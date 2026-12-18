# Decisions: mob-scaffolding

Confirmed with the user on 2026-12-12.

## Summary

Establish the Android/iOS mobile foundation described by the shared breakdown's
`mob-scaffolding` chunk. Preserve the existing hosts and shared assembly while
adding isolated modules, reusable architecture, domain/text utilities, a temporary
navigation demonstration and CI. This request creates planning artifacts only.

## Decisions

### D1 - Module layout
- **Question**: Which module layout should this change establish?
- **Decision**: Retain `:shared` and `:androidApp`; add `:core:domain`, `:core:data`, `:core:presentation` and `:feature:<name>:{domain,data,presentation}` for access, workspace, boards, cards, labels and transfers. Feature modules are shells, not implemented product features. Features never depend on each other; presentation depends on domain, and data implements domain contracts.
- **Alternatives**: Core only; rename assembly to `:composeApp`.
- **Why**: User selected and confirmed core plus feature shells.
- **Depends on**: None.

### D2 - Build conventions
- **Question**: How should repeated module build configuration be managed?
- **Decision**: Use a small included `build-logic` build providing KMP, Compose and Android application conventions; preserve the existing version catalog and toolchain settings.
- **Alternatives**: Explicit repeated module builds.
- **Why**: User confirmed reusable build rules after clarification.
- **Depends on**: D1.

### D3 - Dependencies and assembly
- **Question**: Which architecture libraries may be introduced?
- **Decision**: Approve Koin, JetBrains Compose Navigation, Kotlinx Serialization and explicit Coroutines dependencies. Select compatible pinned versions during implementation. Assemble dependencies/navigation in `:shared`; initialize Koin once per native application startup, not per view-controller creation.
- **Alternatives**: Manual DI with typed navigation; manual DI and minimal navigation.
- **Why**: User selected and confirmed the recommended architecture stack.
- **Depends on**: D1.

### D4 - Platforms
- **Question**: Should configured platform targets and floors change?
- **Decision**: Preserve Android min SDK 26, compile SDK 37.1, target SDK 37, JVM bytecode 11; iOS 18.2, `iosArm64`, `iosSimulatorArm64` and the static `Shared` framework. Cover phone and tablet layouts without adding desktop or `iosX64`.
- **Alternatives**: A changed support matrix.
- **Why**: User selected preservation.
- **Depends on**: None.

### D5 - MVI and dispatchers
- **Question**: What reusable presentation foundation should exist?
- **Decision**: Provide a minimal generic state/action ViewModel with read-only StateFlow and protected state updates, lifecycle-aware Root/Screen separation, and injectable dispatchers. No mandatory event channel, reducer framework or persistence. Plain click navigation uses callbacks.
- **Alternatives**: Documented pattern without a base class; base with opt-in event support.
- **Why**: User selected the minimal base and confirmed the summary.
- **Depends on**: D3.

### D6 - Results and UI text
- **Question**: Which app-wide utilities belong in scaffolding?
- **Decision**: Provide typed results and field-aware validation errors in core domain and resource-backed/dynamic `UiText` in core presentation. Preserve cancellation; do not define speculative HTTP status/error mappings.
- **Alternatives**: Defer these utilities to subsequent feature work.
- **Why**: Chunk scope and the confirmed summary include these utilities.
- **Depends on**: D1, D5.

### D7 - Logging
- **Question**: What logging foundation is approved?
- **Decision**: Shared logger interface with Android/iOS platform adapters accepting fixed event identifiers only; release builds use a no-op logger. No arbitrary values, raw exceptions, credentials, email addresses or monitoring SDK.
- **Alternatives**: No-op logger on all builds.
- **Why**: User selected safe platform logging.
- **Depends on**: D1, D3.

### D8 - Domain representation
- **Question**: How should shared models represent identity, time and relationships?
- **Decision**: Immutable flat Board, Column, Card, Label and User snapshots with `kotlin.uuid.Uuid`, `kotlin.time.Instant`, parent/owner UUID references, positions, Long card numbers, palette-name enum values and Card label UUID sets/display ID. No passwords/tokens or client-assigned identities. These are domain models, not API DTOs.
- **Alternatives**: Per-entity ID wrappers; validated strings; nested entity graphs.
- **Why**: User selected Kotlin standard types and flat snapshots.
- **Depends on**: D1.

### D9 - Validation boundary
- **Question**: Which pure validation helpers belong here?
- **Decision**: Field-aware text normalization, invalid-character rejection, Unicode code-point counting, shared field-length bounds and ASCII board-key rules. No silent truncation. Defer RFC5322 email syntax, password composition and full label-name case folding to feature chunks; server ownership, uniqueness, numbering, mutation and deletion remain server responsibilities.
- **Alternatives**: Implement all pure field rules now.
- **Why**: User selected text plus limits, not complete feature validation.
- **Depends on**: D6, D8.

