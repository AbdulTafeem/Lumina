# GEMINI.md — project rules for Veyraq (Android, Kotlin, Jetpack Compose)

## Project
Veyraq Music: Android app, package and applicationId `com.ivor.ivormusic` (DO NOT change the applicationId or namespace), derived from Koda (GPL-3.0). minSdk 30, targetSdk 36, compileSdk 37.
Backend AND most of the UI intentionally stay as upstream Koda. Koda's DESIGN.md and CLAUDE.md in this repo are still valid. Do not redesign screens that are not listed below.

## Scope: only these touches
1. Remove visible Koda leftovers (names, links, download folder, CI pointing to Koda's author). A list is in AUDIT_LEFTOVERS.md.
2. Real Liquid Glass on the bottom navigation bar (floating one and, if simple, the standard one).
3. Real Liquid Glass on the mini player (music mini player, and the video mini player only if it is easy).
4. My own onboarding look and my own wording for onboarding and a few main texts (string KEYS stay the same, only English text changes).
Everything else stays as it is. If you think something else should change, ask first.

## How to work (strict)
1. ONE step at a time. Never start the next step before I type "next".
2. Every step: (a) say which files you will change, (b) edit, (c) run `./gradlew :app:assembleDebug` and `./gradlew :app:testDebugUnitTest`, fix errors, (d) `git add -A && git commit -m "<step>: <what>"`, (e) short report: files changed, what I should test on my phone, risks. Then STOP.
3. Work on branch `ios-glass`. Never touch `main`. No force-push. Ask before deleting files or running commands outside the repo.
4. Small diffs. If a step needs more than about 8 files, split it.
5. If a build fails and you cannot fix it in 3 tries, stop and show me the error.
6. Do not invent numbers. Glass and spring values are tuned values, expose them as tokens (GlassTokens) so I can adjust them.
7. Never edit or remove LICENSE, upstream copyright headers, NOTICE.md or THIRD_PARTY_NOTICES.md, except to ADD credits. The README and the in-app About must keep the line "Veyraq is based on Koda by ivorisnoob (GPL-3.0)".
8. Never open, print or send local.properties, the keystore folder, signing passwords or any secret.

## Technical rules
- The glass core already exists in ui/theme (GlassSurface, GlassTokens, GlassShaders, a port of MIT licensed samasante/liquid-glass, shared backdrop GraphicsLayer). Reuse and fix it, do not write a second one.
- AGSL needs API 33. API 30-32 must get a clean fallback (frosted tint, gradient rim, specular border). Nothing may crash on API 30. Respect GlassQuality and Reduce Motion.
- Compose: stable state, graphicsLayer for animated values, no work in composition.
- Springs for movement, interruptible gestures, haptics through the existing KodaHaptics helper.
- Glass only on floating layers (nav bar, mini player). Keep text readable on any background.
- Keep all features working and unit tests compiling.