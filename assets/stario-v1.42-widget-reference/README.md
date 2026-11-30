# Stario v1.42: Widget Reference Pack

Recovered from `com.stario.launcher` v1.42 (versionCode 82, minSdk 28, targetSdk 34) with the original author's permission. Decompiled with jadx 1.5.1 (`--deobf --show-bad-code`) and apktool 2.10.0.

**This is a reference, not drop-in code.** Read it to learn exactly how each v1.42 widget looked and behaved, then re-implement it inside the v2 codebase using v2's architecture, theme and widget registry. Do not paste decompiled files into v2.

## What the app is built with

- Classic **XML Views plus custom Canvas views**. No Jetpack Compose, no Flutter.
- Class names are **not obfuscated**, so the code is readable.
- The three built-in widgets (time, battery, music) are **not** Android `AppWidgetHost` widgets. They are views hard-wired into `launcher.xml` and driven from one large `Launcher` activity (`Launcher.java`, about 3,800 lines). v2 should componentize them. Separately, v1.42 hosts third-party Android widgets in the `widgets` flexbox below them (`widgets/LauncherAppWidgetHost*.java`, not included in this pack).
- Decompiler artefacts to ignore:
  - `C1486R` is the app's `R` class.
  - The package `com.stario.launcher.p001ui` is really `com.stario.launcher.ui`.
  - Methods named `m603lambda$...` or `...$$ExternalSyntheticLambda47` are compiler-generated lambdas.
  - `Launcher.java` has 8 jadx markers and `CircularProgressIndicator.java` has 2. They are benign warnings, and I spot-read all the extracted logic.

## Corrections to assumptions made earlier

1. **The small chip under the time (`31` in your screenshot) is the seconds counter, not the date.** When the user's 12-hour preference (`isAMPMon`) is on, it shows `AM`/`PM` instead. It sits inside a rounded outline drawn in the accent colour.
2. **The v1.42 music widget does not look like your screenshot.** In v1.42 it is a wide pill with the album art faded behind the text, title and artist on the left, a play/pause button on the right, and an expandable row (rewind, wave slider, forward). There is no "PLAYING" label and no separate album tile. Use v1.42 for the **logic** (session handling, metadata, controls) and your screenshot for the **look**.
3. **v1.42 did support Material You dynamic colour.** An earlier version of this README said it only used fixed accent palettes. In fact it ships 11 fixed themes **plus** `Theme.Dark.Dynamic` and `Theme.Light.Dynamic`, which map the app's colour attributes onto the system's `material_dynamic_*` palette. The exact mapping is in the Theming section and in `resources/values/styles_dynamic_theme_excerpt.xml`.

## Folder map

| Folder | Contents |
|---|---|
| `time/` | `ClockViewDigital` (the widget in your screenshot), `ClockViewAnalog`, pager and fragments, both clock layouts |
| `battery/` | `CircularProgressIndicator` (the ring), plus the battery receiver and wiring extracted from `Launcher.java` |
| `music/` | Media session logic extracted from `Launcher.java`, `NotificationsService`, `WaveSlider`, supporting views |
| `greeting/` | Greeting text, date line and weather chip logic from `HomeScreen.java`, weather icon map, location picker, header layout |
| `layout/` | `launcher_widgets_section.xml`, the original XML for the clock, battery and media cards (lines 13 to 65 of `launcher.xml`) |
| `resources/` | Drawables, fonts, bounce animations, theme excerpt, custom attrs, strings, manifest excerpt |

## Widget 0: Greeting, date and weather header

Source: `greeting/HomeScreen_greeting_date_weather.java`, `greeting/Globals_weather_icons_and_months.java`, `greeting/home_screen_header_excerpt.xml`, `greeting/home_screen_full.xml`.

**Greeting**
- A single centred line, 30sp, `dm_sans_black`, letter spacing -0.04, one line with ellipsis, soft drop shadow (`@color/shadow`, dy 1, radius 5) because it sits directly over the wallpaper. Text colour is a fixed light colour (`@color/text`), not a theme attribute.
- Chosen once in `onResume` from the hour of day (`Calendar.HOUR_OF_DAY`, `h`): "Good afternoon!" if `12 <= h <= 18`, "Good evening!" if `h > 18`, otherwise "Good morning!". There is no "good night", so 0 to 5 AM also says morning. It does not update live while the screen stays open.
- Tapping the greeting or date opens the system calendar at today's date.

