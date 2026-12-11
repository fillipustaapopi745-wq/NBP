package com.example.data.remote

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.IDToken
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.net.ConnectException
import java.net.UnknownHostException

data class SupabaseAuthUser(
    val id: String,
    val email: String,
    val displayName: String
)

sealed interface EmailSignUpOutcome {
    data object SignedIn : EmailSignUpOutcome
    data class ConfirmationRequired(val message: String) : EmailSignUpOutcome
}

private fun UserInfo.toSupabaseAuthUser(): SupabaseAuthUser {
    val metaName = userMetadata?.get("full_name")?.jsonPrimitive?.contentOrNull
        ?: userMetadata?.get("name")?.jsonPrimitive?.contentOrNull
    val resolvedName = metaName?.takeIf { it.isNotBlank() }
        ?: email?.substringBefore("@")?.takeIf { it.isNotBlank() }
        ?: "NamBuild User"
    return SupabaseAuthUser(
        id = id,
        email = email.orEmpty(),
        displayName = resolvedName
    )
}

@SuppressLint("DiscouragedApi")
private fun resolveStringResource(context: Context, name: String): String? {
    val resId = context.resources.getIdentifier(name, "string", context.packageName)
    if (resId == 0) return null
    return runCatching { context.getString(resId) }
        .getOrNull()
        ?.takeIf { it.isNotBlank() && it.endsWith(".apps.googleusercontent.com", ignoreCase = true) }
}

private fun resolveGoogleWebClientId(context: Context): String? {
    if (SupabaseClientProvider.isGoogleWebClientIdValid()) {
        return SupabaseClientProvider.googleWebClientId
    }
    return resolveStringResource(context, "default_web_client_id")
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun observeAuthUserFlow(): Flow<SupabaseAuthUser?> {
    val client = SupabaseClientProvider.clientOrNull() ?: return flowOf(null)
    return client.auth.sessionStatus.map { status ->
        when (status) {
            is SessionStatus.Authenticated -> status.session.user?.toSupabaseAuthUser()
            else -> null
        }
    }
}

fun currentSupabaseAuthUser(): SupabaseAuthUser? {
    val client = SupabaseClientProvider.clientOrNull() ?: return null
    return runCatching { client.auth.currentUserOrNull()?.toSupabaseAuthUser() }.getOrNull()
}

private suspend fun ensureStarterUserProfile(client: SupabaseClient, fallbackName: String? = null) {
    val user = runCatching { client.auth.currentUserOrNull() }.getOrNull() ?: return
    val name = fallbackName?.trim()?.takeIf { it.isNotEmpty() }
        ?: user.toSupabaseAuthUser().displayName
    runCatching {
        client.from("user_profiles").upsert(
            StarterProfileUpsert(
                userId = user.id,
                displayName = name.take(80),
                accountRole = "buyer",
                region = "Khomas",
                city = "Windhoek",
                verificationStatus = "email_verified"
            )
        ) {
            onConflict = "user_id"
            ignoreDuplicates = true
        }
    }.onFailure {
        Log.w("SupabaseAuth", "Starter profile sync skipped: ${it.message}")
    }
}

suspend fun signInWithEmailPassword(
    email: String,
    password: String
): Result<Unit> {
    SupabaseClientProvider.configurationIssue()?.let { issue ->
        return Result.failure(IllegalStateException(issue))
    }
    val client = SupabaseClientProvider.clientOrNull()
        ?: return Result.failure(IllegalStateException("Supabase client is unavailable."))
    val cleanEmail = email.trim().lowercase()
    return try {
        client.auth.signInWith(Email) {
            this.email = cleanEmail
            this.password = password
        }
        ensureStarterUserProfile(client)
        Result.success(Unit)
    } catch (ce: CancellationException) {
        throw ce
    } catch (e: Exception) {
        Log.w("SupabaseAuth", "Email sign-in failed", e)
        Result.failure(Exception(friendlyAuthError(e)))
    }
}

suspend fun signUpWithEmailPassword(
    email: String,
    password: String,
    fullName: String
): Result<EmailSignUpOutcome> {
    SupabaseClientProvider.configurationIssue()?.let { issue ->
        return Result.failure(IllegalStateException(issue))
    }
    val client = SupabaseClientProvider.clientOrNull()
        ?: return Result.failure(IllegalStateException("Supabase client is unavailable."))
    val cleanEmail = email.trim().lowercase()
    val cleanName = fullName.trim()
    return try {
        val createdUser = client.auth.signUpWith(Email) {
            this.email = cleanEmail
            this.password = password
            if (cleanName.isNotEmpty()) {
                data = buildJsonObject {
                    put("full_name", cleanName)
                }
            }
        }
        val activeSession = client.auth.currentSessionOrNull()
        when {
            activeSession != null -> {
                ensureStarterUserProfile(client, fallbackName = cleanName)
                Result.success(EmailSignUpOutcome.SignedIn)
            }
            createdUser != null && createdUser.identities.isNullOrEmpty() -> {
                Result.failure(
                    Exception("An account with $cleanEmail may already exist. Try signing in or resetting your password.")
                )
            }
            else -> {
                Result.success(
                    EmailSignUpOutcome.ConfirmationRequired(
                        "Account created! Check $cleanEmail to confirm your email, then sign in."
                    )
                )
            }
        }
    } catch (ce: CancellationException) {
        throw ce
    } catch (e: Exception) {
        Log.w("SupabaseAuth", "Email sign-up failed", e)
        Result.failure(Exception(friendlyAuthError(e)))
    }
}

suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
    SupabaseClientProvider.configurationIssue()?.let { issue ->
        return Result.failure(IllegalStateException(issue))
    }
    val client = SupabaseClientProvider.clientOrNull()
        ?: return Result.failure(IllegalStateException("Supabase client is unavailable."))
    val cleanEmail = email.trim().lowercase()
    return try {
        client.auth.resetPasswordForEmail(cleanEmail)
        Result.success(Unit)
    } catch (ce: CancellationException) {
        throw ce
    } catch (e: Exception) {
        Log.w("SupabaseAuth", "Password reset failed", e)
        Result.failure(Exception(friendlyAuthError(e)))
    }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    val client = SupabaseClientProvider.clientOrNull()
    if (client == null) {
        onUnauthenticated()
        return
    }
    if (client.auth.currentUserOrNull() != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity()
    val clientId = resolveGoogleWebClientId(context)
    if (activity == null || clientId == null) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                client.auth.signInWith(IDToken) {
                    idToken = token
                    provider = Google
                }
                ensureStarterUserProfile(client)
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: NoCredentialException) {
            onUnauthenticated()
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: (String?) -> Unit = {},
    onOAuthLaunched: (String) -> Unit = {}
) {
    SupabaseClientProvider.configurationIssue()?.let { issue ->
        onAuthError(issue)
        return
    }
    val client = SupabaseClientProvider.clientOrNull()
    if (client == null) {
        onAuthError("Supabase client is unavailable.")
        return
    }

    val activity = context.findActivity()
    if (activity == null) {
        onAuthError("Sign-in requires an active screen context.")
        return
    }

    val clientId = resolveGoogleWebClientId(context)

    suspend fun launchBrowserOAuthFallback() {
        try {
            client.auth.signInWith(Google)
            onOAuthLaunched(
                "Finish signing in with Google in your browser. You will be returned to NamBuild automatically."
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (oauthErr: Exception) {
            Log.e("SupabaseAuth", "Browser Google OAuth failed", oauthErr)
            onAuthError(friendlyAuthError(oauthErr))
        }
    }

    scope.launch {
        if (clientId == null) {
            launchBrowserOAuthFallback()
            return@launch
        }

        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()

        var idToken: String? = null
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                idToken = GoogleIdTokenCredential.createFrom(cred.data).idToken
            } else {
                Log.w("SupabaseAuth", "Unexpected credential type; falling back to Supabase OAuth")
                launchBrowserOAuthFallback()
                return@launch
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: GetCredentialCancellationException) {
            Log.w("SupabaseAuth", "Google Sign-In cancelled: ${e.message}", e)
            onAuthCancelled(e.localizedMessage?.takeIf { it.isNotBlank() })
            return@launch
        } catch (e: GetCredentialException) {
            Log.w("SupabaseAuth", "Credential Manager unavailable (${e.type}); falling back to browser Google OAuth", e)
            launchBrowserOAuthFallback()
            return@launch
        } catch (e: Exception) {
            Log.w("SupabaseAuth", "Credential Manager failed; falling back to browser Google OAuth", e)
            launchBrowserOAuthFallback()
            return@launch
        }

        try {
            val token = requireNotNull(idToken)
            client.auth.signInWith(IDToken) {
                this.idToken = token
                provider = Google
            }
            ensureStarterUserProfile(client)
            onAuthSuccess()
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e("SupabaseAuth", "Supabase Google IDToken sign-in failed", e)
            onAuthError(friendlyAuthError(e))
        }
    }
}

fun signOut(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("SupabaseAuth", "Failed to clear credential state: ${e.message}")
            } finally {
                runCatching { SupabaseClientProvider.clientOrNull()?.auth?.signOut() }
                onSignOutComplete()
            }
        }
    }
}

