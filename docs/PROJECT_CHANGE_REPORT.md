# Project Change Report — V2 BAMIK Signature Edition

## Summary of Changes
1. **Brand & Design System (`ui/theme/Color.kt`, `ui/components/BamikBrandComponents.kt`, `ui/components/CyberComponents.kt`)**
   - Updated surface token to `#191F27` and added subtle Warm Metallic `#D6B77A`.
   - Built reusable design system components: `BamikLogo`, `BamikWordmark`, `GameTitle`, `PrimaryActionButton`, `SecondaryActionButton`, `MinimalIconButton`, `LevelIndicator`, `ScoreIndicator`, `PinCounter`, `ProgressIndicator`, `PremiumDialog`, `BrandFooter`, `SectionHeader`, `SettingsRow`, `SettingsActionRow`.

2. **Animated 5-Scene Cinematic Introduction (`ui/screens/CinematicIntroScreen.kt`)**
   - Implemented 4.8s full first-launch intro (`Scene 01: The Void` -> `Scene 02: The Rotation` -> `Scene 03: Game Reveal` -> `Scene 04: Creator Signature` -> `Scene 05: Transition`) and 1.5s condensed subsequent-launch transition.
   - Added persistent `hasSeenIntro` in `SaveData`/`SaveManager`, skip control after 0.30s, reduced-VFX support, audio preference respect, and lifecycle safety (no replay on background/foreground resume).

3. **UI/UX Screen Enhancements**
   - **MainMenuScreen**: Redesigned hierarchy with `BamikWordmark` at top, `GameTitle` + `MainMenuOrbitalEmblem` in center, prominent `PLAY` CTA, `LEVELS`/`SETTINGS` secondary actions, About shortcut, and `BrandFooter` (`CREATED BY JAWED` / `A BAMIK GAME`).
   - **GameplayScreen & GameplayOverlays**: Upgraded HUD with `LevelIndicator`, `ScoreIndicator`, `PinCounter`, `ProgressIndicator`, `MinimalIconButton`, and press-animated action buttons without altering verified gameplay physics.
   - **LevelSelectScreen & SettingsScreen**: Applied unified design tokens, `SectionHeader`, `SettingsRow`, `PremiumDialog` reset confirmation, and an **About & Brand** section displaying live `BuildConfig.VERSION_NAME` and `BuildConfig.VERSION_CODE`.
   - **AboutScreen**: Added dedicated About & Credits screen with JAWED & BAMIK attribution, version readout, original asset credits, offline Privacy Policy dialog, and Open-Source Notices dialog.

4. **Security Hardening & Release Readiness**
   - Set `android:allowBackup="false"` and explicit exclusion rules in `backup_rules.xml` and `data_extraction_rules.xml`.
   - Enabled R8 code shrinking (`isMinifyEnabled = true`) and resource shrinking (`isShrinkResources = true`) for release builds in `app/build.gradle.kts`, updated `proguard-rules.pro` with log stripping and DataStore keep rules.
   - Added strict numerical bounds validation (`1..10000` levels, `0..100_000_000` scores, NaN checks) in `SaveManager.deserializeFromJson`.
