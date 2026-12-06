# Security Summary

**Reviewed Files**: 26
**Issues Resolved**: 3

### Issues Resolved
| Area | File | Line | What Was Happening | Impact | Status | How It Was Fixed |
|---|---|---|---|---|---|---|
| Auto Backup Rules | `app/src/main/AndroidManifest.xml`, `backup_rules.xml`, `data_extraction_rules.xml` | 8 | `allowBackup` was enabled with sample commented-out rules. | Low | Fixed | Set `android:allowBackup="false"` and explicitly excluded root data from backup and device transfer. |
| Save Payload Bounds | `app/src/main/java/com/example/game/persistence/SaveManager.kt` | 69 | Large tampered level or score numbers in local JSON were not upper-bounded. | Medium | Fixed | Added strict upper bounds (`10,000` max level, `100,000,000` max score) and `NaN` guards during deserialization. |
| Release R8 & Log Stripping | `app/build.gradle.kts`, `app/proguard-rules.pro` | 45 | Release minification/resource shrinking were disabled. | Medium | Fixed | Enabled `isMinifyEnabled = true` and `isShrinkResources = true` with DataStore keep rules and debug log stripping. |

### Safeguards Verified
| Area | File | How It's Protected |
|---|---|---|
| Permissions | `app/src/main/AndroidManifest.xml` | Declares only `VIBRATE` (install-time); zero network, storage, location, camera, or ad permissions. |
| Exported Components | `app/src/main/AndroidManifest.xml` | Only `MainActivity` is exported as the launcher entry point; all other components are unexported. |
| Secrets & Signing | `app/build.gradle.kts`, `.env.example` | No private keys, passwords, or API tokens exist in source code; release signing reads external env variables. |
