# Standalone music widget for the Stario v2 fork

A grid widget for the v2 launcher that shows the v1.42 music card on its own, outside the date/weather pill. It appears only while music is actually playing.

## What's in this folder

| File | Where it goes in the repo |
|---|---|
| `java/MusicWidget.java` | `app/src/main/java/com/stario/launcher/activities/launcher/widgets/MusicWidget.java` |
| `res/home/layout/home_music.xml` | `app/src/main/res/home/layout/home_music.xml` |
| `launcher-integration.patch` | apply from the repo root with `patch -p1 < launcher-integration.patch` (or `git apply`) |

The patch does four things in `Launcher.java`: adds the import and field, calls `attachMusic(container)` after the clock, calls `musicWidget.detach()` in `onDestroy`, and **removes `glance.attachDialogExtension(new Media(), listener)`** so the music player no longer shows inside the date/weather pill.

No new resources, strings, drawables or dependencies are needed. The widget reuses v2's existing `ic_play_pause`, `ic_pause_play`, `ic_rewind`, `ic_skip`, `ic_forward`, the bounce animations, `SliderComposeView`, and the Glide transformations.

## Before you apply it

If you already have a music widget built by your agent, **remove it first**: its class, its layout, and its attach call in `Launcher.java`. If it also uses the id `MusicWidget`, the grid would treat the two as the same item, and otherwise you would get two music cards.

## Behaviour

- **Appears** when a media session starts playing. **Stays** while that session is paused (so it doesn't vanish on pause). **Disappears** when the session ends or no session is active. A session that was never played is not shown.
- It is only active when both of these are true, exactly as v2's old Media extension required:
  1. the launcher has notification access, and
  2. the Media preference (`Media.PREFERENCE_ENTRY`) is on in settings.
  If the card never shows up, check those two first.
- Default size is 4 columns by 1 row. It can be resized between 2 and 4 columns wide and 1 to 2 rows tall. At roughly 140dp tall or more (the 2-row size) it also shows the transport row: rewind, wave slider, skip, forward. At 1 row it shows the album-art background, title, artist and the round play/pause button.
- The grid remembers the widget's position, so it comes back where you put it.
- Tap the card to open the music app. Play/pause, previous, next, seek and the slider all control the session.

## Design choices you may want to change

- **Session logic comes from v2, not v1.42.** v1.42 re-registered media callbacks on every refresh and never removed them. v2's version fixed that, so I reused it. The look and arrangement follow v1.42.
- **Album art uses v2's pipeline** (square crop, blur, accent tint), not v1.42's plain faded art. That keeps the light text readable and follows the theme. To get v1.42's raw art, delete the `MultiTransformation(...)` line in `updateCover` and set the text colour in `home_music.xml` to match.
- **Theming:** the card uses `colorSurfaceContainer` with a `colorSurfaceContainerHigh` outline, the same roles v2's clock widget uses, so it follows the launcher's Material You theme. Text stays `@color/light` because it sits over album art.
- **Corner radius** is fixed at 30dp, as in v1.42.
- There is no "PLAYING" label (v1.42 never had one). Add a `TextView` above the song title if you want it.

## Verification status

- `MusicWidget.java` parses as valid Java, `home_music.xml` is valid XML, and the patch applies cleanly to the uploaded `Launcher.java`.
- Every v2 class, method, resource and id it references was checked against the repo source.
- **It has not been compiled or run.** I had no Android SDK or Gradle access. Build it, fix anything the compiler flags, and test on a device with Spotify or YouTube Music.

## Things to test first

1. Start and stop music in a player: the card should appear and disappear.
2. Pause: the card should stay. Swipe the player away or close it: the card should go.
3. Resize the widget to 2 rows: the transport row should appear.
4. Change the wallpaper (dynamic colour): the card background and outline should recolour.
5. Rotate or reopen the launcher, and make sure nothing duplicates.

## Licence

Both new files are derived from Stario v2's GPL-3.0 code and carry the GPL header with the original author's copyright. Keep it, and keep the fork GPL-3.0.
