# Widget rebuild summary

## Phase 0: Recon

- Confirmed the primary launcher UI is Java/XML Views, with Compose used only in limited integrations. App SDK levels: min 29, target 36, compile 36.
- Found no DI framework; state is managed through app-scoped SharedPreferences and existing grid-layout persistence.
- Identified `DynamicGridLayout` + `GridTemplateManager` as the launcher's own persisted, draggable home layout. Android `AppWidgetHost` exists separately for external app widgets.
- Traced the shared Glance pill: calendar, media preview, and weather preview share its horizontal extension container; MediaSession management remains in `Media`.
- Confirmed Material 3 dynamic theme styles are present for Android 12+ with static palette alternatives.
- Baseline `:app:assembleDebug` succeeded and the app launched on the Pixel 7 emulator. No warnings were reported by the build tool. The UI-tree dump was unavailable, but screenshot capture succeeded.

## Phase 1: Widget foundation

- Added a `HomeWidget` model, per-type renderer registry, shared theme-based `WidgetCard`, and a `HomeWidgetHost` integrated with the launcher's existing dynamic grid.
- Seeded and persisted the Time + Battery row and the Music row in a dedicated SharedPreferences sub-store; grid positions continue to persist through `GridTemplateManager`.
- Verified `:app:assembleDebug` and deployed/relaunched on the Pixel 7 emulator. The three placeholder cards rendered in the requested arrangement and remained after relaunch.
- The legacy clock and Glance pill are still present; replacing their behavior and separating media from Glance remain in later phases. The music preview shares Glance's horizontal preview container rather than being coded inside Weather.

## Phase 2: Material You theming

- Default to dynamic color on Android 12+ and the existing turquoise palette on earlier Android versions. `DynamicColors` is applied only when the dynamic theme is selected; base-resource aliases provide the turquoise fallback.
- Widget cards and placeholder text resolve Material theme roles (`colorSurfaceContainer` and `colorOnSurfaceVariant`); a source search found no hard-coded hex colors in launcher widget code.
- **Verification:** `:app:assembleDebug` succeeded. On the Pixel 7 emulator, changing to a teal wallpaper recolored the cards and date accent. Light and dark screenshots showed readable widget text and appropriately tinted card surfaces.
- The pre-Android-12 fallback is configured but was not separately exercised on a pre-31 emulator.
