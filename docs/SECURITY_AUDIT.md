# Security Audit — AA: THE ROTATION (BAMIK Signature Edition)

## Audit Scope
- `app/src/main/AndroidManifest.xml` & merged manifest
- `app/build.gradle.kts`, `gradle/libs.versions.toml`, `app/proguard-rules.pro`
- `app/src/main/res/xml/backup_rules.xml`, `data_extraction_rules.xml`
- `app/src/main/java/com/example/game/persistence/SaveManager.kt`
- All source files for network calls, WebViews, logging, secrets, and exported components.

## Findings & Safeguards Applied
1. **Permissions Minimization (Verified)**
   - Only `android.permission.VIBRATE` is declared in `AndroidManifest.xml`.
   - Zero network (`INTERNET`, `ACCESS_NETWORK_STATE`), location, storage, camera, microphone, contacts, SMS, or advertising (`AD_ID`) permissions are present in the merged manifest.
2. **Exported Components (Verified)**
   - Only `com.example.MainActivity` (launcher `MAIN`/`LAUNCHER`) has `android:exported="true"`.
   - No custom exported services, broadcast receivers, or content providers exist. `androidx.startup.InitializationProvider` is `android:exported="false"`.
3. **Backup & Data Extraction Hardening (Fixed)**
   - Updated `AndroidManifest.xml` from `android:allowBackup="true"` to `android:allowBackup="false"`, and replaced sample templates in `backup_rules.xml` and `data_extraction_rules.xml` with explicit `<exclude domain="root" path="." />` directives.
4. **Local Persistence Input Validation (Fixed)**
   - Hardened `SaveManager.deserializeFromJson` with strict bounds clamping (`MAX_SUPPORTED_LEVEL = 10_000`, `MAX_VALID_SCORE = 100_000_000`, `MAX_VALID_STAT = 10_000_000`), `Double.isNaN()` guards on volume floats, and exception fallback to safe defaults so malformed JSON cannot cause crashes or excessive grid allocations.
5. **Release Minification & Log Stripping (Fixed)**
   - Enabled `isMinifyEnabled = true` and `isShrinkResources = true` for `release` in `app/build.gradle.kts`.
   - Added `-assumenosideeffects` rules in `app/proguard-rules.pro` to strip `Log.v/d/i` calls in release builds and DataStore protobuf keep rules.
6. **Secrets & Network Surface (Verified)**
   - Zero hardcoded API keys, signing passwords, or tokens in source code or VCS.
   - Zero HTTP clients, WebViews, dynamic code loading, or analytics SDKs compiled into the application.
