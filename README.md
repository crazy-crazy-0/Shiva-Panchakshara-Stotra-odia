# ଶିଵ ପଞ୍ଚାକ୍ଷର ସ୍ତୋତ୍ରମ୍ — Odia offline app

An Odia-only reader for the Shiva Panchakshara Stotram of Adi Shankaracharya, with the
chanting bundled in and a one-time sync you set by ear.

Every string the user sees is in Odia script and every number is an Odia numeral. The
app declares no permissions and makes no network calls.

## Build

```bash
./gradlew :app:assembleDebug
```

Requires JDK 17 and Android SDK Platform **37.2** (`platforms;android-37.2`). The APK
lands in `app/build/outputs/apk/debug/app-debug.apk` (20 MB, 5.6 MB of which is the
recording).

`compileSdk 37` (minor 2), `targetSdk 36`, `minSdk 24` — Android 7.0 and up.

## What is inside

- 5 verses plus the ଫଳଶ୍ରୁତି, each with its Odia meaning (ଅର୍ଥ)
- the chanting by **Swami Omkarananda (Vedapuri)**, 1:58, from
  [archive.org](https://archive.org/details/sri-shiva-panchakshara-stotram)
- a player with a seek bar and an Odia clock, a paath counter, five type sizes and a
  dark theme

Verse text is the Odia rendering from
[stotrams.com](https://stotrams.com/stotra/shiva-panchakshara/odia); the Odia meanings
were written for this app from the standard gloss of each verse.

## Sync — how the timings were found

Sync is automatic. The dataset carries a start time and a second-line start for every
verse, so the reader highlights the line being chanted from the first play, with no setup.

The recording has no published timing sheet, so the timings were measured from the audio:

1. **Pause grid.** The chant pauses after every *pada*. A −28 dB threshold with a 0.3 s
   minimum gap gives 27 clean segments, each 2.2–4.0 s, from 3.08 s to 115.64 s.
2. **Which padas end a verse.** Every verse closes with *tasmai X-kārāya namaḥ śivāya*,
   so the verse-final padas must sound alike. Comparing the last 1.4 s of every segment
   (24-band log-mel, normalised, cosine similarity) produced one clear cluster:
   segments **5, 9, 13, 17 and 21** are each other's best matches — 0.91, 0.90, 0.84,
   0.81, 0.71 — spaced exactly four apart. That is one verse-final pada per verse.
3. **Corroboration.** The penultimate padas form a second chain at 4, 8, 12, 16, 20, and
   the strongest pair in it is 4~20 — the two verses whose first line ends ମହେଶ୍ଵରାଯ,
   which is what the text predicts. The audio and the text agree.
4. **Result.** Verses start at segments 2, 6, 10, 14, 18 and the ଫଳଶ୍ରୁତି at 22, giving
   verse lengths of 17.96, 18.66, 17.30, 17.38, 16.58 and 15.88 s — consistent, which the
   three earlier attempts were not. The first 11.88 s is an invocation before verse 1, so the reader shows a
॥ ପ୍ରାରମ୍ଭିକ ପାଠ ॥ row that highlights from 0:03.08 — something is lit from the first
note of the chant, never a dead screen.

**Two independent checks that the mapping is right**, both predicted by the text before
being measured in the audio:

- verses 1 and 2 are the only two whose first line ends ମହେଶ୍ଵରାଯ, and their
  line-final padas (segments 3 and 7) are each other's best match at 0.75;
- verses 1 and 5 are the only two with a pada ending ଦିଗମ୍ବରାଯ, and segments 4 and 20
  match at 0.81;
- akshara count against measured verse length gives r = 0.938, with the five verses
  running at 0.29–0.33 s per akshara (the ଫଳଶ୍ରୁତି is chanted faster, at 0.42).

| Verse | Starts | Second line |
|---|---|---|
| ଶ୍ଳୋକ ୧ | 0:11.88 | 0:21.10 |
| ଶ୍ଳୋକ ୨ | 0:29.84 | 0:39.36 |
| ଶ୍ଳୋକ ୩ | 0:48.50 | 0:56.84 |
| ଶ୍ଳୋକ ୪ | 1:05.80 | 1:14.22 |
| ଶ୍ଳୋକ ୫ | 1:23.18 | 1:31.34 |
| ଫଳଶ୍ରୁତି | 1:39.76 | 1:45.96 |

The reader's align mode is still there, but only as a correction: marking a verse by hand
overrides the measured timing for that verse and keeps its line offset. ମେଳାଉଣି ଲିଭାନ୍ତୁ
drops back to the measured timings.

## Dependencies — the app fetches nothing

At runtime this app has **no external dependencies at all**: no INTERNET permission, no
HTTP client, no WebView, no first-run download. The text, the meanings and the recording
all live inside the APK, so the app behaves exactly as it does today even if every URL in
this README stops resolving — including the archive.org page the recording came from.

Building is a different thing, and unavoidably so: Gradle downloads the Android Gradle
plugin, Kotlin and the Compose/AndroidX libraries from Google Maven and Maven Central on
the first build, and the wrapper downloads Gradle itself. Those are the tools that
*produce* the APK, not something the APK needs to run. After one successful build the
toolchain sits in your Gradle cache, and `./gradlew --offline :app:assembleDebug` builds
with no network at all.

## Dependencies are vendored

`libs/m2/` is a complete Maven repository holding every artefact this build resolves —
807 files, 445 MB, in the standard layout (`<group as path>/<artifactId>/<version>/…`).
`settings.gradle.kts` puts it first, so the build never needs Google Maven or Maven
Central. Verified by building with `--offline` and an empty Gradle home:

```bash
gradle :app:assembleDebug --offline -g /tmp/empty-gradle-home
```

The two things that could not go in, and why:

| Piece | Size | Why it is not here |
|---|---|---|
| Gradle distribution | 129 MB | GitHub refuses any single file over 100 MB, so the wrapper cannot carry it |
| Android SDK: platform 37.2, build tools | ~1 GB | Google's SDK licence does not permit redistribution |

So a machine that has never built an Android app needs those two, once. Every library
the app compiles against comes from this repository, and once the SDK and Gradle are
present the build runs with the network unplugged.

## Stack

Same as the chalisa app: AGP 9.5.3 (built-in Kotlin), Gradle 9.9.4, Kotlin 2.5.0,
Compose BOM 2026.12.00, DataStore 1.3.0, kotlinx-serialization 1.13.0. Single activity,
MVVM, unidirectional data flow. No Retrofit, no Room.

The playback position is kept out of the UI state on purpose: it changes ~16 times a
second, and putting it in the state would recompose every verse card on every tick.

## Signing

Debug and release builds use the fixed key `app/shiva-sideload.jks` (alias `shiva`,
password `shivastotram`) so a new APK installs as an update over the previous one. It is
a sideloading key, not a Play key.

## Rights and the recording

The stotra itself is public domain. The recording — Swami Omkarananda (Vedapuri),
1:58, from [archive.org](https://archive.org/details/sri-shiva-panchakshara-stotram) —
carries no licence, and it **is committed here on purpose**: without the audio the
listen-along reader has no point, and an unlicensed upload can vanish at any time.

That makes the file public, so treat this repository as a personal archive rather than a
distributable product. Check with the rights holder before you distribute a build that
contains the recording.

Nothing is downloaded to get it: no build step, no first run, no script. The APK ships
with the recording inside.
