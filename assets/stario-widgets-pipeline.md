# Stario Fork: Widget Rebuild Pipeline

Instructions for the coding agent. Work through the phases **in order**. Finish and verify each phase before starting the next. Commit after every phase with a clear message.

## Context

A reference pack recovered from the v1.42 APK (`stario-v1.42-widget-reference.zip`) accompanies this file. Read its `README.md` first. Use it as a behaviour and visual spec, and re-implement everything in the v2 architecture rather than copying decompiled code.

Stario is an Android launcher (repo archived, v2 source only). The v1.42 source is not available, so the v1-style widgets must be rebuilt from scratch inside the v2 codebase.

Two reference screenshots are attached to the task:

- **Image 1 (target look, v1):** the design to reproduce.
- **Image 2 (current state, v2):** the date/weather pill (marked in red) currently swallows the music player. That is the bug to fix.

**Priority:** widgets. Everything else is secondary.

## Target design (from Image 1)

All widgets are rounded cards (about 28dp corner radius) using a tonal surface colour from the theme, with generous inner padding.

| Widget | Size | Contents |
|---|---|---|
| **Time** | Small square (1x1) | Large bold time (`13:17`) centred. Beneath it, a rounded outline chip with the **seconds** (`31`), or AM/PM in 12-hour mode. See the reference pack. |
| **Battery** | Small square (1x1) | Circular progress ring with a phone icon in the centre. Percentage in bold below (`87%`). Ring fill = battery level. |
| **Music** | Wide (2x1), standalone | Rounded-square album art on the left. On the right: small uppercase status label (`PLAYING`), bold track title, secondary-colour artist name. |

Time and Battery sit side by side in one row. The Music card sits below them as its **own** widget, not nested in any other container. Header text (greeting, date, temperature) is separate from all three and not part of this task unless it is already working.

## Phase 0: Recon (no code changes)

1. Read the whole repo. Identify and write down in a short `NOTES.md`:
   - UI stack (Jetpack Compose, XML Views, or mixed), min/target SDK, DI, state management.
   - How the home screen is structured: where widgets are placed, laid out and persisted.
   - Where the existing **date/weather pill** is implemented and how the **music player** gets embedded inside it.
   - Where the **theme** is defined and whether Material You dynamic colour is already wired up (`dynamicDarkColorScheme` / `dynamicLightColorScheme`, or `DynamicColors` for Views).
   - Whether the launcher uses its own widget abstraction or Android `AppWidgetHost`.
2. Build and run the app once to confirm the baseline works. Record any pre-existing build warnings so you don't mistake them for regressions.
3. Do not start coding until `NOTES.md` exists. **Match the existing stack and conventions in everything that follows.**

## Phase 1: Widget foundation

Goal: one consistent way to define and place home screen widgets.

1. If a widget abstraction already exists, extend it. If not, create a minimal one:
   - A `HomeWidget` model: `id`, `type` (`TIME`, `BATTERY`, `MUSIC`, ...), `size` (span in grid cells), `position`.
   - A shared `WidgetCard` container composable/view: rounded corners, theme-based surface colour, consistent padding and elevation (none or tonal).
2. Add a registry mapping `type` to its renderer, so new widgets are a single entry.
3. Persist the widget list (DataStore/Room/whatever the project already uses) so layout survives restarts.
4. Seed the default home layout to match Image 1: row 1 = Time + Battery, row 2 = Music.

**Done when:** an empty placeholder card for each type renders in the right place and survives an app restart.

## Phase 2: Material You theming

Goal: widgets never hard-code colours.

1. Make sure the launcher theme exposes dynamic colour on Android 12+ and a sensible static fallback (use the teal palette from Image 1 as the fallback seed).
2. Widgets must read colours **only** from theme roles:
   - Card background: `surfaceContainer` / `surfaceContainerHigh`
   - Primary text and icons: `onSurface`
   - Secondary text (artist, labels): `onSurfaceVariant`
   - Accents (battery ring, date chip outline): `primary`; ring track: `primary` at low alpha or `surfaceVariant`
3. Verify by changing the system wallpaper: widgets must recolour without a restart (or at most on activity recreate).
4. Light and dark mode must both work with adequate contrast.

**Done when:** no raw hex colours exist in any widget file, and wallpaper changes retheme them.

## Phase 3: Time widget (from scratch)

