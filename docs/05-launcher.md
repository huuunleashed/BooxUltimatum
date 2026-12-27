# 05 · BooxUltimatum home app

Goal: a home screen that's as good as the Boox home app or better, richer in features, and extremely compatible, so switching away from the Boox home never costs a function. It must also never compete with the Boox home for memory or CPU. The app calls the result *BooxUltimatum home*. In code, the word *launcher* stays in package and class names.

## Compatibility rules (non-negotiable)

1. **Only public APIs for home apps.** Use `LauncherApps` for the app list across all user profiles, launching (`startMainActivity`), badged icons, app shortcuts (`getShortcuts` / `startShortcut`, which are available once BooxUltimatum is the default home app), and package-change callbacks. No reflection and no hidden APIs.
2. **Behave like a home app.** Use `singleTask`, `stateNotNeeded`, `clearTaskOnLaunch`, and its own task affinity. Handle configuration changes (rotation included) without recreating. Pressing Home while already home returns to page one and closes panels. Back never leaves home. It closes what is open, innermost first.
3. **Don't own what BooxUltimatum doesn't need.** Recents (the recent apps screen) are provided by `com.android.onyxquickstep` (verified: `mRecentsComponent`), which doesn't depend on the home app. Boox gestures, NaviBall (Boox's floating navigation button) and EInkWise live in SystemUI and `com.onyx.floatingbutton`. BooxUltimatum home doesn't replace any of them.
4. **Boox functions are first-class.** Every launchable Onyx app is available. The Boox widget has buttons for Library, Notes (the Boox home), Storage and Boox settings, and Boox's own widgets are listed first in the picker.
5. **E-ink etiquette.** Refresh only on events: `ACTION_TIME_TICK`, battery and connectivity broadcasts while visible, and package callbacks. Use pages instead of scrolling, keep motion to zero, support page turns with the volume buttons, and never reflow the page while the keyboard is up.
6. **Always reversible.** BooxUltimatum home ships turned off: its HOME alias is turned on from Suite › Home screen (before 0.6, Settings › Home screen). The Boox home is recorded in the journal before the first switch, and the switcher on the Home screen page returns to it in one tap. With Shizuku the switch is direct. Without it, Android's Default home app page opens for you to confirm. The adb fallback (a command run from a computer) is `cmd package set-home-activity --user 0 com.onyx/.StartupActivity`.

## Home pages in 0.14.0

The four starting pages are Reading, Study, Work and Drawing. Each owns its pinned apps, folders, grid, labels, shelf and landscape arrangement. The wallpaper, fonts, icon treatment, hidden apps and status controls apply to all pages. The time, Wi-Fi, Bluetooth and battery percentage stay visible when the system status bar is hidden. A narrow screen moves the indicators to a separate row.

Use the pencil to open *Arrange home*. *Pages* adds a blank page and lets you change the name and icon, change the order, hide a page or show it again. At least one page remains visible. You can permanently delete a page you added after a second confirmation. Use *Choose apps* to pin several apps at once. Swipes, page buttons and optional volume buttons step through an overflowing grid before moving to another page.

The page index uses stable IDs in `home_pages`. Changing a name or order does not change the keys that hold content. The first upgrade leaves the existing layout and Android widget IDs on Home. Reading starts with a separate copy of the pins, folders and grid. Fresh installs start with the four pages alone. App suggestions come from installed apps and the available Boox functions. An app you remove from a page is not silently added back the next time the app list refreshes.

### Widget sizes and contents

<img src="screenshots/home-widgets.png" width="420" alt="A temporary Workshop page with the habit tracker, week, free space, countdown, timer and clock">

The screenshot shows a page added for testing on the Note Air6 C. Workshop is an example name. The page starts blank before you add anything.

The shelf packs widgets in order into six equal units. A third, half and full row occupy two, three and six units. Small shelves widen widgets as needed. The Boox shelf always takes a full row. Most built-in widgets start at 156 dp tall. Height steps stay at 40 dp with a minimum for each kind. Automatic landscape layout puts a short row above the apps and gives a taller shelf its own column. A narrow window always stacks the two areas.

