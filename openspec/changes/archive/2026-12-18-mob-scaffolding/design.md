# Design

## Context

See `proposal.md` for motivation and shared-spec requirement references, and
`decisions.md` for the user-confirmed choices. The repository currently registers
only `:shared` and `:androidApp`. `shared/build.gradle.kts` already uses the modern
Android KMP library plugin, two ARM iOS targets, a static `Shared` framework and
host/device test registration. `androidApp/build.gradle.kts` is a thin host.
The Swift app has no DI initialization, and no CI workflow is tracked.

The catalog and wrapper currently specify Kotlin 2.4.21, AGP 9.3.1, Compose 1.13.0
and Gradle 9.9.3. Preserve these rather than copying skill-example versions.
OpenSpec configuration/schema modifications predate this change and must remain
untouched.

## Goals / Non-Goals

**Goals:** Make architectural boundaries executable through module dependencies;
keep transport/platform implementation separate from domain models; prove native
host integration and cross-platform text parity without live services.

**Non-Goals:** No framework for speculative feature flows, no generated transport
types, no production design system, and no persistence or authorization substitute.
The two temporary screens implement `specs/mobile-app-shell/spec.md`, not Figma
product screens. Logging implements `specs/mobile-diagnostics/spec.md`.

## Decisions

### 1. Module graph and app assembly (D1, D4)

```text
:androidApp -> :shared <- iosApp (Shared framework)
:shared -> core and feature modules needed for assembly
:core:domain
:core:data -> :core:domain
:core:presentation -> :core:domain
:feature:<name>:domain -> :core:domain
:feature:<name>:data -> own domain + :core:data + :core:domain
:feature:<name>:presentation -> own domain + :core:presentation + :core:domain
```

Register all three layers for access, workspace, boards, cards, labels and
transfers. Keep them empty except for build configuration and concise boundary
documentation until actual capability work supplies contracts and implementations.
Do not add empty Koin modules, speculative repositories, stub backend operations
or placeholder product screens. `:shared` owns the temporary routes and app
assembly. Future feature graphs expose cross-feature callbacks, never imports of
another feature's routes.

Preserve Android namespace/application identity and the iOS framework's name,
static linkage, target set and deployment floor. Only app assembly publishes the
host-facing framework; core/feature libraries do not need independent frameworks.
No `:core:designsystem` exists in this change. Every module retains the approved
Android/iOS targets and JVM bytecode settings.

**Alternative:** Rename `:shared` to `:composeApp` or delay feature shells.
Rejected by D1; the existing name is not an AGP restriction.

### 2. Small convention build and dependency pins (D2, D3)

Include `build-logic` through plugin management. Share the root catalog with that
included build. Provide only KMP-library, Compose-library and Android-application
conventions, composing common configuration instead of copying a full plugin
suite. Keep app-specific framework and identity settings explicit.

The KMP convention applies Kotlin Multiplatform and the modern Android KMP
library plugin, configures approved targets and shared host/native test tasks,
and adds `kotlin.test`. Compose conventions add the existing Compose compiler/UI/
resources/lifecycle support as required. Serialization is enabled where routes
need it, not forced into pure domain modules. Feature presentation receives only
the approved architecture dependencies it needs.

Resolve/pin compatible Koin, Navigation, Serialization and Coroutines versions
in the catalog before adding them. Preserve Kotlin/AGP/Compose/wrapper versions.
The user approved Koin 4.2.2, JetBrains Navigation 2.10.0, Kotlinx Serialization
1.13.0 and Coroutines 1.11.0 during implementation preflight on 2026-12-12.
Their published Kotlin baselines do not exceed 2.4.21; target compilation must
verify the final resolved dependency graph.
If approved versions cannot coexist, stop for user agreement rather than upgrade
the stack. Build-logic's Gradle execution JDK must be compatible with the wrapper;
this is distinct from Android bytecode target 11.

Preserve working Android KMP preview configuration. Do not transplant
`debugImplementation` into KMP source sets or copy deprecated DSL snippets.
Do not exclude all `*IntegrationTest` from host tests; no such exclusion is needed
for this foundation.

