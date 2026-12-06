# Google Play Readiness Checklist — AA: THE ROTATION

## 1. SDK & Package Configuration
- **Package Identity (`applicationId`):** `com.aistudio.aarotation.qxpvkt` (preserved)
- **Target SDK:** `36` (Android 16 — meets Google Play's August 31, 2026 API 36 requirement for new apps and updates)
- **Compile SDK:** `36` (minorApiLevel `1`)
- **Min SDK:** `24` (Android 7.0)
- **Version:** `versionName = "1.0.0"`, `versionCode = 1`
- **App Launcher Title:** `AA Rotation` (11 chars, <= 30 chars, no emojis, no ALL CAPS, no buzzwords)

## 2. Data Safety Declaration Guide
Based on code & merged manifest audit:
- **Does your app collect or share any of the required user data types?** **No**
- **Is all of the user data collected by your app encrypted in transit?** Not applicable (offline-only, no data collected or transmitted)
- **Do you provide a way for users to request that their data is deleted?** Local reset available inside Settings -> Reset Progression.

## 3. Ads, Purchases & Content Rating
- **Ads:** Contains NO ads (`No, my app does not contain ads`). No AdMob/advertising SDKs are included.
- **In-App Purchases:** None.
- **Target Audience:** General arcade audience (`13+` / `Everyone` — do not mark "Designed for Children" unless specifically reviewed).
- **Content Rating Questionnaire:** Pure abstract geometric arcade gameplay; no violence, gambling, user-generated content, or location sharing.

## 4. Remaining Owner Actions Before Play Console Submission
1. **Upload Keystore & Release Signing:** Configure `my-upload-key.jks` (or Play App Signing upload key) with `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` in your secure release environment to sign the `.aab`.
2. **Privacy Policy Hosting (Optional/Recommended):** Host `docs/PRIVACY_POLICY.md` at a public HTTPS URL (e.g., GitHub Pages or studio site) and enter that URL in Play Console -> App Content -> Privacy Policy (Play Console requires a valid URL if listing publicly, even for offline apps).
3. **Device Screenshots:** Capture at least 2–4 real 1080×1920 phone screenshots from an Android emulator or physical device showing Main Menu, active Gameplay, Level Select, and About/Settings.
4. **Store Listing Copy:** Paste title (`AA Rotation` / `AA — The Rotation`), short description, and `store_assets/` graphics (`play_store_icon_512x512.png`, `feature_graphic_1024x500.png`).