**Date line**
- 18sp, `dm_sans_medium`, in the same shadowed light colour.
- English format: `Month D` plus an ordinal suffix (`May 17th`), with the st/nd/rd/th rule including the 11th to 13th exceptions.
- For these languages the format is day-first with no suffix (`17 May`): ro, el, sk, fr, de, fi, it, lv, tr, no, nl, hu.
- Month names come from `month_*` string resources.

**Weather chip**
- A pill next to the date: background `?colorAccent`, padding 5sp, fully rounded (500dp radius). It holds the temperature (18sp, `dm_sans_regular`) and a weather icon. It stays hidden until data arrives.
- Your screenshot shows `15°C` after a "•" separator, not in an accent pill, so it may come from a different build. Match your screenshot for the look.
- Data source: **MET Norway** (`api.met.no/weatherapi/locationforecast/2.0/compact`). It reads the first timeseries entry: `instant.details.air_temperature` and `next_1_hours.summary.symbol_code`.
- Units: Celsius by default. If the `imperial` preference is on, it converts to Fahrenheit and rounds.
- Icons: `Globals.weatherIcons` maps the symbol code to a `[day, night]` pair of drawables (`resources/drawable_weather/`). Night is used when the hour is before 6 or after 19. The icons are filled with `@color/text`.
- Refresh: fetched on a background thread in `onResume`, cached in memory for 15 minutes.
- Tapping the chip opens `weather.com` for the saved coordinates. Long-pressing it opens the location picker.

**Location**
- If the user picked a location, it is read from the `latCoord` and `lonCoord` preferences.
- Otherwise: public IP from `http://checkip.amazonaws.com/`, then lat/lon from `http://ip-api.com/json/<ip>`. Both are **cleartext HTTP** (the manifest sets `usesCleartextTraffic=true`). No Android location permission is used.
- The location picker (`greeting/LocationPickerActivity.java`) loads **openstreetmap.org inside a WebView**, strips the page with injected JavaScript, and **spoofs a Googlebot user-agent**. This is fragile and ethically questionable, so **do not copy it**. Use a proper map or search-based picker instead.

**Likely bugs and issues to avoid in a rewrite**
- MET Norway symbol codes usually carry a `_day`, `_night` or `_polartwilight` suffix (for example `partlycloudy_night`), but the map keys have no suffix. Those lookups would miss and fall back to the clear-sky icon. Strip the suffix first, then pick day or night from it.
- The app sends a generic `User-Agent: Android-device`. MET Norway's terms ask for a unique identifying user agent with contact details, and for respecting caching headers. Do that in the fork.
- Cleartext HTTP for IP geolocation leaks the user's IP and rough location. Prefer HTTPS.
- The 6 to 19 day/night cut-off ignores real sunrise and sunset.

**Layout geometry (home screen)**
- Header block: 15dp top margin, 30dp side margins. Below it, clock and battery are two equal square placeholders with 10dp spacing each side (20dp between them) and a 20dp top margin, then the media placeholder below with a 20dp top margin. See `greeting/home_screen_full.xml`.
- The ratio on the media placeholder is `W,1:2`. I could not confirm how that resolves, so check the real proportions on a device rather than trusting my reading.

## Widget 1: Time (digital clock)

Source: `time/ClockViewDigital.java`, `time/clock_digital.xml`.

- Custom `View` that draws with `Canvas` and repaints every 1000 ms through a looping `Handler`. That loop is never cancelled, which is a leak. Stop it when the view detaches, or tick on `ACTION_TIME_TICK` instead.
- Draws **`HH:MM`** centred, 40sp, font `schibsted_grotesk_black`, always zero-padded to two digits.
- Below it, a **20sp label** in `dm_sans_medium`, centred inside a **rounded outline** (stroke 3.5dp, round caps, in the accent colour, about 40sp wide):
  - 24-hour mode (`isAMPMon` false, the default): the label is the current **seconds**.
  - 12-hour mode (`isAMPMon` true): the label is **AM/PM**, and hour 0 displays as 12.