**Alternative:** Repeated build files. Rejected by D2 in favor of consistent rules.

### 3. Domain snapshots and helper boundaries (D6, D8, D9)

Place immutable Board, Column, Card, Label and User snapshots in `:core:domain`.
Use standard UUID/Instant types, explicit parent/owner references, positions,
Long card numbers, a palette-name enum, Card display ID and label-ID sets.
Use shared specs to determine fields; do not invent fields absent from those
specs or infer API requiredness. Models hold backend-supplied identities/times;
no random-ID defaults, timestamp generation, passwords or tokens.

Flat relationships avoid stale duplicated board graphs. Own collection storage
so mutating a supplied label collection cannot alter a snapshot. These models
must not carry serialization annotations or be used as generated DTOs. A future
API adapter maps published transport types into them.

Provide a small typed result with success/error branches and map/onSuccess/
onFailure helpers. Validation errors identify the field and failure kind without
including input values. Do not add HTTP error enums, retry policy or broad
exception-catching helpers. Coroutine cancellation must propagate unchanged
where suspending code is introduced.

Represent field-length bounds centrally, deriving their values from the shared
requirements referenced in the proposal. Implement ASCII board-key normalization/
validation but not key uniqueness. Email/password bounds do not imply full email
syntax/composition validation is implemented. No server mutation algorithms or
label sorting/case-folding utilities are added.

**Alternative:** ID wrappers or nested snapshots. D8 selected standard types and
flat relationships to minimize boilerplate and duplicated mutable state.

### 4. Unicode normalization as an injected platform capability (D9, D10)

Keep the NFC interface and field-aware normalization/counting/validation pipeline
in `:core:domain`. Implement the NFC adapter/factory in `:core:data` for Android
(`java.text.Normalizer`) and iOS (Foundation canonical composition). Assemble the
adapter through Koin. This keeps domain free of Android/Foundation imports while
using each OS's native normalization.

Apply the exact sequence and password exception from `text-length` requirement
`Text is normalized before validation` and `Passwords are normalized without
trimming`. Validate malformed surrogate input before handing it to native APIs;
retain enough raw-input information to reject prohibited single-line controls
even if trimming would remove them. Explicitly handle Unicode White_Space rather
than assuming `trim()` matches the contract. Count valid surrogate pairs as one
code point; never substitute UTF-16 length or grapheme count. Return normalized
text/count or a field error, not truncated input.

Run a shared fixture corpus through the actual NFC adapters in `:core:data`
common tests on Android host and iOS simulator. Cover combining sequences,
non-Latin text, emoji/ZWJ, whitespace, CRLF/lone CR, allowed multiline controls,
disallowed controls, unpaired surrogates, preserved password whitespace and
length boundaries. Tests in core domain use hand-written NFC fakes where
isolating pure pipeline behavior is useful. No I/O or Unicode library is needed.

**Alternative:** Shared Unicode library. D10 chose native adapters without another
dependency. Platform Unicode-version differences remain a parity-test risk.

### 5. Minimal MVI, dispatchers and UI text (D5, D6)

Put the generic ViewModel base in `:core:presentation`: owned MutableStateFlow,
public read-only StateFlow, protected atomic update and action handling. Do not
mandate event channels or a generic reducer/effect runtime. Use ordinary
JetBrains lifecycle artifacts and constructor injection.

Define the dispatcher capability in core domain using the approved Coroutines
types; supply default/platform implementations from core data and Koin assembly.
Presentation depends on the capability, not core data. Tests can inject
hand-written dispatchers/fakes; do not add Turbine, AssertK, MockK, Robolectric or
coroutines-test without separate approval. Keep foundational state-update tests
synchronous; this change has no async business flows to simulate.

Provide `UiText` resource/dynamic variants in core presentation, including
composable and suspend resolution paths using shared resources. Do not fabricate
product error copy or status-only backend mappings.

The shell can exercise Koin ViewModel resolution and lifecycle-aware state
collection without inventing an action for plain navigation. Root composables
resolve ViewModels; Screen composables render state and forward callbacks.
Navigation controller state stays framework-owned; no custom app-state
composition locals, forced stability annotations or unnecessary side effects.

