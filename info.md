# NamBuild — Firebase, Google JSON & Git Debug APK Configuration Reference

This file documents the exact Firebase, Google Sign-In, signing keystore, Firestore, and GitHub Actions settings used by this app, along with every bug that caused the Git-built debug APK to fail to install or crash while working in preview.

---

## 1. Root Causes: Preview Works vs. Git Debug APK Fails

1. **Signing / Keystore Mismatch (Install Failure & Google Sign-In Error)**
   - Android rejects installing an APK over an existing preview/previous build if the signing certificate differs (`INSTALL_FAILED_UPDATE_INCOMPATIBLE` / *"App not installed as package appears to be invalid"*).
   - GitHub Actions must decode `debug.keystore.base64` into `debug.keystore` before running Gradle and `apksigner`. If `debug.keystore.base64` is missing from Git, the workflow generates a random keystore whose SHA-1 does **not** match `app/google-services.json`, breaking Google Sign-In and APK upgrades.
   - `apksigner` must sign with **v1, v2, and v3** schemes after `zipalign` for compatibility across Android 7 through Android 16 devices.

2. **Missing/Malformed Resources & Package Bloat**
   - `ic_launcher_background.xml` previously had an invalid `aapt` XML namespace (`http://schemas.android.com/apk/res/aapt` instead of `http://schemas.android.com/aapt`), failing Android Lint (`[ResAuto]`) and corrupting adaptive icon compilation on some devices.
   - Large photo drawables (`img_*.jpg`) in `res/drawable/` instead of `res/drawable-nodpi/` caused density upscaling memory issues and Lint `[IconLocation]` errors.

3. **Firebase Initialization (`Default FirebaseApp is not initialized`)**
   - Calling `Firebase.auth` or `FirebaseFirestore.getInstance(...)` before `FirebaseInitProvider` completes (or in unit tests / cold-start edge cases where `namespace = "com.example"` differs from `applicationId = "com.aistudio.nambuild.kwxmpq"`) threw `IllegalStateException`.
   - Fixed via `ensureFirebaseInitialized(context)` in `AuthManager.kt`, called at `MainActivity.onCreate` and inside `NamBuildApp`, with a fallback `FirebaseOptions.Builder()` that reads `R.string.google_app_id`, `R.string.google_api_key`, `R.string.project_id`, `R.string.gcm_defaultSenderId`, and `R.string.google_storage_bucket`.
   - Replaced `resources.getIdentifier("default_web_client_id", ...)` with direct `context.getString(R.string.default_web_client_id)`.

4. **Silent `google-services.json` Warning in Gradle**
   - `app/build.gradle.kts` uses `missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN` and `gradle.properties` sets `googleServices.missing.passthrough=true`. If `app/google-services.json` is not pushed to Git, the APK compiles without Firebase resources and fails at runtime.

5. **Credential Manager / Google Play Services / Location Edge Cases**
   - `AuthManager.kt` now handles `NoCredentialException`, `GetCredentialCancellationException`, and recursive `ContextWrapper` unwrapping (`findActivity()`), and uses one credential option per `GetCredentialRequest` (`GetSignInWithGoogleOption` for button sign-in, `GetGoogleIdOption` for silent startup check).
   - `MapSearchScreen.kt` wraps `LocationServices.getFusedLocationProviderClient(...)` in `try/catch` for devices without Play Services location support.

6. **Firestore Named Database & Rules Parity**
   - Always pass `R.string.firestore_database_id` to `FirebaseFirestore.getInstance(databaseId)`. Never call parameterless `FirebaseFirestore.getInstance()` or `Firebase.firestore` because `(default)` is unprovisioned on this Firebase project.
   - Direct messages and chat replies are capped at `1000` characters in UI to match `firestore.rules`.

---

## 2. Exact Project & Firebase Identifiers