| Widget | What to expect |
|---|---|
| Continue reading and File shortcut | Continue reading can follow the last local book in NeoReader or stay on one chosen book. File shortcut opens the file you choose with Android’s picker. Removing a link leaves the original file alone. |
| Continue writing | Reopen the last notebook in Boox Notes. Each widget can show or hide the name and preview separately. |
| To-do and Note | Each widget has its own content. Tap a task to edit it and tap Done to mark it complete. |
| Sketchpad | Draw with a finger or pen on a fixed 3:2 sheet. Pen-up saves the stroke locally. Undo removes one stroke. Clear asks a second time. Sketchpad uses normal Android input without starting a display pen session. |
| Daily habit, Counter and Countdown | Mark any of the last seven days, count with the two buttons or choose a date. Habit streaks include yesterday when today is still open. |
| Focus timer | Uses a saved deadline and the minute broadcast while home is visible. The timer has no alarm, notification or wakeup. |
| This week, Agenda and Month | Week starts on the locale’s first day. Agenda needs calendar access and reads the next seven days while visible. |
| Battery and Free space | Battery estimates time from the existing battery log, caching the baseline for 15 minutes. Free space shows internal storage and opens Android’s storage settings. |
| Recent apps | Needs usage access. Hidden apps stay out. The list refreshes on returning home. |

Remove a built-in widget with saved content and it remains in *Add widget* under *Removed from this page*. Restore it there. Removing a hosted Android widget releases its Android widget ID. The new built-ins use no outside widget provider.

### How Continue reading finds your page

<img src="screenshots/home-reading-progress.png" width="620" alt="Continue reading with a sample EPUB cover, title and progress on the Note Air6 C">

**Last opened** is the default for new and empty widgets. Open a local book in NeoReader and return home. Tap the title to reopen it or tap the page number to change modes. NeoReader may save progress only when you leave it. The title can be visible to anyone who sees your home screen.

BooxUltimatum asks for one result from NeoReader’s exported metadata provider when the widget appears or home comes back. Both modes check that the provider belongs to `com.onyx.kreader`. Last opened requests the path, title and progress of the most recently accessed local book with a saved page. It includes finished books and excludes unread and removed entries, other volumes and Android’s app folders. The result stays in memory. If NeoReader has no title, the widget shows the file name. A file moved or deleted outside NeoReader may still appear until its library updates.

Tapping the title sends Android’s document URI directly to NeoReader. NeoReader reads its own file and chooses the opening page. BooxUltimatum does not request broad file access or run a background service.

**One book** keeps the same book on home. Existing links and manual markers stay in this mode on upgrade. Switching to Last opened keeps the pin so you can switch back. If another reader opens the document, NeoReader’s last saved page may be older. Choose *Manual* to save a separate marker.

Both modes read off the main thread. In One book, a grant from Android’s document picker must still be present. Only a primary storage document ID or a Downloads ID with an explicit raw path under the primary Download directory can identify the file. Cloud links, opaque IDs and removable storage use the fallback. The widget checks that the exported provider belongs to `com.onyx.kreader`. The pinned file query asks for `size` and, only with automatic progress, `progress` on `content://com.onyx.content.database.ContentProvider/Metadata`, with one bound path and a case-sensitive comparison on `nocasePath`. The saved size must match the file size from Android. There must be exactly one matching row. Automatic progress also needs a positive page no larger than its total. A replacement file with the same path and byte count cannot be distinguished.

The result is held in memory. The saved file link and manual marker stay on the tablet. Progress needs no additional permission, background service, logs of document names or library writes.

### Showing the book cover

Tap the page number or pencil and choose *Show cover* for that widget. You can keep the cover even when you choose Manual for the page number. The cover and title both open the book. If the image is missing, the title and progress use the whole width. The widget never downloads a cover or changes the file.

