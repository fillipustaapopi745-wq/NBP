package com.example.data.remote

import android.content.Intent
import com.example.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.ExternalAuthAction
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.handleDeeplinks
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.serializer.KotlinXSerializer
import io.ktor.client.engine.okhttp.OkHttp
import kotlinx.serialization.json.Json
import java.net.URI

object SupabaseClientProvider {
    const val AUTH_REDIRECT_SCHEME = "nambuild"
    const val AUTH_REDIRECT_HOST = "login-callback"
    const val AUTH_REDIRECT_URL = "$AUTH_REDIRECT_SCHEME://$AUTH_REDIRECT_HOST"

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
    }

    private fun resolveBuildConfigField(name: String): String {
        return runCatching {
            BuildConfig::class.java.getField(name).get(null) as? String
        }.getOrNull().orEmpty().trim()
    }

    val supabaseUrl: String
        get() = resolveBuildConfigField("SUPABASE_URL")

    val supabaseAnonKey: String
        get() = resolveBuildConfigField("SUPABASE_ANON_KEY")

    val googleWebClientId: String
        get() = resolveBuildConfigField("GOOGLE_WEB_CLIENT_ID")

    private fun isValidHttpsUrl(value: String): Boolean {
        if (!value.startsWith("https://", ignoreCase = true)) return false
        val uri = runCatching { URI(value) }.getOrNull() ?: return false
        val host = uri.host ?: return false
        return host.contains(".") && !host.contains(" ")
    }

    private fun isLikelySupabaseApiKey(value: String): Boolean {
        if (value.length < 20 || value.contains(" ")) return false
        if (value.contains("YOUR_SUPABASE_ANON_KEY", ignoreCase = true)) return false
        return true
    }

    fun configurationIssue(): String? {
        val url = supabaseUrl
        val key = supabaseAnonKey
        if (url.isBlank() || url.contains("YOUR_SUPABASE_URL", ignoreCase = true)) {
            return "SUPABASE_URL is missing. Add your Supabase Project URL (https://<project-ref>.supabase.co) in AI Studio Secrets and rebuild."
        }
        if (!isValidHttpsUrl(url)) {
            return "SUPABASE_URL must be your Supabase Project HTTPS URL (e.g. https://<project-ref>.supabase.co from Supabase Dashboard > Project Settings > API), not a password or custom passphrase."
        }
        if (key.isBlank() || key.contains("YOUR_SUPABASE_ANON_KEY", ignoreCase = true)) {
            return "SUPABASE_ANON_KEY is missing. Add your Supabase anon/public API key in AI Studio Secrets and rebuild."
        }
        if (!isLikelySupabaseApiKey(key)) {
            return "SUPABASE_ANON_KEY appears invalid. Copy the full anon/public key from Supabase Dashboard > Project Settings > API into AI Studio Secrets and rebuild."
        }
        return null
    }

    fun isConfigured(): Boolean = configurationIssue() == null

    fun isGoogleWebClientIdValid(): Boolean {
        val id = googleWebClientId
        return id.isNotBlank() &&
            !id.contains("YOUR_GOOGLE_WEB_CLIENT_ID", ignoreCase = true) &&
            id.endsWith(".apps.googleusercontent.com", ignoreCase = true)
    }

    fun googleWebClientIdIssue(): String? {
        val id = googleWebClientId
        if (id.isBlank() || id.contains("YOUR_GOOGLE_WEB_CLIENT_ID", ignoreCase = true)) return null
        return if (!id.endsWith(".apps.googleusercontent.com", ignoreCase = true)) {
            "GOOGLE_WEB_CLIENT_ID is not a Google OAuth 2.0 Web Client ID (expected *.apps.googleusercontent.com). Using Supabase browser Google OAuth fallback when Supabase is configured."
        } else {
            null
        }
    }

    @Volatile
    private var cachedClient: SupabaseClient? = null

    fun clientOrNull(): SupabaseClient? {
        if (!isConfigured()) return null
        return cachedClient ?: synchronized(this) {
            cachedClient ?: createSupabaseClient(
                supabaseUrl = supabaseUrl,
                supabaseKey = supabaseAnonKey
            ) {
                httpEngine = OkHttp.create()
                defaultSerializer = KotlinXSerializer(json)
                install(Auth) {
                    scheme = AUTH_REDIRECT_SCHEME
                    host = AUTH_REDIRECT_HOST
                    defaultExternalAuthAction = ExternalAuthAction.CustomTabs()
                }
                install(Postgrest)
                install(Realtime)
            }.also { cachedClient = it }
        }
    }

    fun handleDeepLinkIntent(intent: Intent?) {
        if (intent == null) return
        val client = clientOrNull() ?: return
        runCatching { client.handleDeeplinks(intent) }
    }

    fun currentUserIdOrNull(): String? {
        val client = clientOrNull() ?: return null
        return runCatching { client.auth.currentUserOrNull()?.id }.getOrNull()
    }
}
