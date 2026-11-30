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

Implementation and verification details will be added after this phase is completed.