1. Render current time in a large, bold, tabular-style font, centred in a `WidgetCard`.
2. Respect the system 12/24-hour setting (`DateFormat.is24HourFormat`).
3. Below the time, show a small outlined chip (outline in `primary`). In 24-hour mode it shows the **seconds**; in 12-hour mode it shows **AM/PM**. (This matches the original v1.42 widget. It is not the date.)
4. Update every minute using a dynamically registered `ACTION_TIME_TICK` receiver (or a lifecycle-aware ticker in Compose). Also handle `ACTION_TIME_CHANGED` and `ACTION_TIMEZONE_CHANGED`. Unregister on dispose so nothing leaks.
5. Text must scale down gracefully for large system font sizes (no clipping or overflow).

**Done when:** it matches Image 1 closely, ticks over exactly on the minute, and honours 12/24h.

## Phase 4: Battery widget (from scratch)

1. Draw a circular progress ring (custom `Canvas`/`CircularProgressIndicator` with round caps) whose sweep = battery percentage.
2. Put a phone icon in the centre of the ring and the percentage in bold text below.
3. Read battery state from the sticky `ACTION_BATTERY_CHANGED` broadcast (`BatteryManager.EXTRA_LEVEL` / `EXTRA_SCALE`, plus `EXTRA_STATUS` for charging). Register dynamically while the launcher is visible; unregister afterwards.
4. Charging state: show a small bolt indicator or switch the icon, without changing the layout size.
5. Animate ring changes smoothly (short tween), but don't animate on first draw.

**Done when:** the ring and percentage track the real battery live, including plugging and unplugging the charger.

## Phase 5: Decouple the music player

This is the bug shown in Image 2.

1. Find where the music player is nested inside the date/weather pill (from Phase 0 notes).
2. Pull it out into its own standalone `MUSIC` widget in the registry. **Do not rewrite the media-session logic.** Reuse the existing code for track, artist, album art and playback state; only move and restyle the UI.
3. Layout per Image 1: album art (rounded square, about 72dp) at the left; status label (`PLAYING` / `PAUSED`, small uppercase, `onSurfaceVariant`), then title (bold, single line, ellipsised), then artist (secondary colour, single line).
4. The date/weather pill must go back to showing only date and weather, with no music UI inside it.
5. **Visibility rule:** the music widget only appears when music is actually playing. When there is no active media session, or nothing is playing, the widget is not shown at all: no placeholder, no empty card, no blank gap. The rest of the home layout (Time + Battery row) should close up cleanly without it.
   - Show it when playback starts and remove it (with a short fade/size transition) when playback stops and the media session ends.
   - Decide how paused state behaves from the existing media-session logic: keep the card visible while a session is active but paused (label switches to `PAUSED`), and hide it only once the session is gone. Note this choice in `NOTES.md`.
   - This visibility is automatic and separate from the edit-mode X button in Phase 6: the user can still remove the music widget manually, and it should not reappear on its own after manual removal unless they re-add it.

**Done when:** with music playing, the music card appears as its own widget under the Time/Battery row; when playback ends, it disappears and the layout reflows with no gap; and the date/weather pill is clean.

## Phase 6: Long-press edit mode with remove (X) button

1. Long-press on a widget (or empty home area) enters **edit mode** with a short haptic tick.
2. In edit mode, every widget shows a small **X** badge at its top-right corner (circular, theme-coloured, at least 48dp touch target even if the visual is smaller).
3. Tapping X removes that widget with a brief exit animation and updates persisted state.
4. Exit edit mode by tapping empty space, pressing back, or the system back gesture.
5. While in edit mode, normal widget taps (e.g. play/pause) should be suppressed so removal isn't triggered accidentally.
6. Give removed widgets a way back: a long-press on empty space, or an existing "add widget" entry point, should let the user re-add Time, Battery and Music. If there is no add flow yet, build a minimal bottom sheet listing the available widget types.
7. Add accessibility labels (`Remove <widget name>`).

**Done when:** you can long-press, remove any widget, restart the app, and the removal persists. You can also add it back.

## Phase 7: Polish and QA

1. Test on at least one small and one large screen/density, and with font scale at 1.0 and 1.3+.
2. Test dark/light mode and 3+ different wallpapers for theming.
3. Check there are no leaked receivers (rotate the screen and background/foreground the launcher repeatedly).
4. Remove dead code from the old pill/music coupling.
5. Update `README.md`: credit Răzvan Albu as the original author, link the upstream repo, state the licence, and document how to add a new widget type via the registry.

## Ground rules

- **Reuse before rewriting.** Only build from scratch what is listed above (time, battery).
- **No hard-coded colours or magic dimensions**; use theme tokens and shared dimension constants.
- **Keep commits small** and phase-scoped so any phase can be reverted cleanly.
- **If something in the codebase contradicts these instructions**, stop and note the conflict in `NOTES.md` instead of guessing.
- **Report back after each phase** with: what changed, what was verified, anything unresolved.
