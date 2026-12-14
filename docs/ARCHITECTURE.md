# AURORA architecture notes

## Layers and dependencies

The app is organised around a small number of explicit boundaries:

- `domain` is pure Kotlin. It has no Android, Compose, Room or DataStore imports.
- `data` owns the local Room schema and DAO. Calculation history is not synchronized or uploaded.
- `preferences` owns the DataStore preference model and setters.
- `presentation` renders UI and delegates arithmetic to the domain engine. `CalculatorViewModel` exposes calculator state as `StateFlow`.
- `AuroraApplication` owns the app-scoped Room database and preference repository.

Navigation is a single Compose `NavHost` hosted by `MainActivity`. Theme and user preferences are observed at the root and distributed to the relevant screens.

## Mathematical parser

`MathEngine` tokenizes number literals and identifiers, inserts implicit multiplication where appropriate, then evaluates through a recursive-descent parser. Grammar layers define additive, multiplicative, unary, exponentiation, postfix and primary expressions. Exponentiation is right-associative; unary sign precedence means `-2^2` is `-(2^2)`. There is no dynamic source execution or JavaScript `eval` path.

The decimal context is 16 significant digits with HALF_EVEN rounding. Standard addition, subtraction, multiplication and division use `BigDecimal`. Transcendental functions and non-integer exponentiation use JVM `Double` math and reject non-finite outputs.

## Data and state

Room stores the expression, displayed result, timestamp and favourite flag. The DAO exposes ordered Flow streams, insertion, update, delete and clear operations. The history list is lazy-rendered, but the initial DAO stream currently emits the full history rather than using paging.

DataStore persists theme, accent preset, haptics, sound feedback, precision, thousands separators, angle mode and default mode. The saved `defaultMode` preference is currently stored but is not yet used to choose the initial route.

## Graphing constraints

The graphing screen accepts up to five semicolon- or newline-separated expressions, samples each over the visible x-domain and draws separate Compose Canvas paths using the active theme palette. Invalid samples break a path rather than failing the entire graph. Pinch/drag and tap coordinate inspection are supported; coordinate readout currently reports the first function. Per-function visibility controls and individually configurable colours are not implemented.

## Currency constraints

The app deliberately has no Internet permission in its manifest. The currency page is a configuration notice only. A real currency provider, rate timestamp, cache age policy, network permission, privacy disclosure and error handling must be designed before live currency conversion is enabled.

## Persistence and backups

Android backup is disabled in the manifest so local calculation history is not silently included in device backup. The database has schema export enabled; generated Room schema JSON files will appear under `app/schemas` after KSP/Gradle runs.
