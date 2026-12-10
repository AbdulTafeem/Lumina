# Veyraq Implementation Plan

## Scope (per GEMINI.md)
1. **Remove visible Koda leftovers** (names, links, download folder, CI pointing to Koda's author; see `AUDIT_LEFTOVERS.md`), while preserving GPL-3.0 headers, `LICENSE`, `NOTICE.md`, `THIRD_PARTY_NOTICES.md`, and `"Veyraq is based on Koda by ivorisnoob (GPL-3.0)"` in `README.md` and in-app About.
2. **Real Liquid Glass on the bottom navigation bar** (`HomeScreen.kt` `HorizontalFloatingToolbar` / `GlassNavBar` and standard nav bar if simple), keeping Koda's layout, items, and compact height.
3. **Real Liquid Glass on the mini player** (`MiniPlayer.kt`, and `MiniVideoPlayerContent.kt` if simple), keeping text legible on any background.
4. **Onboarding look and wording** (`OnboardingScreen.kt` + `values/strings.xml` text values only; string KEYS stay unchanged; keep `Morph` / `RoundedPolygon` hero and M3 Expressive components).
5. **Appearance toggle**: `"Glass navigation and mini player"` (default ON) in Appearance settings (`ThemePreferences`, `ThemeViewModel`, `MainActivity`, `SettingsScreen`, `SettingsPages`, `buildSettingsSearchIndex`); turning it OFF restores exact upstream Koda nav bar and mini player.

## Architecture Map (Verified in Repo)
- **Bottom Navigation Bar**:
  - `app/src/main/java/com/ivor/ivormusic/ui/home/HomeScreen.kt` (hosts the floating bottom bar; key symbols: `import androidx.compose.material3.NavigationBar, import androidx.compose.material3.NavigationBarItem, import androidx.compose.material3.HorizontalFloatingToolbar, nonExpressiveNavigationBar: Boolean = false,`)
  - `app/src/main/java/com/ivor/ivormusic/ui/components/NavBarScrub.kt` and `NavigationBarHiding.kt` (scrub gesture and scroll hide fraction `hiddenFraction()`)
  - `app/src/main/java/com/ivor/ivormusic/ui/home/HomeNavigationRail.kt` (tablet/landscape rail)
- **Mini Player**:
  - `app/src/main/java/com/ivor/ivormusic/ui/components/MiniPlayer.kt` (composables: `MiniPlayerContent, MiniPlainButton, MiniLoadingIndicator, MiniSongIdentity, MiniProgressFill, MiniPlayingArtwork`)
  - `app/src/main/java/com/ivor/ivormusic/ui/video/MiniVideoPlayerContent.kt` (video mini bar)
  - `app/src/main/java/com/ivor/ivormusic/ui/player/MiniPlayerParking.kt` & `ExpandablePlayer.kt` (parking & expand transition)
- **Liquid Glass Core & Backdrop Recording (`ui/theme/`)**:
  - `GlassSurface.kt` (symbols: `rememberGlassTiltAngle, onSensorChanged, onAccuracyChanged, Modifier, Modifier, Modifier, GlassSurface`): records the underlying content into a shared backdrop `GraphicsLayer` (`rememberGraphicsLayer()` / `drawWithContent`) and samples/refracts it behind floating glass surfaces via AGSL `RuntimeShader` on API 33+, with an API 30-32 frosted tint + gradient rim + specular border fallback.
  - `GlassTokens.kt`: tuned optical & spring tokens (blur, refraction, rim alpha, `DampingRatioMediumBouncy`, `StiffnessLow`/`MediumLow`).
  - `GlassShaders.kt`: AGSL RuntimeShader source + API 33 `SDK_INT` guard.
  - `GlassComponents.kt`: `GlassNavBar`, `GlassPill`, `GlassButton` driven by `MaterialTheme.colorScheme`.
  - `GlassSettingsStore.kt` & `GlassSettingsSection.kt`: quality tier (`GlassQuality`), Reduce Motion awareness, and settings UI.
- **Onboarding**:
  - `app/src/main/java/com/ivor/ivormusic/ui/onboarding/OnboardingScreen.kt` (composables: `OnboardingScreen, WelcomePage, LibraryPage, YouTubePage, VideoModePage, ShortsWarningCard`)
  - `app/src/main/res/values/strings.xml` (English string values only; keys preserved)

## Step-by-Step Execution Sequence
- **Step 1**: Revert Gemini's out-of-scope edits (group b) while preserving `main` commits and your purposeful Veyraq assets (`VeyraqLiveBarsMark`, `Glass*`, branding, `mipmap` icons).
- **Step 2**: Wire the Appearance toggle `"Glass navigation and mini player"` (default ON) across `ThemePreferences`, `ThemeViewModel`, `MainActivity`, `SettingsScreen`, `SettingsPages`, and `buildSettingsSearchIndex`.
- **Step 3**: Refine `GlassSurface.kt`, `GlassTokens.kt`, `GlassShaders.kt`, and `GlassComponents.kt` for shared backdrop `GraphicsLayer` refraction (API 33+), API 30-32 fallback, `GlassQuality`, Reduce Motion, and `ColorScheme`-derived tints/rims.
- **Step 4**: Apply gated Liquid Glass (`glassEnabled`) to `HomeScreen.kt` bottom navigation bar and `MiniPlayer.kt` (plus `MiniVideoPlayerContent.kt` if clean), restoring exact Koda rendering when OFF.
- **Step 5**: Audit & clean remaining Koda leftovers from `AUDIT_LEFTOVERS.md` while preserving required GPL-3.0 attribution.
- **Step 6**: Customize `OnboardingScreen.kt` (`MaterialShapes`, colors, illustrations) and English onboarding/main strings in `values/strings.xml` (keeping all string keys intact).
