# Atlante Mobile

Kotlin Multiplatform for Android and iOS, with shared Compose UI.
Product features and API integration are not implemented yet.

## Build ownership

`shared` is the KMP app assembly and publishes the static `Shared` framework.
`androidApp` is the thin Android host (`com.gregorio.atlante`); `iosApp` is the
Swift/Xcode host. Shared Kotlin lives in `commonMain`, with native adapters in
`androidMain` and `iosMain`. There is no desktop or `iosX64` target.

The included `build-logic` build owns three convention plugins:

| Plugin | Responsibility |
|---|---|
| `atlante.kmp.library` | Android KMP library, ARM iOS targets, JVM bytecode 11 and shared host/native test setup |
| `atlante.compose.library` | KMP convention plus Compose, resources, lifecycle and Android preview tooling |
| `atlante.android.application` | Android application, Compose, SDK configuration and JVM bytecode 11 |

App identity and framework publication stay explicit in the host/assembly build
files. Do not publish independent frameworks from core or feature libraries.
KMP preview tooling uses Android main/runtime dependencies, not
`debugImplementation`; the native Android host can use `debugImplementation`.

`gradle/libs.versions.toml` owns dependency pins. Kotlin 2.4.21, AGP 9.3.1,
Compose 1.13.0 and Gradle 9.9.3 are retained. Approved architecture pins are
Koin 4.2.2, JetBrains Navigation 2.10.0, Serialization 1.13.0 and Coroutines
1.11.0. Native targets retain Android min SDK 26, compile SDK 37.1, target SDK 37
and iOS deployment target 18.2.

## Module boundaries

The core modules are `:core:domain`, `:core:data` and `:core:presentation`.
For each of `access`, `workspace`, `boards`, `cards`, `labels` and `transfers`,
`:feature:<name>:domain`, `:feature:<name>:data` and
`:feature:<name>:presentation` are empty feature shells, with build
configuration only. Do not add placeholder repositories, empty DI modules or
product screens until a feature's contract is approved.

| Module | Project dependencies |
|---|---|
| `:core:domain` | None |
| `:core:data` | `:core:domain` |
| `:core:presentation` | `:core:domain` |
| Feature domain | `:core:domain` |
| Feature data | Own feature domain, `:core:data`, `:core:domain` |
| Feature presentation | Own feature domain, `:core:presentation`, `:core:domain` |

Features never depend on each other. Domain never depends on data or
presentation. Keep genuinely shared contracts/models in core domain, reusable
UI utilities in core presentation, and platform implementations in core data.
The assembly in `:shared` wires real dependencies and feature navigation;
cross-feature navigation uses callbacks, not imports of another feature's routes.

## Domain and validation scope

`core/domain` contains flat immutable Board, Column, Card, Label and User
snapshots. Backend UUIDs and UTC instants are required constructor values;
there are no generated identities, local timestamps, passwords or tokens.
Card identity is its UUID, not its potentially reused display ID. Card label
sets are defensively copied on input and access to prevent collection aliasing.

These are not transport DTOs and have no serialization annotations. A future
generated OpenAPI client belongs in data, with explicit mapping into domain
snapshots. Domain fields follow the referenced shared specs `domain-board`,
`domain-column`, `domain-card`, `domain-label`, `domain-user` and
`domain-ordering`; they do not define wire requiredness or mutation behavior.

`Result<T, E>` has typed success/error branches with `map`, `onSuccess` and
`onFailure`. `ValidationError` carries only an `InputField` and failure kind,
never the rejected value. Helpers do not catch exceptions or cancellation.

`validateFieldLength` checks a normalized Unicode code-point count against
the shared field bounds. `validateNormalizedBoardKey` accepts text already
normalized according to `text-length`, converts ASCII lowercase to uppercase,
and checks ASCII-only key format and length. These helpers are deliberately
partial: email RFC 5322 syntax, password composition and full Unicode label
case folding are deferred to feature changes. They do not establish complete
feature acceptance.

Ownership, uniqueness, card numbering, dense-position mutations, timestamp
updates and cascade deletion remain server responsibilities. Snapshots and
local validation are not substitutes for backend authorization or validation.

## Shared text normalization

`TextValidator.normalizeAndValidate` implements the `text-length` pipeline:
reject malformed UTF-16 and raw prohibited controls, convert CRLF/lone CR to LF,
normalize to NFC, trim explicit Unicode White_Space, then count code points and
check field bounds. Single-line controls cannot be hidden by trimming. Card
descriptions allow tab/LF/CR; passwords use NFC only, keep surrounding whitespace
and reject control characters. Board keys then apply the ASCII key helper.

