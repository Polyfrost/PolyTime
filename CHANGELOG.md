# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Added a link to the Polyfrost Discord in Mod Menu

### Changed

- Updated to OneConfig 1.12.1
- Raised the minimum Fabric Loader version to 0.19.5
- Settings that do nothing because PolyTime is off, or because IRL time or Fast Time sets the time, are grayed out

### Fixed

- Fixed IRL time showing the wrong time of day at night and jumping at solar midnight where that is before 0:00
- Fixed IRL time not working on days without a sunset or solar midnight, such as during polar day and night
- Fixed a rare crash when leaving a singleplayer world on 1.8.9
- Fixed the time key binds changing your saved time while PolyTime is off, or while IRL time or Fast Time sets the time
- Fixed IRL time looking up your location while PolyTime is off

## [1.4.0] - 2026-12-24

### Added

- Added time presets: sunrise, day, sunset and night (#38)

### Changed

- The time slider now moves in smaller steps, so you can reach almost any time of day (#39)
- The time now shows as a clock, or as Minecraft ticks if you prefer

### Fixed

- Fixed the sun flickering on 1.21.11 and newer

## [1.3.6] - 2026-12-09

### Added

- Added support for Minecraft 26.4

### Changed

- Updated to OneConfig 1.11.2

### Removed

- Dropped support for Minecraft 1.21.4–1.21.10

## [1.3.5] - 2026-12-01

### Fixed

- Fixed sky shaking on 1.8.9

## [1.3.4] - 2026-11-17

### Changed

- Updated to OneConfig 1.8.0

### Fixed

- The time override now only changes what you see, so mods that need the real time (like some SkyBlock mods) keep working (#28)

## [1.3.3] - 2026-11-02

### Added

- Added moon phase option, allowing you to override the moon phase (#20)
- Readded fast time, allowing you to control the speed time passes (#27)

### Changed

- Made the keybinds hold instead of press, and added adjustable speed (#31)

## [1.3.2] - 2026-10-02

### Fixed

- Used the ClientLevelData time hook below 26.1
- Kept the current day count when overriding time

## [1.3.1] - 2026-09-24

### Added

- Ported to 1.8.9

### Fixed

- Fixed IRL time not being fetched asynchronously (#23)

## [1.3.0] - 2026-09-15

### Added

- Added support for Minecraft 26.3

## [1.2.2] - 2026-07-24

### Fixed

- Fixed some generally harmless invalid mixins

## [1.2.1] - 2026-07-19

### Changed

- Disabled by default (#19)

## [1.2.0] - 2026-07-17

### Added

- Initial stable release for 1.21.1–26.2

### Fixed

- Fixed IRL lunar phases not working

## [1.0.2] - 2024-06-29

### Changed

- Updated the OneConfig wrapper

### Removed

- Removed Fast Time as it didn't work

### Fixed

- Fixed an NPE when the API fails to fetch

## [1.0.1] - 2024-06-24

### Added

- Added Fast Time

### Fixed

- Fixed the mod icon

## [1.0.0] - 2023-11-24

### Added

- Initial release
