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

- `HomeWidgetRegistry` now renders a live `TimeWidgetView` for `TIME`: centered bold tabular digits, a locale-formatted 12/24-hour time, and a primary-outlined day-of-month chip. The compact 12-hour presentation includes a small AM/PM marker in the chip; the clock text has the complete time as its accessibility description.
- Time dimensions are resource-backed and the clock text autosizes. The time card uses narrower horizontal padding than other cards so the small one-cell width can accommodate the 12-hour display.
- `Launcher.onStart()` starts the host's time views; `Launcher.onStop()` stops them. Each view idempotently registers `ACTION_TIME_TICK`, `ACTION_TIME_CHANGED`, `ACTION_TIMEZONE_CHANGED`, and `ACTION_LOCALE_CHANGED`, then unregisters on stop and host detach.
- **Verification:** the debug build and Pixel 7 deployment succeeded. The time card displayed in both 12- and 24-hour modes, remained unclipped at the largest system font size, and advanced from 10:29 to 10:30 at the minute boundary while foregrounded. The system was returned to its original light theme, 12-hour format, and font size after testing.
- **Persisted-layout caveat:** the existing stylized `ClockWidget` occupies grid coordinates `(0, 0)` with a 2x2 span. The new Time card is added to the seeded layout; the old clock remains because removing it without a layout migration could leave a gap or disturb user placements.
- Battery and Music are still placeholders for Phases 4 and 5.