The domain `NfcNormalizer` capability has Android `java.text.Normalizer` and iOS
Foundation canonical-composition adapters in core data. Domain has no platform
imports. The shared native fixture corpus runs through both actual adapters,
including NFC idempotence, whitespace, line endings, invalid input and bounds.
Keep both targets green if OS Unicode data changes.

Length is neither UTF-16 units nor grapheme clusters: a supplementary emoji is
one code point; three emoji joined by two ZWJs are five; `a\nb` is three. NFC
composition happens before counting, so decomposed `e` plus combining acute
counts as one after composition. No input is silently truncated.

```sh
./gradlew :core:domain:testAndroidHostTest :core:domain:iosSimulatorArm64Test :core:data:testAndroidHostTest :core:data:iosSimulatorArm64Test
```

## Presentation foundation

`StateViewModel<S, A>` owns a private MutableStateFlow, exposes read-only
StateFlow and provides protected atomic `updateState`. Keep update transforms
pure because an atomic update may retry. Handle actions in a concrete ViewModel;
there is no mandatory reducer, effect runtime, event channel or persistence.

Root composables resolve ViewModels and collect state with
`collectAsStateWithLifecycle`. Screen composables accept state and callbacks
without data/platform dependencies, and can be previewed without DI. A plain
navigation click calls its callback directly, not a ViewModel event. Introduce
one-time events only when a future ViewModel result requires them.

`UiText` wraps shared Compose string resources or dynamic strings. Use
`asString()` inside composition and `asStringAsync()` in suspending code. These
utilities do not invent product error copy or HTTP mappings. Coroutine
cancellation is never converted into a validation/network error.

Domain exposes `AppDispatchers`; core data supplies `DefaultAppDispatchers`
with platform-supported Main, Default and IO dispatchers. Constructor parameters
accept hand-written controlled dispatchers for tests, and DI can bind an
alternative `AppDispatchers`. Presentation depends on the domain capability,
never on core data. Synchronous state tests do not need a main-dispatcher
override or coroutines-test.

## Temporary shell and native assembly

The approved non-product shell uses fixed-light Material primitives and English
shared resources: `Atlante scaffolding` / `Open navigation check`, followed by
`Navigation check` / `Back`. It is not a Figma design system. Each Screen has a
DI-free preview; Roots resolve ViewModels and collect lifecycle-aware state.
The shell has no ViewModel actions/events because navigation uses callbacks.

Android's `AtlanteApplication` and Swift's App initializer start Koin once.
Activity/view-controller creation only records a fixed host-created event.
The first Android activity in a new process ignores prior-process saved state;
configuration recreation in that process can retain framework navigation.
iOS termination discards the demonstration. No route/product store, backend
request, account, credential, permission or external diagnostic service exists.

`AppLogger.log` accepts only `AppEvent`. Development uses Android Log/iOS NSLog;
Android `BuildConfig.DEBUG` and Swift `#if DEBUG` select release no-op bindings.
No message, exception or user-value parameter exists. Assembly tests inject
recording sinks, NFC adapters and controlled dispatchers; release selection
never constructs a development sink.

### Manual native acceptance

Run this checklist on an Android phone/tablet and an iPhone/iPad, recording the
device/OS, build mode and result for each. Builds/tests are not launch evidence.

1. Cold-launch without connectivity: the resource heading is
   `Atlante scaffolding`, with no account/network/permission prompt.
2. Activate `Open navigation check`, then visible `Back`; separately exercise
   Android system Back. Confirm the exact heading/action text and return route.
3. Recreate native host views repeatedly without restarting Koin or crashing.
   Terminate from the second screen and relaunch: the root must appear.
4. Set the OS's largest accessibility text setting. Check both screens in
   phone/tablet sizes and supported orientations: headings/action text wrap
   without clipping, actions are reachable (scroll as needed), and content
   never overlaps unsafe areas. Restore the device's original setting.
5. Measure action hit areas: Android at least 48 x 48 dp, iOS at least
   44 x 44 points. The shared layout supplies a 48 dp minimum, not a fixed height.
   Confirm readable contrast and heading-then-button TalkBack/VoiceOver order,
   meaningful labels and button roles; record unavailable checks as pending.
   Also check system dark appearance: the shell stays light and system-bar
   icons must remain readable. Restore the original OS appearance afterwards.
