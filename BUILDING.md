# Building AA Rotation

The GitHub Actions workflow at `.github/workflows/android-apk.yml` runs unit tests and builds the Android debug APK on pushes to `main`.

The APK is uploaded as the workflow artifact named `AA-ROTATION-debug`. Download it from the repository's Actions page after the workflow completes.

For a local build, use JDK 21 and run:

```bash
./gradlew testDebugUnitTest assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.
