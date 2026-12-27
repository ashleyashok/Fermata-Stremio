![Super Fermata — Your media. Your drive. One app.](docs/super-fermata.svg)

[![Download the latest ARM64 APK](https://img.shields.io/github/v/release/ashleyashok/super-fermata?label=Download%20APK&style=for-the-badge&color=43e8c7&labelColor=0b1628)](https://github.com/ashleyashok/super-fermata/releases/latest)
[![GPL v3](https://img.shields.io/badge/License-GPLv3-0b1628?style=for-the-badge)](LICENSE)

**Super Fermata** brings YouTube, Stremio, live TV and your local library together on Android phones, Android TV and Android Auto. It’s an independent fork of [Fermata](https://github.com/AndreyPavlenko/Fermata) by Andrey Pavlenko and contributors.

**[Download Super Fermata 3.0.1 for ARM64](https://github.com/ashleyashok/super-fermata/releases/download/3.0.1/super-fermata-3.0.1-arm64.apk)** · [Release notes](https://github.com/ashleyashok/super-fermata/releases/tag/3.0.1) · [SHA-256 checksum](https://github.com/ashleyashok/super-fermata/releases/download/3.0.1/super-fermata-3.0.1-arm64.apk.sha256)

![Super Fermata 3.0.1 Home with a sample episode, YouTube, Stremio, Live TV, TV Garden, Phone mirror and library shortcuts](docs/home-3.0.png)

[Install or upgrade](#install-or-upgrade) · [Home and search](#home-and-search) · [Phone mirror](#phone-mirror) · [Live TV and TV Garden](#live-tv-and-tv-garden) · [Stremio](#stremio-add-on) · [YouTube and Maps](#youtube-search-and-google-maps) · [Build from source](#build-from-source)

## Install or upgrade

The published APK requires **Android 9 or newer** and **ARM64** (`arm64-v8a`). For Android Auto, install it on the connected phone.

1. Download the file ending in `-arm64.apk` from the [latest release](https://github.com/ashleyashok/super-fermata/releases/latest).
2. Open the APK and choose **Install** or **Update**. To keep your settings, sign-in and downloads, install over Super Fermata 3.0.0, 2.0.5 or a compatible Fermata Stremio build. Uninstalling removes app data.
3. Open **Super Fermata**. Grant microphone access if you want voice search. You can start with Live TV or TV Garden without signing in to Stremio.

The package ID is `me.aap.fermata.auto.stremio`. It can coexist with upstream Fermata. If Android refuses an update, check that the installed app came from the same project and uses the same signing certificate.

<details>
<summary>Verify the 3.0.1 APK on a computer</summary>

Save the APK and its matching `.sha256` file in the same folder. Run one of these commands from that folder.

```bash
# Linux
sha256sum -c super-fermata-3.0.1-arm64.apk.sha256

# macOS
shasum -a 256 -c super-fermata-3.0.1-arm64.apk.sha256
```

The result should show `OK`. If verification fails, download both files again from the same release before installing.

</details>

> [!IMPORTANT]
> Type and watch video only while parked. Super Fermata uses the same Home layout regardless of motion. Android Auto controls keyboard access and the dashboard layout, which can vary by vehicle.

## Home and search

Home opens by default. If you chose an add-on to open at startup, that preference takes priority. Tap **Home** in the navigation bar to return to the dashboard.

| To do this | Choose |
| --- | --- |
| Return to the current or most recent item | **Now playing** or **Last played**, when available |
| Resume a movie or episode from your Stremio account | **Continue watching** |
| Play saved Stremio media or manage a download | **Downloads** |
| Explore channels by category | **Live TV → Free IPTV · IPTV-org** |
| Explore channels on a world map | **TV Garden** |
| Share your phone screen with a supported display | **Phone mirror** |
| Browse saved items or local files | **Favorites** or **Folders** |

**Search by keyboard or voice.** Tap **Search media** or the magnifying glass to type, or tap the microphone to speak. After entering a title, choose **YouTube**, **Stremio** or **Folders**. Only the selected source receives the query. Home remembers your last query while it stays open.

If a source is missing, check that its add-on is enabled in **Settings**. TV Garden uses the **Web browser** add-on.

## Phone mirror

**On Android Auto**, while parked, open **Home → Phone mirror → Open Mirror**. Unlock the phone, review what will be shared and approve the Android prompt. If the shortcut does nothing, look for **Super Fermata Mirror** in the Android Auto launcher. Some hosts do not offer Mirror. The shortcut cannot force a host to display it.

**On the phone**, the same shortcut can request Mirror when Super Fermata is open on a connected car display. Otherwise, **Cast settings** opens Android’s wireless display picker where available.

Use the phone’s screen-sharing control to stop. You can decline the prompt without starting a session. The app no longer tries to approve capture automatically or requests root access during screen-sharing setup. Touch control of other apps may be unavailable without separately enabled accessibility support.

## Live TV and TV Garden

### Built-in IPTV playlist

Open **Home → Live TV → Free IPTV · IPTV-org** and choose a channel group. The [IPTV-org public playlist](https://github.com/iptv-org/iptv) is included automatically. Its address is [`https://iptv-org.github.io/iptv/index.m3u`](https://iptv-org.github.io/iptv/index.m3u).

- The app fetches the playlist when you open it, caches it for a day and can reuse the last successful copy if a refresh fails. Streaming still needs an internet connection.
- If you previously added the exact same URL, your saved source appears in place of the built-in entry. Removing that custom source brings the built-in entry back.
- To add another playlist, return to the top of **Live TV** and tap the floating TV button to open **Add M3U IPTV source**. Custom sources can use XMLTV guides and catch-up streams when the provider supports them.

### TV Garden

Choose **TV Garden** on Home or in the Live TV menu. Super Fermata opens [tv.garden](https://tv.garden/) in its built-in browser. The site redirects to [Famelack](https://famelack.com/), so seeing that name is expected.

Channel availability and playback depend on the provider, device and region. If one channel fails, try another to check whether the issue is specific to that stream.

## Stremio add-on

### Set up your catalogs

Open **Stremio** and tap the floating button on its main screen.

- **With an account**, choose **Sign in to Stremio** or **Sign in with auth key**. The app syncs your add-ons and saves the auth key. It sends your password to Stremio during sign-in and does not store it. Choose **Sync add-ons** after changing your collection elsewhere.
- **Without an account**, browse the default Cinemeta catalog or choose **Add add-on by URL** and enter a manifest URL or a `stremio://` link. A catalog can list a title even when no installed add-on offers a playable stream.

Tap the **magnifying glass** in any Stremio folder to search across catalogs. Matches appear as each catalog responds. Use **Filter** to narrow only the list on screen.

### Play and resume

| Action | How it works |
| --- | --- |
| Smart Play | Long-press a movie, episode or Continue watching entry and choose **Smart Play · Prefer HD**. It ranks direct links by their labels, preferring 1080p and then 720p. If there are no direct links, choose a source manually. |
| Manual selection | Tap a title normally. For a series, choose a season and episode. Select a direct HTTP stream or a torrent from the available sources. |
| Continue watching | Signed-in titles appear newest first. Progress is saved per episode, so you can change streams without losing your place. Pausing or stopping syncs progress. A newer position from another Stremio app takes priority. |
| Subtitles | Choose a language and add-on in the player's subtitle menu. For automatic subtitles, enable **Turn on subtitles automatically** in the Stremio menu. |
| Voice playback | Try “Hey Google, play Severance season 2 episode 3 on Super Fermata.” When the assistant forwards the request, the app checks your library first, then searches add-ons. It prefers direct streams over torrents. |

The **Stop** button sits beside Play/Pause. Switching the car off stops Stremio video and saves your position. Automatic play requests when the car starts are ignored for Stremio. After stopping, select a title on screen to restart playback.

### Offline downloads

Long-press a stream and choose **Download for offline**. Both HTTP and torrent downloads are supported. Open **Home → Downloads** to play, cancel, retry or delete items.

Downloads wait for Wi-Fi by default. Change **Download over Wi-Fi only** in the Stremio menu if needed. Downloads continue with the screen off and resume after an interruption or app restart. Uninstalling the app removes downloaded files.

### Playback limits

- Smart Play uses the quality advertised by the add-on. A direct link can still fail. Tap the title normally to try another source.
- The built-in [libtorrent4j](https://github.com/aldenml/libtorrent4j) engine plays one torrent at a time. Finding peers can delay startup. If playback times out, try again.
- **Stopping torrent playback can leave transfers running.** The cached torrent can continue downloading and uploading until another torrent starts or the app restarts. Downloading the torrent you are currently watching stops playback.
- Finishing an episode does not mark it as watched in Stremio’s episode list.

## YouTube search and Google Maps

**YouTube startup.** A fresh session opens the YouTube feed by default. To pick up where you left off, enable **Resume last video** in YouTube settings and tap **Play** on the restored page. Turn it off if an earlier version still brings back an unwanted video. You can keep your sign-in and app data.

**On-screen keyboard.** While parked, open YouTube. If a video fills the screen, press **Back** once. Tap **Search YouTube** in the top bar, enter a query and press the keyboard’s search key or the magnifying glass. Android Auto may restrict typing for everyone using the car screen, including passengers.

**Voice search.** Tap the microphone next to the search field and say the search terms. You can also choose **Voice search** from the menu. If the car’s assistant forwards “Play YouTube live jazz on Super Fermata”, the app searches for “live jazz”. When YouTube is closed, the app holds the latest request in memory until you open it. Search displays results without starting playback.

**Passenger input.** With Super Fermata’s YouTube screen active in the car, a passenger can open YouTube in Super Fermata on the connected phone and choose **Search YouTube on car screen** from the menu.

**Maps and media.** Start playback while parked, open Google Maps and switch to the [Android Auto dashboard](https://support.google.com/androidauto/answer/6348063?hl=en). Android Auto chooses which media session to display. The media card can show playback controls, title, channel and artwork. It cannot show a playing YouTube video beside Maps. If playback pauses when you switch away, check **Pause when leaving the screen** in YouTube settings.

## Local media and playback

Organize local media with folders, favorites, playlists and CUE sheets. Save bookmarks and playback positions for each folder. On Android TV you can also pin favorites and playlists.

Choose MediaPlayer, ExoPlayer or VLC. Playback controls include speed, equalizer, bass and volume boost. VLC also supports audio and subtitle track selection.

## Build from source

Use JDK 17, the Android SDK and NDK versions in the [version catalog](gradle/libs.versions.toml), and CMake 4.1.2. The ARM64 Whisper build uses Linux x86-64 NDK tools.

```bash
git clone https://github.com/ashleyashok/super-fermata.git
cd super-fermata
NO_GS=true ./gradlew -PABI=arm64-v8a -PAPP_ID_SFX=.stremio :fermata:packageAutoReleaseUniversalApk
```

Gradle writes the APK to `fermata/build/outputs/apk_from_bundle/autoRelease/`. On a fresh checkout, the first build creates `res/fermata.jks` and `local.properties`. Keep both private and retain the signing key for future updates.

To install a personal build alongside the published app, replace `.stremio` with your own package suffix. A build signed with a different key cannot update the published APK.

### Run the tests

```bash
NO_GS=true ./gradlew -PABI=arm64-v8a -PAPP_ID_SFX=.stremio \
  :fermata:testAutoDebugUnitTest :web:testAutoDebugUnitTest \
  :stremio:testAutoDebugUnitTest :tv:testAutoDebugUnitTest
```

The [Home layout tests](fermata/src/test/java/me/aap/fermata/ui/view/HomeViewTest.java) cover screen resizing, larger text and disabled add-ons. The [screen-sharing tests](fermata/src/testAuto/java/me/aap/fermata/auto/ProjectionActivityTest.java) check approval, denial and stale requests. Both use Robolectric. Test playback separately on your target phone and head unit.

### Docker build

The build uses an x86-64 container, which runs under emulation on Apple Silicon. The `PATH` change makes Ninja available to the Whisper module.

```bash
docker run --rm --platform linux/amd64 --entrypoint /bin/bash -e NO_GS=true \
  -v "$PWD":/home/circleci/Fermata -v fermata-gradle:/home/circleci/.gradle -w /home/circleci/Fermata \
  cimg/android:2025.11.1-ndk -c 'export PATH=/home/circleci/android-sdk/cmake/4.1.2/bin:$PATH; \
  ./gradlew -PABI=arm64-v8a -PAPP_ID_SFX=.stremio :fermata:packageAutoReleaseUniversalApk'
```

## Credits and license

Super Fermata is distributed under the [GNU General Public License v3.0](LICENSE).

* Original Fermata player © Andrey Pavlenko and [contributors](https://github.com/AndreyPavlenko/Fermata/graphs/contributors).
* Super Fermata © 2026 Ashley Peedikaparambil, including the [Stremio add-on](modules/stremio) and related player changes.

Super Fermata is an independent project and is not affiliated with or endorsed by Stremio, YouTube or Google.
