# AURORA — The Ultimate Calculator

**Tagline:** Beyond Numbers. Beyond Limits.  
**Android application ID:** `com.aurora.calculator`  
**Version:** `1.0.0` (`versionCode = 1`)  
**Minimum Android:** API 26  
**Compile SDK:** API 37  
**Target SDK:** API 36

AURORA is a local-first calculator workspace built with Kotlin and Jetpack Compose. Its core calculator, scientific engine, programmer operations, unit conversions and financial formulas do not require a network connection. Calculation history is stored locally with Room and preferences are stored with DataStore.

> **Build status:** The Kotlin domain engines were compiled independently and passed the smoke checks listed below. A complete Android Gradle build, Android instrumentation tests, APK and AAB have **not** been run or produced in the authoring environment because it has no Gradle installation, Android SDK or ADB, and outbound dependency downloads are unavailable. Do not treat this source snapshot as a verified release build until the checks in this README have been run on an Android development machine.

## Feature status

| Area | Current implementation | Status / notes |
|---|---|---|
| Standard calculator | Arithmetic parser, parentheses, unary signs, percent postfix, factorial, decimals, scientific notation, live preview, copy/share, keyboard entry | Implemented; percent is postfix (`10%` = `0.1`) rather than contextual retail-calculator percentage |
| Scientific calculator | Trig/inverse/hyperbolic functions, powers, roots, logs, constants, factorial, combinations/permutations, memory controls, DEG/RAD | Engine implemented; only the most-used scientific functions are surfaced as keypad buttons; other engine functions can be typed |
| Mathematical engine | Safe recursive-descent parser; BigDecimal arithmetic; explicit errors; no `eval` | Implemented and domain-tested independently |
| Graphing | Canvas plots up to five semicolon-separated `y=f(x)` functions, axes/grid, zoom, pan, tap coordinate inspection, invalid-domain skipping | Implemented; coordinate readout is for the first plotted function |
| Programmer | BIN/OCT/DEC/HEX, 8/16/32/64-bit masking, AND/OR/XOR/NOT/SHL/SHR | Implemented; values are unsigned bit patterns and right shift is logical |
| Unit converter | 14 offline categories, unit search, swap, decimal input, temperature offsets | Implemented; recent-conversion history is not yet persisted |
| Currency converter | Separate screen that explicitly reports provider not configured | Not implemented: no live quotes, cache, provider, or API key is bundled; no fake rates are shown |
| Financial tools | GST, EMI, discount, tip split, percentage of/change/difference, simple/compound interest, profit/loss, average, ratio, age | Implemented; EMI chart is a principal-versus-interest proportion bar rather than a time-series chart |
| History | Room persistence, search, favorites, delete, clear confirmation, copy, share, tap-to-restore | Implemented; history is loaded into a Flow and rendered lazily, but pagination is not added |
| Preferences | Midnight, AMOLED, Pearl, Aurora, Dynamic option; accent presets; default Standard/Scientific screen; haptics, sound feedback, separators, precision, angle mode | Persisted with DataStore; default mode is applied on app launch; Dynamic currently falls back to Midnight on pre-Android-12 devices |
| Release assets | Adaptive vector launcher icon, splash screen, manifest, R8/ProGuard config, release build type | Source configured; final packaging/signing not verified |

## Architecture

```text
app/src/main/java/com/aurora/calculator/
├── AuroraApplication.kt
├── MainActivity.kt
├── data/
│   ├── AuroraDatabase.kt
│   ├── CalculationDao.kt
│   └── CalculationEntity.kt
├── preferences/
│   └── PreferenceRepository.kt
├── domain/
│   ├── math/MathEngine.kt
│   ├── finance/FinancialEngine.kt
│   ├── converter/UnitConverter.kt
│   └── programmer/ProgrammerEngine.kt
└── presentation/
    ├── AuroraRoot.kt
    ├── AuroraTheme.kt
    ├── Components.kt
    ├── *Screen.kt
    └── viewmodel/CalculatorViewModel.kt
```

- **Presentation:** Compose screens, Material 3 theme, navigation and a StateFlow-backed calculator ViewModel.
- **Domain:** Android-independent calculation engines and validation.
- **Data:** Room DAO/database/entity for local calculation history.
- **Preferences:** DataStore-backed theme, default calculator mode, and interaction preferences.

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for design decisions and known constraints, and [docs/STATUS.md](docs/STATUS.md) for the phase checklist and remaining verification work.

## Technology baseline

The project pins a coherent, modern dependency baseline in `gradle/libs.versions.toml`:

| Component | Version |
|---|---:|
| Android Gradle Plugin | 9.4.1 |
| Gradle wrapper distribution | 9.6.0 |
| Kotlin / Compose compiler plugin | 2.5.0 |
| KSP | 2.3.15 |
| Compose BOM | 2026.12.00 |
| Navigation Compose | 2.10.2 |
| Lifecycle | 2.11.1 |
| Room | 2.8.5 |
| DataStore | 1.3.0 |
| AndroidX Core KTX | 1.19.1 |
| Activity Compose | 1.13.0 |

