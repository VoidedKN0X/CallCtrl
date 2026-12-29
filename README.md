# CallCtrl

**A private, offline phone app that replaces your phone's dialer and call screen.**

[![Latest release](https://img.shields.io/github/v/release/VoidedKN0X/CallCtrl?label=download)](https://github.com/VoidedKN0X/CallCtrl/releases/latest) ![Android 15+](https://img.shields.io/badge/Android-15%2B-3DDC84?logo=android&logoColor=white) [![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue)](LICENSE) ![Telemetry-free](https://img.shields.io/badge/telemetry-none-brightgreen) ![Offline](https://img.shields.io/badge/internet-none-brightgreen) [![Sponsor](https://img.shields.io/badge/sponsor-GitHub-ea4aaa?logo=githubsponsors&logoColor=white)](https://github.com/sponsors/VoidedKN0X)

CallCtrl is a full phone app: a keypad with contact search, your call history, your contacts with a number, and the call screen for incoming and ongoing calls. Calls themselves still go through your phone's own telephony, so your SIM, carrier features and emergency calls work exactly as before. It never goes online.

Part of the [Ctrl series](#the-ctrl-series) by VKNXWorks.

<a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/VoidedKN0X/CallCtrl"><img src=".github/assets/badge_obtainium.png" alt="Get it on Obtainium" height="80"></a> <a href="https://voidedkn0x.github.io/CtrlF-Droid/"><img src=".github/assets/badge_ctrlf-droid.png" alt="Get it from our F-Droid repo" height="80"></a>

## Screenshots

<p>
<img src=".github/assets/screenshots/1-recents.png" width="200" alt="Recents">
<img src=".github/assets/screenshots/2-keypad.png" width="200" alt="Keypad">
<img src=".github/assets/screenshots/3-contacts.png" width="200" alt="Contacts">
<img src=".github/assets/screenshots/4-dialling.png" width="200" alt="Dialling">
</p>

## Features

- **Works fully offline.** CallCtrl doesn't have the internet permission and never goes online. It uses Android's own telephony, call log and contacts, and keeps no copy of them
- **Call screen** for incoming, outgoing and waiting calls, also on the lock screen: answer, decline, decline with a text message, mute, keypad tones, speaker, headset and Bluetooth, hold, add a call, swap and merge into a conference
- **Keypad** with letters, tones and vibration you can turn off; searches your contacts by name on the keypad letters or by number as you type. Long-press 0 for +, long-press 1 for voicemail, and the call button brings back the last number you called
- **Recents:** your call history with calls in a row grouped, missed calls in red and a Missed filter. Tap a call for its details: call back, message, add to or open in contacts, copy, block and delete
- **Speed dial:** long-press a key from 2 to 9 on the keypad to call the number you set for it
- **Search in Recents** by name, number, or your own notes and tags
- **Notes and tags on calls**, stored encrypted on the phone, and shown on the call in Recents
- **Call-back reminders:** pick a time on a call (or tap "Remind me in 1 hour" on a missed call) and get a notification with Call and Message
- **Export your call history** as a CSV file, with your notes and tags
- **Confirm before calling** (optional), so a slip of the thumb doesn't call anyone, and **flip to silence**: turn the phone face down to stop the ringing
- **Your own decline messages** for "Reply with a message"
- **Quiet mode on a schedule:** hours and days in which calls don't ring, with favourites or all contacts still getting through; emergency numbers always ring
- **Export and import your settings** as a file
- **Contacts** with a phone number, favourites on top, search, and a choice of number for contacts with several
- **Names of [ContactCtrl](https://github.com/VoidedKN0X/ContactCtrl)'s private contacts** on the call screen, in Recents and in notifications, when you turn on **Show private names in CallCtrl** in ContactCtrl. They also count as known numbers for call screening. CallCtrl never saves these names, also not with a recording
- **Missed call notifications** with Call back and Message, and the caller's name only on the lock screen when your phone allows private notification content
- **Blocked numbers:** block and unblock numbers from Recents or Settings; your phone blocks their calls and texts for every app
- **Call screening** with your own rules: numbers that start with or match a pattern, one number, callers not in your contacts and hidden numbers, plus your own list of callers to always reject or silence. Each rule rejects, silences or allows; rejected calls can stay in Recents as blocked calls with a quiet notification. Emergency numbers are never screened. Import and export the rules and blocked numbers as JSON or CSV
- **Call recording** through [Shizuku](https://shizuku.rikka.app/) (no root): Off, Ask each call, Always, only numbers not in your contacts, or only contacts you pick. Best quality your phone gives (up to 48 kHz, both sides of the call), saved as FLAC (lossless, default), WAV, Opus or AAC. A recording bar on the call screen with the time; a Recordings screen to play, share and delete; recordings on their call in Recents. Private storage, no backups, behind the app lock; optional copies in Music/CallCtrl and auto-delete. Never the microphone
- **Two SIMs:** choose the SIM for each call when there's no default, and see which SIM a call is on
- **The screen turns off at your ear**, and the call keeps a notification with hang up while you use other apps
- **Works with other apps:** phone number links and "Call" buttons in other apps open CallCtrl's keypad with the number filled in
- **App lock** with its own PIN and optional fingerprint unlock (incoming calls can always be answered), and **Hide in screenshots** / **Hide in recent apps** (both off until you turn them on)
- **English, Dutch, French and German**, following your phone's language (Android's per-app language setting lists them too)
- **Ctrl Tonal look**, shared by every Ctrl app: dark and light, following your phone's dark theme setting, one accent colour per app (or your wallpaper's), your phone's own fonts; landscape, tablet and foldable layouts
- **Short vibrations** when you switch tabs, flip a switch or type your PIN; a firmer one after a wrong PIN. They are Android's own touch feedback, which has its setting in Android; **Vibrate on key press** in Settings turns off the one for the keypad's keys

## Requirements

- Android 15 or newer, on a 64-bit ARM phone (nearly every phone from the last several years)
- Works on any Android ROM as a normal app: stock Android, LineageOS, GrapheneOS, CalyxOS, /e/OS and the phone makers' own systems. It doesn't need root or to be built into the system.
- **Google-free and de-Googled:** no Google Play services, Firebase or other Google libraries, and the app never contacts Google.

## Install

1. Open the [latest release](https://github.com/VoidedKN0X/CallCtrl/releases/latest) on your phone, scroll down to **Assets** and tap the file that ends in `.apk` (for example `CallCtrl-v0.1.1.apk`). The "Source code" zip and tar.gz files are not the app; you don't need them.
2. Open it on your phone. Android may ask you to allow installing apps from your browser or file manager.
3. Updates install over the old version. Your settings are kept.

**Automatic updates:** on your phone, tap one of the buttons above.

- **Obtainium:** install [Obtainium](https://github.com/ImranR98/Obtainium) first. The button adds CallCtrl and installs every new release for you.
- **F-Droid:** adds the [CtrlF-Droid repo](https://voidedkn0x.github.io/CtrlF-Droid/) to F-Droid, Droid-ify or Neo Store, with every Ctrl app and automatic updates.

If the Obtainium button doesn't open the app, add `https://github.com/VoidedKN0X/CallCtrl` in Obtainium by hand.

**Make it your phone app:** the first time you open CallCtrl it asks to become your default phone app. You can also do it later in **Settings > Phone app** or in Android's **Settings > Apps > Default apps > Phone app**. To go back, pick your old phone app there. CallCtrl works as a normal app on any Android 15+ ROM; it doesn't need to be built into the system.

## Getting started

- **Keypad:** type a number or a name on the keypad letters; tap a suggestion or the call button.
- **Recents:** tap the phone icon to call back, tap a call for its details. The bin at the top clears the history.
- **Contacts:** tap a contact to call; long-press to open it in your contacts app.
- **During a call:** mute, keypad, speaker (or Bluetooth), hold, add a call, then swap or merge. The bar at the top of CallCtrl leads back to the call.

- **More in Recents:** the magnifier searches names, numbers and your notes (type `#work` for a tag). Tap a call, then tap one of its calls in the list to write a note or tags, or choose **Remind me to call back**.
- **Speed dial, decline messages, quiet mode:** in **Settings > Calls**. Reminders that are still to come are under your profile picture > **Call-back reminders**.

Settings and About are behind your profile picture at the top right of every tab. Call screening is in **Settings > Phone app > Call screening**, call recording in **Settings > Phone app > Call recording**.

## Call recording

Android doesn't let normal apps record calls. CallCtrl records them through [Shizuku](https://shizuku.rikka.app/), a free, open-source app that lets apps use system features without root. Without Shizuku, CallCtrl doesn't record at all: it explains how to start Shizuku, and never falls back to the microphone.

1. Install Shizuku and start it (with **Wireless debugging** on the phone itself, or with adb from a computer). Start it again after each restart of the phone. With recording set to start on its own (every call, numbers not in your contacts, or the contacts you picked), CallCtrl reminds you with a notification after a restart or an update when Shizuku isn't running, instead of only when a call should already be recording.
2. In CallCtrl, open **Settings > Phone app > Call recording**. The Shizuku card shows what's missing; tap **Allow** and confirm in Shizuku's dialog.
3. Choose **Record calls**: Off (the default), Ask each call, Always, Only numbers not in your contacts, or Only selected contacts. The first time, CallCtrl shows a short note about the law.

How it works: while a call is recorded (or about to be), Shizuku starts a small part of CallCtrl in its own process with the rights of Android's debugging shell, which may capture call audio. That part can only capture call audio and hand it to CallCtrl through a pipe: it has no other commands, never records the microphone, and ends when the recording does. CallCtrl encodes and saves the file itself.

- **Quality:** 48, 32, 24, 16 then 8 kHz, stereo then mono, 32-bit float then 16-bit: the best format your phone accepts for call audio. Stereo is kept only when the two channels really differ. If your phone won't give the call audio as one stream, CallCtrl records the other person and you separately and mixes them, and says so if only one side could be captured.
- **Files:** FLAC (lossless, default), WAV (lossless, uncompressed), Opus in OGG or AAC in M4A (smaller), named like `20261113-142501_in_Anna.flac`. Each recording shows the sample rate, channels and source that were really used. If your phone has no encoder for the chosen type, the recording is saved as WAV instead.
- **When:** from the moment the call is answered (never while it rings) until it ends or goes on hold (optionally kept on hold). A second call or a conference gets its own file. The call screen shows a red bar with the time; tap it to stop.
- **Problems:** if Shizuku stops during a call or the phone runs out of space, the recording stops cleanly, keeps what it had, and a notification says why.

**The law:** in Belgium you may record a call you take part in, but using or sharing the recording is restricted (you generally need the other person's consent). Tell the other person you're recording. Other countries have other rules; you're responsible for following the law where you are.

## Is it safe to install?

- **Open source.** All of CallCtrl's code is in this repo, under the GPL-3.0 licence. Anyone can read it.
- **Built by GitHub, not on a personal computer.** Every release on the Releases page is built by [the build workflow](.github/workflows/build.yml) on GitHub Actions, straight from the code in this repo. Each build also checks that the app has no network permission and no Google libraries. The signing key is kept away from the build: one job builds the APK without any secrets, and a separate job that runs no code from this repo signs it and checks the signature against the fingerprint below.
- **Always signed with the same key.** Android refuses to install an update signed with a different key over CallCtrl, and the CtrlF-Droid repo only accepts APKs signed with this key. The SHA-256 fingerprint of CallCtrl's signing certificate is:

  ```
  80:98:04:45:55:FD:7F:38:11:BB:9D:E7:39:AC:AC:33:77:8D:22:B2:DA:B3:C3:5D:9D:5E:8C:B9:68:C5:1C:13
  ```

  Advanced users can check it with [AppVerifier](https://github.com/soupslurpr/AppVerifier).
- **Check a download.** Each release's notes end with the APK's SHA-256, so you can check the file you downloaded (`sha256sum CallCtrl-vX.Y.Z.apk`). With the [GitHub CLI](https://cli.github.com/), `gh attestation verify CallCtrl-vX.Y.Z.apk -R VoidedKN0X/CallCtrl` proves the APK was built by this repo's build workflow from the tagged commit. The signing-certificate fingerprint above stays the check Android and AppVerifier use.

**Permissions.** CallCtrl has **no internet permission**: it can't go online at all. It asks only for what it needs, when it needs it:

| Permission | What CallCtrl uses it for |
| --- | --- |
| Make and manage phone calls (`CALL_PHONE`, `READ_PHONE_STATE`) | Making calls, and reading which SIMs can make them. |
| Read and write the call log (`READ_CALL_LOG`, `WRITE_CALL_LOG`) | Showing your call history, and deleting calls you choose. CallCtrl itself never adds to or changes it (calls rejected by call screening are added by Android, as blocked calls, if you keep that on). |
| Read your contacts (`READ_CONTACTS`) | Names and photos of callers, keypad search and the Contacts tab. |
| Notifications, full-screen alerts (`POST_NOTIFICATIONS`, `USE_FULL_SCREEN_INTENT`) | The incoming call screen and banner, the ongoing call and missed calls. |
| Keep awake (`WAKE_LOCK`) | Turning the screen off while the phone is at your ear during a call. |
| Run at startup (`RECEIVE_BOOT_COMPLETED`) | Call-back reminders: Android forgets alarms when the phone restarts, so CallCtrl sets them again at start-up. It also checks then whether Shizuku is running when calls are meant to be recorded on their own. Granted at install, without a prompt. It isn't a network permission. |
| Use biometric hardware (`USE_BIOMETRIC`) | Optional fingerprint unlock for the app lock. |
| Shizuku API (`moe.shizuku.manager.permission.API_V23`) | Only for call recording: it's Shizuku's own permission, added by the Shizuku library, and it's how the Shizuku app lists CallCtrl among its authorised apps. It grants nothing by itself: CallCtrl can use Shizuku only after you allow it in Shizuku's dialog. Not a network permission. |
| Hide other apps' floating windows (`HIDE_OVERLAY_WINDOWS`) | Hide other apps' floating windows over the PIN screen, and over the lock screen and confirmations, only while they show (never over the call screen). Granted at install, without a prompt. It isn't a network permission. |

`DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` also shows up in the app's details: it's an internal permission Android adds to every app built for Android 13 and newer, and only keeps CallCtrl's own broadcasts private. Speaker, earpiece and mute go through Android's call service, and keypad vibration through the system, so CallCtrl needs no audio-settings or vibrate permission. Call recording needs no microphone or storage permission either: the call audio is captured by the Shizuku part (see [Call recording](#call-recording)), and copies to Music/CallCtrl go through Android's media store.

See [Privacy](#privacy) for what happens to your data.

## App lock

Turn it on under **Settings > Privacy and security > App lock** (tap your profile picture at the top right, then **Settings**). It's off until you turn it on.

- **Its own app PIN** of at least 6 digits, separate from your phone's screen lock. Very obvious PINs such as 111111 or 123456 are refused.
- **Unlock with fingerprint** (optional) only accepts strong biometrics, checked by the phone's secure hardware. The PIN is still needed after the phone restarts and at least every 72 hours.
- **The PIN is never stored.** It's stretched with 600,000 rounds of PBKDF2 and mixed with a key held in the phone's secure hardware.
- **Wrong PINs:** after 5 tries you wait 30 seconds, doubling up to 15 minutes. Restarting the app or the phone, or changing the clock, doesn't skip the wait.
- **Lock again:** as soon as you leave the app (the default), after 1, 5 or 15 minutes or 1 hour away, or only when the app restarts.
- **Forgot your PIN?** It can't be recovered. The lock screen offers to reset CallCtrl's own settings and turn the lock off, after you confirm it's you with your phone's own screen lock (its PIN, pattern or password, or a strong fingerprint). If your phone has no screen lock, the reset only asks for confirmation. Your call history and contacts are not deleted: they belong to your phone, not to CallCtrl. If you have call recordings, it asks whether to delete them or keep them.
- **Call recordings** are behind the app lock too: the Recordings screen and recordings in Recents open only after unlocking.
- **Calls are never locked:** the incoming call screen and the ongoing call always open without the PIN, and show only the call.
- **Missed calls:** **Call back** on the missed-call notification asks you to unlock the phone first when it's locked, so nobody can call out from the lock screen. On the lock screen the notification only shows how many calls you missed, unless your phone is set to show private notification content.

**Hide in screenshots** and **Hide in recent apps** (both off by default): the first keeps CallCtrl out of screenshots and screen recordings, the second shows a blank card in the recent-apps view while screenshots still work. With the app lock on, the recent-apps view always shows a blank card.

## Privacy

**Telemetry-free and Google-free.** CallCtrl has no analytics, crash reporting, usage stats, ads or tracking of any kind, and no Google libraries or services. It has **no internet permission**, works fully offline and never connects to anything: there are no network destinations at all. Every build checks that the app has no network permission and no Google libraries.

- Calls go through your phone's own telephony. Your call history stays in the phone's call log and your contacts in its contacts storage; CallCtrl keeps no copy, its own files hold only its settings, your call screening rules and your call recordings. Screening and recording run on your phone; nothing about your calls leaves it.
- Call recordings stay in CallCtrl's private storage, left out of every backup. Once a recording is finished (and no call is going on) CallCtrl encrypts the audio file there with AES-256-GCM, under a key that is itself locked by a key in the phone's secure hardware (Android Keystore). That protects the audio in files copied off the phone; it does not protect against someone who can use the unlocked phone or the running app. Long recordings (over 32 MB) are encrypted in pieces of 1 MB, so they never have to fit in memory; playing or sharing one first decrypts it into a temporary copy, which takes a moment and needs that much free space. The small notes file next to each recording (number, name, times, format) is encrypted the same way once the recording is finished; only while a call is being recorded is it an ordinary file, because the recorder must never wait for the key. Not encrypted: the file names, your screening rules and your settings. Playing, sharing and saving a copy give a normal audio file as before. They leave it only when you share one, save a copy, or turn on "Save copies to Music/CallCtrl". Shizuku only runs CallCtrl's own capture code; nothing goes to Shizuku's developers or anyone else.
- Your notes and tags on calls and your call-back reminders are kept in CallCtrl's private storage, encrypted the same way as recordings (AES-256-GCM under the data key). If they ever can't be opened, CallCtrl leaves them as they are and says so; it never writes over them. Speed dial, decline messages and quiet mode are settings and aren't encrypted (quiet mode has to be readable the moment a call comes in).
- A call-history export asks for a password and is then written as an encrypted file (`….csv.enc`: AES-256-GCM with a key made from your password by PBKDF2-HMAC-SHA256, 600,000 rounds), only where you choose with the system file picker. **Open a protected export** in Settings turns it back into a CSV file with that password; without the password nobody can open it, CallCtrl included. You can still export an ordinary CSV for a spreadsheet, after a warning. A settings file is a plain, readable file. The settings file never holds the app lock, recording choices, screening rules, notes, reminders or call history, and an import can't turn off **Hide in screenshots** or **Hide in recent apps**.
- Flip to silence uses the motion sensor only while a call is ringing; it needs no permission.
- A text you send when declining a call goes out as a normal SMS through your phone.
- Copied numbers are marked as sensitive, so Android doesn't show them in the clipboard preview.
- CallCtrl is left out of Android's cloud backup and its phone-to-phone transfer.
- The Support, Report a bug, Source code and Licence links on the You page open in your browser, only when you tap them.

## Security

Found a security problem? Please don't open a public issue: [report it privately](https://github.com/VoidedKN0X/CallCtrl/security/advisories/new). [SECURITY.md](SECURITY.md) says what counts, which versions get fixes and how releases are built and protected.

## How CallCtrl is made

CallCtrl is a one-person project by VoidedKN0X (VKNXWorks). Much of the code is written with the help of AI (Claude, by Anthropic). I decide what the app does, review the changes and use the app myself. Every change is listed in the [changelog](CHANGELOG.md), and you can read every line of code here.

## Build from source

You need [Android Studio](https://developer.android.com/studio), or JDK 17 and the Android SDK.

1. Clone the repo:
   ```bash
   git clone https://github.com/VoidedKN0X/CallCtrl.git
   cd CallCtrl
   ```
2. Build the app:
   ```bash
   ./gradlew assembleDebug
   ```
   On Windows, use `gradlew.bat assembleDebug`.
3. The APK is in `app/build/outputs/apk/debug/`. Copy it to your phone and install it.

Or open the folder in Android Studio and press **Run** with your phone connected.

**Dependency verification:** every library and Gradle plugin the build downloads is checked against its SHA-256 in `gradle/verification-metadata.xml`, and the build stops if one doesn't match. When you add or update a dependency or plugin, run the **Dependency verification metadata** workflow from the Actions tab, check the diff of the file it prints, and commit the new `gradle/verification-metadata.xml` in the same push.

## Support the project

CallCtrl is free and open source. If it's useful to you, you can support development on [GitHub Sponsors](https://github.com/sponsors/VoidedKN0X). In the app, tap your profile picture: **About** at the bottom of the You page has **Support CallCtrl** and **Report a bug**, which opens the [issue tracker](https://github.com/VoidedKN0X/CallCtrl/issues). Please report bugs and ideas with the [bug report and feature request forms](https://github.com/VoidedKN0X/CallCtrl/issues/new/choose). Starring the repo helps too.

## The Ctrl series

Native apps for self-hosted services and everyday tools, all with the same design. Most of them exist for Android and for Linux phones (postmarketOS / Phosh). The Android apps install from their Releases page or the [CtrlF-Droid](https://github.com/VoidedKN0X/CtrlF-Droid) F-Droid repo, the Linux apps with apk from the [Ctrl apk repository](https://github.com/VoidedKN0X/ctrl-apk).

| App | What it's for | Android | Linux |
| --- | --- | --- | --- |
| AdCtrl | Control your AdGuard Home DNS server | [AdCtrl](https://github.com/VoidedKN0X/AdCtrl) | [AdCtrl-Linux](https://github.com/VoidedKN0X/AdCtrl-Linux) |
| ArrCtrl | Radarr, Sonarr, Prowlarr, Bazarr, qBittorrent, autobrr and Cleanuparr in one app | [ArrCtrl](https://github.com/VoidedKN0X/ArrCtrl) | [ArrCtrl-Linux](https://github.com/VoidedKN0X/ArrCtrl-Linux) |
| AskCtrl | Chat with Claude, OpenAI and your own AI servers, with your own keys | [AskCtrl](https://github.com/VoidedKN0X/AskCtrl) | [AskCtrl-Linux](https://github.com/VoidedKN0X/AskCtrl-Linux) |
| AuthCtrl | Offline two-factor authenticator with an encrypted vault | [AuthCtrl](https://github.com/VoidedKN0X/AuthCtrl) | [AuthCtrl-Linux](https://github.com/VoidedKN0X/AuthCtrl-Linux) |
| BeamCtrl | TV remote for phones with an IR blaster | [BeamCtrl](https://github.com/VoidedKN0X/BeamCtrl) | – |
| BinCtrl | Waste collection calendar for Belgium, with reminders | [BinCtrl](https://github.com/VoidedKN0X/BinCtrl) | [BinCtrl-Linux](https://github.com/VoidedKN0X/BinCtrl-Linux) |
| **CallCtrl** (this app) | Phone app: dialer, call history and in-call screen | [CallCtrl](https://github.com/VoidedKN0X/CallCtrl) | – |
| CameraCtrl | Private camera with RAW (DNG) on every lens | [CameraCtrl](https://github.com/VoidedKN0X/CameraCtrl) | [CameraCtrl-Linux](https://github.com/VoidedKN0X/CameraCtrl-Linux) |
| ChatCtrl | Matrix chat client for matrix.org and self-hosted Synapse | [ChatCtrl](https://github.com/VoidedKN0X/ChatCtrl) | [ChatCtrl-Linux](https://github.com/VoidedKN0X/ChatCtrl-Linux) |
| ClockCtrl | Alarms, timers, stopwatch and world clock | [ClockCtrl](https://github.com/VoidedKN0X/ClockCtrl) | [ClockCtrl-Linux](https://github.com/VoidedKN0X/ClockCtrl-Linux) |
| ContactCtrl | Contacts: browse, edit, import and export | [ContactCtrl](https://github.com/VoidedKN0X/ContactCtrl) | – |
| CordCtrl | Unofficial, native Discord client | [CordCtrl](https://github.com/VoidedKN0X/CordCtrl) | [CordCtrl-Linux](https://github.com/VoidedKN0X/CordCtrl-Linux) |
| CraftyCtrl | Manage Minecraft servers on Crafty Controller | [CraftyCtrl](https://github.com/VoidedKN0X/CraftyCtrl) | [CraftyCtrl-Linux](https://github.com/VoidedKN0X/CraftyCtrl-Linux) |
| DateCtrl | Calendar for the calendars on your phone and your accounts | [DateCtrl](https://github.com/VoidedKN0X/DateCtrl) | [DateCtrl-Linux](https://github.com/VoidedKN0X/DateCtrl-Linux) |
| DiagCtrl | Offline phone tests and reports | [DiagCtrl](https://github.com/VoidedKN0X/DiagCtrl) | – |
| DocCtrl | Private, offline viewer for PDFs, e-books and comics | [DocCtrl](https://github.com/VoidedKN0X/DocCtrl) | [DocCtrl-Linux](https://github.com/VoidedKN0X/DocCtrl-Linux) |
| FilesCtrl | File manager with NFS, SMB, SFTP, FTP and WebDAV | [FilesCtrl](https://github.com/VoidedKN0X/FilesCtrl) | [FilesCtrl-Linux](https://github.com/VoidedKN0X/FilesCtrl-Linux) |
| FluxCtrl | Native Fluxer chat client with voice and video calls | [FluxCtrl](https://github.com/VoidedKN0X/FluxCtrl) | [FluxCtrl-Linux](https://github.com/VoidedKN0X/FluxCtrl-Linux) |
| FrigateCtrl | Watch and review your Frigate NVR cameras | [FrigateCtrl](https://github.com/VoidedKN0X/FrigateCtrl) | [FrigateCtrl-Linux](https://github.com/VoidedKN0X/FrigateCtrl-Linux) |
| GalleryCtrl | Private, offline gallery with an encrypted vault | [GalleryCtrl](https://github.com/VoidedKN0X/GalleryCtrl) | [GalleryCtrl-Linux](https://github.com/VoidedKN0X/GalleryCtrl-Linux) |
| HomeCtrl | Native app for your Home Assistant | [HomeCtrl](https://github.com/VoidedKN0X/HomeCtrl) | [HomeCtrl-Linux](https://github.com/VoidedKN0X/HomeCtrl-Linux) |
| ImmichCtrl | Photos and backup for your Immich server | [ImmichCtrl](https://github.com/VoidedKN0X/ImmichCtrl) | [ImmichCtrl-Linux](https://github.com/VoidedKN0X/ImmichCtrl-Linux) |
| JellyCtrl | Movies, shows, music and Live TV from Jellyfin | [JellyCtrl](https://github.com/VoidedKN0X/JellyCtrl) | [JellyCtrl-Linux](https://github.com/VoidedKN0X/JellyCtrl-Linux) |
| LijnCtrl | Live De Lijn bus and tram departures | [LijnCtrl](https://github.com/VoidedKN0X/LijnCtrl) | [LijnCtrl-Linux](https://github.com/VoidedKN0X/LijnCtrl-Linux) |
| LinkCtrl | Connect your phone and computer (KDE Connect) | [LinkCtrl](https://github.com/VoidedKN0X/LinkCtrl) | [LinkCtrl-Linux](https://github.com/VoidedKN0X/LinkCtrl-Linux) |
| LumenCtrl | Private, offline photo and video editor | [LumenCtrl](https://github.com/VoidedKN0X/LumenCtrl) | [LumenCtrl-Linux](https://github.com/VoidedKN0X/LumenCtrl-Linux) |
| MailCtrl | Email for Gmail and Proton Mail | [MailCtrl](https://github.com/VoidedKN0X/MailCtrl) | [MailCtrl-Linux](https://github.com/VoidedKN0X/MailCtrl-Linux) |
| MapsCtrl | Private, offline maps and navigation | [MapsCtrl](https://github.com/VoidedKN0X/MapsCtrl) | [MapsCtrl-Linux](https://github.com/VoidedKN0X/MapsCtrl-Linux) |
| MemoCtrl | Notes on your Memos server | [MemoCtrl](https://github.com/VoidedKN0X/MemoCtrl) | [MemoCtrl-Linux](https://github.com/VoidedKN0X/MemoCtrl-Linux) |
| NaviCtrl | Music player for Navidrome servers | [NaviCtrl](https://github.com/VoidedKN0X/NaviCtrl) | [NaviCtrl-Linux](https://github.com/VoidedKN0X/NaviCtrl-Linux) |
| NtfyCtrl | Shared ntfy push service for the Ctrl apps, with topics and history | – | [NtfyCtrl-Linux](https://github.com/VoidedKN0X/NtfyCtrl-Linux) |
| PaperCtrl | Scan and browse documents on Paperless-ngx | [PaperCtrl](https://github.com/VoidedKN0X/PaperCtrl) | [PaperCtrl-Linux](https://github.com/VoidedKN0X/PaperCtrl-Linux) |
| PrintCtrl | Bambu Lab printers through Bambuddy, and Spoolman spools | [PrintCtrl](https://github.com/VoidedKN0X/PrintCtrl) | [PrintCtrl-Linux](https://github.com/VoidedKN0X/PrintCtrl-Linux) |
| ProxCtrl | Manage your Proxmox VE server | [ProxCtrl](https://github.com/VoidedKN0X/ProxCtrl) | [ProxCtrl-Linux](https://github.com/VoidedKN0X/ProxCtrl-Linux) |
| RecorderCtrl | Private, offline voice recorder | [RecorderCtrl](https://github.com/VoidedKN0X/RecorderCtrl) | [RecorderCtrl-Linux](https://github.com/VoidedKN0X/RecorderCtrl-Linux) |
| ReelCtrl | Video and music player for the files on your phone and network streams | [ReelCtrl](https://github.com/VoidedKN0X/ReelCtrl) | [ReelCtrl-Linux](https://github.com/VoidedKN0X/ReelCtrl-Linux) |
| RideCtrl | Offline maintenance, fuel and mod log for your vehicles | [RideCtrl](https://github.com/VoidedKN0X/RideCtrl) | [RideCtrl-Linux](https://github.com/VoidedKN0X/RideCtrl-Linux) |
| SeerrCtrl | Request movies and shows on Seerr / Jellyseerr | [SeerrCtrl](https://github.com/VoidedKN0X/SeerrCtrl) | [SeerrCtrl-Linux](https://github.com/VoidedKN0X/SeerrCtrl-Linux) |
| SendCtrl | Send files and text to nearby devices with LocalSend | [SendCtrl](https://github.com/VoidedKN0X/SendCtrl) | [SendCtrl-Linux](https://github.com/VoidedKN0X/SendCtrl-Linux) |
| ShutterCtrl | Remote control and photo transfer for Canon cameras | [ShutterCtrl](https://github.com/VoidedKN0X/ShutterCtrl) | – |
| SkyCtrl | Weather, air quality, pollen and warnings for your places | [SkyCtrl](https://github.com/VoidedKN0X/SkyCtrl) | [SkyCtrl-Linux](https://github.com/VoidedKN0X/SkyCtrl-Linux) |
| SoundCtrl | JBL headphones and speakers, without the account | [SoundCtrl](https://github.com/VoidedKN0X/SoundCtrl) | – |
| SumCtrl | Offline calculator, unit converter and work tools | [SumCtrl](https://github.com/VoidedKN0X/SumCtrl) | [SumCtrl-Linux](https://github.com/VoidedKN0X/SumCtrl-Linux) |
| SynapseCtrl | Administer your Matrix Synapse server | [SynapseCtrl](https://github.com/VoidedKN0X/SynapseCtrl) | [SynapseCtrl-Linux](https://github.com/VoidedKN0X/SynapseCtrl-Linux) |
| TalkCtrl | Cardo intercom settings, radio and updates | [TalkCtrl](https://github.com/VoidedKN0X/TalkCtrl) | – |
| TapoCtrl | Tapo plugs, bulbs and cameras on your home network | [TapoCtrl](https://github.com/VoidedKN0X/TapoCtrl) | [TapoCtrl-Linux](https://github.com/VoidedKN0X/TapoCtrl-Linux) |
| TextCtrl | Private SMS and MMS messaging | [TextCtrl](https://github.com/VoidedKN0X/TextCtrl) | – |
| TrueCtrl | Monitor and manage your TrueNAS server | [TrueCtrl](https://github.com/VoidedKN0X/TrueCtrl) | [TrueCtrl-Linux](https://github.com/VoidedKN0X/TrueCtrl-Linux) |
| TubeCtrl | YouTube without ads, with SponsorBlock, Return YouTube Dislike and DeArrow | [TubeCtrl](https://github.com/VoidedKN0X/TubeCtrl) | [TubeCtrl-Linux](https://github.com/VoidedKN0X/TubeCtrl-Linux) |
| VaultCtrl | Bitwarden and Vaultwarden password manager | [VaultCtrl](https://github.com/VoidedKN0X/VaultCtrl) | [VaultCtrl-Linux](https://github.com/VoidedKN0X/VaultCtrl-Linux) |
| WakeCtrl | Keep the screen awake, per app or while charging | [WakeCtrl](https://github.com/VoidedKN0X/WakeCtrl) | – |
| WrtCtrl | Manage your OpenWrt router | [WrtCtrl](https://github.com/VoidedKN0X/WrtCtrl) | [WrtCtrl-Linux](https://github.com/VoidedKN0X/WrtCtrl-Linux) |

## License

CallCtrl is licensed under the [GNU General Public License v3.0](LICENSE). © VKNXWorks

Libraries: the [Shizuku API](https://github.com/RikkaApps/Shizuku-API) (MIT licence), for call recording.

The app uses your phone's own fonts; none are bundled.
