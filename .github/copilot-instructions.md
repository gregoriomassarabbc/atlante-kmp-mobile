# Atlante Mobile

Atlante is an Android and iOS app for organizing work with Kanban boards, cards, and shared labels, including board-file import and export. It targets a Kotlin Multiplatform backend client and a shared Compose Multiplatform UI; the client is not implemented yet.

These are the mobile project decisions. Load the relevant repository-local skills listed below; when a skill example conflicts with this file, follow this file and call out the override. Figma is the source of truth for UI design; the backend's generated OpenAPI contract is the source of truth for wire behavior. A design or skill example does not authorize an undocumented endpoint or business rule.

The [backend instructions](https://github.com/gregoriomassarabbc/atlante/blob/main/.github/copilot-instructions.md) describe the server's target decisions. The backend remains a starter: server features and the OpenAPI snapshot are not yet implemented. The mobile foundation exists, but product features and the API client do not. Do not treat target decisions as installed functionality.

## Tech Stack

| Area | Choice | Status |
|---|---|---|
| Platforms | Android and iOS; shared Kotlin and Compose UI, native platform entry points | Current |
| Build and language | Kotlin 2.4.21, Gradle wrapper 9.9.3, AGP 9.3.1, version catalog | Current; see `gradle/libs.versions.toml` and the wrapper for updates |
| UI | Compose Multiplatform 1.13.0, Material 3, shared Compose resources and JetBrains lifecycle artifacts | Current; Figma determines the appearance |
| Android | Min SDK 26, compile SDK 37.1, target SDK 37; JVM bytecode target 11 | Current configuration, not a confirmed long-term support policy |
| iOS | `iosArm64` and `iosSimulatorArm64`; Xcode host, iOS deployment target 18.2 | Current configuration, not a confirmed long-term support policy |
| Async and presentation | Coroutines 1.11.0/Flow and minimal MVI with lifecycle-aware state | Current foundation; feature flows are not implemented |
| Dependency injection | Koin 4.2.2 | Current; assembled in `:shared`, initialized once at native startup |
| Navigation | Type-safe JetBrains Compose Navigation 2.10.0 | Current temporary two-screen shell; feature graphs are not implemented |
| Serialization | Kotlinx Serialization 1.13.0 | Current for typed routes; transport generation remains undecided |
| Networking | Ktor client | Suggested by skills; not installed or adopted yet |
| API client | Backend code-first OpenAPI; generated mobile types/client | Contract is a backend target; generation tool and workflow are undecided |
| Credentials and local data | Platform-protected credential storage; preferences/database only as requirements demand | Security requirement; concrete implementation, cache and offline policy undecided |
| Monitoring | Fixed-event local diagnostics with release no-op; no monitoring provider chosen | No SDK installed |
| Testing | `kotlin.test`; shared host, device and iOS simulator tasks | Foundation host/simulator tests exist; additional test libraries are proposals |

Do not introduce a library or platform target just because a skill names it. Ask before adding an unapproved dependency, tool, service, or module.

## Architecture

### Current layout

`settings.gradle.kts` includes `:shared`, `:androidApp`, `:core:{domain,data,presentation}` and `:feature:<name>:{domain,data,presentation}` for access, workspace, boards, cards, labels and transfers. Feature modules contain build configuration only. The included `build-logic` build provides KMP, Compose and Android application conventions.

`shared/src/commonMain` assembles DI and the temporary navigation shell; `androidApp` hosts the Android activity, and `iosApp` hosts the static `Shared` framework through Xcode. The user-approved fixed-light English two-screen shell is a temporary non-Figma scaffolding exception, not an Atlante design, production theme/language policy or product convention.

Core contains domain snapshots and partial text/field validation, platform NFC/dispatcher/logger adapters, and minimal MVI/`UiText` utilities. Domain snapshots are not transport DTOs; the API client and feature implementations remain out of scope.

### Direction

- Organize work by capability with clean dependency direction: `presentation -> domain <- data`. Keep domain models and interfaces independent of platform and transport implementations; map API types to domain types in data.
- Keep shared UI and business logic in common source sets. Put Android and iOS APIs behind a shared interface or `expect`/`actual`, with both platform implementations where needed.
- Prefer feature isolation, shared core code only for genuinely shared concerns, and app-level assembly for navigation and dependencies. Preserve the current feature/core module names; agree any further module migration separately.
- For screens, use state and actions with a ViewModel; use one-time events only when a ViewModel result requires them. Keep screen rendering independent of data and platform implementations.
- **Skill override — `kmp-module-structure`, `kmp-di-koin`, `kmp-navigation`:** the current app assembly is `:shared`, not `:composeApp`. A module name is not an AGP requirement. Do not rename or split it until a separate migration is agreed.
- **Skill override — `kmp-module-structure`:** do not copy desktop or `iosX64` targets, toolchain versions, or embedded API-key examples into this Android/iOS project. Generated app configuration is not secret storage.
- **Skill clarification — `kmp-presentation-mvi` and `kmp-unit-testing`:** plain click navigation uses callbacks; a ViewModel event is for navigation that depends on a ViewModel result. Do not copy the contradictory click-event test example.
- **Skill clarification — `kmp-compose-architecture` and `kmp-compose-components`:** framework-provided composition locals in previews are not permission to introduce custom app-wide state channels through composition locals.

## Features and Figma

Figma pages and representative mobile frames below are verified references; consult the applicable page for all device, theme, loading, empty, error, and interaction variants. They describe design intent, not implemented endpoints.

| Feature | Summary | Figma |
|---|---|---|
| Access and authorization | Register, sign in, refresh, sign out, and owner-only authorization. The backend must enforce ownership. | [01 Access](https://www.figma.com/design/O61wxesxW9PyN7Yu84gHqm/Gregorio-Massara-s-team-library?node-id=2326-2): [sign in](https://www.figma.com/design/O61wxesxW9PyN7Yu84gHqm/Gregorio-Massara-s-team-library?node-id=2342-2), [create account](https://www.figma.com/design/O61wxesxW9PyN7Yu84gHqm/Gregorio-Massara-s-team-library?node-id=2346-278), [session expired](https://www.figma.com/design/O61wxesxW9PyN7Yu84gHqm/Gregorio-Massara-s-team-library?node-id=2346-6772) |
| Workspace and boards | Browse and manage boards and their Kanban columns; filter and arrange cards as supported by the eventual contract. | [02 Workspace](https://www.figma.com/design/O61wxesxW9PyN7Yu84gHqm/Gregorio-Massara-s-team-library?node-id=2326-3), [04 Boards](https://www.figma.com/design/O61wxesxW9PyN7Yu84gHqm/Gregorio-Massara-s-team-library?node-id=2326-5), [Kanban board](https://www.figma.com/design/O61wxesxW9PyN7Yu84gHqm/Gregorio-Massara-s-team-library?node-id=2377-318) |
| Cards | Create, view, edit, move, label, and delete cards as supported by the eventual contract. | [05 Cards](https://www.figma.com/design/O61wxesxW9PyN7Yu84gHqm/Gregorio-Massara-s-team-library?node-id=2326-6): [card detail](https://www.figma.com/design/O61wxesxW9PyN7Yu84gHqm/Gregorio-Massara-s-team-library?node-id=2396-10206), [move card](https://www.figma.com/design/O61wxesxW9PyN7Yu84gHqm/Gregorio-Massara-s-team-library?node-id=2397-18380) |
| Labels | Manage a shared label library and apply labels to cards. | [03 Shared Labels](https://www.figma.com/design/O61wxesxW9PyN7Yu84gHqm/Gregorio-Massara-s-team-library?node-id=2326-4): [library](https://www.figma.com/design/O61wxesxW9PyN7Yu84gHqm/Gregorio-Massara-s-team-library?node-id=2359-32), [delete warning](https://www.figma.com/design/O61wxesxW9PyN7Yu84gHqm/Gregorio-Massara-s-team-library?node-id=2359-6854) |
| Transfers | Import and export board files; designs include preview, label matching, progress, and failure states. | [06 Import & Export](https://www.figma.com/design/O61wxesxW9PyN7Yu84gHqm/Gregorio-Massara-s-team-library?node-id=2326-7): [import](https://www.figma.com/design/O61wxesxW9PyN7Yu84gHqm/Gregorio-Massara-s-team-library?node-id=2398-318), [export](https://www.figma.com/design/O61wxesxW9PyN7Yu84gHqm/Gregorio-Massara-s-team-library?node-id=2399-16644) |

**Design/backend mismatch:** Figma includes password-recovery and reset screens, but the backend explicitly excludes those flows. Defer them; do not add recovery operations or imply they are supported until the backend scope changes by agreement.

## UI and Design Authority

- Use the [00 Design System](https://www.figma.com/design/O61wxesxW9PyN7Yu84gHqm/Gregorio-Massara-s-team-library?node-id=2317-2) and the relevant feature page as the source of truth for components, assets, tokens, typography, layouts, copy, and states. See [07 Shared States](https://www.figma.com/design/O61wxesxW9PyN7Yu84gHqm/Gregorio-Massara-s-team-library?node-id=2326-8) for shared interactions.
- Inspect the relevant Figma node and its variants before implementing UI. If a necessary element, state, asset, copy, or behavior is missing or inaccessible, ask; do not invent it or substitute a stock design.
- Figma has phone and tablet, portrait and landscape, and light and dark frames, as well as browser frames. Their existence does not decide the app's supported form factors, theme selection, or a browser target. Ask about missing platform-specific behavior.
- **Skill override — `kmp-compose-components`:** Figma wins over Material icon or color fallbacks, mandatory Material 3 bases, and previews for an unapproved theme. Use Material primitives when they faithfully implement the design; ask if they cannot. Do not invent missing dark colors or icons.
- Figma variable values were not verified during planning because the variable tool required an active selection. Inspect them when available; do not infer token values from names.

## Project Decisions

### Backend and environments

- The backend owns application database access and authorization. The mobile app uses its REST API; do not use Supabase Auth, PostgREST, client-side Supabase database access, server credentials, or direct database access.
- Configure non-secret API base URLs per approved environment. Environment names, addresses, local-device networking, and any development TLS exception are undecided. Never embed production credentials or signing secrets in an app or generated configuration.
- Keep automated tests isolated from production and remote Supabase. Ask before using any real backend environment or external service.

### API contract

- The backend targets code-first springdoc OpenAPI under `/api/v1`, with a deliberately committed schema snapshot and drift checks. The snapshot and business endpoints are not present in the current backend starter.
- Consume the actual published/generated contract when available. Preserve requiredness, nullability, UUIDs, UTC timestamps, numeric representations, typed collections, enum/discriminator behavior, bearer security, stable operation IDs, ProblemDetail error codes, and documented `Retry-After` headers.
- Do not guess paths, request fields, validation bounds, defaults, errors, or file formats from Figma. Raise a backend contract gap rather than inventing the wire behavior.
- The generator, generated-code placement, versioning, and regeneration/check commands remain undecided. Once agreed, isolate generated transport types from domain models and never manually edit generated files.
- **Skill override — `kmp-data-layer` and `kmp-error-handling`:** handwritten DTO/helper examples do not override the agreed OpenAPI generation strategy. Preserve structured backend errors and rate-limit headers rather than collapsing everything to status-only enums; handle contract-defined empty responses and rethrow coroutine cancellation.
- Treat removed/renamed fields, changed types or nullability, error codes, and new enum/union variants as potential client compatibility issues. Coordinate contract changes with the backend rather than silently accepting drift.

### Authentication and authorization

- The agreed backend scope is register, login, refresh, and logout only. No email verification, password recovery/change, external identity provider, or OAuth login without a new decision.
- Use the backend's short-lived bearer access JWT and opaque rotating refresh token. Authorization remains server-side and owner-only; do not trust a client-supplied identity for ownership.
- Never log passwords, tokens, signing keys, database credentials, or email addresses. Do not store credentials in plain preferences or expose them through diagnostic payloads.
- Store tokens using platform-protected credential storage, behind a shared interface. Android Keystore-backed protected storage and iOS Keychain are recommended; the exact implementation is pending. DataStore, if adopted, is for non-sensitive preferences, not token storage.
- Coordinate refresh so simultaneous requests cannot redeem the same rotating token twice. Avoid refresh loops or blind replays; handle logout and late responses without resurrecting a logged-out session. The exact single-flight, atomic token-pair replacement, retry, and ambiguous network-failure strategy requires agreement.
- On `429`, preserve the documented `RATE_LIMIT_EXCEEDED` code and `Retry-After` information. Do not invent server limits or add an IP-based client workaround.
- **Skill overrides — `kmp-data-layer` and `kmp-error-handling`:** do not copy DataStore token storage, `LogLevel.ALL`, raw `printStackTrace()`, or simplistic automatic refresh examples. Use protected storage, redacted logging, and contract-aware coordinated rotation instead.

### Local data, theme, and languages

- Offline behavior, caching, account isolation, retention/deletion, and draft persistence are undecided. Do not promise offline reads or writes, sync, or cross-account data reuse. Use Room only if an approved requirement needs it.
- **Skill override — `kmp-data-layer` and `kmp-module-structure`:** Room and offline-first examples are conditional patterns, not adopted requirements.
- Use Figma's verified theme variants and shared resources for user-facing copy and accessibility labels. Light/dark/system selection, launch languages, locale fallback, and date/number formatting policy remain open.
- Android `SavedStateHandle` restoration does not by itself persist an iOS process-killed session. Agree what must survive termination and implement platform-appropriate persistence only when required.

### Platform features, monitoring, and support

- Current supported build targets and configured OS floors are listed in the stack table; long-term support, tablet/orientation policy, and device coverage need agreement.
- Platform features such as file selection/sharing, deep links, biometrics, notifications, permissions, background work, and haptics require explicit product and platform decisions. Figma import/export frames do not establish file formats or implementation details.
- No monitoring SDK or provider is adopted. Agree on crash/performance collection, consent, retention, environment tagging, and privacy before adding one. Keep logs redacted in every environment.

## Accessibility

- Support TalkBack and VoiceOver with meaningful localized labels, roles, state, error announcements, logical focus and reading order. Mark purely decorative imagery appropriately.
- Provide usable touch targets, scalable text, sufficient contrast, and information that does not rely on color alone. Support accessible alternatives for gestures such as drag-and-drop when those interactions are implemented.
- Check long text, screen sizes, safe areas, navigation, and screen reader behavior on both platforms. Raise accessibility/design conflicts with the user; do not silently invent a replacement UI or claim conformance certification.

## Testing

Current automated tests cover foundation models, results, text/field utilities, native NFC adapters, MVI and DI assembly, not product feature coverage. Use the Gradle wrapper and add focused tests for behavior introduced or fixed. Native builds and semantics inspection do not replace actual screen-reader or offline-launch acceptance.

| Scope | Guidance |
|---|---|
| Shared unit | Test pure domain logic, mappers, ViewModels, authorization decisions, and session state with `kotlin.test`, hand-written fakes, and controlled time; exercise Android host and iOS simulator where applicable. |
| Integration | Exercise real data-layer collaboration with a controlled HTTP boundary and approved local-storage adapters; verify serialization, structured errors, cancellation, and account isolation without live production services. |
| Device and UI | Test real platform storage and Compose behavior on an Android device/emulator and iOS simulator; cover representative happy paths and meaningful failure, accessibility, and navigation states. |
| Auth/contract | Cover refresh rotation and concurrent requests, expired/reused tokens, logout and late responses, `429`/`Retry-After`, and representative OpenAPI contract compatibility when the client exists. |

AssertK, Turbine, Ktor MockEngine, and other test dependencies are suggested by skills but not yet installed or adopted. Prefer hand-written fakes; whether the `kmp-unit-testing` Android-only MockK exception is allowed remains open.

**Skill overrides:** Do not blindly exclude every `*IntegrationTest` from Android host runs: host-safe HTTP tests must remain runnable, while Room/UI/platform-only tests run on the appropriate device or simulator. Inject dispatchers where tested non-main work requires control; mutation testing is opt-in when explicitly requested. Do not add Robolectric or test infrastructure without agreement.

### Gradle Commands

These tasks are registered in the current layout. Registration does not mean they have passed, that feature tests exist, or that all platforms are covered. Android tasks need a compatible SDK/JDK; iOS tasks need macOS and compatible Xcode.

| Command | Purpose and prerequisite |
|---|---|
| `./gradlew tasks --all` | Discover available tasks. |
| `./gradlew build` | Aggregate build/checks; does not replace explicit device/simulator validation. |
| `./gradlew :androidApp:assembleDebug` | Build the Android debug APK. |
| `./gradlew :androidApp:bundleRelease` | Build the Android release bundle; distribution signing/readiness is separate. |
| `./gradlew :androidApp:installDebug` | Install the debug app on a connected Android device/emulator. |
| `./gradlew :shared:testAndroidHostTest` | Run shared Android host tests; not device UI or native-platform coverage. |
| `./gradlew :androidApp:testDebugUnitTest` | Run Android shell JVM unit tests, if present. |
| `./gradlew :shared:iosSimulatorArm64Test` | Run shared Kotlin tests on an ARM iOS simulator. |
| `./gradlew :shared:connectedAndroidDeviceTest` | Run shared instrumented tests on a connected Android device/emulator. |
| `./gradlew :androidApp:connectedDebugAndroidTest` | Run Android shell instrumented tests on a connected device/emulator. |
| `./gradlew :shared:allTests` | Aggregate registered shared target tests; inspect its task graph rather than assuming it includes device tests. |
| `./gradlew :androidApp:lintDebug` | Run Android debug lint; not a shared Kotlin formatter or iOS accessibility check. |
| `./gradlew :shared:compileKotlinIosArm64 :shared:compileKotlinIosSimulatorArm64` | Compile shared code for the configured iOS targets; does not build the Swift host. |
| `./gradlew :shared:linkDebugFrameworkIosSimulatorArm64` | Link the simulator `Shared` framework. |
| `./gradlew :shared:checkXcodeProjectConfiguration` | Check Kotlin/Xcode project configuration consistency. |
| `./gradlew :shared:embedAndSignAppleFrameworkForXcode` | Embed/sign the framework when invoked with Xcode's build environment; not a standalone iOS run command. |

Run or archive the iOS host through Xcode. Do not claim formatting, coverage, OpenAPI generation, or future feature-module tasks exist until configured.

## Git Workflow

Inspect the worktree and index; preserve unrelated modified, staged, and untracked files. Stage only intended paths or hunks, never secrets. Do not push, amend, rewrite history, or skip hooks without explicit permission. If a commit is requested, prefer Conventional Commits (`type(scope): imperative summary`), verify applicable checks, and include `Co-authored-by: Copilot <223556219+Copilot@users.noreply.github.com>` unless the user opts out. Whether this repository adopts the backend's automatic local commit policy remains undecided; do not assume it applies.

## Decision Rules and Open Items

- Follow this file over conflicting skill examples and identify the override. Higher-priority instructions still apply.
- Ask before inventing product behavior, validation, permissions, endpoints, fields, file formats, retry rules, token lifetimes, or UI. Do not silently add dependencies, modules, infrastructure, services, or migrations.
- Backend authorization and API contracts govern data behavior; Figma governs visual design. Escalate conflicts between them. The current backend is a skeleton; do not claim designed APIs already exist.
- Resolve before implementing the affected concern: environment URLs/TLS; OpenAPI snapshot handoff and generator; refresh/session lifecycle; local persistence/offline behavior; theme selection and languages; device support and platform features; monitoring/privacy; accessibility conformance target; test dependencies; and Git auto-commit policy.
- When a decision is unresolved, record its status and ask the user at the point it blocks work. Suggestions in skills or this file are not approval to implement them.

## Skill Map

Load the matching repository-local skill when working in its area. If the runtime cannot invoke it, read its `SKILL.md` directly. Apply the overrides above.

| Skill | Use it when |
|---|---|
| [kmp-module-structure](skills/kmp-module-structure/SKILL.md) | Deciding module placement, dependency boundaries, build logic, version catalog, or supported targets |
| [kmp-data-layer](skills/kmp-data-layer/SKILL.md) | Building transport adapters, DTO/domain mappings, session storage, or approved local persistence |
| [kmp-error-handling](skills/kmp-error-handling/SKILL.md) | Defining typed results or mapping backend errors, rate limits, and failures |
| [kmp-di-koin](skills/kmp-di-koin/SKILL.md) | Wiring approved DI, platform bindings, app assembly, or ViewModels |
| [kmp-navigation](skills/kmp-navigation/SKILL.md) | Defining routes, feature graphs, authentication transitions, or cross-feature callbacks |
| [kmp-presentation-mvi](skills/kmp-presentation-mvi/SKILL.md) | Implementing screen state/actions/events, ViewModels, UI mapping, or restoration |
| [kmp-compose-architecture](skills/kmp-compose-architecture/SKILL.md) | Managing screen state ownership, lifecycle, side effects, or recomposition |
| [kmp-compose-components](skills/kmp-compose-components/SKILL.md) | Building Figma-aligned components, resources, previews, or semantics |
| [kmp-unit-testing](skills/kmp-unit-testing/SKILL.md) | Testing pure logic, ViewModels, mappings, validation, or session-state behavior |
| [kmp-integration-testing](skills/kmp-integration-testing/SKILL.md) | Testing data-layer collaboration and approved storage or HTTP boundaries |
| [kmp-ui-testing](skills/kmp-ui-testing/SKILL.md) | Testing Compose behavior on Android devices and the iOS simulator |