**Alternative:** Pattern-only MVI or mandatory event support. D5 chose a minimal
reusable base while preserving simple click callbacks.

### 6. Once-per-startup DI and safe platform logging (D3, D7)

`shared/commonMain` assembles only real bindings. Android starts Koin from an
Application startup hook; Swift starts it once from the native App initializer.
Do not start Koin in `MainViewController` or composable rendering, where repeated
creation would duplicate global initialization.

Define a logger capability in core domain and platform implementations in core
data. Accept only a predefined event enum/identifier, with no free-form payload,
Throwable or user-value parameter. Use platform logging APIs, not a monitoring
SDK. Log only explicitly chosen fixed application lifecycle/navigation events.
Native hosts supply build-mode selection: Android's host build configuration
and Swift `#if DEBUG`. Release binds a no-op implementation on both platforms;
KMP libraries do not pretend to have Android debug/release variants.

Use recording/no-op fakes for tests. Verify platform debug output and release
silence separately; redaction must not depend on stripping an arbitrary string.
No output is transmitted externally.

**Alternative:** No-op-only logging. D7 selected development platform output with
structurally payload-free logging.

### 7. Temporary navigation and native lifecycle (D11, D12)

Use typed serializable routes and a shared NavHost in `:shared`, with the exact
temporary copy/actions in `mobile-app-shell`. Use the approved fixed-light
temporary Material primitives already installed, without extracting a design
system or inventing Figma tokens/icons. Visible text back actions avoid new icon
dependencies. Keep shared English resources and meaningful semantics.

Use safe-area padding and scalable layouts. At the largest OS accessibility
text-size setting on each tested Android phone/tablet and iPhone/iPad, keep
headings and action text unclipped and actions reachable, permitting scrolling
when necessary. Navigation hit areas must measure at least 48 by 48 dp on
Android and 44 by 44 points on iOS. Preview each temporary screen with the same
temporary appearance. Cold launches always start at the root; no saved route,
account or draft store is introduced. Framework-managed navigation during the
current process does not create a cross-platform process-kill restoration promise.

Android system back and visible back on both platforms are acceptance checks.
Do not assume iOS edge-swipe behavior or add gestures/deep links as requirements.

**Alternative:** One placeholder or Figma-only shell. D11 approved an explicit
non-product two-screen check.

### 8. Build and device verification (D13, D14)

Add GitHub Actions jobs for Linux Android assembly, lint and host tests, and a
GitHub-hosted ARM macOS job for shared iOS simulator tests/framework and unsigned
Swift-host build. Select available runner/JDK/Xcode/SDK versions during
implementation and record them in reproducible instructions; do not invent a
runner label. Use minimal workflow permissions and no production/service secrets.

Provide a shared Xcode scheme if necessary so CI does not depend on user-specific
scheme files. Determine a usable simulator from the runner's installed devices.
Unsigned simulator host builds validate Swift/Kotlin integration; compiling
Kotlin targets alone is insufficient.

Implementation preflight verified GitHub's hosted-runner reference and
`actions/runner-images` inventories; the user approved `ubuntu-24.04` (x64),
`macos-26` (ARM64), Zulu JDK 21, Xcode 26.2, Android platform 37.1/build-tools
37.0.0 and iOS 26.2 simulators. Select Xcode through `DEVELOPER_DIR` and discover
the iPhone 17 simulator UUID at runtime; native test tasks accept `--device`.
Both images include the selected Android SDK packages. Use official checkout/
setup-java actions pinned to verified commit SHAs. Keep publication permission
separate from workflow authoring and simulator use.
The shared `Atlante` scheme avoids ambiguity with existing user-specific
`iosApp` schemes without modifying those files.

Native smoke checks exposed white Android status-bar icons over the fixed-light
shell when the OS is dark. The user approved the existing screenshot smoke
check as the regression test without adding UI-test infrastructure. Set explicit
light edge-to-edge system-bar styles in the Android host; the iPhone's existing
status-bar behavior passed the same OS-appearance check.

