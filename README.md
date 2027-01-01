# Extreme IPTV 1.0

**Extreme IPTV** is an extension for [AniZen](https://github.com/salmanbappi/AniZen)
and other Aniyomi-based apps with extensions lib 16. It connects to your own
**Xtream Codes** subscription and shows **VOD movies and series only, no live TV**.

| | |
|---|---|
| Version | **1.0** (the app shows **16.1**: lib 16, build 1) |
| Package | `eu.kanade.tachiyomi.animeextension.all.extremeiptv` |
| Android | 8.0+ |
| Content rating | Mixed (your provider may include adult categories) |

> This extension provides no content and no subscription. You bring your own
> Xtream Codes login from your provider.

## Install

1. Get `extreme-iptv-v1.0.apk` from the
   [Releases page](https://github.com/Louayebdev/Aniextreme/releases).
2. If you have an older build (16.6) installed, uninstall it first. This removes
   the saved login.
3. Install the APK, then in AniZen go to **Browse → Extensions** and trust it.
4. Open **Extreme IPTV** and add your login in its settings.

## Features

- **Two login methods** in settings, only the selected one is shown:
  - *Paste whole Xtream link* — `get.php?...`, `player_api.php?...`, or
    `host:port/username/password/...`; server, username and password are
    parsed for you.
  - *Separate credentials* — server `url:port`, username, password.
- **Account status & expiry** — settings show status, expiry date with days
  left, trial flag, and connections used/max, with a warning when expiry is
  within 7 days.
- **Provider categories** — filters use your provider's own movie and series
  categories with exact names and title counts.
- **One entry per series** — episodes sorted `S01E01`, `S01E02`… with a small
  `— Season 2 —` header splitting seasons.
- **Duplicate grouping** — the same title in 4K / HD / MULTISUB / مترجم /
  مدبلج becomes one entry with labelled versions (toggle in settings).
- **Arabic & non-Latin titles** — Unicode-aware search and grouping with
  Arabic letter folding.
- **Fuzzy search** — typo-tolerant, ranked, combinable with category filters.
- **Disk cache** — the catalogue is cached on the device per playlist, so
  reopening Browse is near-instant; it refreshes in the background after
  6 hours.
- **Recently added** — Latest shows newest provider additions first, plus
  sort filters (recent / title / rating) and a last-30-days filter.
- **Details** — poster, backdrop, plot, genre, rating, year, cast, director,
  and audio/subtitle/format/runtime when the provider returns them.
- **Multiple playlists** — save several Xtream logins and switch between
  them; each keeps its own cache and categories.
- **Parental PIN** — hides adult categories and their titles until unlocked
  for the session (PIN stored hashed; a casual lock, not real security).

## How it works

The extension is a single anime source (`AniSource`, extensions lib 16) written
in Kotlin, under `extremeiptv/src/`:

- `ExtremeIptv.kt` — the source: settings screen, browse/search/latest,
  details, episode lists, video resolution, caching, playlists, PIN.
- `XtreamLinkParser.kt` — parses pasted Xtream links into
  server/username/password.
- `AccountInfo.kt` — account status and expiry formatting.
- `CategoryLogic.kt` — provider category parsing and filtering.
- `Features.kt` — duplicate grouping, title normalization (incl. Arabic),
  fuzzy search, PIN hashing, expiry warnings.

It talks to the provider's Xtream `player_api.php` API:

- auth / `user_info` for status and expiry,
- `get_vod_categories` / `get_series_categories` for category filters,
- `get_vod_streams` / `get_series` for the catalogue (cached in memory
  10 minutes and on disk per playlist; the password is never written to the
  cache file),
- `get_vod_info` / `get_series_info` for details and episodes,
- stream URLs of the form
  `{server}/movie/{username}/{password}/{id}.{ext}` and
  `{server}/series/{username}/{password}/{episode_id}.{ext}`.

Credentials are kept in the source's own preferences on your device and sent
only to your provider. The extension never logs them, but the app's verbose
network logging, if you turn it on, can record request URLs that contain them. The password field is masked, and a pasted link's password is
never displayed.

## Building

The module in `extremeiptv/` uses the
[yuzono/anime-extensions](https://github.com/yuzono/anime-extensions) build system.
The **Build** workflow (Actions tab → Build → Run workflow) runs the unit tests,
copies the module into a pinned yuzono checkout and builds the APK. Download it
from the run's `extreme-iptv-v1.0` artifact. Pushing a `v1.0` tag also attaches
the APK to a release.

To build by hand, copy `extremeiptv/` to `src/all/` in a yuzono checkout and run
`./gradlew :src:all:extremeiptv:assembleRelease` (JDK 25 and the Android SDK).

## Notes

- Playback depends on your provider and your subscription's connection limit.
- If categories don't appear, open the extension settings once, then reopen the
  source.
- Expiry warnings appear in settings and on load failure. The extension can't
  send background notifications.
