# Aniextreme — Extreme IPTV

**Extreme IPTV** is an extension for [AniZen](https://github.com/salmanbappi/AniZen)
(Aniyomi-compatible) that connects to your own **Xtream Codes** subscription and
shows **VOD movies and series only — no live TV channels**.

| | |
|---|---|
| Version | **16.6** (the only version) |
| Package | `eu.kanade.tachiyomi.animeextension.all.extremeiptv` |
| Name inside AniZen | Extreme IPTV |
| Name in Android Settings / installer | **aniextrem** |
| Android | 8.0+ (minSdk 26) |
| Extensions lib | 16 |

> This extension provides no content and no subscription. You bring your own
> Xtream Codes login from your provider; the extension only talks to that
> provider's server.

## Download

Get the APK from the **[Releases page](https://github.com/Louayebdev/Aniextreme/releases)**
(`extreme-iptv-v16.6.apk`), install it, then in AniZen go to
**Browse → Extensions**, trust the extension when asked (it is debug-signed,
not distributed through an extension repo), open **Extreme IPTV**, and add your
login in its settings.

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

The extension is a single AniZen/Aniyomi anime source
(`ConfigurableAnimeSource`) written in Kotlin:

- `ExtremeIptv.kt` — the source: settings screen, browse/search/latest,
  details, episode lists, video resolution, caching, playlists, PIN.
- `XtreamLinkParser.kt` — parses pasted Xtream links into
  server/username/password.
- `AccountInfo.kt` — account status and expiry formatting.
- `Categories.kt` — provider category parsing and filtering.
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

Credentials live only in the source's own preferences on your device and are
never logged. The password field is masked, and a pasted link's password is
never displayed.

## Building

No Gradle — a small shell build compiles the Kotlin source directly:

```bash
./build.sh
```

It runs the unit tests, compiles against aniyomi extensions-lib v16
(compile-only; AniZen provides it at runtime), dexes with `d8`, packages with
`aapt2`, zipaligns, and debug-signs the APK.

Requirements:

- JDK 17 and the Android SDK (platform android-35, build-tools 35.0.0).
  `build.sh` expects them under `~/workspace/android-toolchain/`
  (`jdk/` and `sdk/`); adjust the `TC` variable at the top of the script if
  yours live elsewhere.
- Dependency jars in `libs/` (extensions-lib v16, OkHttp, Injekt, Kotlin
  stdlib/compiler). These binaries are not committed to the repo.

Output: `extreme-iptv-v16.6.apk`.

Unit tests (run by `build.sh`): link parser, expiry formatting, category
parsing/filtering, and feature tests (grouping, fuzzy search, PIN, playlists,
cache round-trip).

## Sharing the APK (Releases)

The APK is shared through this repo's
[Releases page](https://github.com/Louayebdev/Aniextreme/releases):

1. Build the APK with `./build.sh`.
2. On GitHub: **Releases → Draft a new release**.
3. Tag it `v16.6`, title it `Extreme IPTV 16.6`.
4. Attach `extreme-iptv-v16.6.apk` and publish.

Users then download the APK from the release, install it, and trust the
extension inside AniZen as described under [Download](#download).

## Notes

- Playback depends on your provider and your subscription's connection limit.
- If categories don't appear, open the extension settings once (that fetches
  and caches them), then reopen the source.
- Expiry warnings appear in settings and on load failure; an extension
  cannot send background notifications.
