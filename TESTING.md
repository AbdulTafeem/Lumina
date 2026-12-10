# Veyraq Device Testing Checklist

Run through these checks on a physical Android device (and an API 30-32 emulator or device for the fallback path) before cutting a release.

## 1. Glass On and Off Toggle
- Open **Settings > Customization > Glass navigation and mini player**.
- Toggle **Glass navigation and mini player** **ON**: confirm the bottom navigation bar and floating mini player render live refraction, specular rim highlights, and adaptive contrast over scrolling feeds.
- Toggle **Glass navigation and mini player** **OFF**: confirm both surfaces switch cleanly to opaque/tonal Material 3 surfaces with no visual artifacts, flicker, or stale shader layers.
- Kill and relaunch the app to verify the preference persists across restarts.

## 2. Three Distinct Artworks (Adaptive Contrast & Refraction)
Play or queue tracks with three contrasting cover styles and verify text/icon legibility on the mini player and navigation bar:
- [ ] **Bright / white-dominant artwork** (e.g., high-key album cover): dark ink/icons remain crisp and readable without washing out.
- [ ] **Dark / pure-black artwork**: light ink/icons and specular rim highlights remain clearly visible without crushing into the background.
- [ ] **High-saturation neon / multi-color artwork**: chromatic dispersion and tinting stay balanced without clipping or muddying track titles and play/pause controls.

## 3. Themes: Light, Dark, and Pure-Black AMOLED
- Switch theme mode to **Light**, **Dark**, and **AMOLED (Pure Black)** under **Settings > Customization**.
- Confirm the bottom navigation bar, mini player, sheets, and status/navigation system bars adapt cleanly in all three modes with glass both **ON** and **OFF**.
- In **AMOLED** mode, confirm background surfaces stay true `#000000` while glass rims and controls retain clear separation.

## 4. Screen Rotation & Layout Transitions
- Rotate the device between **Portrait** and **Landscape** on Home, Search, Library, and Watch screens with the mini player visible.
- Confirm the glass lens bounds, corner radii, and navigation rail/bar insets resize smoothly without stretched refraction or clipped labels.

## 5. Music Player Expand & Collapse
- Tap the mini player and drag/swipe up to expand into the full Now Playing sheet; drag/swipe down or press Back to collapse.
- Confirm smooth handoff between the glass mini player and full player with no stuck scrim, z-order overlap, or frame drops during the gesture.

## 6. Video Mini Player & Mode Switching
- Start a video, minimize it into the **video mini player**, and switch between **Music** and **Video** modes on Home.
- Confirm the video mini player and glass navigation bar coexist without overlapping controls, audio/video desync, or gesture conflicts.

## 7. New Onboarding Flow
- Clear app data (or install fresh) and walk through the **Onboarding** screens.
- Verify the refreshed onboarding layout, typography, spacing, artwork/cards, and theme/taste setup steps complete cleanly into Home.

## 8. API 30-32 Fallback (Android 11-12L)
- Test on an **Android 11 (API 30)**, **Android 12 (API 31)**, or **Android 12L (API 32)** device/emulator where AGSL `RuntimeShader` is unavailable.
- Confirm the navigation bar and mini player automatically use the Material 3 frosted-tint and specular-border fallback with no crashes, missing backgrounds, or unreadable text.
- Verify **Settings > Customization > Glass navigation and mini player** behaves cleanly and reflects supported capabilities.

## 9. Janky-Frame & Rendering Performance Check (`adb gfxinfo`)
With **Glass navigation and mini player** enabled on a physical device, reset stats, scroll Home/Search feeds and expand/collapse the player for ~15-20 seconds, then inspect frame timings:

```bash
adb shell dumpsys gfxinfo com.ivor.ivormusic reset
# Scroll feeds, switch tabs, and expand/collapse the mini player for ~15-20s
adb shell dumpsys gfxinfo com.ivor.ivormusic
```

Check the output summary:
- **Janky frames:** should stay low (target **< 5%** during active scrolling/transitions, **0%** at idle).
- **90th / 95th / 99th percentile frame time:** confirm 90th and 95th percentiles remain within the display refresh budget (**<= 16.67 ms** at 60 Hz, **<= 8.33 ms** at 120 Hz).
