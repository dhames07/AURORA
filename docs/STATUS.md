# AURORA project checklist

Status reflects the delivered source tree in this archive. A source file being present does not mean the Android binary has been compiled or device-tested.

## Completed in source

- [x] Inspected available workspace and Android build tools before creating the app.
- [x] Created a new Android project, package namespace and version configuration.
- [x] Set up Kotlin, Compose, Material 3, Navigation, ViewModel/StateFlow, Room and DataStore dependencies.
- [x] Added the layered source structure for presentation, domain, data and preferences.
- [x] Implemented the safe expression tokenizer/parser and BigDecimal arithmetic core.
- [x] Implemented standard and scientific calculator interfaces with live preview and explicit errors.
- [x] Implemented local Room history, search, favorites, clear/delete, copy/share and tap-to-restore flows.
- [x] Implemented the programmer calculator with fixed-width bitwise operations.
- [x] Implemented 14 offline unit-conversion categories including temperature offsets.
- [x] Implemented up to five simultaneous graph traces with zoom, pan and coordinate inspection.
- [x] Implemented GST, EMI, discount, tip, percentage, interest, profit/loss, average, ratio and age tools.
- [x] Added four named visual themes plus Dynamic option, accent presets, default Standard/Scientific start mode, haptics/sound controls, decimal precision and angle mode preferences.
- [x] Added adaptive vector launcher icon, splash theme, manifest and R8/ProGuard release configuration.
- [x] Added domain JUnit tests, Room instrumentation test and Compose launch test source files.
- [x] Added build, signing and Play preparation instructions.
- [x] Compiled pure Kotlin domain engines and passed 29 independent smoke assertions.
- [x] Parsed all Android XML resources and the Gradle version catalog successfully.

## Not yet verified or not yet implemented

- [ ] Full Gradle project sync and Android compile.
- [ ] Gradle JUnit suite execution.
- [ ] Room instrumentation tests on an emulator/device.
- [ ] Compose UI tests on an emulator/device.
- [ ] Manual accessibility, font-scaling, small-screen, tablet and landscape QA.
- [ ] Debug APK generation and installation test.
- [ ] Signed release AAB generation and Play Console internal-track test.
- [ ] Live currency provider, timestamped rate cache and network error handling.
- [ ] Recent-conversion persistence.
- [ ] History paging for very large histories.
- [ ] Per-function graph visibility and independent coordinate readouts.
- [ ] Long-press progressive backspace and additional gesture polish.

## Environment blocker

The authoring container has OpenJDK 21 and `kotlinc`, but no Gradle installation, Android SDK, SDK manager, ADB or wrapper JAR. Outbound dependency downloads are also unavailable. The wrapper properties are set to Gradle 9.6.0, but wrapper scripts/JAR could not be generated here. These missing tools prevent a full Android build or APK/AAB production in this session.