| Setting | Exact Value |
|---|---|
| App Name (`strings.xml`, `settings.gradle.kts`, `metadata.json`) | `NamBuild` |
| `applicationId` (`app/build.gradle.kts`) | `com.aistudio.nambuild.kwxmpq` |
| `namespace` (`app/build.gradle.kts`) | `com.example` |
| Firebase `project_id` | `gen-lang-client-0358045458` |
| Firebase `project_number` | `970237738118` |
| `mobilesdk_app_id` / `google_app_id` | `1:970237738118:android:5be3756ebb27e59d456507` |
| `storage_bucket` | `gen-lang-client-0358045458.firebasestorage.app` |
| Firestore Database ID (`firestore_database_id`) | `ai-studio-android-cityscop-975bfc5c-a957-48fd-bbe1-e2a6576519d2` |
| Android OAuth Client ID (`client_type: 1`) | `970237738118-nlejiq6noc8ha1qijjj48c6ft0cdnbr7.apps.googleusercontent.com` |
| Web OAuth Client ID (`client_type: 3` / `default_web_client_id`) | `970237738118-ppt8bcscqhsirf7220hr9aje2bei0vcd.apps.googleusercontent.com` |
| Debug Keystore File (decoded from `debug.keystore.base64`) | `debug.keystore` |
| Debug Keystore Alias / StorePass / KeyPass | `androiddebugkey` / `android` / `android` |
| Debug Keystore SHA-1 (matches `google-services.json`) | `FB:AE:16:D7:D6:B9:86:52:FE:24:D1:B8:0D:94:C1:2B:0B:8D:72:AF` |
| Debug Keystore SHA-256 | `D9:96:37:10:F0:5E:E5:FC:85:75:52:62:AF:8D:31:BE:FF:70:8C:AE:9F:38:02:FF:29:EB:F9:BE:67:C8:A4:A1` |

> **Important Note for Release Builds & Firebase Console:**
> - `app/google-services.json` currently registers only the **debug** SHA-1 (`fbae16d7d6b98652fe24d1b80d94c12b0b8d72af`).
> - If Google Sign-In fails on a physical device or if you build a `release` APK with a separate upload keystore, open **Firebase Console -> Project `gen-lang-client-0358045458` -> Project Settings -> Your apps (`com.aistudio.nambuild.kwxmpq`)**, confirm **Google** sign-in provider is enabled in Authentication, add the SHA-256 (`D9:96:37:10:F0:5E:E5:FC:85:75:52:62:AF:8D:31:BE:FF:70:8C:AE:9F:38:02:FF:29:EB:F9:BE:67:C8:A4:A1`) and any release keystore SHA-1/SHA-256, and replace `app/google-services.json`.

---

## 3. Exact `app/google-services.json`

Save at `app/google-services.json`:

```json
{
  "project_info": {
    "project_number": "970237738118",
    "project_id": "gen-lang-client-0358045458",
    "storage_bucket": "gen-lang-client-0358045458.firebasestorage.app"
  },
  "client": [
    {
      "client_info": {
        "mobilesdk_app_id": "1:970237738118:android:5be3756ebb27e59d456507",
        "android_client_info": {
          "package_name": "com.aistudio.nambuild.kwxmpq"
        }
      },
      "oauth_client": [
        {
          "client_id": "970237738118-nlejiq6noc8ha1qijjj48c6ft0cdnbr7.apps.googleusercontent.com",
          "client_type": 1,
          "android_info": {
            "package_name": "com.aistudio.nambuild.kwxmpq",
            "certificate_hash": "fbae16d7d6b98652fe24d1b80d94c12b0b8d72af"
          }
        },
        {
          "client_id": "970237738118-ppt8bcscqhsirf7220hr9aje2bei0vcd.apps.googleusercontent.com",
          "client_type": 3
        }
      ],
      "api_key": [
        {
          "current_key": "AIzaSyClg6DDZBVySMzGKLneyLCRrfOiroUj-9s"
        }
      ],
      "services": {
        "appinvite_service": {
          "other_platform_oauth_client": [
            {
              "client_id": "970237738118-ppt8bcscqhsirf7220hr9aje2bei0vcd.apps.googleusercontent.com",
              "client_type": 3
            }
          ]
        }
      }
    }
  ],
  "configuration_version": "1"
}
```

---

## 4. Exact `firebase_applet_config.xml` & `firebase.json`

Save at `app/src/main/res/values/firebase_applet_config.xml`:

```xml
<?xml version="1.0" encoding="utf-8" standalone="no"?>
<resources>
    <string name="firestore_database_id" translatable="false">ai-studio-android-cityscop-975bfc5c-a957-48fd-bbe1-e2a6576519d2</string>
</resources>
```

Save at `firebase.json`:

```json
{
  "firestore": [
    {
      "database": "ai-studio-android-cityscop-975bfc5c-a957-48fd-bbe1-e2a6576519d2",
      "rules": "firestore.rules"
    }
  ],
  "emulators": {
    "firestore": {
      "host": "127.0.0.1",
      "port": 8085
    },
    "ui": {
      "enabled": false
    }
  }
}
```

---

## 5. Exact Gradle & Firebase Initialization Code Pattern