- Hour logic: it reads `Calendar.HOUR` (0 to 11) and adds 12 when PM in 24-hour mode.
- Card: square (`layout_constraintDimensionRatio="H,1:1"`), corner radius **30dp**, background `?colorPrimaryVariant`, margin 10dp around, half-width in a two-column row.
- Page indicator and swipe: the clock is a 2-page `ViewPager` (digital and analog) with a dot indicator that fades in. The pager and each page are both rotated 180°, which cancels visually (probably done to reverse the swipe direction). Skip all of this unless you want the swipeable analog face.
- Layout attrs used: `numberTextColor=?colorOnPrimary`, `sweepHandColor=?colorAccent`, `numberTextSize=40dp`.

## Widget 2: Battery

Source: `battery/CircularProgressIndicator.java`, `battery/Launcher_battery_wiring_and_receiver.java`, battery block in `layout/launcher_widgets_section.xml`.

- **Ring:** `CircularProgressIndicator` in a 70dp box. Stroke **7dp**, round caps, start angle 270° (top), clockwise, progress in `?colorAccent`, track in `?colorOnPrimary`, built-in progress animation **disabled**. Percent is set with `setProgress(percent, 100.0)`.
- **Centre icon:** phone outline `ic_pixel` (40dp), centred in the ring.
- **Status overlay (`bolt` ImageView, 25dp, centred over the phone):**
  - Charging (`BatteryManager` status 2) or full (status 5): shows `ic_bolt`.
  - Level 20% or below and not charging: shows `ic_warning`.
  - Otherwise invisible.
- **Percentage text:** `"NN%"`, 30sp, `schibsted_grotesk_black`, `includeFontPadding=false`, 10dp below the ring, centred.
- **Data:** sticky `ACTION_BATTERY_CHANGED`. `percent = level * 100 / scale`. Registered once in `onCreate` (with the `RECEIVER_EXPORTED` flag, value 2, on API 33+, which is appropriate for a system broadcast), unregistered in `onDestroy`.
- **Narrow-screen rule:** the phone icon is hidden (`GONE`) when `widthPx/2 - 50dp < 67dp`, to avoid cramping the ring.
- Card: same square 30dp card as the clock.

## Widget 3: Music player

Source: `music/Launcher_media_logic.java`, `music/NotificationsService.java`, `music/WaveSlider.java`, media block in `layout/launcher_widgets_section.xml`.

**Data and session handling**
- Uses `MediaSessionManager.getActiveSessions(ComponentName(NotificationsService))`. This needs the user to grant **notification access** to the launcher, and `NotificationsService` must be declared in the manifest (`resources/manifest_excerpt.xml`).
- It takes the **first** active session. It registers a `MediaController.Callback` on each session:
  - `onPlaybackStateChanged` re-checks the session and updates play/pause.
  - `onMetadataChanged` refreshes the text and art.
  - `onSessionDestroyed` re-queries sessions.
- **Known bug to avoid:** callbacks are re-registered on every refresh and never unregistered, so duplicates pile up. Register once per controller and unregister when it changes.
- The whole widget is gated behind a settings flag `isMAon` and a screen-ratio check (`heightPixels / widthPixels >= 1.3f`). As decompiled, that division is on two ints, so it effectively requires a ratio of 2 or more. Treat it as a v1.42 quirk and don't copy it.

**Metadata**
- Title: `METADATA_KEY_TITLE`.
- Artist: `METADATA_KEY_ARTIST`, falling back to the string `unknown_artist`.
- Art, tried in order: `ART` bitmap, `ALBUM_ART` bitmap, `DISPLAY_ICON` bitmap (each must be over 10px), then the URI keys `ART_URI`, `ALBUM_ART_URI`, `DISPLAY_ICON_URI`. A `content://` URI is read through `ContentResolver`, otherwise through `FileInputStream`.
- Art is loaded with Glide (150 ms crossfade). A `Palette` is generated from it to recolour the player (`updatePlayerColors`).
- Title and artist fade out for 150 ms, swap, then fade in. The title uses a marquee.

**Controls**
- Play/pause: if the state is playing (state 3), call `pause()`, otherwise `play()`. A 1 ms haptic buzz plays if the vibration preference is on, with a bounce animation.
- Previous/next: `skipToPrevious()` and `skipToNext()`, with bounce-left and bounce-right animations.
- Seek: a `WaveSlider`, updated every second from `PlaybackState.getPosition() / 1000` against the `DURATION` metadata. `seekTo(progress * 1000)` fires on stop-tracking. A small `skipUpdate` counter prevents the slider jumping after user input.
- The play button's corner radius animates over 200 ms: 25dp when paused (circle-ish) and 15dp when playing.