### D10 - Unicode implementation
- **Question**: How should NFC normalization work across Android and iOS?
- **Decision**: Common algorithms with a narrow platform NFC adapter: Android `java.text.Normalizer`, iOS Foundation canonical composition. Explicit Unicode White_Space handling and shared tests run on both platforms.
- **Alternatives**: Add a shared Unicode library.
- **Why**: User approved built-in platform NFC after clarification.
- **Depends on**: D4, D9.

### D11 - Temporary navigation UI
- **Question**: How should the skeleton demonstrate navigation without a product design?
- **Decision**: Two temporary routes: `Atlante scaffolding`, with `Open navigation check`, then `Navigation check`, with `Back`. Use temporary English shared resources, a fixed light appearance, scalable text, usable touch targets and safe-area padding. No telemetry, permissions or product diagnostics.
- **Alternatives**: Single placeholder route; Figma-only shell.
- **Why**: User selected the two-screen demonstration after clarification.
- **Depends on**: D3, D4.

### D12 - Shell lifecycle
- **Question**: What should a cold launch do?
- **Decision**: Start at the root with no process-kill restoration guarantee or storage. This does not decide future account/session or draft restoration. No loading, remote-error or offline flows exist in this local demonstration.
- **Alternatives**: Persist the last route; different temporary theme behavior.
- **Why**: User selected temporary state after clarification.
- **Depends on**: D11.

### D13 - CI
- **Question**: Which build infrastructure is approved?
- **Decision**: GitHub-hosted Linux Android build/host tests and macOS ARM iOS simulator build/tests plus unsigned Swift-host build. No store distribution, signing credentials or real backend services.
- **Alternatives**: Self-hosted macOS; defer CI and leave completion unmet.
- **Why**: User selected GitHub-hosted CI.
- **Depends on**: D2, D4.

### D14 - Verification
- **Question**: What establishes completion?
- **Decision**: Focused `kotlin.test` tests with hand-written fakes for domain/text/MVI/utilities, Android and iOS builds, and manual phone/tablet launch, navigation/back and accessibility smoke checks on both platforms. No new UI-test framework.
- **Alternatives**: Automated foundation only with interactive acceptance unverified.
- **Why**: User selected automated plus manual verification.
- **Depends on**: D5, D6, D8, D10, D11, D13.

## Facts

- Chunk scope and completion criteria come from `docs/breakdown/chunks/03-mob-scaffolding.md` in the `atlante-shared-specs` store.
- Only `:shared` and `:androidApp` are registered; no feature/core modules or build-logic exist - source: `settings.gradle.kts`.
- Shared targets, framework, test registration and current dependencies are configured in `shared/build.gradle.kts`; versions are in `gradle/libs.versions.toml`.
- Android application identity and bytecode target are in `androidApp/build.gradle.kts`; iOS deployment floor and shared Gradle invocation are in `iosApp/iosApp.xcodeproj/project.pbxproj`.
- Existing UI and tests are starter examples, not feature behavior - source: `shared/src/commonMain/kotlin/com/gregorio/atlante/App.kt`, `shared/src/commonTest/kotlin/com/gregorio/atlante/SharedCommonTest.kt`.
- No CI workflow is tracked - source: `git ls-files .github`.
- Local mobile specs inventory is empty; schema is `careful-planning`, with a registered shared-spec reference - source: `openspec list --specs --json`, `openspec/config.yaml`, `openspec context --json`.
- Shared domain and normalization authorities were read in full using `openspec show <id> --type spec --store atlante-shared-specs` for domain-board, domain-column, domain-card, domain-label, domain-user, domain-ordering and text-length.

## Out of scope

- Production feature UI/design system, theme selection, launch language policy and product form layouts.
- HTTP client, generated API client/DTOs, backend error mapping, environment URLs and TLS rules.
- Authentication/session/token storage, offline/cache/draft persistence, sync and database migration.
- Client enforcement of server uniqueness/ownership, card number allocation or cascade deletion.
- Email syntax, password composition and label case-folding helpers.
- Notifications, file integration, deep links, biometrics, permissions, analytics and monitoring.
- Desktop/iosX64 targets, store release, signing secrets and automatic Git commits/pushes.
- Application code changes within the propose workflow.

## Deferred

- Exact compatible architecture-library pins and GitHub-hosted runner/Xcode/JDK selections - settle before implementation adds dependencies/workflows; verify available versions and preserve D4.
- Production UI/theme/language, sessions, API generation and platform features - settle before their respective future changes; not needed for this skeleton.