private fun friendlyAuthError(e: Exception): String {
    if (e is UnknownHostException || e is ConnectException) {
        return "Could not reach your Supabase server. Check your internet connection and verify SUPABASE_URL in AI Studio Secrets."
    }
    val raw = e.localizedMessage ?: e.message ?: "Authentication failed"
    return when {
        raw.contains("Invalid login credentials", ignoreCase = true) ->
            "Incorrect email or password. Please check your credentials and try again."
        raw.contains("Email not confirmed", ignoreCase = true) ->
            "Please confirm your email address using the link sent to your inbox before signing in."
        raw.contains("User already registered", ignoreCase = true) ->
            "An account with this email already exists. Switch to Sign In instead."
        raw.contains("Invalid API key", ignoreCase = true) ||
            raw.contains("401", ignoreCase = true) ->
            "Supabase rejected the API key. Check SUPABASE_ANON_KEY in AI Studio Secrets."
        raw.contains("provider is not enabled", ignoreCase = true) ||
            raw.contains("Unsupported provider", ignoreCase = true) ->
            "Google Sign-In is not enabled in your Supabase project yet. Enable Google under Supabase Dashboard > Authentication > Providers."
        raw.contains("Unable to resolve host", ignoreCase = true) ->
            "Invalid SUPABASE_URL host. Verify your Supabase Project URL in AI Studio Secrets."
        else -> raw
    }
}

@Serializable
private data class StarterProfileUpsert(
    @SerialName("user_id") val userId: String,
    @SerialName("display_name") val displayName: String,
    @SerialName("account_role") val accountRole: String,
    val region: String,
    val city: String,
    @SerialName("verification_status") val verificationStatus: String
)