### Required Gradle Plugins & Dependencies (`app/build.gradle.kts` & `gradle/libs.versions.toml`)
- `alias(libs.plugins.google.services)` (v4.5.0)
- `implementation(platform(libs.firebase.bom))` (v35.1.0)
- `implementation(libs.firebase.firestore)`
- `implementation(libs.firebase.auth)`
- `implementation(libs.androidx.credentials)` (v1.5.0)
- `implementation(libs.androidx.credentials.play.services)` (v1.5.0)
- `implementation(libs.googleid)` (v1.1.1)

### Safe Initialization & Firestore Instantiation
- Call `ensureFirebaseInitialized(applicationContext)` in `MainActivity.onCreate()` before accessing `Firebase.auth`.
- Read Web Client ID with `context.getString(R.string.default_web_client_id)`.
- Initialize Firestore strictly with the named database ID:
  ```kotlin
  val databaseId = app.getString(R.string.firestore_database_id)
  val db = FirebaseFirestore.getInstance(databaseId)
  ```

---

## 6. Exact GitHub Actions Workflow (`.github/workflows/build-apk.yml`)

```yaml
name: Build Debug APK

on:
  push:
    branches:
      - main
      - master
  workflow_dispatch:

jobs:
  build-apk:
    runs-on: ubuntu-latest

    steps:
      - name: Checkout repository
        uses: actions/checkout@v4

      - name: Set up JDK 21
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: "21"

      - name: Set up Gradle
        uses: gradle/actions/setup-gradle@v4

      - name: Prepare debug keystore and env
        run: |
          if [ -f debug.keystore.base64 ]; then
            tr -d '\r\n' < debug.keystore.base64 | base64 -d > debug.keystore
          elif [ ! -f debug.keystore ]; then
            keytool -genkeypair -v -keystore debug.keystore \
              -storepass android -alias androiddebugkey -keypass android \
              -keyalg RSA -keysize 2048 -validity 10000 \
              -dname "CN=Android Debug,O=Android,C=US"
          fi
          keytool -list -keystore debug.keystore -storepass android -alias androiddebugkey
          if [ ! -f .env ] && [ -f .env.example ]; then
            cp .env.example .env
          fi

      - name: Run tests, lint and assemble Debug APK
        run: |
          chmod +x gradlew
          ./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug --no-daemon

      - name: Sign and verify APK (v1, v2, v3)
        run: |
          BUILD_TOOLS_DIR=$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -n 1)
          APK_IN="app/build/outputs/apk/debug/app-debug.apk"
          APK_OUT="app/build/outputs/apk/debug/NamBuild-debug.apk"
          "$BUILD_TOOLS_DIR/zipalign" -f -p 4 "$APK_IN" "$APK_OUT"
          "$BUILD_TOOLS_DIR/apksigner" sign \
            --ks debug.keystore \
            --ks-pass pass:android \
            --ks-key-alias androiddebugkey \
            --key-pass pass:android \
            --v1-signing-enabled true \
            --v2-signing-enabled true \
            --v3-signing-enabled true \
            "$APK_OUT"
          "$BUILD_TOOLS_DIR/zipalign" -c -v 4 "$APK_OUT" > /dev/null
          "$BUILD_TOOLS_DIR/apksigner" verify --verbose --print-certs "$APK_OUT"

      - name: Upload Debug APK
        uses: actions/upload-artifact@v4
        with:
          name: NamBuild-debug-apk
          path: app/build/outputs/apk/debug/NamBuild-debug.apk
          if-no-files-found: error
```

---

## 7. Pre-Push Checklist for Git & Phone Testing

1. Verify these files are included when pushing to Git (none are excluded by `.gitignore`):
   - `app/google-services.json`
   - `app/src/main/res/values/firebase_applet_config.xml`
   - `debug.keystore.base64`
   - `firestore.rules`
   - `firebase.json`
   - `firebase-blueprint.json`
   - `.github/workflows/build-apk.yml`
   - `gradlew`, `gradle/wrapper/gradle-wrapper.jar`, `gradle/wrapper/gradle-wrapper.properties`
2. If you previously installed an older APK signed with a different keystore on your phone, **uninstall the old NamBuild app from the phone** before installing `NamBuild-debug.apk` from GitHub Actions.
3. Deploy Firestore rules when changing `firestore.rules`:
   - Uses database `ai-studio-android-cityscop-975bfc5c-a957-48fd-bbe1-e2a6576519d2` in `firebase.json`.
   - Local rules emulator test command:
     ```bash
     FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
     ```