Use existing wrapper tasks and discover new module tasks after registration:
Android `:androidApp:assembleDebug`, `:androidApp:lintDebug` and affected
`:<module>:testAndroidHostTest`; iOS affected `:<module>:iosSimulatorArm64Test`,
`:shared:compileKotlinIosArm64`, `:shared:compileKotlinIosSimulatorArm64`,
`:shared:linkDebugFrameworkIosSimulatorArm64` and
`:shared:checkXcodeProjectConfiguration`. Build the Swift host with
`xcodebuild -project iosApp/iosApp.xcodeproj -scheme <shared-scheme> -sdk iphonesimulator -destination 'generic/platform=iOS Simulator' CODE_SIGNING_ALLOWED=NO build`
in Xcode's proper build environment. Do not run the embed/sign task standalone.

Keep tests with the work they verify. Model tests target meaningful identity/
relationship/collection behavior, not constants or trivial accessors. Utility
tests cover error propagation, result mapping and state isolation. Native tests
cover the actual NFC adapters. Add no new UI testing framework; manual checks on
Android phone/tablet and iPhone/iPad cover launch, forward/back, cold restart,
the largest OS accessibility text-size setting, unclipped headings/action text,
reachable actions without unsafe-area overlap, measured navigation hit areas
(at least 48 by 48 dp on Android and 44 by 44 points on iOS),
TalkBack/VoiceOver and development/release logging. Include these explicit
checks in the documented manual acceptance checklist.

CI workflow creation and actual green runs are distinct. Check runs on a branch
only after normal user-authorized publication; do not push automatically.
Missing devices, compatible toolchains or CI access are blockers to the relevant
acceptance checks, not reasons to report those checks passed.

**Alternative:** Self-hosted iOS or automated-only acceptance. D13/D14 approved
hosted builds and interactive smoke checks.

## Risks / Trade-offs

- [Many initially empty modules] -> Keep shells minimal and document boundaries;
  do not add stub runtime code to justify their existence.
- [Platform NFC/Unicode-version differences] -> Run identical native-adapter
  fixtures on Android and iOS; resolve discrepancies before helper completion.
- [Future API contract differs from snapshots] -> Isolate generated DTOs and
  mapping in later data work; no hand-written wire assumptions here.
- [Partial validation mistaken for complete acceptance] -> Name/document helpers
  by their actual text/length/key scope and explicitly defer feature rules.
- [Build-mode leakage] -> Select logger at native startup and verify release
  silence on both platforms.
- [Hosted runner or toolchain unavailable] -> Verify supported versions first;
  request agreement if preserving the current stack becomes impossible.
- [Manual coverage cannot run locally] -> Keep acceptance pending and request
  device/simulator access or recorded user validation; do not substitute builds.
- [Temporary UI mistaken for product design] -> Label it as scaffolding and keep
  all theme/language/product decisions with future Figma-aligned work.

## Implementation Verification Evidence

- Foundation tests: 28 tests per platform (18 domain, 5 data, 2 presentation,
  3 shared assembly) pass on Android host and the iOS 26.2 simulator.
- Native builds: Android Debug/Release APKs, Android lint, both Kotlin iOS
  targets, simulator framework linking, and unsigned Swift Debug/Release host
  builds pass. Workflow YAML and embedded shell syntax checks pass.
- Native shell: Android phone (API 35), Android tablet (API 36), iPhone 17 and
  iPad (A16) (iOS 26.2) exercise forward/visible-back navigation and native host
  creation. Android system back passes. Termination from the second screen resets
  to the root on all four devices. Android offline launch/reset checks pass.
- Accessibility: maximum OS text settings on all four tested devices show
  unclipped headings/actions and safe, reachable buttons in portrait and
  landscape. Native layout/AX measurements meet minimum hit areas.
  The settled Android shell under dark OS appearance now has readable system-bar
  icons; the equivalent iPhone check passes. Actual TalkBack/VoiceOver traversal
  remains pending; native semantics inspection is not spoken-output evidence.
