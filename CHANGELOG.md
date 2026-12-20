# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [0.1.1] - 2026-12-20

### Changed

- Now needs Fabric Language Kotlin 1.14.4 or newer.
- Now needs Fabric Loader 0.19.5 or newer, or 0.20.1 or newer on 26.4.
- The 26.4 build now targets 26.4.1.

## [0.1.0] - 2026-12-17

### Added

- A bundled benchmark world with mountains, water, forest and a village, with its own seed and save on 1.8.9.
- Flight, static terrain and sky benchmark cases.
- Fixed gamerules, a hidden spectator camera and fixed video settings during a run, with every changed setting put back afterwards.
- Average FPS, 1% and 0.1% lows, frame time percentiles, GPU frame time, memory and VRAM, with 3 interleaved runs per case.
- CPU use and server tick time from spark, when it's installed.
- Warnings for lost focus, forced VSync, integrated GPUs, slow world loading and unstable runs.
- A results screen with baseline comparison, plus JSON and CSV files.
- The `/minebench` command, and an optional MineBench button in the Options screen.
- Mouse input is ignored during a run; middle-click turns it back on.
- System info for support tickets.
- Command-line runs with `-Dminebench.run`.
- A public API (`dev.deftu:minebench-api`) for other mods to add benchmarks and metrics.
- API ready checks, a per-frame callback, and a way for cases to skip or fail themselves part-way.
- API GPU and CPU timers, counter metrics, and metrics that say which direction is better and how many decimals to show.
- API per-case timing, video settings and required mods, plus custom camera paths, fixed cameras, time of day, weather and block placement.
- API case warnings and notes, a reference case per suite, suite and case events, mod system info, and starting runs from code.