The widget looks up only the current book’s thumbnail in NeoReader’s `Thumbnail` provider. It prefers the middle size, then the small size. The lookup uses an exact match on `originContentPath`. A new document gets a fresh image state, so it cannot inherit the previous book’s picture. The launcher caches up to four decoded thumbnails in memory, keyed by the thumbnail file and its update time.

The launcher tries to read the local image directly. If Android restricts access and Shizuku is already running and allowed, it can read a recognised thumbnail from the Boox cache. The widget never passes a book path to the helper. A document chosen through Android’s picker can also supply its own thumbnail. The cover is optional and independent of progress.

### Continue writing with Boox Notes

<img src="screenshots/home-continue-writing.png" width="420" alt="Continue writing on the Note Air6 C with a blank test notebook, its grid preview and page 1 of 2">

Choose *Arrange home → Add widget → Continue writing* on any page. Tap the notebook name or preview to resume. Tap the bottom row to change the widget title, *Show notebook name* or *Show preview*. These settings apply to one widget. The separate *Note* widget still holds text you type on the home screen.

When you return home, BooxUltimatum checks the latest record in `NoteAccessHistory`. It checks the notebook and each parent folder in `NoteModel` before requesting the name or preview. A locked notebook, a missing folder or an unknown protection status leaves a shortcut to Boox Notes. The widget never searches further back for a different notebook.

Boox Notes supplies the notebook image through `NoteThumbnail`. The preview can show a different page from the one you resume. Paged notes use the saved position plus one and the page count. The widget omits the marker for text notes and invalid positions. Boox Notes decides where to resume. Changes appear after Notes saves them.

The widget uses the Boox Notes app on the tablet. It needs no Shizuku or file picker. BooxUltimatum keeps the result in memory while home is active. It never saves the notebook ID, name or image in the widget settings.

## Earlier home screen

- **Header:** time, date, Wi-Fi with network name, Bluetooth, airplane, Do not disturb and battery, each opening its system control. Three buttons sit beside them: Boox settings (a gear), BooxUltimatum settings (its needle mark) and Arrange home (a pencil). Every item can be shown or hidden, as symbols, symbols and words, or words. There are 8 Wi-Fi and 8 battery designs (Appearance).
- **Grid:** paged favourites and folders (named, up to four icons in the tile), 3–8 columns and 2–8 rows, never narrower than a comfortable cell. A horizontal swipe turns the page, in one repaint when the finger lifts. Icon shapes are as designed, circle, rounded, squircle and square. Icon styles are original, monochrome and greyscale. Frames that Boox draws into its own icons are detected and removed inside a shape, so each icon has one outline. A one-word name that is too long for its cell (BooxUltimatum) steps its size down instead of breaking mid-word.
- **Widgets:** clock (a Braun AB1-style dial with minute ticks, heavier hour ticks and two hands, and no second hand, so the screen isn't repainted every second), month, agenda, weather (Open-Meteo, a city you type, units from that city's country), battery, next alarm, note, the Boox widget (Library, Notes, Storage and Boox settings), and any app's widget through `AppWidgetHost`. Widgets are half or full width, and Shorter and Taller change their height in 40 dp steps. A row that doesn't fit first gives up its extra height, down to standard, and only then is skipped. Widgets are never pushed over the apps. Arrange home and the footer say how many are off screen.
- **Landscape:** widgets and apps sit side by side instead of stacked, so apps keep more than one row. Lists and panels are capped in width so lines stay readable.
- **Typing on home:** city search and the note open in a panel at the top of the screen, above the keyboard. Home pads itself only for the system bars and ignores the keyboard, so typing never reflows it. The bottom panels that take text (folder rename, new folder) lift themselves above the keyboard. An earlier version froze home at the tallest height seen, which could push the footer off screen after an inset change (a change in the space the system bars take, for example switching to gesture navigation). That is gone.
- **Drawer and panels:** a paged, searchable All apps (swipe or use the volume buttons to turn pages). It also lists the Boox functions that aren't launchable as apps of their own (Notes, Library, Storage, Shop, Boox settings). Apps can be sorted A–Z, by icon colour or by last use, as a grid or a list. Apps Boox froze are listed dimmed with a frozen tag instead of missing, because Android hides them from home apps while the Boox home still opens them. Touching and holding an app opens a panel for open, shortcuts, pin, reorder, folders, hide, app info and uninstall. Panels sit on a paper veil that closes them when tapped.
- **Look:** plain paper, the system wallpaper, or a picture (stored at half resolution, with the rotation in its EXIF data applied, removable), with an adjustable paper veil. The font follows the tablet font by default, loaded at every weight. The Boox system font is often a variable file (one font file with adjustable weights) whose default instance is its lightest. The font can also be BooxUltimatum's own or any downloaded Google font. A text-weight offset makes text one step heavier by default. Labels switch between black and white ink with a soft halo depending on the backdrop, and an ink strip sits under the status bar because the firmware keeps its icons white here.

