# Dependency Audit — AA: THE ROTATION

## Active Production Dependencies (`app/build.gradle.kts`)
All active dependencies are official AndroidX / Jetpack / Kotlin libraries validated for Google Play Creator Program and standard Play compliance:

| Dependency | Version | Purpose | Network / Ad SDK? |
|---|---|---|---|
| `androidx.compose.bom` | `2024.09.00` | Jetpack Compose UI BOM | No |
| `androidx.activity:activity-compose` | `1.10.1` | Edge-to-edge Activity & BackHandler | No |
| `androidx.compose.material3` | BOM | Material 3 UI components | No |
| `androidx.compose.material:material-icons-*` | BOM | Vector icons | No |
| `androidx.core:core-ktx` | `1.18.0` | Core Kotlin extensions | No |
| `androidx.datastore:datastore-preferences` | `1.1.7` | Offline local preferences storage | No |
| `androidx.lifecycle:*` | `2.8.7` | ViewModel & lifecycle-aware state collection | No |
| `org.jetbrains.kotlinx:kotlinx-coroutines-*` | `1.10.2` | Coroutines & Flow | No |

## Removed / Commented-Out Unused Dependencies
To minimize APK/AAB size and eliminate unnecessary attack surface, the following unused template dependencies remain commented out:
- Firebase (`firebase-bom`, `firebase-ai`, `firebase-appcheck-*`)
- Networking (`retrofit`, `okhttp`, `logging-interceptor`, `moshi-*`)
- Room (`room-runtime`, `room-ktx`, `room-compiler`)

## Test-Only Dependencies (`testImplementation` / `debugImplementation`)
- `junit:4.13.2`, `robolectric:4.16.1`, `kotlinx-coroutines-test:1.10.2`, `androidx.test.*`, `androidx.compose.ui:ui-test-*` (excluded from release APK/AAB).
