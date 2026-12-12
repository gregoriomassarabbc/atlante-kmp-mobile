# Tasks

Implementation starts only after a separate apply request. Follow `decisions.md`
and `design.md`; shared-spec requirement references are in `proposal.md`. All
checks below are future implementation checks, not claims of current success.

## 1. Dependency preflight and convention build

- [x] 1.1 Verify compatible pinned Koin, JetBrains Navigation, Serialization and Coroutines versions against the existing catalog/wrapper, present the pins to the user and settle them before manifest edits; verify agreement is recorded and no unapproved dependency or toolchain upgrade is required.
- [x] 1.2 Create the included `build-logic` build and small KMP/Compose/Android-application conventions using the shared catalog; verify included-build plugin validation and `./gradlew tasks --all` succeed with approved targets and bytecode settings.
- [x] 1.3 Migrate existing shared/Android build configuration to those conventions while retaining application identity, SDK settings, previews and static `Shared` framework; verify `./gradlew :androidApp:assembleDebug :shared:compileKotlinIosArm64 :shared:compileKotlinIosSimulatorArm64 :shared:checkXcodeProjectConfiguration`.
- [x] 1.4 Document build-logic ownership, the preserved `:shared` assembly and selected dependency pins in repository build/architecture documentation; verify instructions match the configured plugins and successful commands.

## 2. Core and feature module graph

- [x] 2.1 Register `:core:domain`, `:core:data`, `:core:presentation` and domain/data/presentation shells for access, workspace, boards, cards, labels and transfers; verify `./gradlew projects` lists every approved module and no unapproved design-system/database/desktop module.
- [x] 2.2 Configure the dependency edges from design section 1 without speculative repositories, business operations or empty DI bindings; verify Gradle project dependency reports show no cross-feature or domain-to-data/presentation edges, and compile new modules for Android and both iOS targets.
- [x] 2.3 Document module boundaries and feature-extension conventions with the actual module names; verify every documented dependency direction matches the registered graph.

## 3. Domain snapshots, results and field utilities

- [x] 3.1 Implement flat Board/Column/Card/Label/User snapshots, Kotlin UUID/Instant identity/time, palette names, parent/owner references, positions, Long card numbers and label-ID sets; add focused model tests for identity distinct from display ID and supplied-collection mutation isolation, then verify `./gradlew :core:domain:testAndroidHostTest :core:domain:iosSimulatorArm64Test`.
- [x] 3.2 Implement typed results, focused result helpers and field-aware input-free validation errors; test transformed success, unchanged errors and correct callback branch behavior, then verify the core domain host/simulator tests pass.
- [x] 3.3 Implement centralized field bounds and ASCII board-key normalization/validation referencing shared requirements; add focused lower/upper boundary, lowercase ASCII and non-ASCII/digit key cases, then verify the core domain host/simulator tests pass without adding uniqueness checks.
- [x] 3.4 Document snapshot versus transport separation and the partial-validation boundary, including deferred email syntax/password composition/label case folding; verify documentation references the shared spec IDs and does not claim complete feature validation or server enforcement.

## 4. Unicode pipeline and native adapters

- [x] 4.1 Implement the domain NFC capability and field-aware shared normalization/counting pipeline; add focused fake-adapter tests for normalization order, raw prohibited controls, password whitespace, malformed surrogate rejection and non-truncating bounds, then verify core domain host/simulator tests pass.
- [x] 4.2 Implement Android Normalizer and iOS Foundation NFC adapters in core data; run an identical common fixture corpus through both actual adapters covering combining characters, Unicode White_Space, CRLF/lone CR, emoji/ZWJ, non-Latin text, multiline controls, invalid characters and length boundaries; verify `./gradlew :core:data:testAndroidHostTest :core:data:iosSimulatorArm64Test`.
- [x] 4.3 Document NFC adapter boundaries and shared text-length conformance, including normalization idempotence and differences from UTF-16/grapheme counting; verify both platform fixture outputs match the referenced shared scenarios.

## 5. MVI, dispatcher capabilities and UI text

- [x] 5.1 Implement the minimal state/action ViewModel base in core presentation, with read-only StateFlow and protected updates but no mandatory events; add synchronous fake/subclass tests for action-driven updates, repeated updates and instance isolation, then verify `./gradlew :core:presentation:testAndroidHostTest :core:presentation:iosSimulatorArm64Test`.
- [x] 5.2 Define the domain dispatcher capability and core-data implementations for assembly; verify hand-written controlled dispatchers can be injected without platform imports in presentation/domain and the affected Android/iOS compilation/tests pass.
- [x] 5.3 Implement resource/dynamic `UiText` and composable/suspend resolution using shared resources; verify Android/iOS compilation, focused non-Compose behavior where applicable, and resource-backed shell text in the native smoke checks.
- [x] 5.4 Document Root/Screen separation, lifecycle-aware state collection, direct navigation callbacks, optional future events and cancellation preservation; verify examples match the minimal foundation and introduce no unapproved test framework.

