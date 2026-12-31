# Changelog

All notable changes to Orba. Download the latest version from the
[Releases](https://github.com/btalal/OrbaLauncher/releases/latest) page; install `orba.apk` over the previous one,
your tiles and settings are kept.

## [Unreleased]

## [3.15] - 2026-12-31
### Fixed
- Home key service: Google TV's quick settings panel stays open. Orba mistook it for the Google home screen and closed
  it ([#1](https://github.com/btalal/OrbaLauncher/issues/1), thanks to shajz for the report and the fix).
- "Orba" theme: the **background** setting works again. Since 3.14, animated and still waves both showed the official
  ribbons; they are now separate choices (Orba ribbons by default), and the screensaver follows.
- Bringing over settings now resets those the source had left at their default, and ignores unknown or invalid ones.
### Added
- **Settings backup** (Orba settings, Android 10+): favourites, tile order, hidden apps and settings are saved to
  `Downloads/Orba/orba-reglages.json`, with no permission. After uninstalling Orba, open the file from a file manager.
- **Remote digits 1 to 4** open the favourite in that position, while Orba is on screen.
- **Night mode** (off by default): dimmer, warmer picture from 20:00, 21:00, 22:00 or 23:00 until 7:00.
- **OLED protection** (on by default): after 3 minutes without a key press the home screen dims and the grid shifts by a
  few pixels every minute.

## [3.14.3] - 2026-12-29
### Fixed
- App icon no longer sits on a white plate on Android 8+ and Google TV (adaptive icon: the Orba ring on midnight blue).

## [3.14.2] - 2026-12-20
### Changed
- New Orba icon and logo: the ring now has a transparent centre. Nothing else changes.

## [3.14.1] - 2026-12-12
### Fixed
- "Orba" theme: the focused choice in a window (settings, menus, first-start assistant) was cut at its edges by the
  zoom. Choices now keep room for the zoom and glow, and the window title and text line up with them.

## [3.14] - 2026-12-12
### Changed
- **The "Orba" theme is now the official Orba theme** (the original theme of OrbaTV for Android, the reference for
  every Orba app): official ribbon background with its veil, glass tiles and buttons with no border (white 7 % → 20 %
  when selected), ×1.06 zoom in 170 ms, soft 20-ring glow in the app's own colour, focused text in light violet and bold,
  15 sp pills, windows `#F2050C26` with 26 dp corners, section title with a round cyan dot.
  Glossy and OLED are unchanged. Theme names updated in the 5 languages.
- **"Orba" is now the default theme** for a new installation. An Orba already installed keeps the theme it was showing
  (Glossy, the former default, unless another one was chosen); the chosen theme is now always saved.

## [3.13] - 2026-12-07
### Added
- **Home key turned off?** Android silently turns the *Home key → Orba* service off when Orba is force-stopped
  (Settings › Apps, memory cleaners), when Orba sits on a USB drive that gets unplugged, or sometimes after an update.
  Orba now notices it and offers once to turn it back on (*Turn it back on* / *Later* / *Don't ask again*).
- **First-start assistant** (new installs only): language → theme → favourites → Home key. Updates from an older Orba skip it.
- **Home key explanation screen** before the accessibility settings open: what the service sees, what it does with it,
  what it never does, with *I agree* / *No thanks*. It can be shown again from Orba settings → *Home key* (shows on / off).
- **Bring over settings** between the GitHub Orba (`fr.maison.accueil`) and the Google Play Orba (`com.orbatech.launcher`):
  favourites, tile order, hidden apps, theme, language and the rest, copied on the TV itself (no file, no network).
  The other Orba must be 3.13 or later. The Home key consent is never copied.
- **Time** in Orba settings: automatic (follows the TV, 12- or 24-hour), 24-hour or 12-hour. The screensaver follows it.
### Changed
- Apps are read in the background and only when something changed: going back to Orba no longer stalls the remote.
- The Wi-Fi / Ethernet icon updates as soon as Android reports a change (no more 10-second polling).
- Breathing glows and highlights no longer create new gradients on every frame.
- The app is declared **TV only** for Google Play (`leanback` required); the GitHub APK still installs anywhere.
- `build.ps1 -Play` builds the Google Play bundle (`.aab`, package `com.orbatech.launcher`) with bundletool.
### Fixed
- Orba always installs in the TV's internal memory: on a USB drive (adopted storage), unplugging it stopped Orba and
  turned the Home key service off.
- The stock home screen could stay on screen when it came back within 4 seconds of the previous replacement (quickly
  leaving an app): it is now checked again when that delay ends.
- After an app update, its tile kept the old logo, and could fail to open if the app changed its start screen.
- Apps installed on a USB stick (adopted storage) now appear as soon as the stick is mounted.
- The **Sources** button is hidden on boxes without TV inputs (it only showed an error).
- The Home key also replaces the Fire TV home screen automatically.
- The screensaver screen can no longer be opened by other apps.
- The service description now says it receives remote key presses but only reacts to Home.

## [3.12] - 2026-11-24
### Added
- **5 languages**: Spanish, Italian and Arabic join English and French. Every text now lives in `res/values*/strings.xml`;
  Arabic uses a mirrored, right-to-left layout (the Orba logo keeps its own direction).
- **Language** in Orba settings: automatic (the TV's language, default) or a fixed one; applied at once, screensaver included.
### Changed
- Menus widen when a label needs it, so long Spanish and Italian labels are not cut.
### Fixed
- In a long menu, options no longer scroll over the window title; the list fades out where it continues.
- The first selected tile zooms from its centre (it used to grow sideways), and the glow is never cut at the screen edges.

## [3.11.1] - 2026-11-23
### Changed
- The **screensaver** follows the chosen theme: deep black with a soft amber glow in OLED (no waves), unchanged in Orba and Glossy.
- The repository is now named **OrbaLauncher** (old links keep working).

## [3.11] - 2026-11-23
### Added
- **Themes** (Orba settings → *Theme*, applied at once): **Orba** (the plain original look), **Glossy** (the OrbaTV
  render: translucent glass, glossy highlights, a gradient cyan → blue → violet glow that gently breathes, gradient
  section titles) and **OLED** (deep black `#0A0A0C`, amber accent, Inter type, no waves, sober glow, as in OrbaTV).
  Glossy is the default; the choice is kept.
### Changed
- Focus on the header buttons, menus and tiles follows the chosen theme; long app names scroll instead of being cut.

## [3.10] - 2026-11-23
### Added
- **Uninstall…** in the tile menu (long-press OK), for apps you installed yourself; Android's own confirmation
  window appears before anything is removed. System apps don't show the option.
### Fixed
- **Smooth screensaver**: the logo, time and date no longer stutter or shimmer. They are drawn once into
  graphics layers (the text once a minute) and only moved, rotated and faded by the GPU: 60 frames per second
  measured on a Philips OLED.

## [3.9] - 2026-11-19
### Added
- **App on start-up** (Orba settings → *On start-up*, off by default): after a full start of the TV, Orba opens
  the chosen app once (e.g. a TV box or live TV app); Home brings Orba back. No permission needed. It does not
  run when the TV only wakes from a light standby.
- **Signal colours** on the Wi-Fi icon: green when strong, yellow when medium, red when weak or offline (soft tones
  that suit the midnight-blue background). Ethernet keeps its normal colour.
### Fixed
- After a full restart of the TV, the stock home stayed on screen for about a minute before Orba replaced it (the
  Home service starts after the stock home is already shown). Orba now appears a second or two after start-up.

## [3.8] - 2026-11-19
### Added
- **Favourites dock**: up to 4 apps in large tiles above the grid, with the selected app's name in large type.
  Long-press OK on a tile → *Add to favourites* / *Remove from favourites*; *Move* reorders the dock. On first
  start, the dock is filled with the big streaming apps already installed (YouTube, Netflix, Prime Video,
  Disney+, Canal+, Apple TV, in that order).
- Repository: TV cleanup tools (`tools/`) with the list tested on the Philips 65OLED908, automatic APK build on
  GitHub Actions, contributing guide, issue and pull request templates, this changelog.

## [3.7] - 2026-11-19
### Added
- English and French: Orba follows the TV's language for menus, settings, dates and the screensaver.
- Long-press OK on a tile → **App info…** (force stop, clear cache, uninstall).
- Sideloaded Android apps (`LAUNCHER` category) appear in the grid.
- The remote's **Source / Input** key opens the Sources panel; active HDMI ports show a `●` in Orba's own list.
- Orba declares `CATEGORY_HOME`: it can be the native Home app once the stock launcher is disabled.
### Changed
- The Home shortcut service recognises `launcherx`, `tvlauncher`, `leanbacklauncher` and Xiaomi's `com.mitv.tvhome`.
- Minimum Android version lowered to 8.0 (API 26).

## [3.6] - 2026-11-19
### Added
- Animated screensaver: the logo ring spins and pulses, the time and date drift slowly across the screen (OLED
  friendly). Also registered as an Android screensaver (DreamService).
- **Orba settings** on the TV (hold OK on the gear): tiles per row (4 to 7), background (animated waves, still
  waves, pure black), selection glow (app colour or Orba cyan), screensaver delay.
### Changed
- MIT licence, English README with badges and a demo GIF.

## [3.5] - 2026-11-19
### Added
- **Sources** button in the header: opens the Philips Sources panel, or a list of HDMI inputs on other TVs.
### Fixed
- Philips: the Sources panel crashed while the Help app (`org.droidtv.eum`) was disabled; it must stay enabled.

## [3.4] - 2026-11-18
### Added
- First public version: the Orba home screen (logo, time, date, app grid with a glow in each app's colour,
  animated waves), Wi-Fi and Settings icons, move and hide tiles, Home key shortcut through an accessibility
  service.

[Unreleased]: https://github.com/btalal/OrbaLauncher/compare/v3.14.2...HEAD
[3.14.2]: https://github.com/btalal/OrbaLauncher/releases/tag/v3.14.2
[3.14.1]: https://github.com/btalal/OrbaLauncher/releases/tag/v3.14.1
[3.14]: https://github.com/btalal/OrbaLauncher/releases/tag/v3.14
[3.13]: https://github.com/btalal/OrbaLauncher/releases/tag/v3.13
[3.11.1]: https://github.com/btalal/OrbaLauncher/releases/tag/v3.11.1
[3.11]: https://github.com/btalal/OrbaLauncher/releases/tag/v3.11
[3.10]: https://github.com/btalal/OrbaLauncher/releases/tag/v3.10
[3.9]: https://github.com/btalal/OrbaLauncher/releases/tag/v3.9
[3.8]: https://github.com/btalal/OrbaLauncher/releases/tag/v3.8
[3.7]: https://github.com/btalal/OrbaLauncher/releases/tag/v3.7
[3.6]: https://github.com/btalal/OrbaLauncher/releases/tag/v3.6
[3.5]: https://github.com/btalal/OrbaLauncher/releases/tag/v3.5
[3.4]: https://github.com/btalal/OrbaLauncher/releases/tag/v3.4
