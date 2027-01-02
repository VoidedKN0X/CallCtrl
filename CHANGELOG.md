# Changelog

What changed in each CallCtrl release. Every release on the [Releases page](https://github.com/VoidedKN0X/CallCtrl/releases) also lists the exact changes in that build.

To publish a new version: bump `versionCode` and `versionName` in `app/build.gradle.kts`, add a section here, and push to `main`. Pushes without a version bump only build; they don't make a release.

## v0.15.9 (2027-01-02)

Checked before this release was published, with builds shrunk like the released one, without internet, and without a crash. **On a Samsung Galaxy S9:** updated from 0.15.8 with the app lock on, where a wrong PIN was refused and the right one opened the app; a new PIN, with Back tapped twice while it was being saved; the lock off and on again, with restarts; ten settings changed, which were kept after a restart; and a panel that fills the screen on its side, when to lock again, in six text sizes on its side and in three upright: opened, an entry tapped, scrolled to its last line and closed with Back. **On an Android emulator:** with CallCtrl as the phone app, a made-up call came in, and a reply of your own of 101 characters was typed and arrived whole. **Not tried:** real calls, a text message sent by a real SIM card, a recording, and a real fingerprint.

### Fixed
- **A panel that fills almost the whole screen reacts to taps.** In two of the Ctrl apps, such a panel took no tap and didn't close with Back, with the phone on its side or with large text. CallCtrl has the same kind of panel; a narrow strip above it stays free now.
- **Your own reply to a call can be 300 characters long.** It stopped at 40.
- The note that blocked numbers can't be saved is shorter, so that it fits with the largest text.

## v0.15.8 (2026-12-31)

Checked before this release was published, with builds shrunk like the released one that had no network permission, and without a crash. **On a Samsung Galaxy S9:** updated from 0.15.7 with the app lock on, where a wrong PIN was refused, the right one opened the app and a note was kept; "Forgot PIN?" read to its end in German with the largest text, upright and on its side, and left with "Cancel"; and the app lock turned off and on again, with a restart after each. **On an Android emulator, with made-up contacts and calls:** a word typed in the search under "Recents" and "Contacts" on its side with the keyboard open, in English and in German with the largest text, where it could be read; in 0.15.7 the keyboard covered it. A note and tags typed for a call, in English and in German with the largest text, upright and on its side, saved, and still there after a restart. "Forgot PIN?" in German, English, Dutch and French with the largest text, upright and on its side, to its last word. Every switch and choice of the settings page changed (10), and all still so after a restart; the settings saved to a file and restored from it in a new installation, except "Colour from wallpaper" and "Reduce transparency", which aren't in the file. An own decline message, a speed dial number, the hours and days of quiet mode, and a number and rules for call screening typed and still there after a restart. With CallCtrl as the emulator's phone app, the screening rules saved as JSON and as CSV and imported again in a new installation. The call history, with two made-up calls, saved without a password and with one, which can't be read as text; the protected file refused a wrong password and opened with the right one. **Not tried:** real calls, a recording, and being the phone's own phone app.

### Fixed
- **With the phone on its side, what you type in the search fields under "Recents" and "Contacts" stays in sight.** It stood behind the keyboard. The title makes room for it while the keyboard is open.
- **While you type in a question, the field stays in sight and the buttons come right after it.** Before, they were behind the keyboard, with large text and with the phone on its side.

## v0.15.7 (2026-12-30)

Checked before this release was published, with test copies that can't use the network, without a crash of CallCtrl and without a real call. **On a Samsung Galaxy S9,** with copies shrunk like the released one and without access to calls and contacts: updated from 0.15.6 with the app lock on, where the PIN was kept; the app lock turned off and on again, each with a restart; the keypad at the largest text upright, and on its side at the largest and at the normal text. **On an Android emulator,** with such copies: the keypad with matching contacts, before and after. **On an Android emulator,** with copies that measure every page, made-up contacts and made-up calls: German and French at the largest text upright, German on its side at the largest and at the normal text, with questions and menus open; and the call page with made-up calls drawn on it: ringing, talking, with the keypad and with two calls. **Not tried:** a real call, two SIM cards, a recording, and a real finger.

**Correction:** the text of 0.15.6 says that "Forgot PIN?" showed its last word in four languages, in normal and the largest text, upright and on its side. For that version the end had not been proven then, and in normal size it had run in English only. It was seen afterwards, with a shrunk copy of that version, on a Samsung Galaxy S9: the last letter and both whole buttons in all four languages, in both sizes, upright and on its side.

### Fixed
- **With large text or the phone on its side, menus and lists at the bottom of the screen scroll to their last row,** such as where a call's sound goes, the SIM to call with, and a recording's or speed dial's menu.
- On the keypad, "Add to contacts" and "Message" keep their height when contacts match the digits typed; they were squeezed flat below three matches. With little room, the matches scroll. Their words get a second line.
- **With the phone on its side, the keypad stands beside the number, and during a call the buttons beside the caller.** The lowest row of keys, the call button and "End call" were below the edge of the screen.
- In quiet mode, with large text, the days of the week stand in two rows, so that their names can be read.
- With large text, names, numbers, notes and settings get more lines instead of ending in dots.

## v0.15.6 (2026-12-29)

Checked before this release was published, with test copies shrunk like the released one that can't use the network, without a real call and without a crash of CallCtrl. On a Samsung Galaxy S9, with a copy that skips the page asking for permissions and has none: updated from 0.15.5 with the app lock on, the PIN was kept; the lock was turned off and on again, each with a restart. On an Android emulator: not being the phone app, the export of the screening rules said why it can't be made instead of opening Android's file page, and the page of blocked numbers said that Android refuses them; as the phone app it saved the rules as JSON and as CSV; in German at the largest text, the notice before recording calls could be read to its end; "Forgot PIN?" in four languages, in normal and the largest text, upright and on its side, showed its last word and whole buttons; the page behind a list followed a change between light and dark. **Not tried:** a real call, a real finger, a phone with full storage, and on the Galaxy S9 everything named here for the emulator only.

### Fixed
- The export of the screening rules says why it can't be made before Android asks where to save it. Android gives the list of blocked numbers to the phone app only, and the message now says that.
- When Android refuses the blocked numbers, CallCtrl says so instead of showing an empty list, and there is no "+" to add one.
- With the phone on its side, or with large text, a question uses more of the screen and scrolls as a whole, so that a long one can be read to its end. Buttons that don't fit beside each other stand under each other.

## v0.15.5 (2026-12-27)

Checked before this release was published, with test builds shrunk like the released ones that can't use the network, made-up calls and a made-up note, and without a crash. **On a Samsung Galaxy S9:** updating from 0.15.4 with the app lock on, where the PIN and the note stayed. **With CallCtrl ended by Android while the file page was open:** the settings were saved whole after the PIN; and when they couldn't be read, no new file was left and an earlier one stayed as it was. **On an Android emulator:** the made-up call history exported with a password and opened again into a CSV file; and with CallCtrl ended by Android while the place for that CSV file was chosen, 0.15.4 left an empty file without a word, and 0.15.5 left none and said so. **Only read in the code:** exporting screening rules or blocked numbers that can't be read. **Only in automatic tests:** a file that couldn't be written to its end. **Not tried again,** because nothing in them changed: turning the lock off and on, the fingerprint, languages, large text and the light theme. **Not tried:** real calls.

### Fixed
- "Open a protected export" says so when Android closed CallCtrl while you chose where to save it, and leaves no empty file. Before, there was an empty file and no message.
- When your screening rules, blocked numbers or settings can't be read, exporting them leaves no empty file behind. Found by reading the code.
- An exported file that couldn't be written to its end is deleted, not left half.

## v0.15.4 (2026-12-26)

Checked before this release was published, with test builds shrunk like the released ones and a made-up note and calls, without internet, without access to calls and contacts, and without a crash. **On a Samsung Galaxy S9:** updating from 0.15.3 with the app lock on, where the note stayed; a wrong PIN, after which every key looked as before; turning the lock off and on again with a restart after each, also with Cancel and Back tapped while it was being saved; typing four digits, turning the phone and finishing the PIN, in Dutch and German with large text; exporting over an earlier export while the call history couldn't be read, where 0.15.3 replaced it with an empty list and this version left it as it was and said so; the same into a new file, where nothing was left behind; "Forgot PIN?" to the end, which erases CallCtrl's own data and closes it, after which a new note was saved and still there after a restart; and the first page in German. It opened in 0.31 seconds instead of 0.41 (average of three starts). **On an Android emulator:** the turned PIN page, the fingerprint, which now asks for the PIN first, the first page in Dutch and German, the lock page in French, and the pages with large text and in the light theme. **Only in automatic tests:** a lock that can't be turned off because the app locks at that moment, and an existing file that can't be opened for writing. **Not tried:** updating with reminders, the other pages in French, real calls, call screening, recording, and a real fingerprint.

### Changed
- **Turning on fingerprint unlock asks for your PIN first.** That way nobody can add their own finger while the app happens to be open. If it is on already, nothing changes.

### Fixed
- **Exporting the call history never replaces an earlier export with nothing.** When the call history couldn't be read, CallCtrl took that for "no calls", said that it had exported 0 calls, and wrote an empty list over the file if you had picked an existing one. It now reads everything first, and says that nothing was saved.
- An existing file you picked stays when it can't be opened for writing. Before, CallCtrl deleted it.
- Turning the lock off is refused when the app locks at that same moment.
- Back and Cancel no longer leave a PIN page while your PIN is being checked or saved. The page says "Saving…" meanwhile.
- The PIN keys no longer move when a longer message comes or goes.
- With the phone on its side, the PIN keys are beside the title. Before, some or all of them were below the edge of the screen.
- The message when "Forgot PIN?" couldn't delete everything is short enough to be read whole.
- After a wrong PIN, some of the keys you had pressed lost their background.

## v0.15.3 (2026-12-25)

Checked before this release was published, on a Samsung Galaxy S9 with test builds shrunk like the released ones, made-up notes, reminders and screening rules, and stand-ins for a busy and a lost key and for the fingerprint, without internet, without access to calls and contacts, and without a crash: updating from 0.15.2 with the app lock on, where notes and reminders stayed; turning the lock off and on again; a busy key, after which the notes were back; a lost key, where new notes were saved and the old ones came back when the key worked again; the way back in with a fingerprint when the PIN's key was lost; damaged settings, which 0.15.2 silently replaced by the standard ones and this version says and keeps, with "Try again" and "Start over"; a damaged lock file, where the PIN still worked; damaged screening rules, which were said on their page and kept, with "Try again" and "Start over"; and "Forgot PIN?" to the end. **Only in automatic tests:** a full storage, a lock that can't be turned off or reset because nothing can be saved, and both lock files damaged. **Only read in the code:** what an export says when notes are missing, and that a protected export only removes an empty file. **Not tried:** real calls, call screening itself, recording, a phone that really lost its keys and a real fingerprint.

### Fixed
- **Your PIN works again after a phone update that broke its key.** Some phones lose the key behind the PIN when the system is updated, and then refuse the right PIN. CallCtrl now says so, and lets you in with your fingerprint, after which you choose a PIN again. Nothing is lost then.
- **Recordings, call notes and call-back reminders after a phone update.** Some phones lose the key that encrypts them when the system is updated. The key is now kept in a way that doesn't depend on the phone's separate security chip; a key that still works moves over by itself. What was encrypted only with a key that is really lost can't be recovered, also not by an app update.
- **Without that key you can go on:** new recordings are encrypted again, and you can add notes and reminders again. Before, notes and reminders stayed locked for good and new recordings stayed unencrypted. What can't be opened is kept, and comes back by itself if the key ever works again.
- **When the phone's secure storage is only busy for a moment,** the app asks again by itself, also for the reminders right after the phone restarts.
- **"Delete after" checks every encrypted recording** and never deletes one that can't be opened now.
- **A save that can't be put in its place no longer removes the copy that was there.**
- When a note or a call-back reminder can't be saved, CallCtrl says that it is only in memory and keeps trying. When something of your notes can't be deleted with the call history, it says that too.
- A copy of a recording that the phone's library doesn't take is no longer called copied.
- **Screening rules and quiet hours that can't be read are no longer taken for "none".** CallCtrl keeps a second copy. If both can't be read, calls ring as usual, a notification says so, and the damaged file is kept. Numbers on the phone's own blocked list stay blocked.
- **Settings that can't be read are no longer taken for the standard ones.** CallCtrl says so and lets you try again or start over. Until then CallCtrl hides itself in screenshots and recent apps, asks before it calls, records nothing and deletes no recordings, and nothing is written over the damaged file.
- **A damaged lock file no longer turns the app lock off.** CallCtrl keeps a second copy, and your PIN is checked with that. If both can't be read, the app stays locked.
- "Forgot PIN?" only turns the app lock off once everything it deletes is gone from the phone. When something can't be deleted, the lock stays on and CallCtrl says so.
- Turning the app lock off only counts once that is saved. When it can't be, the lock stays on, your PIN keeps working and CallCtrl says so.
- **An export of your call history says when notes are missing in it.** Notes and tags that can't be opened at that moment were left out without a word. Exported screening rules never silently miss the phone's blocked numbers any more.
- When Android closed CallCtrl while you picked the file for a protected export, nothing was written, as it should be, but the file you picked was removed. If that was an older export, it was lost. Now only an empty file is removed.

## v0.15.2 (2026-12-23)

Checked before this release was published, with test builds on a Samsung Galaxy S9: updating from 0.15.1 with the app lock on works, and the button was looked at in French and German at the largest text size, before and after. No calls were made.

### Fixed
- **Large text: long button texts are no longer cut off.** At the largest text size the French "Définir comme appli Téléphone" lost its end; buttons now use a second line when they need one.

## v0.15.1 (2026-12-23)

Checked before this release was published: on a Samsung Galaxy S9 without a screen lock, with a made-up recording: both questions, Cancel, the largest text, erasing everything and starting again. The link with a phone's screen lock only has automatic tests; it was not tried on a phone. Erasing during a call was not tried either.

### Fixed
- **"Forgot PIN?" can no longer be passed with a screen lock somebody else just set.** Whoever held a phone without a screen lock could set one and then use it to turn the app lock off, with your call recordings and notes still there. The app lock is now linked to the screen lock the phone has while you enter the app PIN. Removing that screen lock breaks the link; changing it doesn't.
- **Without such a link, the app lock can only go together with everything it protects.** CallCtrl first says exactly what is erased and what stays, asks twice, and then lets Android clear its storage, so nothing can stay behind halfway. Nothing is ever erased by itself.

Already using the app lock? The link is made the next time you unlock with your PIN. Resetting asks for the phone's PIN, pattern or password; a fingerprint isn't enough.

## v0.15.0 (2026-12-22)

Checked on a phone before this release was published: with test builds of both apps: the name of a private contact in Recents, only with the setting on in ContactCtrl, also with ContactCtrl closed; Recents in four languages, light and dark, with large text and in landscape. Not checked: a real incoming call, and the two released apps together (they recognise each other by the certificates of their releases, which test builds don't have).

### Added
- **Names of ContactCtrl's private contacts** on the call screen, in Recents and in notifications, when **Show private names in CallCtrl** is on in ContactCtrl 0.14.0 or newer. They count as known numbers for call screening and quiet hours. CallCtrl shows these names but never saves them, also not with a recording.

### Changed
- **The blur behind the tab bar** is the app's own code now, drawn only when what's behind it changes, instead of a library's. It looks the same.
- **The glowing ring** no longer needs a blur in every frame, and stays round in landscape.
- **Switches in Settings** have the same icon tile as the other rows.

### Fixed
- **The last call under the ring in Recents** shows the contact's current name, as the list does, instead of the name or number saved with the call.

## v0.14.0 (2026-12-22)

Checked on a spare test phone without a SIM card before this release was published: no call could be made or received there, so the call screen and a real recording were not part of this check.

### Added
- **A reminder to start Shizuku again.** Shizuku stops when the phone restarts. With recording set to start on its own (every call, numbers not in your contacts, or the contacts you picked), CallCtrl now tells you with a notification after a restart or an app update when Shizuku isn't running, instead of only when a call should already be recording.
- **Password-protected call-history export.** Export call history now asks for a password and writes an encrypted `.csv.enc` file. **Open a protected export** turns it back into a CSV with that password. An ordinary CSV is still possible: CallCtrl then tells you first that anyone who gets the file can read it.
- **Tapping the tab you are already on goes back to the top** of Recents and Contacts.

### Changed
- **The notes kept with a recording are encrypted too.** Who called and when is stored next to each recording; once the recording is finished that file is now encrypted like the recording itself. Notes from earlier versions are encrypted the first time the app runs, and nothing is lost when that can't be done: the file then stays as it was.
- **The keyboard is asked not to learn** what you type in the app.
- **Turning the phone keeps the page you were on** on wide screens.

### Security
- The **Message** button on missed-call and reminder notifications now opens the phone's default messaging app by name, so no other app can put itself in between.
- Releases are now signed with APK Signature Scheme v3 as well as v2, with the same key, so they install over earlier versions as before. Every build also checks the app's permissions against a fixed list, checks its libraries for known vulnerabilities and checks that the app writes nothing to the system log.

## v0.13.2 (2026-12-16)

Checked on a spare test phone with a debug build, made-up contacts and call history before this release was published (no calls were placed): setting CallCtrl as the phone app, the keypad, recents, contacts, Back, the app being closed by Android in the background, large text and display size, landscape, light theme and every language. Incoming and ongoing calls were not tested.

### Fixed
- **Back tapped twice quickly** (for example on Settings or the profile page) no longer closes the main screen too: it used to leave an empty screen with only the tab bar until you switched tabs.
- **Switch explanations in Settings are never cut short.** With larger text or a longer translation they ended in "…" after three lines; they now show in full.

### Changed
- **Large text and display size:** every tab in the tab bar keeps its full size, and the selected tab shows its name only when it fits whole (otherwise just its icon). Empty and error messages keep clear of the tab bar and scroll when they don't fit.
- **Landscape:** screens keep clear of side navigation buttons and the camera cutout on phones that have them at the side.

## v0.13.1 (2026-12-15)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **The floating tab bar sits lower.** It is now 12 dp above the navigation bar instead of 28 dp, so it sits closer to the bottom edge and covers less of the screen. Everything that floats above it (buttons and pop-up messages) and the room left at the end of lists move down with it, so the gaps stay the same.

### Documentation
- README: the Ctrl series table now lists DiagCtrl, the new offline phone test and report app. Docs only; the app itself is unchanged.
- README: the Ctrl series table now lists AuthCtrl, the new offline two-factor authenticator (TOTP, HOTP, Steam, Yandex and mOTP codes in an encrypted vault, with Aegis-compatible backups). Docs only; the app itself is unchanged.

## v0.13.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **A hidden easter egg.** Type *#*#2255#*#* on the keypad (it spells CALL) for a little message and confetti. Nothing is dialled.

### Changed
- **System fonts only.** The app no longer bundles its own fonts: numbers, IDs and other fixed-width text now use your phone's built-in monospace font, and everything else uses the system font as before. The app is a little smaller too.

## v0.12.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **New look: Ctrl Tonal.** The background glows are gone. Every screen is built from deep, dark tones in one colour family (soft light ones in light mode), with cards as solid rounded blocks one tone above the background instead of glass.
- **Colours follow your wallpaper.** With "Colour from wallpaper" on (the default), the background, cards, text tones and accent all come from your wallpaper. Turn it off in Settings and the same tones are worked out from the app's own colour instead.
- **Buttons and the selected tab** use the accent: main buttons are filled with it, and the selected tab sits on a soft pill of a deeper accent tone instead of a white (or black) pill.
- **Stronger blur** on the floating tab bar: what scrolls under it is blurred more, and the bar is more see-through. "Reduce transparency" in Settings still makes it solid.
- **Switches** are one solid accent colour when on (no more two-colour gradient).

## v0.11.0 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **New look: Ctrl Island.** Cards and settings lists now sit in frosted-glass islands with rounded corners and a thin edge, over a true-black (or light) background with soft glows in two colours. Text inside cards keeps clear of the edges.
- **New app icon.** A drawn white handset on green on a tile that follows your phone's theme: light in light mode, dark graphite in dark mode. With themed icons turned on, it takes your system colours like the other icons.
- **Reduce transparency** (Settings): turns the glass into solid panels and switches off the blur, if you find it easier to read or want to save a little battery.

### Changed
- **Colours from your wallpaper are now on by default.** The accent and the second glow colour come from your wallpaper (Material You). To keep the app's own pink, turn off "Colour from wallpaper" in Settings; if you had turned it off before, it stays off.
- **Switches** run from the accent into the second colour when on, the knob is white and springs across, and the phone gives a light tick when you flip one.
- **Tab bar**: the floating tab bar is frosted glass that blurs whatever scrolls under it, and the selected tab is a soft tint of the accent instead of a solid white (or black) pill.

## v0.10.2 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Text and icons are readable again.** The previous version made screen backgrounds see-through to show the glow, and on those screens text and icons without their own colour, such as screen titles, list names and top-bar icons, fell back to black on the dark background. They use the theme's text colour again.
- **No more bright blocks in lists.** Every row drew its glow past its own edges, so the rows stacked their glow on top of each other and the top of a list showed a bright, hard-edged block of colour. Each row now draws only its own part of the glow, so the glow looks the same as on the rest of the screen.
- **Labels above the big number are no longer cut off.** The first and last letters of the small labels at the top of the main card (for example the label on the left and the sort order on the right) were clipped by the card's rounded corners, left over from when the card had a box.

## v0.10.1 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **The status bar is no longer black.** The app asked Android to paint the status bar (and the navigation bar) a solid colour, which your phone draws over the app. Both are now see-through, so the accent glow carries on behind the clock and icons, and the gesture bar sits over the app instead of a black strip.
- **The glow on every screen.** Screens, top bars, tab rows and the lock screen used to paint a plain background over the accent glow, so it only showed on some screens, or only behind the status bar. They now draw the same glow, lined up with the rest of the app, so it looks the same everywhere and nothing shows through when a list scrolls under a top bar.
- **A softer status bar over pictures.** The layer behind the clock is now slightly see-through (92%), so over a backdrop or artwork it reads as a soft shade rather than a solid band, while text that scrolls under it stays hidden.

## v0.10.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **The Pulse ring on the main screen.** Recents opens with your last call: its length inside a glowing ring (empty for a missed call), with who it was and when under it.
- **The status bar follows the theme.** The strip behind the clock and icons now shows the app's soft accent glow over its background instead of plain black (or white), and lists scroll softly under it instead of stopping at a hard edge.

## v0.9.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **Your phone's own font.** All text now uses your phone's system font (Roboto, or the font your phone maker uses) instead of the bundled Instrument Sans, so the app matches the rest of your phone. Numbers and code keep JetBrains Mono. The app is a little smaller because it no longer carries its own font.
- **A floating tab bar.** The tab bar at the bottom is now a rounded pill only as wide as its tabs, centred, slightly see-through with a soft shadow and no outline. The selected tab is a round white pill (black in light mode) with its name; the others show just their icon.
- **A smaller tab title.** Each tab's title is now 24-point semibold instead of the big bold heading, and sits right under "CallCtrl", so lists start higher on the screen.
- **Icons in small tiles.** Icons in lists and settings sit in small rounded grey tiles, and grey icons are drawn in the text colour so they're easier to see.

## v0.8.1 (2026-12-02)

Built and checked by CI only: not yet run on a phone when it was published.

### Fixed

- **"Colour from wallpaper" now reaches every control.** With the switch on, standard controls such as loading spinners, text cursors and selections, sliders and date or time pickers also take your wallpaper's colour instead of staying in CallCtrl's own colour.

## v0.8.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Colour from wallpaper.** A new switch in Settings, "Colour from wallpaper", lets CallCtrl use your wallpaper's colour (Material You) as its accent instead of its own, for the glow, switches, highlights and anything else in the accent colour. It's off by default; black, white and the rest of the look stay the same.

### Changed

- **No more boxes.** Lists, settings groups, cards and stat tiles no longer sit in grey boxes: everything is straight on the background, separated by spacing and thin lines, like AdCtrl.
- **The big card at the top is no longer a coloured box.** Its big number and text now sit straight on the background in white (black in light mode), with the accent kept for highlights.
- **A simpler header.** The top of each tab shows "CallCtrl" small and grey instead of the capitalised wordmark.
- **Main buttons are white pills** (black in light mode), like in the other Ctrl apps.

## v0.7.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **A new look: Pulse.** CallCtrl gets the calmer, more modern design that AdCtrl got first, replacing the violet "Signal" look. Dark mode is now pure black with deeper, borderless cards; light mode is a soft cool white. Dark or light still follows your phone.
- **A colour of its own.** CallCtrl's accent is now pink instead of violet, so each Ctrl app is easy to tell apart while they all share the same look.
- **A soft glow.** A faint pink glow sits behind the top of the screen.
- **The selected tab is a white pill** (black in light mode) in the tab bar, instead of a violet one.
- **Main buttons are white pills** (black in light mode) instead of violet rounded rectangles.
- **Rounder controls.** Switches, chips, small buttons and the profile picture are now fully round.
- **A new font.** Text uses Instrument Sans instead of Space Grotesk, and small labels use it too instead of a monospaced font, so the app reads more calmly.
- **Cards no longer have outlines**; they stand out from the background by their colour alone.

## v0.6.2 (2026-11-22)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

Built and checked by CI only: nothing here has been run on a phone yet.

### Fixed

- **Automatic call recording now also works for the first call after CallCtrl was closed.** When a call came in (or went out) while CallCtrl wasn't running, Android started it for the call, and the recorder decided whether to record before CallCtrl had read your settings. It then saw "Record calls automatically" as off and didn't record that call, without telling you. The recorder now reads your saved settings first; until it has decided (a few milliseconds), the call counts as not recorded, and your tap on Record always wins.
- **The recording player no longer leaks when a recording can't be opened.** If a damaged recording couldn't be prepared, the half-made player stayed in memory (and a second one was made on the retry). It is now released, and a recording is opened in the background instead of on the main thread, so opening a long FLAC or WAV recording no longer makes the screen stutter.
- **No screenshot of CallCtrl in the first moment after it starts.** With **Hide in screenshots** on and the app lock off, the first frames after a cold start could be drawn before CallCtrl had read that setting, so they weren't hidden from screenshots, screen recordings and the Recents preview. CallCtrl now stays hidden until your settings are read (a few milliseconds), then follows the setting as before. The call screen is not affected.
- **A short or declined call no longer stays in memory.** When the contact lookup for a call finished after the call had already ended, the call was kept until the phone app service stopped. It is now dropped.

### Changed

- **Less work during a call.** CallCtrl asked Android for the list of SIMs and recreated its five notification channels on every change during a call (HD voice, conference updates and so on). The SIMs are now asked once per call and the channels made once.

### Security

- **"Forgot PIN?" now asks for your phone's screen lock first.** Resetting CallCtrl's app lock (and deciding about your call recordings) now needs your phone's own PIN, pattern, password or a strong fingerprint, so someone who picks up your unlocked phone can't simply reset it. Cancelling the prompt changes nothing. If your phone has no screen lock, the reset works as before, after the confirmation.

## v0.6.1 (2026-11-22)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Removed

- **Debug flag on the Shizuku helper.** The small helper part that Shizuku starts for call recording no longer asks to be debuggable in test builds; it is now never debuggable (Android's default). Release builds already worked this way, so nothing else changes.
- **All logging in release builds.** The release build now also strips warning, error and other log lines (until now only debug, verbose and info lines were stripped), including any from libraries. CallCtrl itself writes no logs. Nothing else changes.

## v0.6.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **CallCtrl in French and German, following the phone's language.** When your phone is set to French, CallCtrl now shows in French (polite "vous"); set to German, it shows in German (informal "du"). Every screen is translated, including the call screen, call notifications, call screening, call recording, the app lock and the You page; the three standard decline messages are in French or German too. Product and format names (Shizuku, FLAC, Opus, JSON, CSV, Music/CallCtrl, ...) stay as they are. Android's per-app language setting (Settings > Apps > CallCtrl > Language) now lists English, Dutch, French and German, so you can also pick a language for CallCtrl alone. Not yet tried on a phone.

## v0.5.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Speed dial.** In **Settings > Calls > Speed dial** you give keys 2 to 9 a number each, from your contacts or typed in. On the keypad, long-press the key (with nothing else typed) to call it. Key 1 stays voicemail and key 0 stays +. A key without a number tells you where to set it.
- **Search in Recents.** The magnifier at the top of Recents searches your call history by name (also a contact's name), by number, and by your own notes and tags; typing `#work` looks at tags only. It searches the newest 1,000 calls, the same ones Recents shows.
- **Notes and tags on calls.** Tap a call in Recents, then tap one of its calls in the list to write a note (up to 500 characters) and tags (comma-separated). They show under that call, a small note icon marks the call in the list, and search finds them. Notes are kept in CallCtrl's private storage, encrypted like recordings (AES-256-GCM under the data key), and are removed when you delete the call or clear the history in CallCtrl. If the notes file can ever not be opened, it is left as it is and notes can't be changed until it opens again.
- **Export call history.** **Settings > Recents > Export call history** writes your whole call log to a CSV file where you choose: date, time, kind of call, number, name, duration, SIM, and your note and tags. The file is readable text and isn't encrypted. Cells that start like a spreadsheet formula get a leading apostrophe.
- **Call-back reminders.** In a call's details, **Remind me to call back** offers in 15 or 30 minutes, 1 or 3 hours, this evening (19:00) or tomorrow morning (09:00). The missed-call notification also gets **Remind me in 1 hour**. At that time a notification says who to call back, with **Call** and **Message**. Reminders still to come are listed under your profile picture > **Call-back reminders**; tap one to remove it. They are stored encrypted like notes. The alarms are inexact on purpose (that needs no special permission), so Android may show a reminder a few minutes late while the phone is resting.
- **Confirm before calling** (Settings > Calls, off by default). With it on, CallCtrl asks "Call …?" before any call you start in the app goes out: keypad, Recents, Contacts and speed dial. Emergency numbers are never held up. The **Call back** button on a missed-call or reminder notification then opens the keypad with the number filled in instead of calling at once.
- **Flip to silence** (Settings > Calls, off by default). While a call rings, turning the phone face down stops the ringing; the call keeps coming in and can still be answered. A phone that already lies face down when the call comes in doesn't silence it by itself. Uses the motion sensor only while a call is ringing.
- **Your own decline messages.** **Settings > Calls > Decline messages**: change, delete or add (up to 6) the texts that "Reply with a message" offers when a call comes in, or go back to the three standard ones.
- **Quiet mode on a schedule** (Settings > Calls > Quiet mode, off by default). Choose from when until when and on which days; in those hours incoming calls don't ring or vibrate. They still show on the screen and in Recents, and nothing is rejected. Your favourites (starred contacts) still ring unless you turn that off, and you can let everyone in your contacts through. Emergency numbers always ring. It works with call screening on or off, and only while CallCtrl is your default phone app (that is when Android asks it about each call).
- **CallCtrl in Dutch.** CallCtrl now follows your phone's language: with the phone set to Dutch (Nederlands, also Belgian Dutch) every screen and notification is in Dutch, including the three standard decline messages; any other language shows English as before. There is no language switch in the app: Android picks it (you can also set a language per app in Android's settings under Apps > CallCtrl > Language). Technical names such as SIM, Shizuku, FLAC and the app's name stay as they are.
- **Export and import settings.** **Settings > Settings file** saves the keypad, Recents and call switches, your speed dial, decline messages and quiet mode to a readable `.json` file, and imports them again after showing exactly what would change. The file never holds the app lock or its PIN, whether or whose calls are recorded, the copy to Music or "Delete after" (an import can never start recording, publish or delete recordings), screening rules, notes, reminders or call history. An import can turn **Hide in screenshots** and **Hide in recent apps** on but never off.

### Changed

- **"Forgot PIN?" also turns quiet mode off.** It already reset CallCtrl's own settings and call screening rules; quiet mode is one of those settings now. Your notes on calls and your reminders are kept, like your recordings.
- **One new permission: run at startup (`RECEIVE_BOOT_COMPLETED`).** Android forgets alarms when the phone restarts, so call-back reminders are set again at start-up (and after an update of CallCtrl). It is granted at install without a prompt and is not a network permission; CallCtrl still has no internet permission and the build still checks that.

### Project

- **Checksum list regenerated without the old entries.** `gradle/verification-metadata.xml` was regenerated on CI with the fixed workflow and committed exactly as printed (its SHA-256 matches the log). It now lists only the 382 components the build downloads today; the leftovers from earlier library and build-tool versions are gone.
- **The checksum list no longer collects old entries.** The hand-started workflow that regenerates `gradle/verification-metadata.xml` used to add the new checksums to the existing file, so entries for library versions that are no longer used stayed in it. It now clears the old entries first and writes only what the build uses, and prints the file's SHA-256 so the copy that gets committed can be checked against the log. Nothing in the app changes.
## v0.4.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published. It is the first release built with the new build tools (Android Gradle Plugin 9, stricter code shrinking), so update over your installed version and check that your data and settings are still there.

**This encrypts long call recordings that were left as normal files until now. An older version of CallCtrl cannot read them afterwards (details below).** Built and checked by CI only: nothing here had been run on a phone when it was pushed.

### Security

- **Long call recordings are now encrypted too.** Until now a finished recording above 32 MB (roughly 10 to 15 minutes of FLAC, about 3 minutes of stereo WAV) stayed a normal audio file in CallCtrl's storage, because encrypting it needed the whole file in memory at once. Such recordings are now encrypted in pieces of 1 MB, so neither encrypting nor opening one ever holds more than a piece in memory. Same key and cipher as before (AES-256-GCM under the key in `data.key`, which is locked by a key in the phone's secure hardware). Recordings up to 32 MB are encrypted exactly as in 0.3.0, and recordings that are already encrypted are never rewritten.
- **How the pieces are protected.** The file starts with a marker (`CALLCTRL-REST2`), the piece size, the length of the recording and a random file number. Every piece is encrypted on its own with its own random starting value, and is tied to that header, to its position in the file and to whether it is the last piece. So pieces that were swapped, repeated, left out, cut off, added or taken from another recording, and any change to the header or to a single bit, are noticed and the recording is refused instead of played wrong.
- **Long recordings you already have are encrypted the same careful way as short ones**, one at a time, in the background, only when no call is going on, the next time CallCtrl starts or you open Recents or Recordings. The encrypted copy is first written next to the original and synced to storage, then read back, decrypted and compared byte for byte with the original, and only then put in its place in one step. If anything fails or the app is stopped halfway, the original stays as it is and still plays. Three things are specific to long recordings: it needs free space for a second copy of the recording while it works (if there isn't enough, plus 50 MB to spare, the recording simply stays a normal file for now); it stops at once when a call starts and tries again later; and a recording whose encryption failed for another reason is not tried again until the next time CallCtrl starts, so it doesn't rewrite hundreds of megabytes over and over.
- **Playing, sharing and "Save a copy to Music" still give a normal audio file.** For a long encrypted recording, playing and sharing first decrypt it into a temporary copy in CallCtrl's cache (removed as before: the playing copy when you close the recording, when the app locks and at the next start; a shared copy after an hour). The copy only gets the recording's name once every piece checked out. "Save a copy" decrypts while it copies; if a piece is damaged the copy is thrown away and you get "couldn't save".
- **What you may notice:** opening a long recording to play or share it now takes a moment (the whole file is decrypted first; before, long recordings were normal files and opened at once), and it needs as much free space as the recording is big. If there isn't room, you get the existing "can't open" message and the recording itself is untouched.
- **If the key is lost**, long encrypted recordings behave like the short ones: they are kept as they are, counted in the "encrypted recordings can't be opened" notice with **Try again**, and never removed by "Delete after".
- **An older CallCtrl can't play them.** CallCtrl 0.3.0 and older see a long encrypted recording as a normal audio file that won't play, and sharing it gives an unreadable file. Before going back to an older version, use "Save a copy to Music/CallCtrl" (or Share) on the recordings you want to keep.

### Faster

- **Typing on the keypad no longer waits for your contacts.** On every digit, the app walked through every contact on the main thread, twice: once for the suggestions and once to see whose number it is (comparing phone numbers properly is slow). Both now happen in the background. What you may notice: the suggestions, the contact's name under the number and the "Add to contacts / Message" row update a moment after the digit appears instead of in the same instant. The name under the number is only ever shown for exactly the digits on screen; the "Add to contacts" row keeps its last state for that moment so it doesn't blink with every digit. Which suggestions you get is unchanged.
- **Recents with call recordings is lighter.** To show which calls have a recording, every call was compared with every recording, starting with the slow phone-number comparison. The time of the call is now checked first, which rules out nearly every pair with two simple comparisons. The result is the same.
- **Searching contacts prepares the search text once per letter**, not again for every contact. Same results.
- **Scrolling the Contacts tab reuses rows better.** Rows and letter headings are marked as different kinds of list item, so each is reused only for its own kind. Nothing looks different.

### Changed

- **Newer build tools and libraries; nothing changes in how CallCtrl looks or works.** CallCtrl is now built with the current stable toolchain: Android Gradle Plugin 8.11.1 → 9.5.1, Gradle 8.14.3 → 9.9.2, Kotlin 2.2.0 → 2.4.21 (with its Compose and serialization compiler plugins) and Compose BOM 2025.07.00 → 2026.09.00 (Compose 1.12.1, Material 3 1.4.0). The libraries move to the versions the newest Ctrl apps use: activity-compose 1.10.1 → 1.13.0, core-ktx 1.16.0 → 1.18.0, lifecycle 2.9.1 → 2.10.0, navigation-compose 2.9.1 → 2.9.8, datastore-preferences 1.1.7 → 1.3.0, kotlinx-serialization-json 1.9.0 → 1.13.0 and kotlinx-coroutines-android 1.10.2 → 1.11.0. The Shizuku library (13.1.5) is unchanged. No library was added, and the app is still Google-free (CI checks it).
- **Compiled against the Android 17 SDK.** Compose 1.12 needs `compileSdk` 37, so that goes from 36 to 37. The Android versions CallCtrl runs on and targets are unchanged (`minSdk` 35, `targetSdk` 36), so Android treats the app exactly as before.
- **The app is shrunk by a newer R8.** Android Gradle Plugin 9 compiles Kotlin itself (the separate Kotlin Android plugin is gone from the build files) and brings the R8 version that understands Kotlin 2.4. The release APK is about 4.0% larger (3.46 MB → 3.60 MB). The newer R8 shrinks more strictly than the old one, so the release build needs a check on a phone before the next version is published. CallCtrl's own keep rules are unchanged, including the one for the call-recording capture service that Shizuku starts by name.
- The checksums Gradle verifies every download against (`gradle/verification-metadata.xml`) were regenerated on CI for the new versions. Built and checked by CI only; not yet run on a phone.

### Project

- A unit test (`ChunkedSealedFileTest`, 16 tests) covers the new format: several pieces, lengths that are an exact number of pieces, an empty file, every single flipped bit, a file cut off at every possible length, extra data at the end, pieces swapped, repeated, dropped or taken from another file (with and without the header changed to match), wrong keys, bad headers, that already encrypted files are never rewritten, and that encrypting which is stopped or fails at any point leaves the normal file and no temporary file. These tests, and the existing `SealedFileTest`, were run on a computer and pass; CI builds the app but doesn't run unit tests, and none of this has run on a phone.
- **The signing key is no longer available to the build.** Until now the release key and its passwords were present in the same GitHub Actions job that runs Gradle, so any build plugin or library could in principle have read them. The build job now has no secrets at all and produces an unsigned APK. A separate job, which checks out no code and runs no Gradle, signs it with `apksigner`, and then refuses to hand it on unless it is signed by exactly the certificate published in SECURITY.md and README.md and its contents are identical to what the build job made. Same key and same signature scheme (v2) as before, so updates will install as usual. This changes how CallCtrl is built and signed, not the app itself. Seen working on CI for builds that don't publish; the publishing step runs with it for the first time at the next release.
- **The build checks that the published fingerprint and the enforced one are the same.** If `build.yml`, SECURITY.md and README.md ever disagree about the signing certificate, the build fails.
- **Builds no longer use a saved Gradle cache, and the Gradle plugin portal is no longer a plugin source.** Other Ctrl apps had builds fail with "Dependency verification failed ... from repository Gradle Central Plugin Repository", and keep failing until the caches were deleted by hand. The cause (found on DateCtrl): when Maven Central can't be reached for a moment, Gradle takes the Kotlin plugin "marker" file from the Gradle plugin portal instead, the portal serves a different file under the same name, verification rightly refuses it, and the failed run then saved that state as the cache for every later run. Now every build and the code scan start from a clean Gradle home, and `settings.gradle.kts` lists only Maven Central and Google's Maven for plugins. Dependency verification itself is unchanged and as strict as before. Builds take a minute or two longer.

## v0.3.0 (2026-11-20)

**This release encrypts some of what the app stores on the phone. An older version cannot read it afterwards, so export or back up anything you need before you update (details below).** Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Security

- **Finished call recordings are now encrypted in CallCtrl's storage.** A recording is still written as a normal audio file while the call lasts; the recorder itself is unchanged. Afterwards, in the background and only when no call is going on, CallCtrl replaces the audio file with an encrypted copy (AES-256-GCM). The key is 32 random bytes kept in `data.key` in CallCtrl's private files, itself encrypted by a key in the phone's secure hardware (Android Keystore, StrongBox when the phone has it) that can't be copied off the phone. No PIN or fingerprint is needed for it, and it is separate from the app lock. What this protects: the audio in files copied off the phone (a storage dump, a backup tool with root). What it does not protect: someone who can use the unlocked phone or the running app; the app lock is still what keeps people out of the app.
- **Recordings you already have are encrypted too**, one at a time, the next time CallCtrl starts or you open Recents or Recordings. Each file is first written out encrypted next to the original, read back, decrypted and compared byte for byte with the original, and only then put in its place in one step. If anything fails, or the app is stopped halfway, the original recording stays as it is and CallCtrl tries again later. No recording is ever without a readable copy.
- **Playing, sharing and "Save a copy to Music" work as before and still give a normal audio file.** To play an encrypted recording, CallCtrl decrypts it into a temporary file in its cache, which is removed when you close the recording, when the app locks and when it next starts. Sharing an encrypted recording hands the other app a decrypted copy from the cache with the same file name; that copy is removed after an hour. Opening a long encrypted recording can take a moment before Play responds.
- **Deliberately not encrypted, and why:**
  - *Recordings larger than 32 MB* (roughly 10 to 15 minutes of FLAC, about 3 minutes of stereo WAV, hours of Opus or AAC): encrypting and opening a file needs all of it in memory at once, and CallCtrl must never run out of memory around a call. These stay normal audio files, as before.
  - *The small notes file next to each recording* (number, name, times, format): the list, "Delete after" and the recorder read and write it, also during calls, and nothing there may wait for the key.
  - *The file names* (date, direction and name or number, like `20261113-142501_in_Anna.flac`): they are the names your shared and saved copies get.
  - *Your call screening rules* (`screening.json`): they are read the moment a call comes in, and screening must never wait for a key.
  - *Settings.* Your call history and contacts are the phone's own and were never CallCtrl's files.
- **If the key is ever lost** (for example the phone's secure key storage was reset, or CallCtrl's files were copied to another phone), encrypted recordings can't be opened. CallCtrl then keeps them exactly as they are, shows "encrypted recordings can't be opened" with a **Try again** button at the top of the Recordings screen, does not let "Delete after" remove them, never makes a new key over the old one, and keeps recording new calls (those stay normal files). You can still delete such recordings yourself.
- **An older CallCtrl can't play encrypted recordings.** If you go back to 0.2.1 or older, encrypted recordings show in the list but won't play, and sharing them gives an unreadable file. Before downgrading, use "Save a copy to Music/CallCtrl" (or Share) on the recordings you want to keep.

### Project

- A unit test (`SealedFileTest`) covers the encrypted file format, the step that replaces a normal file with an encrypted one, and the key rules. CI builds the app but doesn't run unit tests.

## v0.2.1 (2026-11-20)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Faster

- **Searching contacts no longer stutters with a big address book.** For every contact, on every letter you typed, the app rebuilt the small text pattern it uses to ignore accents ("é" finds "e"). It is now built once and reused. The same goes for the pattern that works out the initials shown for contacts without a picture, which ran for every such row while scrolling. Search results and initials are exactly the same as before.
- **Keypad suggestions do less work per digit.** The keypad spelling of each name (Anna = 2662) is joined into one string when contacts load, instead of again for every contact on every digit you type. The suggestions are the same.
- **The Contacts tab doesn't regroup the list while you use it.** Favourites and the A-Z sections were worked out again every time the list was laid out; now only when the contacts or the search text change.
- **Grouping call history is lighter.** To decide whether two calls belong in one group, the calendar day of every call was worked out twice; now once. The groups are the same.

### Privacy

- **The app is hidden from screenshots from its very first frame when it opens locked.** The "not in screenshots or screen recordings" protection was switched on a moment after the first frame was drawn, so the very first frame of the lock screen was not covered. It is now set before anything is drawn when the app lock is on (and when "Hide in screenshots" is already known to be on). Nothing changes while the app is open.

### Not changed

- CallCtrl has no home-screen widgets and no Quick Settings tiles, so there was nothing to remove.
- Call handling, call screening and the call recorder are untouched.

## Project updates (2026-11-19)

### Project

- **The weekly code scan no longer fails at random.** CodeQL has to watch the app being compiled, but its build could take the compiled code from Gradle's build cache instead, and then the scan stopped with "CodeQL detected code written in Java/Kotlin but this run didn't build any of it" (and GitHub mailed a failed run). The scan's build now runs with `--no-build-cache`, so the code is always compiled. No app changes, so no new version.

## v0.2.0 (2026-11-13)

Call screening: decide which calls ring, which ring silently and which are turned away, with your own rules. And a call recorder that works through Shizuku, in lossless quality. Still fully offline.

### New

- **Call screening** (Settings > Phone app > Call screening, off until you turn it on). Before a call rings, CallCtrl checks it against your rules and rejects it, lets it ring silently, or lets it through. It works while CallCtrl is your default phone app.
- **Rules by number:** "starts with" (for example +44 or 0900), one exact number, or a simple pattern where ? is one digit and * any number of digits (for example +32 4?? 12 *). Spaces and dashes don't matter, and +32 and 0 forms of the same number both match.
- **Rules for who is calling:** callers who aren't in your contacts, and hidden or private numbers.
- **Three actions:** Reject declines the call without ringing; Silence lets it ring without sound or vibration, so it ends up as a missed call; Allow always lets it through. When several rules match, Allow wins, then Reject, then Silence, so you can make exceptions (for example: silence everyone who isn't a contact, but allow your doctor's number).
- **Your callers list:** numbers you always want rejected or silenced, even when they're saved in your contacts.
- **Contacts always ring** (on by default): calls from your contacts skip the rules.
- **Rejected calls in Recents:** they're kept in your call history as blocked calls (you can turn this off), and an optional quiet notification tells you a call was rejected, without sound or a banner.
- **Emergency numbers are never screened**, whatever your rules say.
- **Import and export:** save every rule, your callers list and your blocked numbers as a JSON file, or as a CSV file (one line per rule or number) for a spreadsheet or another app, and import them again on another phone. Importing adds to what you have and checks every line; a plain list of numbers is imported as numbers to block.
- **Blocked numbers stay shared:** the blocked list is still your phone's own list, so numbers you block in CallCtrl are blocked in your messaging app too, and the other way round. Android blocks them before your screening rules are checked.
- **Call recording** (Settings > Phone app > Call recording, off until you turn it on). Android doesn't let normal apps record calls, so CallCtrl does it through [Shizuku](https://shizuku.rikka.app/), a free app you start with Wireless debugging (no root). The settings page shows where Shizuku stands (not installed, not running and how to start it, waiting for your OK, or ready) and asks Shizuku's permission for you.
- **What gets recorded:** Off, Ask each call (a Record button on the call screen), Always, Only numbers not in your contacts, or Only the contacts you pick. Recording starts when the call is answered, never while it rings, and stops when the call ends or goes on hold (you can keep it recording on hold). A second call or a conference gets its own file.
- **On the call screen:** a red bar with the recording time; tap it to stop. In every mode but Off there's a Record button to start one yourself.
- **Best quality your phone gives:** CallCtrl tries 48 kHz down to 8 kHz, stereo then mono, 32-bit float then 16-bit, and uses the best one your phone accepts for call audio (both sides of the call). When the two channels hold the same sound it saves mono, half the size and nothing lost. If your phone won't share the call audio as one stream, CallCtrl records the other person and you separately and mixes them, and tells you if only one side could be captured. It never falls back to the microphone.
- **File types:** FLAC (lossless, the default), WAV (lossless, uncompressed), or the smaller Opus (OGG) and AAC (M4A). Each recording shows its real sample rate, channels and what was captured.
- **Recordings screen** (from Settings > Call recording): play with a seek bar, share, save a copy to Music/CallCtrl, delete. Recordings also show on their call in Recents, with a small mark on the call.
- **Private by default:** recordings stay in CallCtrl's own storage, left out of every backup, behind the app lock. Optional: save a copy of each new recording to Music/CallCtrl, and delete recordings automatically after 7, 30, 90 or 365 days.
- **A short legal note** the first time you turn recording on: in Belgium you may record calls you take part in, but using or sharing them is restricted; tell the other person.
- **When something goes wrong:** if Shizuku stops during a call, or the phone runs out of space, the recording stops cleanly, what was recorded is kept, and a notification says why.

### Changed

- **"Forgot PIN?"** now also resets the call screening rules, along with CallCtrl's other settings. Your call history, contacts and blocked numbers are still not deleted. If you have call recordings, it asks whether to delete them or keep them.
- **New permission, for Shizuku only:** CallCtrl now lists Shizuku's own "moe.shizuku.manager.permission.API_V23", which is how the Shizuku app shows CallCtrl among its authorised apps. It grants nothing by itself, and it isn't a network permission.

## v0.1.5 (2026-11-12)

### Fixed

- **The caller's name is readable in the dark theme.** On the call screen the name (or number) under the picture, the name above the in-call keypad, the second caller's name and the quick-reply and audio lists were drawn in black, so on the dark background you could hardly see them. Text now takes its colour from the theme everywhere in the app: light on the dark background, dark on the light one, and it changes with your phone's dark mode.

### Changed

- **Slightly smaller download.** The bundled JetBrains Mono font (numbers, readouts and labels) no longer carries the Cyrillic, Vietnamese and maths-alphabet letters CallCtrl never shows itself, which takes about 0.1 MB off the download and 0.2 MB off the installed app. Everything looks the same; if a name or a log line shown in that font uses one of those scripts, those letters are now drawn with your phone's own font.

## v0.1.4 (2026-11-05)

CallCtrl now needs Android 15 or newer.

### Changed

- **Needs Android 15 or newer.** Android 13 no longer gets security updates and Android 14's end early 2027, so CallCtrl now supports Android 15, 16 and 17 only. On older phones the version you have keeps working, but it won't get updates.

## v0.1.3 (2026-11-05)

Confirmations are readable by accessibility apps again.

### Fixed

- "Can't be undone" confirmations (such as clearing call history) can be read again by apps that use accessibility, such as password managers and automation apps. 0.1.2 hid them from those apps; now only the lock screen, the PIN screens and "Forgot PIN?" are hidden from them. Other apps' floating windows are still kept off these confirmations, and screen readers such as TalkBack keep working everywhere.

## v0.1.2 (2026-11-05)

More protection for the PIN screen and confirmations, and a way to check that a download really comes from this repo. CallCtrl still has no internet permission, and calls work exactly as before.

### Security

- **No floating windows over the PIN screen:** while the lock screen, a PIN screen, "Forgot PIN?" or a delete confirmation is open, other apps' floating windows (chat heads, overlays) are hidden, so they can't cover or imitate it. They come back as soon as it closes, keep working everywhere else in CallCtrl and are never hidden over the call screen. This uses Android's "hide overlay windows" permission, which is granted at install without a prompt. It isn't a network permission: CallCtrl stays offline.
- **PIN screens hidden from accessibility misuse (Android 14+):** the lock screen and PIN screens are hidden from apps that use accessibility access to read the screen. Real accessibility tools such as TalkBack keep working.
- **Stricter about other apps' requests (Android 16+):** CallCtrl now only accepts requests from other apps that match what it declares: the launcher, `tel:` links, "dial" and "show call log" requests, the call button, and Android's call and missed-call services.
- **Every library checked:** the build now refuses any library or build plugin whose SHA-256 doesn't match the one recorded in the repo.

### Project

- **Check a download:** this is the first release with GitHub build provenance. The release notes end with the APK's SHA-256, and `gh attestation verify CallCtrl-v0.1.2.apk -R VoidedKN0X/CallCtrl` proves the APK was built by this repo's workflow from the tagged commit. The README explains both, next to the signing-certificate fingerprint, and lists the new permission.

## Project updates (2026-11-05)

No app changes in this push, so no new version.

### Project

- **Proof of where each APK comes from:** from the next release on, the build workflow attests every APK with GitHub's build provenance (signed through Sigstore), and the release notes end with the APK's SHA-256. `gh attestation verify CallCtrl-vX.Y.Z.apk -R VoidedKN0X/CallCtrl` then proves an APK was built by this repo's workflow from the tagged commit.
- **Workflow audit:** a new zizmor workflow checks the GitHub Actions workflows for security problems whenever they change. zizmor itself is installed pinned to one version with its SHA-256.
- **Least privilege in CI:** every workflow now starts with no permissions, and each job asks only for what it needs. Only the release job can write, and it alone gets the permissions to sign the build provenance.
- **CodeQL:** a new workflow scans the app's code for security problems every week and when the app changes. Results go to the repo's Security tab; it never blocks a release.
- **Dependency verification:** a new workflow writes `gradle/verification-metadata.xml`, the SHA-256 of every library and Gradle plugin the build downloads, so the build can refuse anything that doesn't match. CLAUDE.md explains how to update it when a dependency changes.

## v0.1.1 (2026-11-05)

A privacy and security check-up: two permissions fewer, and no calling out from the lock screen.

### Security

- **Call back needs an unlocked phone**: tapping **Call back** on a missed-call notification on the phone's lock screen placed the call straight away, without unlocking. It now asks you to unlock the phone first, like **Message** already did. When the phone is unlocked it calls back right away as before.

### Privacy

- **Two permissions fewer**: CallCtrl no longer has the "change your audio settings" and "control vibration" permissions. Switching between speaker and earpiece and muting go through Android's call service, and keypad vibration through the system, so neither was ever used. Everything works as before.
- **Fewer log messages**: release builds now strip debug and info log messages from the libraries CallCtrl uses as well (CallCtrl itself writes nothing to the system log).

### Project

- README: the permissions table names every permission the app has, the Privacy section says CallCtrl is Google-free with no network destinations at all, the App lock section covers **Call back** on the lock screen, and the Ctrl series list shows all 28 apps.
- The build now also checks that the Gradle wrapper is an official Gradle release and that the APK is signed with CallCtrl's release key before it's published. `.gitignore` also keeps `google-services.json` out of the repo.

## v0.1.0 (2026-11-05)

The first release of CallCtrl: a private, offline phone app in the Ctrl series, made to replace your phone's dialer and call screen on any Android 13+ phone.

### New

- **Becomes your phone app** in one tap the first time you open it (or later in Settings), then asks for the call, call history, contacts and notification permissions it needs. You can also use the keypad without making it your phone app.
- **Incoming call screen**, also over the lock screen: Answer, Decline, and Reply with a message (three ready-made texts or your own). When you're using the phone, an incoming call shows as a banner with Answer and Decline. Your phone keeps playing the ringtone, including each contact's own ringtone.
- **During a call:** caller name, photo and number label, call timer, mute, keypad tones, speaker, headset and Bluetooth (with a choice of output when Bluetooth is connected), hold and resume, add a call, swap between two calls and merge them into a conference.
- **Call waiting:** a second incoming call shows on the call screen with Answer and Decline; answering puts the first call on hold.
- **Choose a SIM** for each call when you have two and no default, and see which SIM a call is on.
- **Screen off at your ear** during calls on the earpiece, and a call notification with Hang up while you use other apps; a bar in CallCtrl leads back to the call.
- **Keypad** with letters, tones and vibration; contact suggestions as you type, by number or by name on the keypad letters; Add to contacts and Message for new numbers; long-press 0 for +, long-press 1 for voicemail; tapping call with nothing typed brings back your last number.
- **Recents:** your call history with calls in a row grouped, missed calls in red, an All / Missed filter, call back with one tap, and Clear call history. Opening Recents marks missed calls as seen.
- **Call details:** call, message, open in contacts or add to contacts, copy the number, block or unblock, delete, and every call in the group with time and duration.
- **Contacts tab** with every contact that has a number, favourites on top, search, and a choice of number for contacts with more than one; long-press opens the contact in your contacts app.
- **Missed call notifications** with Call back and Message; on the lock screen they show the caller only when your phone allows private notification content.
- **Blocked numbers** in Settings: add and remove numbers; your phone blocks their calls and texts for every app.
- **Works with other apps:** phone number links and call buttons in other apps open the keypad with the number filled in.
- **App lock** with its own PIN (at least 6 digits) and optional fingerprint unlock; calls can always be answered without it. **Hide in screenshots** and **Hide in recent apps**, both off by default.
- **Ctrl / Signal look** in dark and light, following your phone's theme, with layouts for phones, tablets and foldables.
