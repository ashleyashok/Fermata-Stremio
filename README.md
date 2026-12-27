![Super Fermata — Your media. Your drive. One app.](docs/super-fermata.svg)

[![Download the latest ARM64 APK](https://img.shields.io/github/v/release/ashleyashok/super-fermata?label=Download%20APK&style=for-the-badge&color=43e8c7&labelColor=0b1628)](https://github.com/ashleyashok/super-fermata/releases/latest)
[![GPL v3](https://img.shields.io/badge/License-GPLv3-0b1628?style=for-the-badge)](LICENSE)

**Super Fermata** brings YouTube, Stremio, local media and IPTV together on Android, Android TV and Android Auto.
It’s an independent fork of [Fermata](https://github.com/AndreyPavlenko/Fermata) by Andrey Pavlenko and contributors.

## Install or upgrade

1. Download the APK whose name ends in `-arm64.apk` from the [latest release](https://github.com/ashleyashok/super-fermata/releases/latest) on your Android phone.
2. Open the APK and choose **Install** or **Update**. If you already use **Fermata Stremio**, install over it to keep your settings, downloads and sign-in. The package remains `me.aap.fermata.auto.stremio` and can coexist with upstream Fermata.
3. Open **Super Fermata** on your phone. Grant microphone access if you use voice search. For Stremio, open its menu and choose **Sign in to Stremio**.

> Type and watch video only while parked. Android Auto controls keyboard availability and dashboard layout. Device and car compatibility varies.

## Home and search

Home opens by default. If you selected a startup add-on, that preference still takes priority.
Tap **Home** to return to the dashboard. The last played card appears when there is a recent item.
**Continue watching** opens your Stremio progress and **Downloads** opens saved Stremio media.

![Home in the Dark theme, rendered with an example episode](docs/home-3.0.png)

Tap **Search media** or the microphone, enter a title and choose YouTube, Stremio or Folders.
Only the selected source receives the query. Search remembers the last query while Home remains open.

## Live TV and TV Garden

* **Live TV** includes [IPTV-org’s public playlist](https://iptv-org.github.io/iptv/index.m3u).
  Open **Free IPTV · IPTV-org** to fetch it. The app caches the playlist for a day and can reuse the
  last successful copy if a refresh fails. Streaming still needs connectivity. If you already added
  this exact URL, your source takes its place. Your other playlists remain available.
* **TV Garden** opens [tv.garden](https://tv.garden/) in Super Fermata’s Web Browser. The site now
  redirects to [Famelack](https://famelack.com/). The shortcut is available from Home and the Live TV
  menu when Web Browser is enabled. The website and individual channels are operated by third parties.
  Availability varies by region, device and provider.

## What you can do

| Source | Features |
| --- | --- |
| [YouTube](#youtube-search-and-google-maps) | Search by keyboard or voice, return to a paused video, and see the active title and artwork beside Maps. |
| [Stremio](#stremio-add-on) | Sync your add-ons, continue an episode, choose subtitles, stream HTTP or torrents, and download for offline use. |
| Local library | Organize folders, favorites, playlists and CUE sheets. Save bookmarks and playback positions for each folder. |
| TV and radio | Open IPTV playlists, XMLTV program guides and catch-up streams. Pin favorites and playlists on Android TV. |
| Playback | Choose MediaPlayer, ExoPlayer or VLC. Adjust speed, equalizer, bass and volume boost, or switch audio and subtitle tracks with VLC. |

## YouTube search and Google Maps

* **Type on the car screen.** While parked, open YouTube in Super Fermata. If a video fills the screen,
  press Back once. Tap **Search YouTube** in the top bar, type a query and press the keyboard’s
  search key or the magnifying glass. The field uses Android Auto’s keyboard. The car can restrict
  typing while moving, including for passengers.
* **Speak a search.** Grant Super Fermata microphone permission on the phone before your trip. Tap the
  microphone beside the search field and say just the search terms. The menu also has **Voice search**.
  When the car’s assistant forwards “Play YouTube live jazz on Super Fermata”, the app searches
  YouTube for “live jazz”. If YouTube is closed, the app holds the latest request in memory
  until you open it. A search shows results without starting a video.
* **Optional passenger input.** With Super Fermata’s YouTube screen open in the car, a passenger using the
  connected phone can open YouTube in the same Super Fermata app and choose **Search YouTube on car screen**
  from the menu. This option appears only while the car’s YouTube screen is active.
* **Maps and media.** Start your selection while parked, open Google Maps, then tap the
  [Android Auto dashboard](https://support.google.com/androidauto/answer/6348063?hl=en).
  Android Auto chooses which media session to show. Super Fermata supplies the title, channel and thumbnail
  when available. The dashboard media card shows playback controls. It can’t display live YouTube video.
  If playback pauses when you switch away, check **Pause when leaving the screen** in the YouTube add-on settings.

## Stremio add-on
The Stremio add-on lives in [`modules/stremio`](modules/stremio) and works in the app and in Android Auto.

* **Sign in.** Open the Stremio section, tap the floating button and choose *Sign in to Stremio* (email and
  password) or *Sign in with auth key*. The app syncs your add-ons. It sends your password to Stremio once
  and never stores it. Use *Sync add-ons* to pick up add-ons you change in Stremio later.
* **Without an account.** Cinemeta is added on first launch, and *Add add-on by URL* accepts any
  `manifest.json` or `stremio://` link.
* **Browse.** Tap the magnifying glass in the Stremio toolbar to search across catalogs from any folder.
  Matches appear as catalogs respond. The filter still narrows the current list. Open a series to
  choose a season and episode.
* **Smart Play.** Long press a movie, an episode or a Continue watching entry and select
  *Smart Play · Prefer HD*. This picks a direct stream by its label, favoring 1080p then 720p.
  If there is no direct link, choose a stream manually. Tap normally to see all available sources.
  Each title lists the streams offered by all add-ons that serve it.
* **Playback.** HTTP streams play directly. Torrent streams play through a built-in BitTorrent engine
  ([libtorrent4j](https://github.com/aldenml/libtorrent4j)) that downloads the selected file in order,
  ahead of the playback position, so seeking works.
* **Stop and autoplay.** The play bar has a ⏹ Stop button next to Play/Pause, on the phone and on the car
  screen. Switching the car off stops a Stremio video instead of pausing it, and Android Auto's automatic
  *play* when the car starts is ignored for Stremio, so nothing plays until you pick a title. Your position
  is still saved, and music and other media resume as usual.
* **Continue watching.** When you're signed in, a *Continue watching* folder at the top lists your Stremio
  account's in-progress titles, newest first, with the time left. Your position is saved per episode rather
  than per stream, so switching to another stream of the same episode resumes at the same spot. Progress is
  synced to your Stremio account when you pause or stop, and a newer position from another Stremio app wins.
* **Subtitles.** Subtitles from your account's subtitle add-ons (for example OpenSubtitles v3) are listed in the
  player's subtitle menu, labelled with their language and add-on. Your device language and English are listed
  first. Subtitles stay off until you pick one. To start with subtitles in your language, enable
  *Turn on subtitles automatically* in the Stremio menu.
* **Voice search.** Say *"Hey Google, play &lt;title&gt; on Super Fermata"* to resume the episode you were watching, or add
  *"season 2 episode 3"* for a specific episode. Titles in your library are matched first, then the add-ons'
  search. HTTP and debrid streams are preferred over torrents because they start faster.
* **Downloads.** Long-press a stream and choose *Download for offline*. HTTP and torrent streams can both be
  downloaded. Progress shows in a notification and in the *Downloads* folder, where you can play, cancel,
  retry or delete. Downloads wait for Wi-Fi by default (*Download over Wi-Fi only* in the Stremio menu), keep
  running with the screen off, and resume after an interruption or app restart. Files are kept in the app's
  storage and are removed if you uninstall the app.

### Playback limits

* The first torrent can take a while to start while peers are found. If playback gives up, press play again.
* One torrent streams at a time. Its data is kept in the app cache until another torrent starts or the app
  restarts, and it keeps downloading and uploading after you stop watching until then.
* Finishing an episode doesn't mark it as watched in the Stremio app's episode list.
* Downloading a torrent that is currently streaming stops the stream.
* Voice search depends on Google Assistant passing the request to Super Fermata, which varies by device and car.
* After a Stremio video is stopped, the steering-wheel play button doesn't restart it. Pick it from the screen.

## Build from source

```bash
git clone https://github.com/ashleyashok/super-fermata.git
cd super-fermata
```

Use JDK 17 and the Android SDK versions in [the version catalog](gradle/libs.versions.toml).
The Whisper native build uses Linux NDK tools. With Android SDK and CMake configured on Linux, run

```bash
NO_GS=true ./gradlew -PABI=arm64-v8a -PAPP_ID_SFX=.stremio fermata:packageAutoReleaseUniversalApk
```

For a personal build alongside the published app, replace `.stremio` with your own package suffix.
An APK signed with a different key cannot update the published build.

### Docker build

The first build creates a keystore at `res/fermata.jks`. Keep that file and `local.properties` private.
Use the same key for future updates to your own builds. The image is x86_64 only, so it runs under emulation on
Apple Silicon. The `PATH` change makes `ninja` available to the whisper module's native build.
```bash
docker run --rm --platform linux/amd64 --entrypoint /bin/bash -e NO_GS=true \
  -v "$PWD":/home/circleci/Fermata -v fermata-gradle:/home/circleci/.gradle -w /home/circleci/Fermata \
  cimg/android:2025.11.1-ndk -c 'export PATH=/home/circleci/android-sdk/cmake/4.1.2/bin:$PATH; \
  ./gradlew -PABI=arm64-v8a -PAPP_ID_SFX=.stremio fermata:packageAutoReleaseUniversalApk'
```
The APK is written to `fermata/build/outputs/apk_from_bundle/autoRelease/`.

## Credits and license

Super Fermata is distributed under the [GNU General Public License v3.0](LICENSE).

* Original Fermata player © Andrey Pavlenko and [contributors](https://github.com/AndreyPavlenko/Fermata/graphs/contributors).
* Super Fermata © 2026 Ashley Peedikaparambil, including the [Stremio add-on](modules/stremio) and related player changes.

Super Fermata is an independent project and is not affiliated with or endorsed by Stremio, YouTube or Google.
