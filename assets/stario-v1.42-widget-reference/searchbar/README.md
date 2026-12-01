# Recovered Stario search bar (pill at bottom of home screen)
Source: Stario v1.42 `res/layout/launcher.xml` → `container_pill`.

Copy `res/` into an Android module (needs ConstraintLayout; `font/dm_sans_medium.ttf` is DM Sans, OFL).
Include with `<include layout="@layout/search_bar"/>` anchored to the bottom, with a ~30dp horizontal margin.
Theme attrs used: colorPrimary (pill fill), colorOnPrimary (text/cursor), colorSecondary (icons).
Behaviour (focus animation, filtering apps, engine icon swap) lives in compiled code, not in resources:
toggle `@id/settings` ↔ `@id/search_engine` visibility on focus, and filter on `@id/query` text changes.