- Diagnostics: fresh Android/iPad Debug logs contain all four fixed enum events.
  Android Release and the unsigned iPhone simulator Release host produce zero
  foundation events after launch and forward/back actions; repeated iOS Release
  host creation is also silent. Verification artifacts include
  `android-development-events.txt`, `ipad-development-events.txt`,
  `android-release-events.txt` and `iphone-release-events.txt`. The Android
  Release APK used a disposable emulator-only test signature; permanent release
  signing configuration was not changed. Source inspection confirms an
  enum-only API and no external logging service or networking implementation.
- Hosted CI: the user authorized branch publication and
  [PR #1](https://github.com/gregoriomassarabbc/atlante-kmp-mobile/pull/1).
  [Run 49040196735](https://github.com/gregoriomassarabbc/atlante-kmp-mobile/actions/runs/49040196735)
  passes both Android and iOS jobs at source revision `8c3c04d`. Android build,
  lint and host tests pass; iOS compile/link/simulator tests and the unsigned
  Swift-host build pass. The initial Android job failed because `sdkmanager`
  was absent from `PATH`; invoking the installed command through `ANDROID_HOME`
  fixes that failure without changing the approved matrix.
- Outstanding gates: actual TalkBack/VoiceOver acceptance and iOS cold launch
  with genuinely isolated connectivity remain pending by explicit user decision.
  Tasks 6.4, 8.2 and 8.3 stay unchecked; builds and native semantics inspection
  are not substitutes for these checks.
- Subsequent Android check on the current design-system-integrated tree:
  `:androidApp:assembleDebug` passed. On isolated Android 15 phone and Android
  16 tablet emulators with Wi-Fi and mobile data disabled and no active default
  network, UI automation verified forward navigation, visible Back, system Back
  and termination/relaunch to the root. At font scale 2.0, hierarchy bounds for
  both actions exceeded 48 x 48 dp on each emulator. This is not a visual
  clipping or spoken TalkBack check. The emulators were stopped afterwards;
  the connected physical device was not used. The outstanding gates above
  remain pending.
- Subsequent user-assisted TalkBack check: on a Pixel 7a running Android 17,
  the user reported that both shell screens announced the heading followed by
  the correctly labeled button in order. The user also reported passing visual
  checks at maximum font size on both screens in portrait and landscape. A
  subsequent attempt to measure the phone's buttons at maximum size could not
  confirm the setting or app focus, so no phone measurement was recorded. The
  phone's TalkBack service and font scale were restored after the checks, and
  the task-installed app was removed. Android tablet TalkBack, iOS VoiceOver and
  genuinely offline iOS cold launches remain pending.
- Cleanup: original text-size, rotation, Android connectivity and OS-appearance
  settings are restored. Android phone/iPhone hosts are restored to Debug builds.
  Temporary Android UI instrumentation is stopped and the disposable signing
  key is removed. The task-created tablet emulator and both iOS simulators are
  stopped at the manual acceptance pause; the pre-existing phone emulator and
  physical devices are preserved.
- Final scope review: the published diff preserves `:shared`/`:androidApp`,
  application identity, static `Shared`, ARM iOS targets, configured SDK floors,
  JVM bytecode 11 and the existing Kotlin/AGP/Compose/wrapper versions. The three
  core modules, eighteen feature-layer shells and dependency edges match D1.
  Only approved architecture pins and required platform/lifecycle integration
  were added; there is no desktop target, API/DTO implementation, persistence,
  monitoring SDK or new test framework. README and repository instructions now
  describe the implemented foundation without claiming product features.
  Pre-existing OpenSpec config/schema edits remain unchanged and unstaged.

## Migration Plan

Introduce build conventions/modules first, preserving native identities/framework
linkage. Land utilities/tests, then DI and the temporary shared navigation.
Replace starter greeting code and its obsolete tests only when the new shell is
wired; preserve unrelated worktree/index changes. Add CI/docs and perform the
acceptance checks before declaring the chunk complete.

There is no persisted-data migration or deployment to a backend. Rollback is a
normal revert of the implementation changes, restoring the starter build/UI;
do not reset unrelated user work or rewrite history.

## Open Questions

- Exact approved-library pins and hosted runner/toolchain selections are safely
  deferred to the implementation preflight in tasks 1.1 and 7.1. The architecture
  and target floors are fixed; incompatible choices require user agreement.