Kotlin 2.5.0 is selected because its published compatibility range includes AGP 9.4.1 and Gradle 9.6.0. AGP 9.4 requires Gradle 9.6.0. Compose BOM 2026.12.00 is pinned; the Android SDK Platform 37 must be installed for compilation. JDK 17 or newer is required by the Android Gradle toolchain; JDK 21 is a suitable choice.

## Open and build the project

### 1. Install the toolchain

Install Android Studio and configure:

- JDK 21 (or another supported JDK 17+).
- Android SDK Platform 37.
- Android SDK Build-Tools compatible with the installed platform tools.
- An Android 8.0+ emulator or a USB-debugging-enabled device for instrumentation tests.
- Gradle 9.6.0 for the one-time wrapper bootstrap if the wrapper files are not present.

### 2. Generate the Gradle Wrapper once

This source bundle contains `gradle/wrapper/gradle-wrapper.properties`, but it does not contain `gradlew`, `gradlew.bat` or `gradle-wrapper.jar`. Those wrapper artifacts could not be generated in the authoring environment because Gradle was not installed and network access was unavailable.

From the project root, on a machine with Gradle 9.6.0 installed:

```bash
gradle wrapper --gradle-version 9.6.0 --distribution-type bin
```

Then use the generated wrapper for all subsequent commands:

```bash
./gradlew --version
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

On Windows PowerShell, use `gradlew.bat` instead of `./gradlew`.

### 3. Install SDK packages and sync

In Android Studio, open this folder and install the requested SDK Platform 37 if prompted. Then sync Gradle. The first dependency resolution requires internet access to Google's Maven repository, Maven Central and the Gradle Plugin Portal.

### 4. Run checks

```bash
# Pure JVM unit tests
./gradlew testDebugUnitTest

# Android instrumentation tests (requires emulator/device)
./gradlew connectedDebugAndroidTest

# Full debug APK build
./gradlew assembleDebug

# Release build (unsigned unless signing environment variables are configured)
./gradlew bundleRelease
```

Outputs, after a successful build:

- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
- Release AAB: `app/build/outputs/bundle/release/app-release.aab`

## Release signing

Do not commit signing keys or passwords. Create an upload keystore and store its details in your secure CI secrets or local environment. Example keystore creation:

```bash
keytool -genkeypair -v \
  -keystore aurora-upload.jks \
  -keyalg RSA -keysize 4096 -validity 10000 \
  -alias aurora-upload
```

Set these environment variables before invoking `bundleRelease`:

```bash
export AURORA_SIGNING_STORE_FILE="/secure/path/aurora-upload.jks"
export AURORA_SIGNING_STORE_PASSWORD="<keystore-password>"
export AURORA_SIGNING_KEY_ALIAS="aurora-upload"
export AURORA_SIGNING_KEY_PASSWORD="<key-password>"
./gradlew bundleRelease
```

The release build is configured to use this signing config only when all four values are present. Otherwise Gradle can produce an unsigned release artifact; it is not ready for Play Console upload.

## Package name and versioning

Before publishing, replace `com.aurora.calculator` in both `namespace` and `applicationId` with a package name controlled by the publisher. Update version code and version name in `app/build.gradle.kts` for each release. Changing `applicationId` after publishing creates a different Play app identity.

## Mathematical behavior

- Standard decimal operations use `BigDecimal` with `MathContext(16, HALF_EVEN)`.
- Functions requiring transcendental computation use Kotlin/JVM `Double` math and are converted back to the defined decimal context.
- Trig functions use the selected DEG/RAD mode. Hyperbolic functions use their standard dimensionless input.
- Percent is a postfix operator: `50%` evaluates to `0.5`, and `200*10%` evaluates to `20`. It is not a contextual “add 10 percent to 200” operator.
- Programmer mode treats inputs as integer bit patterns, masks to the selected width, and renders unsigned representations. SHR is a logical right shift.
- Division by zero, invalid domains, malformed expressions and out-of-range values return explicit errors rather than zero.

## Test evidence

The four pure Kotlin domain files (`MathEngine`, `FinancialEngine`, `UnitConverter`, `ProgrammerEngine`) were compiled independently with the available Kotlin/JVM compiler. The reproducible `scripts/domain-smoke.sh` harness completed 29 successful assertions, including positive and negative parser paths, angle modes, financial formulas, temperature offsets, bitwise behavior and age arithmetic.

Run the standalone Kotlin/JVM smoke harness with `./scripts/domain-smoke.sh`. The repository also contains JUnit domain tests plus Room and Compose instrumentation tests. Those Gradle/JUnit/instrumentation test suites have **not** been executed in this environment. The Android project has **not** been synced, compiled, installed or run on a device here.

## Privacy

The manifest does not request Internet access or other runtime permissions. Standard calculations, financial tools, programmer operations, unit conversions, preferences and history are local. The currency screen remains disabled until an exchange-rate provider is deliberately configured. No ads, analytics, accounts or third-party tracking SDKs are included.

## Google Play preparation

See [docs/PLAY-STORE-CHECKLIST.md](docs/PLAY-STORE-CHECKLIST.md). The current target SDK is 36, meeting the published API 36 minimum for new apps and updates from August 31, 2026; confirm Play Console policy again immediately before submission.