6. Inspect local development logs for only fixed `APP_STARTED`,
   `HOST_VIEW_CREATED`, `NAVIGATION_OPENED` and visible-back
   `NAVIGATION_RETURNED` events. Repeat with Release: this foundation must be
   silent. System logs from the OS/framework are not this logging foundation.

## Local builds

Use the wrapper. The Gradle daemon criteria select Java 21/Azul; the convention
build uses Java 21, independently of Android bytecode target 11. Install a
compatible Android SDK and Xcode for the platform tasks.

```sh
./gradlew tasks --all
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./gradlew -p build-logic validatePlugins
./gradlew :androidApp:assembleDebug :shared:compileKotlinIosArm64 :shared:compileKotlinIosSimulatorArm64 :shared:checkXcodeProjectConfiguration
```

Run the iOS host from `iosApp/iosApp.xcodeproj` in Xcode. Kotlin compilation does
not replace a Swift-host build or interactive launch.

```sh
./gradlew :shared:testAndroidHostTest
./gradlew :shared:iosSimulatorArm64Test
```

Simulator tests require an available ARM iOS simulator. Host-safe tests must not
be blanket-excluded by `*IntegrationTest` naming. Device UI checks, simulator
tests and JVM host tests cover different boundaries.

## GitHub Actions

`.github/workflows/mobile.yml` runs on main pushes, pull requests and manual
dispatch, with only `contents: read`. Official checkout v6/setup-java v5 actions
are pinned to verified commits. Both jobs use Zulu JDK 21 (matching the Gradle
daemon's Azul requirement), without signing or application-service credentials.

| Job | Verified hosted image/toolchain |
|---|---|
| Android | `ubuntu-24.04` x64, Android platform 37.1/build-tools 37.0.0 |
| iOS | `macos-26` ARM64, `/Applications/Xcode_26.2.app/Contents/Developer`, iPhone 17 / iOS 26.2 |

The images were checked against GitHub's
[hosted runner reference](https://docs.github.com/en/actions/reference/runners/github-hosted-runners)
and the
[Ubuntu 24.04](https://github.com/actions/runner-images/blob/main/images/ubuntu/Ubuntu2404-Readme.md)
and [ARM macOS 26](https://github.com/actions/runner-images/blob/main/images/macos/macos-26-arm64-Readme.md)
inventories. Images change; CI fails explicitly if the selected simulator is
missing instead of silently substituting a different runtime.

The Android job invokes `"$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager"`
(the hosted image does not add it to `PATH`), ensures the approved SDK packages
and runs:

```sh
./gradlew :androidApp:assembleDebug :androidApp:lintDebug \
  :core:domain:testAndroidHostTest :core:data:testAndroidHostTest \
  :core:presentation:testAndroidHostTest :shared:testAndroidHostTest
```

For iOS, use a compatible local Xcode (the hosted job sets `DEVELOPER_DIR` to
the path above), discover/boot the simulator, and pass its UUID to **each** test
task. The following matches CI; skip `boot` only if that device is already booted.

```sh
simulator_id=$(xcrun simctl list devices available --json | jq -er \
  '[.devices["com.apple.CoreSimulator.SimRuntime.iOS-26-2"][] |
    select(.name == "iPhone 17")][0].udid // error("iPhone 17 / iOS 26.2 unavailable")')
xcrun simctl boot "$simulator_id"
xcrun simctl bootstatus "$simulator_id" -b
./gradlew :shared:compileKotlinIosArm64 :shared:compileKotlinIosSimulatorArm64 \
  :shared:linkDebugFrameworkIosSimulatorArm64 :shared:checkXcodeProjectConfiguration \
  :core:domain:iosSimulatorArm64Test --device "$simulator_id" \
  :core:data:iosSimulatorArm64Test --device "$simulator_id" \
  :core:presentation:iosSimulatorArm64Test --device "$simulator_id" \
  :shared:iosSimulatorArm64Test --device "$simulator_id"
xcodebuild -list -project iosApp/iosApp.xcodeproj
xcodebuild -project iosApp/iosApp.xcodeproj -scheme Atlante \
  -configuration Debug -sdk iphonesimulator \
  -destination 'generic/platform=iOS Simulator' CODE_SIGNING_ALLOWED=NO build
```

`Atlante` is a shared scheme, distinct from any user-specific `iosApp` scheme.
The unsigned command builds the Swift host with Xcode's Kotlin embed environment;
do not invoke the embed task standalone. These jobs verify builds/tests, not
interactive navigation, screen readers or release logging. Actual green hosted
runs require separate user-authorized publication; local success is not CI evidence.
