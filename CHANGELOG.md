# Changelog

All notable changes to BooxUltimatum. Newest first. The project follows [Semantic Versioning](https://semver.org) loosely while it is below 1.0: minor versions add features, and anything may still change between them. Dates are in the tablet's time zone (UTC+7).

## [Unreleased]

### Changed

- **Illustrated guides.** The README now points to separate setup, home, sleep, battery, drawing, system, access and privacy guides. The website shows the same tasks with new screenshots from a Note Air6 C running BooxUltimatum 0.14.0 and Nib 0.6.2.

## [0.14.0] (2026-12-27)

BooxUltimatum adds custom home pages and compact widgets. Continue reading follows the last local book you opened in NeoReader. Continue writing reopens your last notebook in Boox Notes. Nib is unchanged.

### Added

- **Pages on the home screen.** Start with Reading, Study, Work and Drawing. Each page has its own apps, folders, widgets and grid. Add a page, choose its name and icon, change its position or hide it. An upgrade keeps the previous layout under Home and copies its pins to Reading.
- **Continue reading.** New and empty widgets follow the last local book with saved progress in NeoReader. Tap the title or cover to resume. Tap the page number to switch between Last opened and One book. Existing pins keep their document and marker.
- **Show cover in Continue reading.** Each widget can show a local thumbnail beside the title and page, even with a manual marker. Some tablets need Shizuku to read NeoReader’s cached cover. If the image is unavailable, the title and progress use the full width.
- **Automatic progress for a pinned book.** BooxUltimatum checks the page NeoReader saved for the chosen local file when you return home. If it finds no clear match, the manual marker stays available. You can choose Manual at any time.
- **Continue writing.** Add this widget to follow the last notebook you opened in Boox Notes. Tap its name or preview to resume. The widget shows the saved page when available. Hide the name and preview separately. A locked or unavailable notebook leaves a shortcut to Boox Notes.
- **More built-in widgets.** Boox tablets now have 20 choices. To-do, Sketchpad, Focus timer, Countdown, Daily habit, Counter, File shortcut, This week, Free space and Recent apps each fit on a page. Recent apps needs usage access. Restore removed widgets with personal content from the same page’s widget list.
- **Choose apps** lets you pin multiple apps to the current page without leaving the list.

### Changed

- **Smaller widgets and more room for apps.** Arrange home offers one third, half or full width, with shorter and taller sizes. A narrow shelf can widen a widget without changing your choice. In landscape, each page can put its widgets above or beside the apps. Automatic chooses according to the space and contents.
- **Battery, Agenda and Note.** Battery estimates the time left when the log has enough readings. Agenda loads calendar entries off the main thread. Notes have independent text.

### Fixed

- **Status information stays visible.** With the system status bar hidden, home keeps the time, Wi-Fi, Bluetooth and battery percentage in its own header. Airplane mode and Do not disturb appear while on.

### Research

- **Boox Notes 46313 on a Note Air6 C with firmware 4.3.1** supplied a notebook preview and zero-based page position. Reopening an older notebook without editing it changed the widget. Tapping the preview resumed the saved page. Locked folders were checked in unit tests only.
- **NeoReader covers on the same tablet** matched a temporary EPUB and PDF in both orientations. The pinned EPUB kept its cover with a manual marker. Shizuku was available during the check.
- **Last opened on a Note Air6 C with firmware 4.3.1** followed a change from an EPUB to a PDF without a page turn. Both books reopened at their saved positions. Removing the most recent book from Boox Library brought back the previous one.
- **NeoReader 39264 on a Note Air6 C with firmware 4.3.1** reported one-based page pairs for a temporary PDF and EPUB. Going home caused NeoReader to save the new position. The signed launcher read the new position in both formats using the selected file’s path and size. Switching to Manual and back retained both positions.
- **Note Air6 C on firmware 4.3.1.** A signed update retained the old home and its 18 pins. A sketch made with touch swipes kept its proportions over rotation. Continue reading reopened a temporary text document with Android’s viewer and kept a manual marker. Restoring a removed counter kept its value, and the status indicators stayed visible in both system bar modes. Physical pen latency was not tested.

## [0.13.0] (2026-12-27)

BooxUltimatum compares battery drain over two periods and shows the capacities Android reports. These readings use the existing log and battery broadcast without extra permissions or wakeups.

### Added

- **Compare battery drain in Battery › History.** Compare the last 24 hours, 3 days, 7 days or 30 days with the period just before it. Each column shows the recorded time and estimated percentage of a full charge used per hour, separately for use and sleep. Sleep includes time the display stayed on. Charging and gaps are left out. Under an hour of readings shows a dash. *Copy figures* leaves out dates, app names, notes and tablet identifiers.
- **Two capacity readings in Battery › Health.** See full charge and design capacity when Android supplies them. Time to full uses the reported full capacity when available. Full charge can exceed design capacity, so these figures alone do not establish wear. Both new features are in English, Simplified Chinese and Vietnamese.
- **A table of tablets and what works on them.** `DEVICES.md` and a new section of the website, *Which tablets it runs on*, show 25 features across eight columns: the maintainer's Note Air6 C, six Boox tablets whose owners reported on GitHub (Note Air4 C, Go 10.3, Go 10.3 Gen II Lumi, Note Air 2 Plus, NoteX3 Pro and Tab Mini C), and tablets that aren't Boox. Each cell says whether the maintainer checked the feature, an owner reported it working, it is partly checked, not yet seen working, doesn't work or isn't offered there, with a note and the issue it came from. Both are built from `knowledge/devices.json` by `tools/dev/device_matrix.py`, and a test on every push fails when either drifts from the data.

### Changed

- **The website follows 0.13.0 and Nib 0.6.2.** Its status line, readings and *Get it* section named 0.10 and retold every release since. They now name the current releases and leave the history to this changelog. The access scale says what the fifth `adb` grant adds on Android 16, and that Shizuku opens the apps Boox froze. The battery section lists the alerts and the two safeguards, and its findings use the log's 28-day standby figure and the four nights the display stayed on.
- **The technical guide's battery findings** add the 28-day standby figure, the display that stayed on four times, and the processor that stays awake after Android restarts by itself. It no longer says the first overnight run is still to do.

### Fixed

- **A measured capacity of 3700 mAh is shown.** Health used to confuse this reading with its fallback for an empty log.
- **Display checks reject incomplete replies.** An empty pen state can no longer pass as a stopped pen. A failed connection clears the previous pressure reading.
- **Repository checks and release links.** The language checks close their input files. The site and installation guide now agree about the current apps and the firmware on the maintainer’s tablet.
- **The firmware number on the Device page and in reports.** The overview's subtitle lost the firmware number when the maintainer's tablet moved to 4.3.1, because its parser still expected a two-part version; it now accepts three. A tablet whose build id has no firmware line, such as a Tab Mini C on 4.2, now falls back to Boox's vendor fingerprint. Both paths are one `Firmware.from` in `kit:core`, tested against the real build strings.
- **Instant ink on a Note Air 2 Plus and a Go 10.3 Gen II Lumi.** The README and the website still said it had no effect there and that the reports were open. Their owner reported it working after 0.5, and issues #1 and #2 were closed on 2026-10-01; 0.7.1 had made the website match the README, which was the one out of date. The technical guide already said so.
- **Smaller drifts.** The README offered `Nib-0.4.2.apk` where the release is `Nib-0.6.2.apk`, and its layout table stopped the design docs at `11`. The technical guide called Over Transparent "T1 with one consent", where its one permission is asked for on the tablet (T0, as 0.12.0 corrected in `docs/06`), still tagged live updates *New*, and said one sentence twice. `CONTRIBUTING.md` said the Vietnamese translation was on the way.

### Research

- **The pen’s coordinates in all four orientations.** On 4.3.1 the two additional coordinate queries returned display and screen coordinates together and mapped the screen back to the sensor. All 24 tested pairs round-tripped. Notes 46313 still maps samples before filtering moves.
- **On the Note Air6 C with firmware 4.3.1**, the two signed updates installed in place. History showed all four windows and kept the 30-day choice over rotation. Health matched Android’s broadcast in both orientations. Nib’s Lab restored the original fountain settings on exit after rotation. Failure paths were checked with unit tests. No physical strokes were tested in this pass.
- **The display client on firmware 4.3.1.** All 42 named display codes used by the kit match 4.3. The pen reader, event listener and pen engine match byte for byte. The framework changed how it maps partial refreshes. The pressure maximum is 4095, with 4096 levels including zero. See [the comparison and local checker](docs/09-ink.md#checking-a-firmware-update).
- **What is inside Boox's pen engine, and what it says about Nib's ink.** The engine is ten pens over one stroke pipeline, from a point producer and a smoothing filter through a spline, a brush and a brush applier to a convex hull and a polygon merger, with a width calculator beside it. Its two fountain pens are different laws: the older one averages the last six points' pressure, while the one Boox Notes draws with applies each point's own pressure, so Nib's measured width laws already match it. What is left to check is the rest of the pipeline, starting with how the engine places and joins points between pen samples. The structure is set out in `docs/09-ink.md` › *Inside the pen library*. Its smoothing filter is rebuilt as `PenSmoothing` in `nib-engine`, with tests and the pen-up tail; nothing calls it yet.
- **A Tab Mini C on firmware 4.2 runs the suite, and the display's direct route works there.** Its owner reported it in [issue #7](https://github.com/huuunleashed/BooxUltimatum/issues/7), on 0.12.0 and Nib 0.6.1, with the app's own logcat: the sleep screen was applied and seen through a real sleep, Nib's preview followed a real pen and the stroke landed after the pause, and Instant ink previewed in Sketchbook, all without Shizuku. The display's pen-configuration call (`SET_REGION_PEN_CONFIG`, 1049090) is refused with a `SecurityException` on that firmware, which the app logs once and skips, so the eraser end and the side button keep the firmware's default. `Build.DISPLAY` carries no `_x.y-rel` line there; the firmware line is in `ro.vendor.build.onyxfp` (`..._4.2-rel_0603...`). Boox's *Freeze new apps* froze both apps right after install, and they started once its switch was turned off. Nothing else was checked: updates while asleep, Over Transparent, the power-off screen, Shizuku, the tablet font, the status bar, the Google Fonts browser, and Nib's save and export were not tried.
- **The maintainer's tablet moved to firmware 4.3.1, and the interfaces the suite relies on still answer there.** The Note Air6 C updated from 4.3 (`rel_0817`) to 4.3.1 (`rel_10162`, built 16 October 2026, still Android 16). Read-only probes afterwards: the display's pen-state and pressure getters reply as before. The daydream, the hidden App Freeze page and the 22 Onyx packages are unchanged, and wireless debugging is still absent. The `adb` grants and Shizuku's permission survived the update, and the hub's accessibility service and alarms came back after the restart. The original feature checks used 4.3. The sleep screen and physical pen strokes still need a fresh check on 4.3.1.

## [Nib 0.6.2] (2026-12-27)

Nib takes more care with the pen preview settings shared by drawing apps.

### Fixed

- **A preview leaves shared settings alone if Nib cannot save their original values.** A missing, empty, truncated or invalid parameter list skips the override. Nib keeps the original settings for a later session or launch when the display refuses to restore them. A refused first change leaves nothing to undo. An incomplete saved list is never applied.

## [Nib 0.6.1] (2026-11-01)

Nib's preview now draws a light stroke as light as the finished ink, instead of solid black under the nib.

### Fixed

- **A light stroke now previews as light as it draws.** The display never blends a preview colour: Boox's own note app sends an opaque colour for every style and gets the marker's 50 % by compositing its own segments before they leave the app. Nib therefore sends the colour its ink will leave — a 45 % dab previews as that grey, a half-opaque pen as `#808080` — instead of solid black, and the marker keeps its own half alpha rather than being lightened twice. A solid grey can't composite over ink already on the page, so crossing lines still differ. Seen in the marker style on the tablet; the other styles are not yet seen.

## [Nib 0.6.0] (2026-11-01)

Nib's new strokes are smoothed by the same filter Boox's own pen engine uses, so a line follows the pen instead of stepping between samples. It is not yet seen on a tablet.

### Changed

- **The ink follows the pen the way Boox's own pens do.** Nib's stroke builder now smooths each new stroke's position with the firmware's own filter rather than its earlier exponential average: a window as long as the brush's Smoothing setting, up to fifty samples, and the pen-up run-on the engine uses. Drawing made before this release opens and renders exactly as it did, because the smoothing is applied while the stroke is drawn, not when it is shown. The Smoothing slider keeps its meaning and its unit. Details in `docs/09-ink.md` › *Inside the pen library*.

### Fixed

- **A stroke still ends exactly on the point where the pen lifted,** as before: the pen-up run-on is eased onto that point rather than left trailing behind it.

## [0.12.0] (2026-10-19)

BooxUltimatum 0.12.0 gives the suite its own language. The app follows the tablet's language until the reader chooses another one, and the choice is kept for each app, so the hub and Nib can be in different languages. The hub, Nib, the shared kit and the updater read in Simplified Chinese and Vietnamese, and each app has a Language row of its own. A check and a convention make the next language a folder and a line. Nothing about how the apps work has changed. Checked by unit tests, lint and a release build, and by reading the pages in both languages on the Android 36 emulator; not yet seen on a tablet.

### Added

- **The app's own language.** BooxUltimatum and Nib follow the tablet's language, and each app now has a Language row: Device › Language in BooxUltimatum, and About › Language in Nib. The choice is kept for that app alone, so choosing Chinese in one does not change the other. On Android 13 and later the app's languages also appear in Android's own App languages screen, and the app and that screen write to the same place, so they cannot disagree. On Android 11 and 12 the app keeps the choice itself and starts the screen again in the new language. Checked on the Android 36 emulator: the Language row, the app in Simplified Chinese and back, the system's own App language screen, and Nib staying in English. Not yet seen on a tablet, and the Android 11 and 12 route is not yet checked.
- **A Simplified Chinese translation** of BooxUltimatum and the shared kit, from the reader who raised issue #6: every string and plural in the hub and in the kit, 1 720 of them. There is no Traditional Chinese translation: a reader who wants Chinese today is offered Simplified, by name, and Traditional would be a folder of its own.
- **A Vietnamese translation** of the hub, Nib, the shared kit and the updater: every string and plural, 2 266 of them, in `values-vi`. It was written with an assistant and checked against the English side by script, which holds the words, the values and the plural forms right, but says nothing about how it reads. A reader who writes Vietnamese is welcome to correct it.
- **A check that keeps a translation honest.** `tools/dev/check_translations.py` reads every language folder against the English one and reports a string that is missing or one that should not be there, a value that changed, a doubled percent sign, a plural form the language does not have, a key in a different order, and a language an app offers that it has no words for. It runs on every push, and `--report` says what each language covers.
- **The convention a translator works to**, in `docs/12-languages.md`: one folder per language, the same file names, the values in a string left as they are, the brand names and units left in English, the plural forms the language really has, and a glossary for each language.

### Fixed

- **Two documents that had drifted from the code.** `docs/06-sleep-screen.md` called Over Transparent a T1 mode; its permissions are asked for in the app, not granted from a computer, so the mode is T2 with a T0 route without Shizuku. `docs/08-nib.md` still said the pencil's grain was resampled at zooms between the tiles' √2 steps; the levels are 1/4096ths now and a settled view snaps onto one, which the maintainer checked on the tablet through 0.4.1's test builds.

### Changed

- **Sixty-three strings no code used are gone** from the hub. They were left over from the *Measure drain* screen and the old Battery log page, and a translator had to translate them for nothing.

## [Nib 0.5.0] (2026-10-19)

Nib 0.5.0 reads in Simplified Chinese and Vietnamese, and has a Language row of its own on the About page, so it can be in a different language from BooxUltimatum. Nothing about drawing changed. Checked by unit tests, lint and a release build, and by reading the pages in all three languages on the Android 36 emulator; not yet seen on a tablet.

### Added

- **A Language row on the About page.** Nib follows the tablet's language until the reader chooses another one, and the choice is kept for Nib alone, so it does not change BooxUltimatum. On Android 13 and later Nib's languages also appear in Android's own App languages screen, and the two write to the same place, so they cannot disagree.
- **A Simplified Chinese translation of Nib**, its 546 strings and plurals, so the whole suite reads in one language. It was written with the same glossary as the rest of the Chinese translation, and the Chinese of the hub was written by a speaker of the language, so the two agree on the words.
- **A Vietnamese translation of Nib**, its 546 strings and plurals, with the rest of the suite.

## [0.11.0] (2026-10-13)

BooxUltimatum 0.11.0 is a checkpoint for the words of the suite. Every description in the hub, in Nib and in the kit they share, and every document that describes them, was rewritten under one guide, the section *Words* of `AGENTS.md`: one voice, one name for each thing, and nothing written for one person or one tablet. Nib 0.4.2 ships with it. Nothing about how the apps behave changed. Checked by unit tests, lint and a release build, and by reading the Overview, Tweaks, Device and Nib pages on the Android 36 emulator; not yet seen on the Note Air6 C.

### Changed

- **One guide for every word the suite shows.** `AGENTS.md` has a new section, *Words*: who the text is for (any owner of a Boox tablet, not the maintainer), the voice, how a feature is described (what it does, what it needs, what it costs) and a table of terms, each with the word to avoid. The rule for names that sat under the UI conventions moved into it. `tools/dev/check_words.py` checks every string resource against the table, and its test runs on every push.
- **468 of the 2 373 strings were rewritten** (365 in the hub, 99 in Nib, 4 in the shared kit). A feature's description now says what it does, what it needs and what happens without it, where it used to leave the reader guessing, and the rewritten strings have 14 sentences over 25 words where they had 46. Each draft was checked for its placeholders, XML safety and banned terms, and then reviewed by a second model; 27 were sent back.
- **One name for each thing.** *BooxUltimatum* and *Nib* instead of *this app* and *the hub*; *home app* instead of *launcher*; *font* instead of *typeface*; *Touch and hold* instead of *long-press*; *button* instead of *key*; *Turn on* and *Turn off*; and *Undo*, *Restore*, *Remove*, *Delete* and *Clear* each with one meaning. A few labels changed with them: *Turn off the Boox store and shop* (was *Disable*), *Add Instant ink tile* (was *Add to Quick Settings*), *Previous period* and *Next period* (were *episode*), *Processor time* (was *CPU time*) and *Volume buttons turn pages* (was *Side buttons*).
- **A claim from one tablet now says which.** Sentences such as *On this tablet the display has stayed on overnight* (the restart note, the refresh and the guard on the Alerts page, Doze, the status bar, Nib's Lab) now name the Note Air6 C or say *seen on a Note Air6 C*, in 18 places.
- **The Sleep page says what a Boox sticker is** before it lists the steps that use one, which the reader of issue #5 had asked for.
- **The documents follow the same guide:** the README, the site, `PRODUCT.md` (whose users are now any owner of a Boox tablet, with the maintainer's Note Air6 C as the best-tested one rather than the only), `DESIGN.md`, `CONTRIBUTING.md`, `SECURITY.md`, the issue and pull-request templates, and the design docs `docs/01`, `03` and `05` to `11`. The history (earlier changelog entries, `knowledge/experiments.md`, `docs/00`, `02` and `04`) keeps its original words.

### Fixed

- **Texts that were wrong.** The weather widget's privacy line said only the city name is sent, and the chosen city's coordinates go to Open-Meteo too. Instant ink's notification text said nothing else is ever notified, which the Battery report and the restart note contradict. Its limits text blamed Pencil for looking broken at small widths, and the textured pen is Grainy pencil. The description of *Switch off a display that stays on* listed its steps in another order than the code and left out that two of them need the accessibility service. The Battery page said a verdict needs about a day of unplugged use, and the code gives one from an hour of recording.
- **Documents that disagreed with the code.** `docs/07` said removing the Home screen module is refused without Shizuku, and the code opens Android's Home settings and goes on; it also counts one Quick Settings tile where Instant ink has two. `docs/08` had the wrong file format (1.3), Lab page count (13) and place of the fast-mode setting. `docs/09` named *At breaks* as Nib's default and the code defaults to *Auto*. `docs/10` said nothing was built, when 0.9.0 built it. The site had the 0.75 sticker crop on the wrong side, listed live-update steps that don't exist and left out the fifth adb grant.
- **The device finding form didn't open.** `.github/ISSUE_TEMPLATE/device_finding.yml` had an unquoted `: ` that made it invalid YAML, so GitHub couldn't show the form.

### Research

- **The first nap on 0.10.2 worked as designed, and weakened the lead.** The tablet was unplugged and closed at 10:14:49; the 30-minute alarm fired at 10:44:51 while it slept, judged the sleep healthy (the processor awake 1.6 % of the time) and saved the first reference snapshot (`processor_ref`). No `processor_awake` row was written, as expected on a healthy tablet. The reference shows the display in DOZE with no display suspend blocker held, the same word the research suspected in the restless state, so DOZE alone does not explain it. What a restless snapshot will be compared on is in `docs/10-battery.md` 4.12. Not yet seen in the restless state.

## [Nib 0.4.2] (2026-10-13)

Nib 0.4.2 rewrites Nib's own text under the same guide as BooxUltimatum 0.11.0: fuller descriptions of what a setting does, one name for each thing, and claims that were seen on one tablet say which. Nothing about drawing changed. The hub is 0.11.0. Checked by unit tests, lint and a release build, and Nib's home page on the Android 36 emulator; not yet seen on the Note Air6 C.

### Changed

- **99 of Nib's 551 strings were rewritten.** Settings and Diagnostics descriptions say what a setting does and what it needs. *Put every card back beside its key* is now *Restore every card beside its button*, and the Lab's *Panel* and *Digitizer* read *Display* and *Pen sensor*.
- **A claim from one tablet now says which.** The marker's colour limit, the palette (*Tuned for Kaleido 3 screens*) and the Lab's lists of what hasn't been seen working name the Note Air6 C.
- **The shared updater text** (4 strings, shown by both apps) follows the same guide.

### Fixed

- **The zoom hint said the page snaps upright.** It snaps to a quarter turn.

## [0.10.2] (2026-10-13)

BooxUltimatum 0.10.2 follows the research after 0.10.1 (`docs/11-not-resting.md`). The state that follows Android restarting by itself, in which the processor never goes to sleep, was already half-detected but mislabelled, and nothing said so until morning. This release corrects the label, says it within about 30 minutes of a sleep starting, and keeps the evidence for the cause. Checked by unit tests (one of them on the owner's own log of the night) and lint; the note and the snapshots are not yet seen on a tablet in that state.

### Added

- **A note within about 30 minutes when the processor stays awake while the tablet sleeps.** The refresh of the sleep screen already wakes the tablet every 30 minutes, and at each one the hub compares the time that passed with the time the processor was awake. At 25 minutes or more, not charging at any point, and 90 % awake or more (the clean sleeps of the log never went above 28.6 %, every sleep after both restarts of Android was at 100 %), it writes one `processor_awake` row and posts a note that cannot be swiped away, once per boot and every 12 hours while it is still pending. If an app has held a partial wake lock for 20 minutes or more, the note says an app kept the tablet awake and points to Battery › Causes without naming it; otherwise it advises a restart, which has cleared this each time it has been seen. It runs whether or not the refresh switch is on, on the alarm that already exists, and reads `dumpsys power` once.
- **The power state, while it is happening.** The first stretch of a boot in which the processor stayed awake writes a `processor_awake` snapshot to the deep log: the power manager's flags, the `Suspend Blockers` counts, the display's state and its doze request (`dozeScreenState`, which reads DOZE or DOZE_SUSPEND in sleep), the deviceidle state and the wake locks of apps. The first healthy stretch of a boot writes the same as `processor_ref`, to compare it with. The kernel's wakeup sources are permission denied even to the shell, so this is as close as the hub can get without root.
- **What the hub itself did before Android restarted.** When the dropbox shows Android restarted by itself, a `restart_context` record keeps the crash's process, package and first frames and what the hub logged in the five minutes before it. Two restarts on a tablet that runs the hub are not a control group, and this is the only way to tell whether anything we do precedes one. Wake locks of apps and the hub's actions count as app data in a shared report.
- **A tag on the episodes.** A sleep in which the processor stayed awake is tagged *Processor stayed awake* in Battery › Today, in words.
- **A rule for names in `AGENTS.md`.** A name says what the thing does, in plain words, even when that makes it longer; one feature has one name everywhere.

### Changed

- **Clearer names.** *Sleep keep-alive* is now *Refresh the sleep screen while asleep*, *Sleep guard* is *Switch off a display that stays on* (still Experimental), their plate is *Alerts and safeguards*, and *The processor didn't sleep* is *The processor stayed awake while the tablet slept*. The morning report's line about the second reads *The display-off attempt*.
- **Sleeps in which the processor stayed awake are not a normal sleep.** `Baselines`, the before-and-after of a tweak (`Marks`) and with them the time-left estimate leave them out, so a day in that state no longer raises what counts as normal or reads a tweak as "Higher". They get one finding whatever they drew below 100 mA, where 35 mA used to be "standby drain" and 25 mA "the processor didn't sleep"; at 100 mA or more it stays standby drain, a Problem.

### Fixed

- **Today no longer reports a stuck display that was not one.** A bare sample that found the display ON counted as a stuck display if the processor could not sleep, which is always true after Android restarts by itself, so every 30-minute tick that fell in the live screen's refresh turned its segment into "Display on while asleep". Over the whole log that was 7 false Problems of 28 to 39 mA, 30 to 58 minutes each, on 2026-10-12 beside the 4 real ones (289 to 396 mA). A bare sample now needs the drain of a stuck display (120 mA), or is a short segment continuing a display-on run. The log is recomputed on every read, so the old entries disappear with the update.

## [0.10.1] (2026-10-13)

BooxUltimatum 0.10.1 follows the night of 2026-10-13, when the display stayed on again 90 minutes after the tablet slept and the battery ran from 52 % to 0 %. 0.10.0 could notice that and retry, but its guard was off, and nothing tried to stop it happening. This release turns the guard on, adds a precaution against the pattern behind it, and makes the restart advice hard to miss. Checked by unit tests and lint; not yet seen working on the sleeping tablet.

### Added

- **A sleep keep-alive.** While the tablet sleeps, if nothing has refreshed Boox's sleep screen for 30 minutes, the hub sends the same `onyx_dream_refresh` the live sleep screen and the guard use, and sets the next alarm. In every stuck episode so far (2026-10-08 twice, 2026-10-12, 2026-10-13) the display went ON exactly 90 minutes after the sleep screen last went to doze with nothing in between, and a sleep that did have refreshes (the live screen's, every 5 minutes) never stuck. A refresh costs about 0.04 mAh, so 30 minutes is well under 1 mAh a night, and it runs whether or not live updates, quiet hours or the accessibility service are on. It has its own switch on Battery › Today › Alerts, on by default, and each wake writes one `keepalive` row (`sent=<n> min=<m>`, or `missed` when a sleep of an hour or more had no refresh at all, which is what a cleared alarm would look like). It is a precaution against a pattern from four episodes, not a proven cure, and it can only be seen working the next time Android restarts by itself.
- **The state of the power and dream services two minutes into a display left on.** The deep snapshot written at `display_on` now holds the wakefulness, the dream's state and the newest wake-lock log lines (`REL` and `ACQ dream:doze` around the onset). The log of the night is gone by morning, and with it what ended the doze; this keeps it. It counts as app data in a shared report.
- **Release notes follow a fixed template, and a check refuses notes that don't.** The notes of a release describe it in general terms to someone using the app (a summary, what's new, what was fixed, what was tested and what wasn't seen, the known limits), with the dates, figures and identifiers left to this changelog; the hub's updater shows their first 800 characters, so the opening has to stand alone. `tools/dev/release-notes.template.md` (and one for test builds) is the starting point, `tools/dev/check_release_notes.py` enforces the structure and `publish.ps1` runs it before building. The rule is in `AGENTS.md`, and 0.10.0's notes were rewritten to it.

### Changed

- **The sleep guard is on unless you turn it off.** It was opt-in, and it was still off on the night of 2026-10-13: the owner had not seen the switch, and the log shows `display_on` and `display_stuck` and then nothing, because a guard that was off returned without a word. A choice already made on a tablet is kept. When a round comes due and the guard is off, the log now says so (`guard`, `r<n> off`). Shizuku was reachable all that night, so every step, including the key presses, would have run.
- **The note after Android restarts by itself stays until the tablet is restarted.** The first note was quiet, cleared by a tap, and went unseen. It now has a channel of its own at default importance (still silent), is not cleared by a tap, and returns every 12 hours, and when the screen turns on, if it was swiped away and the tablet has still not been restarted.
- **A shared battery report keeps the guard's and keep-alive's notes.** They name no apps.
- **The restart note gives the second reason too.** After Android restarts by itself the tablet also stops sleeping deeply until it is restarted (see Research), so the note says it may use several times as much while asleep.

### Research

- **The fourth stuck-display episode.** The display went ON at 01:41:14.289, 5 400.05 s after the last doze entry (00:11:14.238), with no wake reason, and stayed on until the battery died at 06:31, 1 900 mAh at 310 to 360 mA. No system process crash since 2026-10-11 20:42:34 and no reboot since, so the tablet spent two nights in the state that followed it. The evidence, and the correction of the 2026-10-12 note that said the guard was on by default, are in `knowledge/experiments.md`.
- **After Android restarted by itself the CPU stopped suspending during sleep.** From the reboot of 2026-10-09 to the restart of 2026-10-11 the tablet's 55 longer sleeps drew a mean of 6.8 mA with the CPU asleep 99 % of the time. In the 20 after the restart the CPU slept 0 % of the time, in the day and at night, and the tablet drew 12 to 39 mA until the reboot on 2026-10-13, which returned to 99.7 %. The restart of 2026-10-08 showed the same (the CPU never slept, 10 to 46 mA), and the draw varies too much for any single multiple. So that state has two symptoms, the idle drain and the stuck display; the keep-alive and the guard address only the second, and what keeps the CPU awake is not found.
- **The 90-minute clock restarts at each refresh.** The 2026-10-08 episode that began at 18:37 counted from a doze entry at 17:07:07, not from the start of the sleep 119 minutes earlier, and every sleep with a refresh inside 90 minutes in the same state was fine. What starts the clock is still not found (deep and light Doze are both disabled on this firmware).
- **`dumpsys batterystats --history` needs `dumpsys -t 180`** on a tablet that has just booted: the default 10 s limit cut the dump off at 2026-10-07.

## [0.10.0] (2026-10-12)

BooxUltimatum 0.10.0 follows the night of 2026-10-12, when the display stayed on while the tablet slept and the battery went from 62 % to 18 %, and the owner's list of complaints. Tested on a Note Air6 C with firmware 4.3 (Android 16), by the owner and over adb. Checked on the tablet: the restart note, the end of the false stuck-display Problems, and frozen apps opening and freezing again from both the home screen and the lock. Not yet seen: the sleep guard's new steps healing a stuck display, and the quiet-hours steppers, the "Paused until" note and the charging-bar cover on the sleeping screen, which need a stuck display or a person looking. On Android 16 the restart note needs one extra grant after updating: `adb shell pm grant app.booxultimatum android.permission.READ_DROPBOX_DATA` (the Access page lists it).

### Added

- **A note when Android restarts by itself.** Both stuck-display nights began after the system process crashed and restarted with no restart of the tablet since (2026-10-08 and 2026-10-11, in the dropbox), and a real restart was followed by three clean nights. The hub now posts one note per such restart (*Android restarted by itself*) saying so, and Today shows the restart as a Watch finding with the same advice until the tablet is restarted. Two cases are a pattern, not a cause. It needs the `READ_DROPBOX_DATA` grant on Android 16 (see Fixed).
- **Quiet hours you set.** *Not at night* on Sleep has *Pause from* and *Resume at* steppers instead of fixed 23:00 to 07:00.
- **The sleep screen says when it is paused.** A live face whose next update falls in quiet hours shows "Paused until 07:00" at its top left edge, so a picture that stands still all night no longer looks like a screen that stopped.
- **Frozen apps open from home with Shizuku, and freeze again.** Tapping an app Boox froze enables it with Shizuku's shell and starts it, as Boox's own home does; without Shizuku the panel says why and offers Boox's App Freeze page. The hub notes what it unfroze and freezes it again about a minute after you are back on the home screen (unless the app is in front again) and when the tablet locks, because nothing else does: Boox's auto-freeze only acts on an app unused for its set number of days, and Boox's own home leaves an app it opened enabled too. It only ever refreezes apps it unfroze itself, keeps the list on disk so an install doesn't lose it, and waits for Shizuku if Shizuku isn't running.

### Changed

- **The sleep guard tries until the display is off.** On 2026-10-12 it made one attempt 10 minutes into a stuck display, both steps that could run failed, and nothing tried again for five hours. It now starts at 2 minutes, runs the whole ladder again at 5, 10, 20 and 40 minutes and hourly after, and has two new steps (telling the Boox dream the display is on, which is the report it waits for before it dozes again, and waking and locking the tablet with a wake lock). A wake it causes itself doesn't send the morning report. It is still opt-in (Battery › Today › Alerts). The ladder was never seen to heal a stuck display; each step's result is logged with its round.
- **The sleep screen covers Boox's charging bar at once.** On the charger the overlay carries the published picture straight away, instead of the bar showing for about six seconds until a fresh render and refresh. The first frame of a sleep is also drawn in quiet hours, which is what shows the paused note.
- **Battery › Today reads in sentences.** The verdict and the findings say what happened in one plain sentence (when, how long, what the battery did) instead of a line of figures, the read line carries how much of the day was recorded, *Battery now* is the scale, the charge state and the time left, and fewer findings are listed under the verdict. The figures remain in the episode's details.

### Fixed

- **The hub could never read the dropbox on this tablet, so it never saw a restart of Android.** Firmware 4.3 is Android 16, where the dropbox service asks an app that targets API 35 or later for `READ_DROPBOX_DATA` and no longer accepts `READ_LOGS` (compat change `ENFORCE_READ_DROPBOX_DATA`, read from `DropBoxManagerService` in android16-release and seen as `enableSinceTargetSdk=35` in `dumpsys platform_compat`). The hub targets 36 and only asked for `READ_LOGS`, so every read threw a `SecurityException` that the code turned into "no restart": no `restartAt` was ever written to a snapshot (not at 20:42:50 or 23:43 on 2026-10-11, with `system_server_crash` at 20:42:34 in the dropbox), and the new note and Watch finding could not have appeared. The hub now declares `READ_DROPBOX_DATA`, which is `signature|privileged|development` and so adb-grantable; Access counts the two grants as one lamp, the grant script and README list it, and a failed read is logged once instead of vanishing.
- **Battery · Today no longer lists a sleeping half hour as a stuck display.** A battery sample that happened to land in the sleep screen's 1.3 s refresh read "display on", and the whole segment after it became a Problem even at 6 mA with the processor asleep for 98 % of it (6:50 to 7:20 PM and 3:50 to 4:50 PM on 2026-10-11, both at 51 % to 51 %). A bare sample now counts only if the processor could not sleep through the segment; the hub's own confirmed `display_on` and `display_stuck` rows still count by themselves.
- **Tapping a Boox-frozen app did nothing.** The start of a disabled app throws; the panel's Open key repeated it silently, and the panel told you opening it would work.
- **A finding's two sentences ran together.** Today wrote "(4 h 57 min).The battery went from…" because the second sentence's string began with a space, which Android's resource compiler trims.

### Research

- **The display forced on 90 minutes after sleep, three episodes in 12 days.** Exactly 90.0 min after doze on 2026-10-12 and 90.1 min on 2026-10-08, each after a restart of Android's system process (a crash in `RecentTasks.getPersistableTaskIds` on 2026-10-11). The dream was alive and silent for the whole stuck period. `onyx.action.DISPLAY_CHANGED_STATE` isn't a protected broadcast and the dream listens for it with an exported receiver. See `knowledge/experiments.md` (2026-10-12).

## [0.9.1] (2026-10-11)

BooxUltimatum 0.9.1 follows up issue #4, where the Shizuku helper service doesn't start on a Go 10.3 (firmware 4.2). It doesn't fix why, because that isn't known yet; it stops the failure costing anything and makes *Test Shizuku* find the reason. Nib is unchanged. Checked by unit tests on the JVM and a release build with lint. Not run on any tablet: the failure has never been reproduced here, so nothing below has been seen on the Go 10.3.

### Added

- **When the helper service doesn't start, *Test Shizuku* now reads why.** Through Shizuku's direct route, which works there, it lists this app's processes (whether a `:shell` helper exists at all, or is running and silent) and the newest log lines about Shizuku, user services or a crash of this app, with other apps' names left out. *Copy result* includes them, so one report can show where the start stops.

### Changed

- **Once the helper service has failed to start, no command waits for it again.** Commands go the direct way at once and the helper is tried in the background after 10 minutes, then an hour, then every six hours, and straight away when Shizuku restarts. Before, the first command after each 10-minute pause waited the full ten seconds for a helper that still didn't start (by reading the code; not measured on a tablet).
- **Test Shizuku waits up to half a minute for the helper** instead of ten seconds, and says when it connected later than a normal call would wait, so a slow helper can be told from one that never starts.

### Research

- **What the two Go 10.3 reports show** (user reports, not our measurements): on firmware 4.2-rel, Android 12, with Shizuku API 13 and then API 14, the server and the permission are fine and a command through Shizuku directly runs as uid 2000, while the helper service doesn't answer within ten seconds on both. The direct route also works against an API 14 server. Reading the helper's setup found nothing that differs from Shizuku's reference user service; the cause is still open. See `knowledge/experiments.md`.

## [Nib 0.4.1] (2026-10-09)

Nib 0.4.1: zooming and the stroke eraser work properly, and a pen's width and the pencil's grain are the page's, as in any drawing app. The hub is unchanged (0.9.0). Tested on a Note Air6 C with firmware 4.3 through three test builds (0.4.1-test.1 to test.3): the owner checked the zoom and the stroke eraser, the pencil's grain and the pens' width on the tablet and reported that everything went well. The speed figures below were measured on the emulator; the tablet's own times were not recorded. Drawings are saved in file format 1.3 now (a stroke's dot size); Nib 0.4.0 and earlier open them, and draw the pencil's dots at the screen's pixels as they always did.

### Changed

- **Nib: a pen's width is the page's, so a stroke is bigger on screen in proportion to the zoom.** The display adds a constant number of screen pixels to what it is sent (the pencil's stamp is `1.16 × width + 5`, the fountain pen draws 3 wider), and Nib used to send it `width × zoom` and commit the ink to match, so those pixels stayed the same on screen at every zoom and a stroke drawn zoomed in came out thinner on the page than one drawn at 100 %: a 2.5 px pencil was 7.9 px at 100 %, 4.6 at 300 % and 3.5 at 800 %, on screen only 5 times wider over a 32-fold zoom. Now the display is sent just enough less for the stroke to be the same width on the page at every zoom, and the ink is committed at that width, so ink and preview still agree. On the emulator a 2.5 px pencil drawn at 78 %, 100 %, 141 %, 200 % and 283 % came out 7.9 px wide on the page every time (9.3, 7.9, 6.4, 5.4 and 4.2 before). Zoomed far out the display can't be sent less than 1 px, so a stroke is then as thin on screen as it can show (below about 78 % for the default pencil, 67 % for the default fountain pen). At the usual fit-to-screen the pencil is a little thinner than before (6.2 px on screen at 78 % against 7.3). The fountain pen's floor and speed thinning are still measured on screen. Only the pencil and the fountain pen had this; every other pen's width was already the page's. Seen on the tablet by the owner (test.3), who reported that it went well; the display's preview is sent widths up to about 50 px at 800 %, which the emulator can't draw.
- **Nib: the pencil's grain scales with the page, like Procreate's.** Its dots used to be one screen pixel at every zoom, so zooming in showed finer and finer grain against the stroke, and a stroke looked different at each zoom. Each stroke now remembers the zoom it was drawn at (its dot size, `1 / zoom` in document pixels, stored in the drawing from file format 1.3), so at that zoom it is the display's preview, dot for dot, as before, and at any other zoom it is the same picture scaled with the page: magnified, the same dots become blocks of pixels (never grey), and shrunk, the dots under a pixel average into their tone. Zooming in and back out returns the identical picture. Strokes drawn before have dots one document pixel across, so at fit-to-screen they look smoother than they did. A file written by this version opens in Nib 0.4.0 and earlier, which draw its dots at the screen's pixels as they always did. Seen on the tablet by the owner (test.2), who reported that it went well.

### Fixed

- **Nib: zooming no longer redraws the page square by square.** After a zoom the tiles of the old zoom now stay on screen, scaled, until every tile of the new one that is on screen is ready, and the page changes in one frame. Before, each tile of the new zoom replaced its old one as it was finished, which showed as blurry squares turning sharp (zooming in) or sharp ones turning to a smudge (zooming out), and on an e-ink panel can mean a refresh per square *[verify]*.
- **Nib: the pencil is crisp at the zoom it was drawn at, fit-to-screen included.** Tiles were drawn at the nearest of zoom levels a factor of √2 apart and then scaled to the real zoom (by up to 19 %), which turned the stipple pencil's one-pixel dots into grey blur at most zooms, fit-to-screen included, where the strokes looked thinner and less detailed than zoomed in. The view now settles exactly onto a tile level (levels are 1/4096ths of the zoom; the shift is well under a pixel at the page's far edge), so tiles are drawn 1:1 and 100 % is exactly one screen pixel to one document pixel.
- **Nib: drawing a zoom's tiles takes a fraction of the time.** The stipple pencil's dot work needs no square root and works out each page cell's threshold once per run (the same dots; 1.6 to 2 times quicker on the JVM, measured), and up to three threads draw tiles side by side. On the emulator a page of 14 pencil strokes took 1.0 to 2.1 s to draw again after a zoom (100 % to 283 %) and now takes 0.16 to 0.23 s; that is the emulator; the owner found zooming good on the tablet, but its times were not recorded.
- **Nib: the stroke eraser no longer slows down with every stroke it crosses.** It redrew each crossed stroke on every frame, inside a layer as big as the page; with the stipple pencil that is thousands of dots a stroke, so sliding over several strokes made it lag and stop responding for a moment. Each stroke is now drawn once into one picture that every frame takes out of the layer, and it stays out until the page has been drawn again without it, so strokes don't flash back at the lift. On the emulator, sliding across 12 pencil strokes took a median frame of 34 ms against 150 ms (90th percentile 48 ms against 200 ms or more), and 2.5 s against 4.1 s for the gesture; the emulator's absolute times mean little, and the owner found the eraser good on the tablet.

### Research

- **Scaling the grain with the page makes a zoom cheaper, not dearer.** The cells a stroke covers are the same at every zoom, so working them out no longer grows with the zoom: on the emulator the 14-stroke page's redraw at 200 % went from about 0.35 s (before the grain scaled) to 0.19 s, and at 283 % it takes 0.16 s. A stroke drawn zoomed in costs as much to draw at any zoom as it did when drawn, since it has that many cells.
- **The emulator ran the stipple loop far slower per pixel than the JVM does** (roughly 0.7 µs against 10 ns, by rough figures), so its absolute times say little about the tablet; use ratios, and the batch's wall time in the `nib.render` log.
## [0.9.0] (2026-10-09)

BooxUltimatum 0.9.0 and Nib 0.4.0. The hub's Battery section is rebuilt around what the log shows, after the night of 2026-10-08, when the display stayed on while the tablet slept and nothing said so. Checked on a Note Air6 C (firmware 4.3, Android 16): the hub was installed there, and its Today page and the new *Test Shizuku* probe were read against the tablet's own log; History, Causes and Health were checked on the emulator with that same log. Not yet seen on the tablet: the morning report as a notification, the sleep guard (nothing has shown that any of its steps wakes a stuck display), and a night recorded by the new display detector. Nib's switch was checked on the emulator only.

### Added

- **The Battery section is four pages: Today, History, Causes and Health.** The old single page is gone, and every page reads one model of the log, so a chart can never disagree with its words.
- **Today** says whether it is OK: a verdict (Normal, Watch, Problem, or Not enough data yet) with the findings behind it and their numbers, never a guessed cause (*Display on while asleep, 11:54 PM to 6:17 AM, 6 h 22 min, 60 % to 0 %, 2 223 mAh, 349 mA, processor never slept*). Under it, the charge and how long it should last at your usual use, with the range and what it rests on (43 h from 10 days of your log on the tablet); how much of the last 24 hours was recorded, with the fix when the hub can't record; a 24-hour strip with the list of what happened as its text twin; and the alerts.
- **History** has windows of 24 hours, 3, 7 and 30 days, the totals by state, the standby draw day by day against its normal spread, a table of days, discharge sessions from unplug to plug, *Marks* with before-and-after, the earlier measurements, and *Recording* (pause, export, share).
- **Causes** splits the charge by state and by the app in front, lists what kept the tablet awake and woke it between the three-hourly snapshots (not since boot), and shows the Wi-Fi and front light averages.
- **Health** shows the capacity the log learned, the battery's condition and temperature, how it is charging, and a note on Boox's 80 % charging protection.
- **The log records what it was missing.** Every row carries the display's state and the app in front; `display_on` and `display_stuck` rows follow 2 and 10 minutes of a display that stays on while the tablet isn't in use (written by a handler, with no wake lock and no alarm), and the three-hourly snapshots add the display state, the Doze wake lock, the hub's background allowance, the boot count and any framework restart. A new header line is appended when the layout grows instead of renaming the old file, and old files still read.
- **Marks replace *Measure drain*.** Type a short label at the top of History and the hub compares the quiet-asleep draw before and after, needing 12 hours asleep on each side and saying "not distinguishable from a normal day" when the change is smaller than the tablet's own day-to-day spread. Tweaks you apply or undo are marked automatically. Past measurements stay readable.
- **A morning report** (on by default, with a switch on Today). After a night asleep of 4 hours or more on battery it posts one quiet notification, with no sound and no personal text: how much the battery used, or what was unusual; and after the battery ran out, when. It uses the notification permission, which the switch asks for.
- **A sleep guard** (*Experimental*, off by default). If the display stays on for 10 minutes while the tablet is asleep, it asks the system to refresh its sleep screen, then locks the screen through the accessibility service the live sleep screen already uses, then, with Shizuku, presses the sleep key; each step is logged. It is untested on the tablet: nothing has shown that any step heals a stuck display.
- **A battery report to share**, a zip of the last 72 hours of the log, the findings and a one-page summary. App names and your marks' words are left out unless you tick *Include app names*.
- **Device › Access has *Test Shizuku*.** It checks each step between the app and Shizuku (the server, the permission, the helper service, a command through the helper, a command through Shizuku directly) and shows which ones pass, with *Copy result* for a report. *Force deep sleep* is back there as a developer test, where the old Battery page's Tools plate had it.
- **Nib: a switch for instant ink.** Settings › Writing › Instant ink (marked experimental, on by default) turns the display-drawn preview off. Off, Nib never opens a display pen session and draws every stroke itself, a little slower, as it does where there is no such display; Diagnostics still tests the display. It applies when a drawing is next opened. Checked on the emulator in both orientations: with it on, the canvas tries to open the session; with it off, it makes no attempt and a stylus stroke is committed without a preview.

### Changed

- **Overview's Drain plate is now a Battery block** from the same model, with the verdict, the charge and the time left, linking to Today. The old figure there came from a single manual measurement made on 2026-09-26 and said 5.10 %/h.
- **Standby is judged against the tablet's own quiet-asleep draw** (15 mA over its last 10 days), and a display that stayed on is counted on its own, not as standby.
- **Shizuku commands no longer fail when the helper service can't start.** They go through Shizuku's own process route instead, which needs no helper of ours; the error says which step failed rather than "not running or not allowed" when Shizuku is running and allowed; and the helper is tried again after 10 minutes or when Shizuku restarts. This answers issue #4, reported on a Go 10.3 with two Shizuku builds. The direct route was checked on the Note Air6 C (it ran `id` as the shell user in the release build), not on the reporters' tablets, so the issue stays open until they confirm.
- **The Battery page's other plates moved.** *Why it wakes* is in Causes, the *Battery usage* link is in Causes › More, and the battery log's controls are in History › Recording.

### Fixed

- **A Shizuku helper that never started could cost every concurrent call its own ten-second wait** (by reading the code; not measured). The first failure now settles it for all of them.

### Research

- **The night of 2026-10-08: the display stayed on while the tablet slept.** Twice, exactly 90 minutes after the display last went to sleep (18:37 to 21:02, and 23:46 until the battery died at about 06:17), and both times after Android's system process crashed and restarted at 16:32. It drew a steady 330 mA with the processor unable to sleep: 2 879 mAh in 8.6 hours, 38 % of everything the tablet drew on battery in three days, against 9 mA for 50.8 hours of ordinary sleep. Reconstructed from Android's battery history (which survives a battery shutdown but is written only every 30 minutes), the hub's own log and the dropbox; Android billed the screen to Tachiyomi, which was idle. The mechanism of a refresh that never returns to doze, the crash, the hub's lost background permission and the per-app costs are recorded in `knowledge/experiments.md`; what starts the 90-minute event is still unknown.
- **The Battery section's design** (`docs/10-battery.md`): the verdict and findings, one source of truth instead of two drain systems, the accessibility rules for the charts, and the opt-in guard. System › Tweaks is left for later, with the contract between the two written down.
- **The model's rules, checked on two months of the real log.** Quiet sleep lets the processor sleep (median 0.92 of the time) and the stuck display doesn't (0.00); the tablet's own quiet-asleep draw is 15 mA over 10 days, not the 9 mA of its best nights. See `knowledge/experiments.md`.
- **Shizuku's direct route works in the minified release build.** `Shizuku.newProcess`, private since API 13.1 and reached by reflection, ran `id` as uid 2000 beside the helper service on the Note Air6 C.
- **Wireless debugging exists on this firmware after all.** It was on and reachable on build `2026-09-16` (after the 2026-10-01 OTA), which reopens whether Shizuku can be started from the tablet itself *[verify]*.

## [0.8.0] (2026-10-07)

Nib 0.3.0, its biggest release: Nib writes the way BOOX's own apps do, and each of its pens draws the ink the display previews, measured on the tablet. The hub's Instant ink gains two of those previews. Tested on a Note Air6 C with firmware 4.3 through ten test builds of Nib; the owner judged the pencil, the brush pen and Diagnostics by eye. What hasn't been seen on the tablet says so below.

### Added

- **Nib: moving a selection keeps up with the pen.** The lasso's strokes are drawn once, ahead of time, into a picture at the page's own pixels, and each frame of a move, scale or turn just places it, where it used to draw every stroke twice a frame: with the stipple pencil that was several seconds a frame on the emulator, now a few tens of milliseconds. The display follows the drag in its fast mode, as it does a moving page, and cleans up after. After the drop the page is drawn again in the background while the strokes stay where you put them, so nothing jumps back or waits. Settings › Display › *Fast refresh while things move* turns the fast mode off.
- **Instant ink: two more previews**, measured for Nib: *Brush pen*, which swells with pressure as BOOX's brush does, and *Grainy pencil*, BOOX's black stipple, darker as you press and broader as you lean, for apps whose pencil or charcoal has grain.

### Changed

- **Nib: Settings in four pages**, Writing, Display, Fingers and Layout, each a screen's worth instead of one long list. *Preview the eraser end* moved there from Diagnostics, which keeps only what's for testing the tablet.
- **Nib: the stipple pencil draws much faster.** Each stroke's dots are worked out once however many stamps overlap (about seven), and drawn into the page as one mask instead of thousands of points; a stroke crossing many tiles is worked out once for all of them. Drawing a page again after a zoom or a move takes about half the time.
- **Nib writes the way BOOX's own apps do.**
  - Quick strokes follow each other with nothing reaching the panel in between. The display holds Nib's frames for the whole writing session, and Nib's ink replaces the preview only at a break: a touch on a control, a panel, undo, a tool change, a gesture.
  - Every floating card is kept clear of the preview at once.
  - While you write, the cards that change (undo, redo, the pen slots, the sizes) are drawn straight into the display's layer, so they stay current.
- **Nib: Show the finished ink** (Settings › Writing):
  - **Auto**, the default: at breaks for the pens the display previews faithfully; for textured, blended and see-through ink, after you pause, by drawing Nib's exact ink into the display's layer without a refresh.
  - Or at breaks only, after a pause of your choice (0.4 to 2 s), or after every stroke as before.
- **Nib: the display draws more of what you do.** The pen's eraser end shows its track as you erase, and the lasso its dashed path, instead of pausing the preview.
- **Nib: pens matched to BOOX's own.**
  - The fineliner is the native plain pen.
  - The fountain pen's pressure sensitivity and smoothing are sent to the display, so the preview thins the way the ink does.
  - The marker is laid down opaque and blended at half strength.
  - Pencil, graphite and both charcoals shade broader and lighter when you tilt the pen.
  - A new Asian calligraphy pen joins the Latin one.
  - Every preview style BOOX Notes uses is offered.
- **Nib: fast refresh while you move the page** with your fingers, as in BOOX's own apps, cleaned up once you stop. You can turn it off in Settings › Display.
- **Nib: Palm guard** (Settings › Fingers, off until it's confirmed on the tablet): finger touch is switched off over the page while the pen is near, so a resting hand can't move it.
- **Nib: Refresh screen** in the menu, and one gentle clean after a drawing opens or a panel closes.
- **Nib: Diagnostics › Lab**, with a check for each new display call, and the answers logged for the next build.
- **Nib Lab probes pen state 4 and the eraser painters.** One surface holds state 4 (which the firmware names erasing but never sends) and reads it back; another tries eraser painters 0 to 8, one band each. Sessions now set the SDK’s raw-drawing defaults on open (brush previews on, the eraser end previews Nib’s eraser track) and put them back on release, and the stray-session cleanup also tells the display its client died.
- **For developers: `kit:ink` is now the suite's ink SDK.** It has the complete display interface: the pen session, several excluded areas at once, what each part of the pen draws, the style's own parameters, pictures pushed into the display's layer, refreshes in any update mode, the fast mode, the display's geometry and finger touch switched off in areas. On top of that sit a writing choreography every drawing surface shares, a palm guard, and a guard that undoes whatever a crashed process left on the display. `docs/09-ink.md` describes it, with the full call table and a ledger of every finding and where it's used.
- **Nib's pens are calibrated to BOOX's own, measured on the tablet.**
  - The fountain pen thins with pressure as BOOX's does (p to the power of twice its sensitivity), a little more when you write fast, and never below 2 px.
  - The brush follows the square root of pressure, and the marker thins to 80 % at a light touch.
  - The pencil keeps its width and lets pressure set how dark it is.
  - The charcoal broadens with tilt from about 15°, exactly as the display's preview does, so the two now match; before, the preview looked much thicker.
  - The pencil, graphite and charcoal no longer thin with pressure.
  - Strokes already drawn keep their look. Drawings are now format 1.2 and open unchanged.
- **Thin pencils and fineliners are previewed in the plain pencil style at every width** (checked on the tablet from 0.5 to 3 px), so their preview is no longer thicker than their ink.
- **Nib ignores a resting pen's repeated samples**, as BOOX's pen reader does, which steadies the ends of strokes. A slow, careful line keeps its shape.
- **Nib: a new pencil, drawn the way the display previews it.** The pencil is now BOOX's own 1-bit stipple, rebuilt from measurements of BOOX's pen library on the tablet: black dots, never grey, that cover as much of the line as you press, from a few specks at a light touch to solid black at full pressure, and that broaden when you lean the pen without getting lighter. It's previewed in the display's charcoal v2 style, which draws that same stipple, so the preview and the ink look alike: grain, darkness, width and tilt. The dots stay one screen pixel at any zoom, as the preview's do. The width is the one the display is sent, as BOOX's own pens have it, so a 2.5 px pencil lays a line about 8 px across; the thinnest is about 6 px, and the fineliner is there for finer lines. Brush settings › Feel › *Tilt* sets how much leaning broadens it, from not at all to twice BOOX's own, and the preview follows. Opacity and width-from-pressure aren't offered for it, since the preview couldn't follow them. Your pencil slots move to it with their width and colour; strokes drawn with the old pencil keep their look, and that pencil is no longer offered.
- **Nib: the brush pen and the highlighter draw what their previews show.** The brush pen no longer thins with speed or tapers at its ends, which the display's brush style can't draw, so its ink is as wide as its preview all along: BOOX's own brush. The highlighter's nib is round, as the display's marker style previews it, instead of a flat chisel that made its ink as little as a third of the preview's width in some directions; it still multiplies over what's under it. Strokes drawn before keep their taper and chisel, and a brush pen slot tuned for speed or taper draws without them now.
- **Nib: only the fountain pen's pressure response can be changed.** The display takes a pressure response from an app only for the fountain style, as its sensitivity; it draws every other pen's its own way. A soft or firm preset, or a tuned curve, reshaped the ink but not the preview, so a soft brush pen's thick and thin strokes looked flatter than its preview's. Each pen now keeps to its style's law: the brush pen the square root of pressure, measured on the display itself while the owner drew; the marker and highlighter 0.8 to 1; the calligraphy and square pens none, as the square pen style ignores pressure (their width followed it before); the plain pens none. Brush settings › Pressure says so for those pens, and the presets stay for the fountain pen. Strokes already drawn keep their look.
- **Instant ink says what its brushes draw** on the Ink page: the pencil a steady line exactly as wide as set, the fountain pen up to 3 px wider as it follows pressure.

### Fixed

- **Nib: the fountain pen's preview is no longer wider than its ink.** The display draws its fountain preview 3 screen pixels wider than the width it's sent, and BOOX Notes draws its own fountain ink 3 pixels wider to match. Nib sent the same width but drew its ink without those pixels, so the preview stood up to twice as wide as the stroke that replaced it, and swelled with pressure while the ink, held at its 2 px floor, hardly changed. The fountain pen's ink now carries the same 3 screen pixels at the zoom you write at, with its floor and its thinning at speed measured on screen too, so it follows the preview at every pressure. Measured on the tablet: a 4 px fountain pen now lays down 6.5 px at full pressure, where it laid down about 3.6 px. Strokes already drawn keep their look, and a size set for the fountain style in Diagnostics › Match preview starts again from 1, once.
- **Nib: the ballpoint previews at its own width**, in the pencil style as BOOX Notes previews its ballpoint, rather than in the fountain style, which drew it 3 px wider. The dash's stand-in style is the pencil style too, for the same reason.
- **Nib waits until the display has the frame with your last stroke** before the preview is replaced. It used to assume that one screen refresh after drawing was enough; now SurfaceFlinger itself says when it has taken the frame (Android 13 and later), so a stroke just lifted can't vanish for a refresh and come back when the preview is swapped. Checked on the tablet: SurfaceFlinger reported every held stroke's frame.
- **Diagnostics pages that aren't about the fountain style** preview their fineliner ink in the pencil style, so their preview matches the stroke that replaces it.
- **Diagnostics: a band's stroke no longer goes missing after a few strokes.** Each band redrew every stroke in every frame; with the stipple pencil's tens of thousands of dots, each frame came later than the one before, and by about the sixth stroke later than the release waits, so the display was given the frame without the newest stroke until another one came along (owner's report and log, 2026-10-07). Each finished stroke is now recorded once and replayed in every frame. A first fix in 0.3.0-test.8, a kept bitmap of the whole page, made it worse, since every stroke made the GPU take the whole page again: each stroke vanished and came back.
- **Nib: long pencil strokes are committed faster.** Each tile now replays only the stipple stamps that reach it, instead of working out the whole stroke for every tile it crosses (a long stroke took 150 ms on the tablet).

### Research

- **Why BOOX Notes' preview and ink look seamless.** Its fountain pen sends the display the pen's width, then draws its ink with the newer of BOOX's two fountain algorithms at that width plus 3 screen pixels (`FountainShapes.createNeoPenV2`, a constant named `FOUNTAIN_PEN_V1_COMPENSATION`). The older algorithm, measured with penlab, is `2 + (w + 1) × pressure²` whatever its sensitivity, speed or minimum width, so the display, whose preview thins with sensitivity, isn't drawing it: it draws the newer law 3 px wider. Four earlier observations on the tablet agree, among them a fineliner previewed in the fountain style with no pressure response looking "much thicker" than its ink. Calligraphy (twice the width) was already matched.
- **BOOX Notes' pens, mapped to the display's styles.** Its pencil (shape 2, `NormalPencilShape`) is a plain round line, previewed in the display's pencil style, which draws a plain line too, so the two match by construction. Its only textured pen, the charcoal (shape 22, `CharcoalScribbleShape`), is previewed in the charcoal style (charcoal v2 for its second texture) with the tilt parameters on where the device supports them, and drawn by its own charcoal renderer (`ShapeFactory`, `NoteRenderUtils`). The owner finds every pen in Notes previews about 99 % like its ink. Nib's pencil, grainy and broadened by tilt, is previewed in the plain pencil style, so it can't look like its ink: the display's only textured previews that follow tilt are its two charcoal styles.
- **On the Note Air6 C, BOOX Notes doesn't refresh after each stroke.** Its pen-up grayscale refresh is off on devices marked `vendor.onyx.tablet`, which this one is. It computes each stroke's ink point by point as the pen moves, draws it into the page at pen-up, and shows it at the next break.
- **The display's own preview widths, measured while the owner drew.** The kernel logs each 20th preview update with its rectangle; paired with the pen's own pressure, they show the plain pencil style drawing exactly the width it's sent, and the brush style following BOOX's brush law, `2w·√p`, as Nib's brush pen ink does. The fed-stroke width calls return nothing on FW 4.3.
- **The display's own preview can't be drawn without the pen.** The calls that feed it points from an app (`moveTo`, `quadTo`, `penUp`) are accepted on FW 4.3 but draw nothing, and the display reads only the pen's own input node. Preview checks stay with the owner; everything on Nib's side of them can now be checked with Android's stylus input command.

## [0.7.2] (2026-10-05)

A battery pass over the app's own background work, measured on the Note Air6 C from three and a half days of the tablet's own battery history.

### Changed

- **Live updates stop being a one-minute habit on battery.** At the one-minute step the live screen woke the panel 1 384 times in 32 hours — 98.7 % of every panel wake on the tablet in that charge cycle — and the framework billed the app 50.8 mAh of panel power for it, 38 mAh a day. One minute is still offered, and still means one minute while charging; on battery the shortest step is 5 minutes, which gives back about 30 mAh a day. The Sleep page says so under the choice.
- **The live screen's wake lock is held for 4 seconds instead of 8.** Measured: the display is back in doze 1.2–1.6 s after each tick, while the lock stayed held for a mean of 6.68 s — 1 392 holds totalling 2 h 35 m in 32 h, 98.6 % of all partial wake lock time on the tablet. Five of those seconds bought nothing.
- **Every live update logs how long its render took**, so that 4-second budget can be checked against real numbers instead of assumed. A render that ever comes near the limit is logged as a warning rather than failing quietly.

### Fixed

- **The battery log's two frontlight columns are filled at last.** Both sysfs nodes are root-only, so the per-row plain read always failed and the columns were empty in all 957 rows of September and October 2026. The row now reads them through Shizuku, exactly as the three-hourly snapshot always has, and caches the answer for five minutes so the shell service is not bound for every row.
- **A night with no live updates is no longer reported as a fault when the step in force was longer than the one chosen.** On battery a one-minute choice runs at five minutes, and the check for a missed update was still measuring against one minute.

### Research

- **What the tablet's battery actually does.** From its own records over 3.4 days: reading manga draws 229–551 mA depending on the session, with a five-session average of 291 mA; the whole-device idle floor is 10.2 mA and the worst measured idle window 63.2 mA, tracking the Wi-Fi radio; AOSP's own model can name only 507 of the 1 442 mAh a charge cycle drains, so most of the energy goes somewhere unmeasured. Before this release the suite's live sleep screen accounted for 98.7 % of every time the tablet lit its panel.
- **Two notes earlier in this file are corrected by that measurement.** The 0.7.0 note that "an hour of sleep used about 1 % of battery" describes the whole tablet asleep, not this feature: the one-minute step itself measured about 1.6 mAh an hour, 0.04 % of the battery. And the 0.5.0 note that the battery cost "isn't measured yet" now has a number.

## [0.7.1] (2026-10-04)

The transparent sleep screen, made to fit the panel it lands on, and what a full sweep of the code and the tablet turned up. Tested on a Note Air6 C with firmware 4.3 (Android 16, build `0916`): the plate Over Transparent writes was measured on the tablet and sits entirely inside the band Boox keeps — before this release 76 % of it was cut away when the tablet slept on its side — and both orientations publish the picture in their own shape. The transparent sleep screen itself, and the route that needs no Shizuku, are still to be seen on the tablet: Boox's own screensaver style has to be chosen by hand for the first.

### Added

- **Over Transparent keeps clear of what Boox cuts away.** Boox decodes the sticker at the panel's size in the rotation the tablet sleeps in and keeps only the middle 0.75 of its long side (read from the decompiled `com.onyx`), so a plate near an edge disappeared when the tablet slept on its side. Every plate is now drawn inside the square that survives either rotation, its soft edge included. One sticker file is right in both orientations, and a plate no longer collides with Boox's clock.
- **Over Transparent without Shizuku.** The plate is written through Shizuku when it runs, and otherwise by the app itself: allowing pictures on the Sleep page lets it find the sticker Boox saved, and one tap asks Android for permission to write that picture (`MediaStore.createWriteRequest`). The page says which route is in use and what it needs. The write is a copy beside the target and a rename, and the size is read back afterwards, so Boox never decodes half a picture.
- **A re-pick in Boox is noticed.** A newer `sticker_*.png` than the one the app remembers means the owner chose again in Boox: the app follows the new sticker, puts the old file back the way Boox made it, and keeps a list of every sticker it has written, so Restore returns all of them rather than only the newest.
- **The Sleep page names the sticker file it writes**, and points at Boox's own *fit* scale setting for the style, which shows the whole sheet instead of the middle of it.
- **A plate render test** (`hub/src/androidTest/.../SleepOverlayTest.kt`) paints every plate at the panel's size, checks that no ink at all lands outside the band Boox keeps, and writes a PNG per plate — the sheet, and the same sheet cropped the way Boox crops it — so the composition can be looked at without a sleep. `.\gradlew.bat :hub:connectedDebugAndroidTest` runs it on a device or emulator.
- **Tests for the crop arithmetic** (`SleepCropTest`) and for what counts as a busy update (`AppUpdateTest`).

### Changed

- **Sleep live ticks log their skew.** Each tick records how late past its scheduled minute it fired, so a firmware that holds alarms shows up as late ticks instead of looking like the app missed them. Logging only; the schedule is untouched.
- **Over Transparent does no work it cannot use.** A sticker plate no longer renders and encodes the other orientation, and a rotation no longer writes the sticker through Shizuku: the plate is already right in both rotations.
- **The README, the landing page, the design doc and the evidence log** now carry the crop rule, the three `onyx.action.SCREENSAVER` types, where the Transparent snapshot is taken and what the dream's refresh does and does not reload, each with how it was read.

### Fixed

- **The Sleep page said a plate was live while nothing of ours was on the screen.** Boox's screensaver style is Boox's own choice and the app can't read it, so applying Over Transparent now says so plainly instead of claiming the face is the sleep screen, and the mode's steps warn that a switch from Sleep image leaves the last picture in place — a portrait picture on a tablet that sleeps on its side is scaled up and cropped, which is what the owner saw on the tablet while this release was tested.
- **Two BooxUltimatum pictures could pile up in the gallery.** A picture the app still owns is adopted again when its remembered row is lost, rather than a `name (1).png` copy being made beside it; and when the plain name was taken by a picture the app can no longer write (an older copy's row, left by the move to the release-signed build) the reason is logged and the Sleep page says the older file is the owner's to delete in Files.
- **Instant ink could die for the rest of the session.** The pen reader was restarted at most five times and the count was never reset, so five losses spread over a day left the service reporting *No pen* for good. A reader that lives a minute now counts as healthy and starts the count again.
- **Instant ink's notification could not be seen.** It carries the only *Turn off* and *Recover screen* keys outside the app, and Android 13+ hides notifications unless the owner allows them — which the hub never asked for. The permission is now declared and asked for when Instant ink is switched on, with a line on the Ink page while it is missing.
- **Restore put the tablet in a state it did not describe.** In Over Transparent mode, Restore switched Boox off the Transparent style and cleared the journal before the sticker was copied back, so a failure left the plate showing while the app said it was off. Boox's own sticker now goes back first, and the style is only given back in Sleep image mode, where the app set it.
- **One failed update check silenced updates for a day.** The last-check time was written before the result was known, so an offline check counted as a check. Only an answered one does now.
- **Battery drain could be divided by zero.** When the charge counter read 0 the derived capacity was 0 too, and every rate became infinite. A zero capacity now falls back to the rated one.
- **A face could print "0 %" for a battery it could not read.** An unsupported property answers `Integer.MIN_VALUE`, which the reading clamped to 0. It is now treated as unknown: the battery line says so and the gauges and figures are left out.
- **Updates while asleep left about 18 MB of garbage per refresh.** Each face was drawn into a fresh panel-sized bitmap that was never reused or freed; two buffers now alternate, so a whole night allocates two.
- **A failed rotation-ahead render was invisible.** The cache write returns silently on a rename failure, so the fault was never seen; it is logged now.
- **Two taps on Install could start two installer sessions** for one release: Android's confirmation screen did not count as busy.
- **The home screen's loader thread outlived the home screen.** Its queue holds work that captures the activity, so a finished home screen was kept alive by a parked thread; the model now closes both it and its handler.
- **The Tweaks page read the journal once per row while drawing**, on the main thread. It is read once for the page now.
- **The landing page claimed more than the README.** It said instant ink was "confirmed" on a Go 10.3 Lumi and a Note Air 2 Plus, where testers had reported it had no effect; it now says what the README says. Its 0.6 label for Nib, and its "debug-signed for now" note about releases, were stale too.
- **The README disagreed with itself on the version** (badge 0.6.0, status line 0.5, download 0.7.0) and on signing, and `PRODUCT.md` still said no first-party battery measurements existed. All three now read as the released truth.

## [0.7.0] (2026-10-01)

Steadier sleep and ink, and a home that keeps frozen apps visible. Tested on a Note Air6 C with firmware 4.3 (Android 16), with the 1-minute live step and instant ink checked on the tablet by the owner.

### Added

- **A Clean screen tile and key** (Quick Settings, and the Instant ink page). They clean all ghosting off the panel in one pass, the way NeoReader cleans a colour panel. The tile waits until Quick Settings has closed.
- **Sleep live updates every minute.** The *While asleep* step now offers 1 minute, for checking that updates arrive without waiting through a 5-minute step. Checked on the tablet: the 1-minute step arrives, and an hour of sleep used about 1 % of battery, sometimes one hour, sometimes two. (Corrected in 0.7.2: that ~1 % an hour is the whole tablet asleep. The one-minute step itself measured about 1.6 mAh an hour, and it now runs only while charging.)
- **Home shows Boox-frozen apps instead of hiding them.** Packages Boox froze kept a launch entry stock still opens, but Android hides them from launchers, so Word, Firefox and KOReader vanished from home and search on a reporter’s Lumi (issue #3). The drawer now lists them dimmed with a frozen tag (checked on the tablet with a disabled app), opening still works, and the app panel explains where to stop Boox freezing them again.

### Changed

- **Instant ink batches strokes.** Quick strokes now share one hold, and the app’s own ink replaces the preview once the pen pauses. You choose the pause (0.4 to 2 s, 0.8 s by default), or it happens when the pen leaves, the eraser end comes near, you switch apps or the screen locks. The default pause was half a second before, and the app’s frames went through at each one; the longer default and the longer choices keep more quick strokes in one hold. Each hold is logged with its stroke count and why it ended. Checked on the tablet: instant ink works.
- **Instant ink's recovery** (the Ink page, the notification, and home's check for a leftover session) also clears the display's fast mode, excluded areas and pen settings, and turns finger touch back on. If the hub dies mid-session, its next start ends the session.
- **The Ink page names the computer command for usage access.** On firmware where the switch refuses, it now shows `adb shell appops set app.booxultimatum GET_USAGE_STATS allow` (checked on the tablet).

### Fixed

- **Sleep live updates survive one missed tick.** The alarm receiver re-arms the next update before handing the tick to the service, so a tick that finds the service unbound no longer ends the whole sleep’s chain.

### Research

- **The firmware's full call table, read from the decompiled framework** (`captures/`, read-only; only numbers and short signatures kept): pen-up (16711784) and app-died (16711717) beside the session calls; fed strokes returning the display's computed width; the bitmap, region-config, bypass, turbo and dither payloads; the SDK opening with style 0 and pen state 1 and closing through pause to stop, as `kit:ink` does. NeoReader's wait-for-update is a timed sleep (150 ms minimum, 200 ms on its pen path), not the firmware call. Open tablet probes: fed-stroke widths, pen state 4, eraser painter ids.
- **BOOX's apps hold the app's frames for a whole writing session** (traced on the tablet). In Notes and NeoReader, three bursts of quick strokes with pauses between them produced about 45 preview updates and a single release, when the page was left. The e-ink controller switches to its handwriting scheme once. Nib 0.2 released after every stroke, and the controller switched schemes twice per stroke, which is the lag felt between quick strokes. The native apps release only at breaks: a menu, undo, a pan or zoom, the eraser, leaving.
- **BOOX's pen library measured on the tablet** (penlab, `tools/host/penlab`): the width laws of the fountain, brush, marker, ballpoint and calligraphy, the pencil's opacity, and the charcoal's tilt curve. Only the numbers are kept, in `docs/09-ink.md`. Fast mode, the deep clean and finger-touch areas were also checked from the shell.
- **The display keeps several excluded areas in its multi-region mode** (tested on the tablet with two), so an app can keep all its controls clear of the preview at once.
- **The display's own geometry and pen settings, read back from the tablet:** the panel-to-screen matrix, the digitizer's range, and each preview style's parameters (the fountain's pressure sensitivity and smoothing, the charcoal's tilt, the calligraphy nib's angle). The pen reports tilt, which Android passes to apps.
- **From the decompiled apps and framework**, each still to be tried on the tablet:
  - pictures drawn straight into the display's layer during a hold, which Notes uses to keep its toolbar current;
  - a pen configuration per part (tip, eraser end, side button);
  - the fast mode used while the page moves;
  - update modes by number;
  - finger touch switched off in areas, which Onyx also documents for apps;
  - the widths the display computes for each point.

  The final ink of the native pens is computed in libraries an ordinary app can't load, so Nib keeps its own engine, tuned to the same parameters.

## [0.6.0] (2026-09-28)

BooxUltimatum becomes a suite: the hub you know, a first separate app, Nib 0.2.0 for drawing, and a kit of libraries they share. Tested on a Note Air6 C with firmware 4.3 (Android 16), with a real pen for Nib, and on an emulator shaped like it. Known limits: Nib's preview can still look a little wider than the stroke (Diagnostics › *Match preview* tunes it), the display's preview styles 3 to 7 are still unverified and stand-ins show instead, and neither app has been tried on another Boox model.

### Added

- **Nib's new look and tools.** The canvas fills the screen, with the page lying on a grey desk, and the tools float over it like cut cards: hard black outlines and solid shadows, which stay crisp on e-ink.
  - **The editor:** a pill with Library, Undo and Redo, and one with Brushes, Colour, Layers and the menu. A tool rail holds six pen slots, each drawn as its own stroke, the eraser, lasso, eyedropper and hand, and upright size and opacity sliders. A view chip shows the zoom and the turn, with *Reset view*. There's also a full-screen mode, and the rail can move to the right for left-handers.
  - **Panels** open next to their key. Drag them by the header, pin them to keep them open, and they remember where they were in each orientation.
  - **Every brush shows itself:** the Brushes panel draws each brush's own sample stroke. Brush settings has sliders with − and + keys and typed values for width (with a dot to scale), opacity, pressure (with its curve), smoothing, texture, nib angle, speed and taper.
  - **Colour:** a saturation square and hue strip, a palette tuned for Kaleido, recent colours, hex entry and an eyedropper.
  - **Layers:** thumbnails, opacity, Normal, Multiply or Clip, and keep-transparency.
  - **Turn the page** with a two-finger twist or the hand tool. It snaps upright within 5°.
  - **The lasso** moves, scales and turns strokes, duplicates, recolours or deletes them, and moves them to another layer.
  - **Also:** paper colours and guides (dots, grid, lines); exports with paper, transparent, or each layer as a PNG in a zip; and a straight line when you hold the pen still at the end of a stroke.
  - **The library** has search, sorting, a New card with page sizes (including custom px or mm), and choosing several drawings at once.
  - Everything is undoable, and drawings from 0.1 still open.
- **A font manager** (System › Fonts › Installed), which opens first once anything is installed. It lists every font BooxUltimatum installed: set in its own face, with its styles, size, where it's in use and a lamp for on or off.
  - **Turn off and on.** Turning a font off hands every use back first: the tablet font goes back through the usual restore, the home screen and this app to their own fonts, the sleep screen to the tablet font. The files are then kept aside, so nothing offers the font. Turning it on puts it back.
  - **Delete** does the same hand-back, then removes every copy BooxUltimatum made. Fonts in NeoReader's folder that came from elsewhere are listed but never touched.
  - Also: *Delete unused fonts*, *Turn all off*, sorting, filters, pages, *Use for → Sleep screen*, and an *Installed* filter in the browser.
  - Every change is journaled.
- **Storage** (Device › Storage). It shows what each suite app keeps (logs, crash reports, cache, downloaded updates, shared exports, and your own data such as drawings, fonts and the battery log) and clears temporary files, or logs and reports, per app. Your data is counted but never cleared.
- **Each suite app keeps its leftovers bounded by itself.** Cache files go after three days or past 64 MB, downloaded updates after a day, and shared exports after a week (keeping the newest five). Logs already stay under 8 MB and two weeks.
- **Nib, a drawing app of its own.** It uses Boox's instant pen preview in its own window, like Boox Notes does, with many more brushes, very fine widths and unlimited layers. It installs and uninstalls on its own and works without BooxUltimatum. See `docs/08-nib.md`.
- **A Suite page** (Suite › Apps and modules). It installs, opens, updates and uninstalls the suite's apps, and lists the modules built into BooxUltimatum: Home screen, Sleep screen, Instant ink and Battery log.
  - **Removing a module stops it and undoes what it changed.** The home goes back to Boox, the sleep and power-off screens go back to Boox's own, Instant ink turns off and its Quick Settings tile goes away, and the battery log stops recording.
  - **Its pages leave the menu until you add it back.**
- **Logs for every suite app, in every build.** Each app keeps a logbook of what it did and what went wrong, including crashes and the reason Android gave for each stop, for about two weeks. Device › Logs shows the latest entries, turns on detailed logging for 24 hours, and shares one zip with every suite app's logs. The logs hold no drawings, typed text, or account or network names, and nothing leaves the tablet unless you share it. Problem reports now quote the logbook instead of Android's raw log.
- **Test builds.** *Offer test builds* on the Device page lets the hub install unfinished builds published for checking on a real tablet. They're off by default, and a release always replaces its own test build.

### Changed

- **The menu is five sections instead of eleven pages:** Overview, Suite, Battery, System and Device. A section with several pages shows them as tabs. Links from the home screen, the Quick Settings tile and notifications still open the right page.
- **Home screen switching has its own page** (Suite › Home screen), moved from Settings.
- **The updater looks after every suite app.** It reads more releases, orders test builds correctly before their release, and still checks each APK's SHA-256, package, version and signing key before Android installs it.
- **Instant ink steps aside for suite apps,** as it does for Boox's own, since Nib drives the pen preview itself. Suite apps can't be picked for Instant ink.
- **For developers:**
  - The code is split into modules. `hub/` (formerly `app/`) and `nib/` are the apps, `nib-engine/` holds Nib's drawing model in pure Kotlin, and `kit/` holds the shared libraries (`core`, `log`, `ui`, `ink`, `update`). `docs/07-suite.md` explains how they fit.
  - Unit tests cover the logbook, the release feed and version order, the pen session's display calls and Nib's engine, and CI runs them on every push.
  - `tools/dev/publish.ps1` publishes a release or a test build of either app, with its checksum and R8 mapping file.

### Fixed

- **Home: a faded, shifted copy of the home screen could show under it, and the wallpaper sometimes didn't show.** When the screen turns off, Android keeps a picture of the home screen, and on unlock it can show that picture as a placeholder. Seen through home's transparent wallpaper mode, the picture was a frozen copy from the moment the tablet slept, shifted by the status bar. On other unlocks its white background hid the wallpaper. Home now opts out of those pictures and placeholders, and declares its wallpaper from the start. It's in every refresh mode because it isn't an e-ink effect.
- **System › Tweaks and System › Apps could load forever** once Shizuku was in use (checked on the tablet: with Shizuku running, both pages now load at once). A shell command that never finished blocked the page for good, and a Shizuku service that couldn't be reached cost every call its own ten-second wait.
  - Commands now always time out, and a service that can't be reached makes calls fail at once for a short while.
  - Background restriction is read for every app in one call instead of one call per app.
  - Slow pages and failed commands are logged.
- **Nib: the preview stroke was wider than the stroke that replaced it.** The preview is now sent at the brush's width at your usual pressure, which Nib learns from your strokes, and Diagnostics › *Match preview* tunes it per preview style. On the tablet the preview matched the stroke in the three styles checked, with no extra factor.
- **Nib: the first stroke could lose its start.** The display session now opens drawing rather than paused, and it no longer pauses when the pen leaves hover range over the canvas. On the tablet, the first strokes after opening were whole three times out of three.
- **Nib: a stroke started just after the pen passed over a panel could lose its start.** Nib used to pause the pen preview over its floating panels and resume it at the canvas, and the resume came too late for a quick stroke. Now the preview keeps running and the display is told to leave out the panel under the pen, so the panel stays clean and the next stroke starts at once.
- **Nib: Diagnostics showed the first probe's bands on every tab** and logged no answers for the others. Each tab now has its own surface. The Styles probe sizes its previews like the editor does, so it compares shapes rather than widths.
- **Nib: the marker and highlighter previews didn't show in most colours.** The display drops a translucent preview in any colour but grey or yellow. They're now previewed in solid colour, which covers what's under the stroke until you lift the pen. Settings › Display preview can switch them to a see-through grey as light as the colour instead. Diagnostics has a *Marker colours* probe for this.
- **If Nib was stopped in the middle of drawing, by an update or a crash, the pen preview went on drawing over every app, the home screen included,** until something reset the display. Nib now notes when it holds the display, and its next start ends a session left behind. The home screen also ends any session still drawing a moment after it appears.
- **Fonts › Use for the home screen now switches the home screen's font;** before, it only saved the file. Removing a font from NeoReader no longer removes other fonts whose names start the same way.
- **After a Boox app, Instant ink could open a new session instead of taking over the paused one**, when the display still reported the pause as in progress, and then miss that first stroke.

### Research

- **Region exclusion works on firmware 4.3** (tested on the tablet). One call tells the display to leave a rectangle out of the pen preview: it keeps only the last rectangle sent, an empty list clears it, and it can be given in screen coordinates, which the display turns into its own. Nib uses it for its panels. See `knowledge/experiments.md`.
- **The display's marker style drops translucent colours** (tested on the tablet): at half alpha it shows only greys and yellow, while opaque colours show, very pale ones excepted.
- **The display doesn't notice when the app that opened a pen session dies** (tested on the tablet): the session goes on drawing until any app sets the pen state to stop.
- **Android's list of background-restricted apps comes back one package per line**, which is how the one-call read above parses it.
- **The in-app updater works end to end.** The published 0.5.0 found 0.5.1, downloaded it, checked it and handed it to Android's installer, which updated in place after one "allow installs from this app" prompt. The installed APK matched the published file byte for byte.
- **Firmware 4.3's display helper offers many more calls than Instant ink uses,** read from the decompiled framework: a full refresh, refreshes with a chosen mode, region exclusion, strokes the app feeds itself, stroke parameters. Its eight preview styles are numbered 0 to 7. None of the new calls has been tried on the tablet; Nib's Diagnostics page probes them.
- **A study of steffest/Boox-EinkDraw,** a drawing app for the Note Air4 C. It has no licence and depends on Onyx's binary SDK and a copied system library, so Nib is a clean-room design. Its open zoom problem (the preview stops matching the stroke) shaped Nib's rendering.

## [0.5.1] (2026-09-27)

A steadier Instant ink, rebuilt from measurements with a real pen: the first stroke is previewed, the preview never sticks, and it can be switched from Quick Settings. Tested on a Note Air6 C with firmware 4.3 (Android 16), in Sketchbook and alongside Boox Notes.

### Added

- **An Instant ink switch in Quick Settings.** Turn it on or off without leaving your drawing app. The Ink page has an *Add to Quick Settings* key, and with no app chosen yet the tile opens the Ink page.
- **Turn off and Recover screen on Instant ink's notification**, one pull-down away while you draw.

### Changed

- **Instant ink keeps its display session ready.** It opens as soon as Instant ink is on and waits, paused, whenever the pen is away or another app is in front, then resumes the moment the pen comes near a chosen app. The first stroke now gets the preview: after unlocking, after tapping into the app with the pen, and on quick strokes. Before, the session opened only as the pen arrived, and the display missed the stroke that followed at once.
- **The "While drawing" choice is gone.** The display holds the app's own drawing back while the pen touches, whatever the app does, and letting it through mid-stroke ended the preview. So "Show both" could never show both. The app's brush and colour now always take over after the lift, as *Show only the preview* did.
- **Turning the tablet no longer restarts the session**, since its region already covers both orientations.
- **Boox's own apps are left alone.** Instant ink pauses over them and never ends a session there, since Boox Notes and others run sessions of their own.

### Fixed

- **With "Show both", the black preview stayed on screen for good** and the app's own drawing was held back behind it.
- **The first stroke after unlocking had no preview.** Instant ink now pauses at screen off and resumes, instead of ending and reopening.
- **A quick first stroke lost its touch** while the pen reader was still finding which input is the pen.
- **Recover screen while Instant ink is on** now resets the service's own record too, so the next stroke starts cleanly.
- **A session left behind by an earlier run** (after a crash or an update) no longer keeps the app's frames held: it's cleared when Instant ink starts over this app or a chosen one.
- **The pen reader restarts itself** if its input node goes away, instead of going quiet.
- **The Ink page shows the right state** after the Quick Settings switch or the notification changed it.

### Research

- The firmware holds app frames from each touch by itself (SurfaceFlinger's `HandlePenTrigger`) until `ENABLE_POST` lets them through again. A hold-and-release pulse replaces the preview even when nothing held the frames.
- Letting app frames through while the pen still draws ends the preview for the rest of that stroke.
- A session started after the touch has begun misses that stroke, and one started about 35 ms before it can too. A paused session resumes instantly, even at the touch. On a quick stroke the pen hovers only about 45 ms before touching, and a quick first touch comes in the same batch as the hover.
- A paused session is quiet in other apps: no preview and no held frames. Boox's system app stops the session when Boox Notes opens, and Notes leaves its own session paused when you switch away.

## [0.5.0] (2026-09-27)

The sleep screen now updates while the tablet sleeps, with twenty-one faces to use it. Instant ink explains itself on other Boox models, and the app can update itself and file reports. Tested on a Note Air6 C with firmware 4.3 (Android 16).

### Added

- **Faces made for updates while asleep.** Three new faces read what a sleeping tablet can truthfully say every few minutes, each with its own portrait and landscape layout:
  - **Dial:** a Braun-style wall clock with the date, time asleep and the battery.
  - **Clock:** the time as large as the panel allows, with time asleep, the battery and the next event along the foot.
  - **Monitor:** a readout of the sleep itself, with how long, the battery on a tuning scale with what it has used and its rate, the next event counted down and the next alarm.

  Each carries an "Updated 10:25 · every 5 min" line. Without updates while asleep, they show the moment the tablet was put down and say so.
- **The Sleep page puts live first.** Live faces lead the picker with a *Live* tab. *While asleep* sits right under the faces. The preview shows a live face as it reads 1 h 25 min into a sleep. New installs start on the Dial.
- **Ten more faces**, nine of them made for updates while asleep:
  - **Cube:** a cube clock in real 3D perspective, with a cast shadow.
  - **Split-flap:** hours and minutes on flip cards.
  - **Dashboard:** tiles you choose, such as battery, time asleep, alarm, events, day progress, moon, weather and year.
  - **Word clock:** the time spelled out in a letter grid, in five-minute steps.
  - **Day ring:** the whole day on one ring, with events, night and the sleep so far.
  - **Timeline:** today as a line of events, with the sleep marked.
  - **LCD:** a Braun-style display with drawn seven-segment figures.
  - **Sky:** the sun's height through today, sunrise and sunset, and the moon's phase.
  - **Broadsheet:** a newspaper front page, *The Daily Standby*.
  - **Year:** the whole year as dots, and the only still face of the ten.
- **Options for individual faces**, right under the picker:
  - Dial styles: Braun, railway, all numerals, 24-hour.
  - 12- or 24-hour time.
  - The Dashboard's tiles.
  - Cube shading.
  - Word clock style and minute dots.
  - Day ring orientation and night shading.
  - Timeline span.
  - LCD slant and unlit segments.
  - The Broadsheet headline.
  - The Year layout.
- **The face picker is split** into *Live faces* and *Still faces*. Tap the preview to see the face at full size, with the time it took to draw.
- **What faces can know:**
  - The moon phase, worked out on the tablet.
  - Sunrise and sunset for the home screen's weather city (never GPS).
  - The week number and day of the year.
  - The home screen's cached weather, with the time it was read. Nothing is fetched while the tablet sleeps.
- **Live sleep screen (While asleep).** The face can now update while the tablet sleeps, every 5 to 60 minutes, so the date, battery and agenda stay true, and Boox's charging bar is covered. It's off by default. There are options for charging only and for no updates at night. It's been verified on battery on the Note Air6 C: the face goes up a few seconds after sleep and redraws at each step. It needs three things, all allowed on the tablet: an accessibility service (it only holds the picture and can't read the screen), background use, and exact alarms. The Sleep page lists each with a status lamp and a key. (Measured in 0.7.2: about 1.6 mAh an hour at the one-minute step, and a fifth of that at five minutes.) The battery cost isn't measured yet.
- **In-app updates.** The Device page's *This app* plate checks GitHub Releases, at most once a day when the app opens or when you ask. It downloads the APK, checks its SHA-256 and signing key, and installs it through Android's installer. Development builds explain that they update from the computer instead.
- **Report a problem or idea.** A form on the Device page fills in the GitHub issue form, or copies or shares the report. You pick what to include and can preview each part: device, app and access, feature status, input devices, battery, and this app's recent log. Nothing personal is included, and nothing is sent until you press a key.
- **One answer to "which tablet is this".** A single device profile recognises Boox from the build and from Boox's system app, and takes the pen from Android's own list of input devices. The launcher, the Apps page, Instant ink and reports all use it.
- **Instant ink diagnostics.** The Ink page shows the pen's input device, the display route, the pen's pressure range and a live pen test, so a report from an untested tablet says what's missing.

### Fixed

- **Instant ink stayed "Ready" and never switched on without usage access.** Android reports no foreground app without it, and raises no error. The Ink page now checks for it and opens the permission page, and the README no longer lists Instant ink as needing nothing.
- **The pen could be misread on other models.** Android doesn't let apps read the kernel's input device names, so 0.4 always used `event5`, which on other tablets can be a different device. The app now listens to every readable input node, takes the one that reports a pen tool, and remembers it.
- **On tablets other than Boox:**
  - The Apps page opened on an empty *Boox* filter.
  - The Boox shelf widget was offered and placed by default.
  - The Sleep and Ink pages, which need Boox firmware, were shown.
- **Large system fonts:**
  - The left rail couldn't scroll, so its last tabs were unreachable on a 7" tablet.
  - The clock's time overlapped its dial.
  - Calendar days were clipped.
  - Home widget text now follows the system font size up to 115 %.
- **Background work when BooxUltimatum isn't the home screen.** Settings › Home screen now says when Boox's restriction could stop the sleep screen's refreshes and the battery log, and links to the switch that lifts it.
- **The live face now goes up a few seconds after the tablet sleeps**, not only at the first update, and it carries on if the app is updated while the tablet sleeps.
- **The status bar's battery percentage** can't be shown without the battery icon, because Android draws the figure inside the icon. The Appearance page now says so instead of offering a switch that does nothing.
- **The Clock face** no longer cuts its readings short in either orientation. The **Monitor** face fills its landscape layout.

### Research

- **The sleep screen is Onyx's doze dream.** Any app can make it wake the display with `onyx_dream_refresh`, and only an accessibility overlay shows over it while the tablet is locked.
- **Boox's power manager clears wake-up alarms during sleep** for apps that aren't on its full-access list. An app joins the list when its background usage changes to allowed.
- **Boox's charge limit is fixed at 80 %.** Other levels would need root: the threshold files can't be read even by the shell, so Shizuku can't change them.
- **Apps can't read `/sys/class/input`** (SELinux), but they can read the `/dev/input` nodes. Reports from a Note Air 2 Plus and a Go 10.3 Gen II Lumi (#1, #2) led to the Instant ink fixes above.
- **Agent Skills for anyone working on the project with an AI agent**, in `.agents/skills/`: tablet testing, the firmware interfaces found so far, how sleep faces are built, and building and releasing. `tools/host/ui.ps1` drives the app over adb for tests and screenshots.

## [0.4.1] (2026-09-27)

### Fixed

- **Boox App Freeze is now always one tap away.** It's in BooxUltimatum's Settings hub (search "freeze"), and on every app's page whether or not Shizuku is running. In 0.4.0 the button only appeared when Shizuku wasn't running.

## [0.4.0] (2026-09-27, the first public preview)

The first build published as an APK. It folds in the research from the Reddit launch thread, so the answers to it are fixes and features rather than apologies. Tested on one Note Air6 C, firmware 4.3, Android 16.

### Added

- **Instant ink** (Ink destination, experimental). While an app you pick is in front, the display draws the pen stroke straight onto the panel as Boox Notes does, and the app's own stroke replaces the preview half a second after the lift. It needs no root, no Shizuku and no change to the app. Checked with a real pen in Sketchbook:
  - Boox's display service can hold an app's frames back while the pen draws and let them through after the lift. That swaps the preview for the app's stroke without closing the pen session.
  - The frames are held from **hover**, as Onyx's SDK arms at hover, rather than from pen-down. The one stroke in ten that used to lose its first millimetres of preview no longer does.
  - The stroke is sent as **style, then width, then colour**, after the session starts. Choosing a style resets the width to its default, so the width setting had never applied before; it does now.
  - The preview region is a square as large as the panel's long side, because the service reads it in the panel's landscape frame. A portrait-shaped region missed the bottom quarter.
  - The route check also asks for the pen's pressure range, a device constant, so firmware with different codes fails the check instead of silently drawing nothing. A held side button counts as the eraser.
  - It tries Onyx's own firmware helper (`android.onyx.ViewUpdateHelper`, the class the SDK calls) first, then direct display calls. On FW 4.3 Android blocks the helper for third-party apps, so the direct route is used; the Ink page shows which one.
- **Power-off screen.** Sleep › *Use as power-off screen* makes the chosen face what the tablet shows when switched off, through the same Boox broadcast with type 17, in portrait and without the battery and put-down time. Boox confirms it saved the picture; how it looks at a real power-off is still to check.
- **Works without Shizuku** in more places:
  - **The whole tablet's font:** the font is written to `Documents/BooxUltimatum/` through MediaStore and the switch is broadcast by the app itself. Verified with Shizuku stopped.
  - **Making BooxUltimatum the home screen:** opens Android's own Default home app page when Shizuku isn't running, still remembering the Boox home for going back.
  - **Background restrictions:** each app's page links to Android's App battery usage page ("Allow background usage", the same switch Boox turns off) and to Boox's App Freeze page.
- **Boox's hidden App Freeze page.** Firmware 4.3 still has the Freeze Settings page a Redditor described (Freeze new apps, Auto Freeze, a switch per app), but not in its menus. BooxUltimatum opens it directly. Thanks to the Redditors who described the freeze settings and the long-press Optimize › Others route.
- **Setup scripts** for owners with a computer: `tools/host/grant-permissions` grants the four one-time permissions, and `tools/host/start-shizuku` starts Shizuku after a reboot, each for Windows (`.ps1`) and macOS or Linux (`.sh`).
- **Screenshots** of the app and home screen in `docs/screenshots/`, taken on the tablet and anonymised.
- **A landing page and technical guide** in `site/`, published to GitHub Pages: what it does, the access levels, and how each part works, with links to the exact files.
- **GitHub project files:** issue forms (bug, device finding, idea), a pull request template, `SECURITY.md`, fuller contributing guidelines, a CI workflow that builds, lints and checks prose, and a Pages deploy workflow.
- **Release signing:** `-Pbu.signing=<properties>` signs with a key kept outside the repository. Without it, builds stay debug-signed.
- **A new icon.** An ordered-dither ramp: grey made only of black and white cells, the way e-ink draws it, with one 2×2 colour cell lit, since one Kaleido colour pixel covers four mono ones. It draws no outline of its own, so launcher masks never double it, and it has a themed single-colour layer. It was chosen from six concepts and replaces the needle-and-scale placeholder. The PNG versions are in `docs/brand/`.

### Changed

- **The in-app glyphs were redrawn as one family:** the same stroke, padding and optical size, true arcs, and legible at 24 dp and inverted in the selected rail pill.
  - Sleep is a properly built crescent with a lamp.
  - Fonts is a clean "Aa".
  - Settings is a gear rather than a sun that read as brightness.
  - The battery terminal, slider knobs, app grid gaps and chevrons were fixed.
  - The header's BooxUltimatum key uses the new mark.
- **The README explains Shizuku:** what it is, what each access level adds, and how to start it with the bundled scripts.

### Fixed

- **Corrected: "undocumented" was wrong for Instant ink and the sleep screen.** The fast pen path is a documented Onyx feature, offered to app developers through Onyx's pen SDK ([onyx-intl/OnyxAndroidDemo](https://github.com/onyx-intl/OnyxAndroidDemo)) for drawing inside their own app, and the screensaver broadcast is in the same SDK. What Instant ink adds is using the path on behalf of apps that don't include the SDK, and handing the stroke back after the lift. The README, the website and `THIRD_PARTY.md` now say so and credit the SDK. Thanks to the Redditor who pointed it out.
- **Corrected: the status bar claim.** Tablet-wide, BooxUltimatum shows or hides the system's status bar icons (and this needs only the one-time adb grants, not Shizuku). The custom Wi-Fi and battery designs are drawn in its own home header. Replacing the system's icon artwork would need a system overlay, which Android allows only with root.
- **Corrected: Freeze Settings.** An earlier note said the option wasn't on firmware 4.3; the page is there, only hidden from the menus.
- **Sleep screen after a rotation.** Turning the tablet and sleeping soon after showed the face cropped, because the face for the new shape was only drawn seconds later.
  - Each refresh now also prepares the other orientation, and a turn swaps it in at once.
  - A last check runs as the tablet starts to sleep.
  - Verified: rotate then sleep within 0.2 s in both directions, and rotate and sleep at the same instant from the lock screen.
- **The sleep screen style switch is never sent while the tablet is asleep.** Other developers report that doing so blanks the sleep screen to white; it now waits for the next wake.
- **Boox's bottom bar on the sleep screen** (battery and "Press power button to wake up") is now switched off through Boox's settings, and faces use that strip. Boox still forces the bar on while the tablet charges; the studio says so.
- A new version redraws the sleep face on its own after installing.

### Research

- Three research passes: Onyx's SDK and open-source apps that use it (Notable, CalliPlus's notes, KOReader, Readest), getting Shizuku through restarts without a computer, and e-ink UI and sleep-screen tools. The findings behind this release are in `knowledge/experiments.md`. Shizuku surviving restarts and a full-refresh key are planned for 0.5 and 0.6.

## [0.3.0] (2026-09-26)

### Added

- **Sleep screen studio** (Sleep destination). Your own sleep screen in your font, instead of Boox's presets.
  - Eight faces, each with its own portrait and landscape layout: Almanac, Instrument, Poster, Under the clock, Photo, Note, Return card and Minimal.
  - Boox reads the picture fresh at every sleep but never while asleep, so the studio redraws it while the tablet is awake (every 5 minutes by default, and on battery, time and rotation changes).
  - The picture is set through the same unprotected broadcast Boox Settings uses, sent from the app itself.
  - *Over Transparent* keeps Boox's Transparent style and lays a plate over it through its sticker file (needs Shizuku).
- **Swipe paging** on home and in All apps.
- A **BooxUltimatum settings key** in the home header, beside Boox Settings and Edit.

### Fixed

- **Battery log:** the "boot" rows were force-stops (Android 15+ sends the boot broadcast to a force-stopped app), so real boots are now told apart by the boot count. The log now records screen, plug and level transitions, front light, Wi-Fi and Doze state. Deep snapshots no longer start the Shizuku helper.
- The home footer and All apps key could vanish or slip down after an inset change, for example switching to gesture navigation. Home now pads only for the system bars, and panels with a text field rise above the keyboard.
- Long one-word app names shrink to fit instead of breaking mid-word.

### Research

- First battery analysis on FW 4.3:
  - Standby is already near the floor (0–12 mA).
  - Screen-on use (430–640 mA, with the processor awake 93 % of the time) is where the battery goes.
  - Doze is off at every boot by design; turning it on changes little, because Boox's own sleep already switches Wi-Fi off and suspends.
- Boox Notes' fast ink is drawn by SurfaceFlinger straight from the pen, and any app can switch that path on over another app (the basis of Instant ink).
- EinkWise's per-app handwriting mode was tried on Sketchbook and didn't engage. Its config was restored byte for byte.

## [0.2.1] (2026-09-26, feedback round)

### Added

- **Whole-tablet font without root.** Fonts › *Use on the whole tablet*, through the broadcast SystemUI handles for Boox Settings (`onyx.action.font.replace.system`). It has a weight choice, a journaled *Restore previous*, and a shortcut to Boox's font settings.
- **Boox apps in All apps:** Notes, Library, Storage, Shop and Boox settings, opened through the Boox home's own entry points.
- **All apps** sorts A–Z, by icon colour or by recent use, as a grid or a list (two columns in landscape).
- Round **glyph keys** for settings, edit, page turns, All apps and Close.

### Fixed

- **Text too thin:** the tablet font here is a variable Manrope whose default instance is ExtraLight. Home now loads the tablet font at every weight, and Appearance › Text sets a weight offset (one step heavier by default).
- The **Settings key** opens Boox Settings. The stock Android app is labelled *Android settings* and the Boox home *Boox home*, so no two icons share a name.
- **System wallpaper** shows through. **Label ink** follows the backdrop: white with a dark halo on dark pictures, black with a paper halo on light ones.
- **Status bar:** the firmware keeps status icons white over apps EinkWise tunes, so they vanished on paper. The app and home draw an ink strip under the bar.
- **EinkWise:** saving an EinkWise setting restricts the app in the background again, so home lifts that on every return.
- **Landscape:** app pages centre and widen to 1200 dp.

### Changed

- BooxUltimatum home became the **default home screen** on the owner's tablet, with the Boox home journaled and one tap away.

## [0.2.0] (2026-09-26)

### Added

- **Launcher:**
  - Folders, icon shapes, wallpapers, and a custom header with 8 Wi-Fi and 8 battery designs.
  - Boox widgets and a grouped widget picker.
  - A two-pane landscape layout, Shorter/Taller widget heights, and a top panel for typing.
- **Appearance** destination: system-wide status bar icons (`icon_blacklist`, journaled restore) and the home's look.
- **Battery log:** a non-wakeup alarm, CSV plus deep JSONL snapshots, a chart, and a one-zip share.
- **Google Fonts browser:** 1946 families with previews, a Vietnamese filter, and install to `/sdcard/fonts` for NeoReader, the home screen or the app.
- Weather with debounced city search and units from the city's country (Open-Meteo, credited).

### Changed

- The Shizuku helper process (about 66 MB) is released after 45 s idle. Measured: the launcher uses about a third of the Boox home's memory and 0 % idle CPU.
- Redrew the logo without a frame, so launcher masks don't double it.

## [0.1.0] (2026-09-25)

### Added

- The hub app:
  - The "Braun Instrument" design.
  - The tweak framework with a journal, and 19 reversible, tiered tweaks.
  - Apps search and per-app detail.
  - Battery drain measurement and wakeup sources.
  - The Settings hub, the Shizuku user service, and the first launcher.
- *Let your apps keep running*: Boox sets `RUN_ANY_IN_BACKGROUND=ignore` on apps you install, which is why music stops and screen sharing goes blank.
- Host tools: `recon.ps1`, `power-logger.ps1`, `pull-apks.ps1` and `start-shizuku.ps1`.
- Research docs: device research, product vision, reverse-engineering plan, architecture, and upstream survey. Package knowledge base seeded from the Note Air 3 C community analysis.

### Decided

- **No root.** The product targets T0–T2 (app, adb grants, Shizuku).
- *Enter deep sleep sooner* was dropped, because Android 16 blocks shell DeviceConfig writes.
