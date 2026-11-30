# Widget rebuild recon

## Phase 0: Recon

- **UI stack:** The launcher is primarily Java + Android Views/XML. Compose is enabled and used in limited places (for example `SliderComposeView`), but the launcher/widget surface is not Compose. The app uses Material Components/Material 3 styling. `:app` has `compileSdk 36`, `minSdk 29`, and `targetSdk 36`.
- **DI and state:** No DI framework is configured; `Launcher` constructs its own widget objects. Persistent settings use app-scoped `SharedPreferences` through `Stario`, with Gson serialization where needed. There is no DataStore or Room dependency apparent in the app module.
- **Home screen/layout persistence:** `Launcher` hosts `ClockWidget`, `SearchWidget`, `PinnedCategory`, and `Glance` inside `DynamicGridLayout` (the `LockDetector` subclass in `launcher.xml`). `GridTemplateManager` loads per-grid-size JSON defaults and persists user-adjusted placements to SharedPreferences under `Entry.GRID_TEMPLATE_MANAGER`; draggable items are keyed by IDs. The launcher also has a separate system `AppWidgetHost` flow for user-added Android app widgets (`WidgetsDialog`/`WidgetHost`/`WidgetGrid`). These are two distinct widget systems; the new home-card widgets should extend the launcher's internal `DynamicGridLayout` rather than the Android host flow.
- **Date/weather and music placement:** `Glance` is a rounded `GlanceConstraintLayout` with a horizontal extensions container. `Calendar` is attached as an inline view extension. `GlanceDialogExtension.attach()` also adds each extension's preview to that same container and opens the full-screen dialog on tap. `Media` supplies `MediaPreview`; `Weather` supplies `WeatherPreview`. Thus the media preview and weather/date content share the Glance pill, but the music preview is not implemented inside the Weather class itself. `Media` retains the existing `MediaSessionManager`/`MediaController` logic and listens for active-session changes. The screenshot/current behavior in the brief can be addressed at the Glance composition boundary; do not rewrite media-session logic.
- **Theme:** Theme definitions are XML resource styles, selected by `Theme` and `ThemedActivity`. Android 12+ dynamic styles exist in `res/themes/values-v31/dynamic_{light,dark}.xml` and inherit Material 3 `DynamicColors.DayNight`; the app also provides static named palettes. Widget backgrounds can read existing theme attributes such as `colorSurfaceContainer`, and text roles such as `colorOnSurface`/`colorOnSurfaceVariant`.
- **Reference/behavior note:** The supplied `assets/v1screenshot.png` depicts the intended Time + Battery row and standalone Music card. The checked-out V2 code instead renders its own clock and the Glance pill, with media/weather previews conditionally inserted into the pill. Paused-session behavior for the future standalone music card should follow the pipeline's explicit choice: stay visible while the active session is paused; hide only when the session is gone. Manual removal is a later phase and must suppress automatic re-addition.

### Baseline verification

- `:app:assembleDebug` completed successfully before implementation. The Gradle tool reported no warnings; it did not provide detailed compiler output, so no additional pre-existing warnings were observable.
- Deployed `com.stario.launcher.debug` to `emulator-5554` (Pixel 7) and confirmed the launcher activity was foregrounded by screenshot. The UI hierarchy helper failed to read its dump file, but screenshot capture worked.

## Phase 1: Widget foundation

- Added `HomeWidget` with ID, type, span (`WidgetSize`), and grid position; `HomeWidgetStore` serializes the list to a dedicated `Entry.WIDGETS` sub-preference and seeds Time + Battery followed by Music.
- Added `HomeWidgetRegistry` for type-to-renderer lookup and `WidgetCard` as a shared Material card using theme surface/on-surface roles, a 28dp radius, shared padding, and no elevation.
- Added `HomeWidgetHost` to place the three placeholder renderers in the launcher's existing `DynamicGridLayout`. The existing `GridTemplateManager` remains the source of persisted, user-adjusted grid placement; list membership/defaults are held by `HomeWidgetStore`.
- **Verification:** `:app:assembleDebug` succeeded. Deployed and relaunched on the Pixel 7 emulator; screenshot showed Time and Battery placeholders on one row and Music below. Re-deployment/relaunch retained the three cards.
- **Unresolved for later phases:** The legacy clock and Glance pill remain beside the new cards; see Phase 3 for the persisted-grid caveat and live time renderer. Battery and Music remain placeholders until Phases 4 and 5. The music preview shares Glance's horizontal preview container rather than being coded inside Weather.

### Phase 2: Material You theming