## 6. Native DI, safe logging and navigation shell

- [x] 6.1 Assemble real Koin bindings in `:shared` and initialize once from Android Application/Swift App startup, not view-controller or composable creation; add focused assembly tests with fakes and verify repeated native view creation does not cause duplicate Koin startup during smoke checks.
- [x] 6.2 Implement fixed-event logging capability, Android/iOS adapters and native build-mode selection with release no-op bindings; test recording/no-op selection with hand-written fakes and verify affected host/simulator tests pass with no arbitrary payload/Throwable API.
- [x] 6.3 Replace starter greeting behavior with typed `Atlante scaffolding` and `Navigation check` routes, exact English resource copy and visible navigation/back callbacks; verify Android APK and shared iOS framework builds, plus the forward/back scenarios in `mobile-app-shell`.
- [ ] 6.4 Add safe-area/scalable temporary layouts, labeled button semantics and matching fixed-light previews without a production design system; verify previews compile, headings/action text remain unclipped and actions reachable without unsafe-area overlap at the largest OS accessibility text-size setting on each tested Android phone/tablet and iPhone/iPad (scrolling if necessary), navigation hit areas measure at least 48 by 48 dp on Android and 44 by 44 points on iOS, and TalkBack/VoiceOver checks from the spec pass.
- [x] 6.5 Remove obsolete starter-only code/tests/assets only where replaced by this shell, preserving unrelated files; document the temporary appearance, root-on-cold-launch behavior and device smoke procedure, then verify no removed starter reference remains in the affected builds.

## 7. GitHub-hosted CI and reproducible native builds

- [x] 7.1 Verify available GitHub-hosted ARM macOS/Linux runners and compatible JDK/Xcode/Android SDK/simulator versions, present and settle the selections with the user before writing workflows; verify the agreed matrix preserves current targets/floors and requires no signing credentials or real service.
- [x] 7.2 Add a Linux Android CI job building the debug APK, running affected core/shared host tests and Android debug lint with minimal workflow permissions; verify the same commands succeed locally or on an authorized runner and host-safe tests are not excluded.
- [x] 7.3 Provide a shared Xcode scheme when needed and add the ARM macOS job running affected shared/core simulator tests, compiling both iOS targets, linking the simulator framework and building the Swift host unsigned; verify Xcode scheme discovery and the design's unsigned host command succeed without user-specific scheme files.
- [x] 7.4 Document exact runner/toolchain selections and runnable CI/local commands, including simulator prerequisites; verify commands match the workflows and distinguish framework compilation, Swift-host build and interactive launch coverage.
- [ ] 7.5 Verify actual Android/iOS workflow runs after normal user-authorized publication; request publication/access permission if needed, never push automatically, and leave this task incomplete until both jobs have green run evidence.

## 8. Integrated acceptance

- [x] 8.1 Run the integrated Android build/lint/affected host tests and iOS compile/link/simulator tests/unsigned Swift-host build from the final tree; verify all commands succeed and retain their results without treating build success as a device launch check.
- [ ] 8.2 Launch on Android phone/tablet and iPhone/iPad devices or simulators and exercise offline cold launch, forward navigation, visible Back, Android system back, repeated host creation and termination/relaunch; verify every `mobile-app-shell` navigation/lifecycle scenario and absence of backend/permission/storage side effects.
- [ ] 8.3 On each tested Android phone/tablet and iPhone/iPad, use the documented manual acceptance checklist to check unclipped headings/action text and reachable actions without unsafe-area overlap at the largest OS accessibility text-size setting (scrolling if necessary), measure navigation hit areas of at least 48 by 48 dp on Android and 44 by 44 points on iOS, and check readable contrast and logical TalkBack/VoiceOver labels/roles/order; verify the shell accessibility scenarios and record unavailable checks as pending rather than passing.
- [x] 8.4 Inspect fixed-event development output and release silence on Android and iOS; verify all `mobile-diagnostics` scenarios, no user-value/exception payload and no external transmission.
- [ ] 8.5 Review final changes against the agreed scope and record unit/native/CI/manual acceptance evidence; verify preserved application identity/framework/targets and no unapproved modules, dependencies, API assumptions, storage or unrelated worktree edits.