## As the default home (verified 2026-09-26)

Set as the default home app through the Home screen page (then under Settings, now under Suite) on the maintainer's Note Air6 C (NA6C), firmware 4.3. Checked there:

- The Home button returns to home from any app, and Back on home stays on home.
- App shortcuts appear in the touch-and-hold panel (they need the default home app role), and launching one works.
- Library, Notes (the Boox home, opened as a normal screen) and Storage open from the Boox widget, and Home comes back from each.
- Recents (`com.android.onyxquickstep`) opens and returns to home.
- After the app process is killed, the Home button restarts home at once and the default is kept.

## The window and the wallpaper

- **Why the window is transparent.** In System wallpaper mode it has no background of its own and shows the wallpaper through `FLAG_SHOW_WALLPAPER`. That's the only way: since Android 13, reading the system wallpaper takes a permission ordinary apps aren't given.
- **The ghost it caused.** A transparent home shows whatever Android leaves beneath it. Android keeps a picture of the home screen when the screen turns off, and on unlock it can show that picture as a starting window. Behind a transparent home it looked like a frozen, faded copy one status bar lower, and on other unlocks its white background hid the wallpaper (reported by the maintainer, 2026-09-28).
- **The fix.** Home has its own theme, `Theme.BooxUltimatum.Home`: transparent, with the wallpaper declared and `windowDisablePreview`. On Android 13 and later it also calls `setRecentsScreenshotEnabled(false)`, so Android only ever keeps a picture of the transparent theme. The Plain paper and A picture backgrounds paint an opaque background over it at runtime. The first frame after each start is logged under `home`, with whether the window shows the wallpaper.

**Pen ink left over home.** The display doesn't notice when an app that opened a pen session dies, so an app killed mid-stroke (Nib during an update, for instance) left its preview drawing over home. No app draws over home, and Instant ink pauses there. So 1.5 s after home comes to the front, `StrayInk` reads the display's pen state off the main thread. If a session is still drawing, it recovers the screen the way the Instant ink page's *Recover screen* does. It logs a warning under `ink` when it does.

## Resource budget (measured 2026-09-26, `knowledge/experiments.md`)

Measured on the maintainer's Note Air6 C with `dumpsys meminfo` and `top`. PSS (proportional set size) is the memory a process really uses, with shared memory counted by its share.

| | BooxUltimatum home | Boox home (`com.onyx`) |
|---|---|---|
| PSS in the foreground | 64–132 MB (about 60 MB is window buffers just after start) | 455 MB |
| PSS in the background | 29–44 MB | — |
| CPU while idle on home | 0.0 % | 0.2 % |

The design choices behind these figures:

- No polling.
- Receivers and the network callback are registered only between `onStart` and `onStop`.
- An 8 MB icon cache is trimmed when the UI is hidden.
- The wallpaper is decoded at half resolution in RGB_565 (16 bits per pixel) and only when the file changes.
- Widget hosting listens only while visible.
- Weather is refreshed only while visible and at most hourly.
- The Shizuku helper process is released after 45 s of idle.

## Planned

- Notification dots through an opt-in notification listener.
- Onyx front-light and refresh quick actions through the Onyx SDK.
- Export and restore the complete layout.