**Visibility (v1.42 behaviour)**
- When there is no session, the card fades out over 150 ms and a placeholder reading "No active media session" (`dm_sans_medium_italic`, 18sp) is shown in its place.
- **Your requirement is different:** the card should be fully hidden unless music is playing. Do not copy the placeholder.

**Card styling (v1.42)**
- Title: 20sp `dm_sans_black`, letter spacing -0.04.
- Artist: 16sp `dm_sans_regular`.
- Play/pause button: 50dp, 15dp padding, background `?colorPrimaryVariant`, 15dp corner radius.
- Transport row: rewind and forward 50dp each, slider 50dp tall with a 3dp track.
- Margins: 30dp inside the card, 10dp outside.
- The container is scaled 2x on Y with children at 0.5x, as a trick for the expand animation. Don't replicate it.

## Theming: map the old attributes to Material You

v1.42 ships **11 fixed accent themes** (Black, Blue, Cyan, Green, Lime, Orange, Pink, Purple, Red, Turquoise, Yellow) **and a dynamic theme** (`Theme.Dark.Dynamic`, `Theme.Light.Dynamic`, API 31+). See `resources/values/styles_theme_excerpt.xml` and `resources/values/styles_dynamic_theme_excerpt.xml`.

The dynamic theme maps the app's own colour attributes onto Material You tonal palette steps:

| App attribute | Dark dynamic | Light dynamic |
|---|---|---|
| `colorAccent` | `material_dynamic_primary50` | `material_dynamic_primary50` |
| `colorOnPrimary` | `material_dynamic_neutral99` | `material_dynamic_neutral10` |
| `colorPrimary` | `material_dynamic_neutral20` | `material_dynamic_neutral95` |
| `colorPrimaryVariant` | `material_dynamic_neutral10` | `material_dynamic_neutral90` |
| `colorPrimaryContainer` | `material_dynamic_primary40` | `material_dynamic_primary70` |
| `colorSecondary` | `material_dynamic_primary90` | `material_dynamic_primary20` |

This is the strongest reference for your "widgets take on the launcher's Material You theme" requirement. In v2, express the same idea with Material 3 roles so wallpaper colours flow through:

| v1.42 attribute | Where it's used | Use in v2 (Material 3 role) |
|---|---|---|
| `?colorPrimaryVariant` | Card background | `surfaceContainer` (or `surfaceContainerHigh`) |
| `?colorPrimary` | Outer frame, search pill | `surfaceContainerHigh` |
| `?colorOnPrimary` | Text, icons, ring track | `onSurface` (track: `onSurface` at low alpha) |
| `?colorAccent` | Ring progress, clock chip outline, slider | `primary` |
| `?colorPrimaryContainer` | Analog clock face | `primaryContainer` |
| `?colorOnPrimaryContainer` | Minute hand | `onPrimaryContainer` |
| `?colorSecondary` | Analog clock numbers | `secondary` |

Use `onSurfaceVariant` for secondary text such as the artist.

## Suggested porting order for the agent

1. Read `layout/launcher_widgets_section.xml` and the widget notes above. Summarise each widget's behaviour back before writing code.
2. (Optional) Port the **greeting, date and weather header** if v2's version is missing or broken. Fix the listed issues instead of copying them.
3. Port **Time** first (simplest): draw `HH:MM` plus the outlined seconds or AM/PM chip, with a lifecycle-aware ticker.
4. Port **Battery**: ring, phone icon, bolt and warning states, percent text.
5. Port **Music**: reuse v2's existing media code where it exists, using v1.42 only as a behaviour reference. Make it appear only during playback.
6. Replace every `?colorXxx` reference with Material 3 theme roles from the table above.
7. Compare each widget against your screenshot before moving on.

## Caveats

- I could not run or compile any of this. The pack is static analysis only.
- Dimensions come from the XML and are exact, but the final proportions depend on screen size.
- The fonts included (DM Sans and Schibsted Grotesk) are open-licence typefaces. Check that v2 does not already bundle them.