- `ThemedActivity` now defaults to the dynamic theme on Android 12+ and the turquoise static palette below Android 12. The base `Theme.Light.Dynamic` / `Theme.Dark.Dynamic` aliases inherit the corresponding turquoise themes; Material `DynamicColors` application is conditional on the selected dynamic theme.
- The shared widget card uses `colorSurfaceContainer`, and placeholder text uses `colorOnSurfaceVariant`. A search of launcher widget source found no raw hex colors.
- **Verification:** the debug build succeeded. Changing the emulator wallpaper from the prior blue/lavender look to teal visibly recolored the widget surfaces and Glance date accent. Light and dark screenshots both showed legible card text and theme-appropriate surfaces.
- The pre-Android-12 static fallback is configured but was not visually tested on a pre-31 device.

### Phase 3: Time widget

- Corrected `TimeWidgetView` to show the current locale-formatted time and a primary-outlined seconds chip in 24-hour mode or AM/PM chip in 12-hour mode; it no longer displays the day of month. The clock digits remain bold, tabular, centered, and autosized.
- The view updates on `ACTION_TIME_TICK`, time/timezone/locale changes, and a lifecycle-bound second ticker so the seconds remain live. `HomeWidgetHost` starts and stops it with the launcher lifecycle.
- **Verification:** `:app:assembleDebug` succeeded and the Pixel 7 screenshot showed the 12-hour AM/PM chip. Temporarily switching to 24-hour mode displayed a changing seconds value in the chip; the emulator was returned to 12-hour mode. The helper for reading the UI hierarchy failed, so validation used screenshots.
- **Persisted-layout caveat:** the legacy stylized `ClockWidget` is still present alongside this widget. It was not removed because doing so without a layout migration could disturb user placements. Large-font-scale behavior was not retested in this rerun.

### Phase 4: Battery widget

- Replaced the Battery placeholder with `BatteryWidgetView`: a theme-colored circular progress ring, centered phone outline, localized bold percentage, and an overlaid bolt while charging or full. The ring track uses the accent role at low alpha; all geometry is dimension-resource-backed.
- The host registers for sticky `ACTION_BATTERY_CHANGED` while the launcher is started and unregisters on stop/detach. Initial battery state draws without animation; subsequent level changes animate over 250 ms.
- **Verification:** `:app:assembleDebug` succeeded and the Pixel 7 showed the sticky 100% reading. Simulated discharge updated the display and ring to 57%; simulated charging showed the bolt without changing layout size. Battery simulation was reset afterward. The UI hierarchy helper failed, so validation used screenshots.

## Greeting and legacy homescreen cleanup

- Added a registry-backed Greeting widget with a time-of-day greeting and localized date line, styled as an uncarded header to match the reference. It is dynamically theme-colored and autosizes the greeting text.
- The default layout now places a full-width Greeting above square Time + Battery cards and a full-width Music card below. Existing widget lists are migrated to these four-column spans and positions. A new grid-layout key namespace avoids stale positions from the removed legacy layout; subsequent user rearrangements persist normally.
- Removed the legacy stylized clock and Glance date/weather pill from Launcher attachment, so neither appears on the homescreen. Their implementation files are retained; the existing Time and Battery cards remain as the active clock and phone-charging widgets.
- The launcher previously detached Glance, including its inline Calendar, Media, and Weather previews/dialog entry points.
- **Verification:** `:app:assembleDebug` succeeded. Deployed to the Pixel 7 emulator; the homescreen showed the greeting header, Time and Battery side by side, and Music below. The legacy stylized clock and Glance pill were absent after relaunch.

### Phase 5: Decouple the music player

- Replaced the Music placeholder with a standalone card containing rounded album art, playback status, track title, and artist. The card reads Material theme roles and dimension resources.
- The existing `Media` class still selects/observes active media sessions and supplies track metadata/artwork; its widget listener surfaces active paused sessions as `PAUSED`. The card fades/scales away when no selected media session is available or the existing media feature is disabled, and stays hidden without a session. Listener registrations are tied to the launcher start/stop lifecycle.
- The home grid now uses square cells, making the `2x2` Time/Battery spans square and the `4x2` Music span a 2:1 card. Time and battery use the reference pack's Schibsted Grotesk Black; the Music label/title/artist use bundled DM Sans Medium/Bold/Regular faces. The standalone player also reuses the existing media transport action for play/pause.
- The Phase 4 cleanup detached Glance entirely, so the date/weather pill itself is currently absent. No music UI is nested in it; restoring that pill is unresolved and was not guessed as part of this phase.
- **Verification:** `:app:assembleDebug` succeeded and the updated launcher was deployed to the Pixel 7 emulator. With an active playing session, the standalone card displayed album art, `PLAYING`, title, and artist. Pausing the emulator's test session removed the session from the system, and the card disappeared while Time and Battery remained; a retained-but-paused active session was not available to verify manually.
