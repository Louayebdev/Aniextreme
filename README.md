# Extreme IPTV — AniZen/Aniyomi extension

Xtream Codes VOD extension: **movies and series only, no live TV channels.**

- Package: `eu.kanade.tachiyomi.animeextension.all.extremeiptv`
- Version: 16.6 (versionCode 6, extensions-lib 16)
- APK: `extreme-iptv-v16.6.apk` (debug-signed, same key as 16.1–16.5 — installs as an update)
- Android app label (Settings / package installer): **aniextrem**; name inside AniZen stays **Extreme IPTV**

## Install

1. Install the APK on the phone (allow installs from your file manager/browser when Android asks).
2. Open AniZen → Browse → Extensions. If it asks whether you trust the extension, accept — it is debug-signed, not from a repo.
3. Open **Extreme IPTV** in Sources, then its settings (gear icon).

## Settings — login

Pick a **Login method**:

- **Paste whole Xtream link** — paste the link your provider gave you, any of:
  - `http://host:port/get.php?username=X&password=Y&type=m3u_plus`
  - `http://host:port/player_api.php?username=X&password=Y`
  - `http://host:port/username/password/12345.ts`
  The extension figures out server, username and password.
- **Enter server / username / password** — fill the three fields separately.
  Server can be `host:port` or `http://host:port`.

Only the selected login method's fields are shown; the other method is hidden.
Summaries show the current server/username (password stays masked, and the
pasted link's password is never displayed).

The **Connection status** section checks your account when settings open (and
after you change login details): account status, **expiry date with days
left** (from the provider's `user_info.exp_date`; "No expiry date reported by
provider" if the provider sends none), trial flag, and connections used/max.
If you are not logged in or the server cannot be reached, it says so plainly.

Then go back and browse. Popular/Latest show movies + series, newest first.

## Provider categories

Filters use your provider's own categories, fetched from
`get_vod_categories` (movies) and `get_series_categories` (series), with the
exact names the provider gives plus a title count, e.g. `Action (123)`.
"Movie category (from provider)" and "Series category (from provider)" are
separate filters, both defaulting to All categories. Picking a movie category
shows only movies in it; picking a series category shows only series in it;
picking both shows the union. Filtering is local against the cached
catalogue (the provider `category_id` is matched exactly), so it is instant
and works together with search. Category names/ids/counts are cached on the
device when the login is checked in settings and after each catalogue load,
so filters show them immediately on opening Browse — AniZen snapshots the
filter list before the (potentially huge) catalogue finishes loading, which
is why earlier versions could show no categories. Titles belonging to
several provider categories (`category_ids`) match each of them.

## Series layout

Each series is **one entry**. Inside it, episodes are sorted by season then
episode number and named `S01E01 - Title`. A small non-playable header
episode `— Season 2 —` separates each season. This was chosen over AniZen's
native season sub-entries so a series stays a single library entry.

## What's new in 16.5

- **Disk cache**: the catalogue is saved on the device (per playlist, keyed by
  a hash of server+username; the password is never in the cache file), so
  reopening Browse is near-instant. It refreshes in the background when older
  than 6 hours. Corrupt caches are dropped and refetched automatically.
- **Recently added**: Latest shows newest provider additions first; filters
  add Sort by (Recently added / Title A–Z / Rating) and a
  "Recently added (last 30 days)" checkbox.
- **Audio/subtitle/format info**: details show Audio, Subtitles, Video,
  Quality, Bitrate, Format and Runtime lines when the provider actually
  returns them — nothing is invented when it doesn't.
- **Duplicate grouping** (Settings → Browsing, on by default): the same movie
  in 4K/HD/MULTISUB/VF… becomes one entry; open it and pick the version,
  labelled like "4K • MULTISUB • mkv". Series group the same way, each
  version expanding under its own header with its seasons intact.
- **Fuzzy search**: typo-tolerant ranked search (exact > prefix > token >
  subsequence > edit-distance) over the cached catalogue, still combinable
  with category filters.
- **Expiry warning**: settings flag expiry within 7 days (stronger within
  3 days / expired). If loading fails because the account expired, the error
  says so. No background notifications — an extension can't reliably send
  them; the warning shows in settings and on load failure.
- **Multiple playlists**: Settings → Playlists. Your existing login becomes
  "Default" automatically. Enter another login above, give it a name, tap
  "Save login as playlist"; switch or delete playlists there. Each playlist
  has its own catalogue cache and categories.
- **Parental PIN**: Settings → Parental control. Set a 4–8 digit PIN
  (stored hashed), enable "Hide adult categories", and provider categories
  like Adult/XXX/18+ plus their titles disappear from browse/search/filters
  until the PIN is entered (unlock lasts until AniZen restarts or "Lock
  now"). Honest note: a casual lock, not real security.

## What's new in 16.6

Tested against a real provider (26,711 movies, 15,523 series, 32+38
categories). Fixes from that data:

- **Arabic/non-Latin titles fixed**: normalization was ASCII-only, so ~12k
  Arabic titles normalized to blank — no duplicate grouping and no search
  matches for them. Normalization is now Unicode-aware with Arabic letter
  folding (إ/أ/آ→ا, ة→ه, ى→ي); مترجم/مدبلج variants group together and are
  labelled as versions. Bracketed distinguishing text is kept, generic title
  words ("English") are no longer stripped as tags, and same-title movies
  from different release years no longer merge.
- Movie plot/genre/cast/director/release date from the catalogue are kept
  (details no longer empty before fetch); poster fallbacks added.
- Empty provider tech fields (`audio: "{}"`) no longer display; episode
  titles no longer repeat series name + "S01 E01"; series runtime shows
  "min / episode".
- Search normalizes the query once and caches normalized titles per
  catalogue instead of recomputing them per search.

## Notes / limitations

- Catalogue is cached in memory for 10 minutes and on disk (see above);
  changing login settings clears the memory cache. Browsing pages locally,
  50 titles per page.
- Credentials are stored only in the source's own preferences on the device
  and are never logged. The password field is masked.
- Tested against a real Xtream provider API (auth, categories, catalogue,
  movie/series info shapes) during the 16.4 category fix; playback itself
  still needs confirming on the phone. Unit tests: `ParserTest.kt` 10/10, `ExpiryTest.kt` 8/8,
  `CategoryTest.kt` 10/10, `FeaturesTest.kt` 40/40 (grouping, fuzzy search,
  PIN, profiles/migration, cache round-trip, expiry thresholds) passing.
  16.6 was tested against a real provider API + catalogue harness
  (grouping/search/cache on 42k titles); playback on the phone still needs
  confirming (account allows 1 connection, so no stream test was run).

## Build

`./build.sh` — compiles Kotlin against aniyomi extensions-lib v16
(compileOnly; AniZen provides it at runtime), runs the parser tests,
dexes with d8, packages with aapt2, zipaligns and debug-signs.
Requires the toolchain at `~/workspace/android-toolchain/` and the jars in `libs/`.
