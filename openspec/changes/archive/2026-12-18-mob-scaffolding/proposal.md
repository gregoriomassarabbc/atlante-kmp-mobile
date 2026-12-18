# Proposal

## Why

The mobile repository is a two-module greeting starter, so subsequent Atlante
features lack shared domain types, architecture boundaries and repeatable
cross-platform verification. Establish the `mob-scaffolding` foundation now to
unlock API-client and design-system work without inventing either.

## What Changes

- Preserve `:shared` app assembly, the thin Android host and the iOS `Shared`
  framework; replace only starter demonstration behavior.
- Add three core modules and isolated domain/data/presentation shells for access,
  workspace, boards, cards, labels and transfers, using included-build conventions.
- Introduce the approved Koin, typed navigation, Serialization and Coroutines
  foundation; provide minimal MVI, dispatchers, typed results, field errors,
  `UiText` and fixed-event platform logging.
- Provide flat immutable shared domain snapshots and text/length/board-key
  helpers, backed by Android/iOS NFC adapters and focused tests.
- Add a temporary two-route navigation check, starting at the root on cold launch,
  with no backend, credentials, persistence or product-design claim.
- Add GitHub-hosted Android/iOS builds and tests plus a documented manual
  phone/tablet launch, navigation and accessibility acceptance checklist,
  checking unclipped text and reachable actions at the largest OS accessibility
  text-size setting and minimum navigation hit areas of 48 by 48 dp on Android
  and 44 by 44 points on iOS.
- No product API, shared-spec or persisted-data compatibility changes. Removal
  of starter greeting behavior is intentional scaffolding replacement.

## Capabilities

### New Capabilities

- `mobile-app-shell`: Native launch, temporary shared navigation and accessible
  phone/tablet demonstration behavior.
- `mobile-diagnostics`: Fixed-event, non-sensitive platform diagnostics with
  release output disabled.

### Modified Capabilities

None. The local mobile specs inventory is empty. Domain/text behavior already
belongs to shared specifications and is not duplicated as mobile capabilities;
module organization, MVI, utility APIs and CI are design/task concerns.

## Shared-spec requirements

Authority: the registered `atlante-shared-specs` store. References below describe
implementation dependencies, not changes to the shared requirements.

| Spec ID | Exact requirement names implemented or depended on | Boundary |
|---|---|---|
| `domain-board` | Boards have a backend-assigned identifier; Board name; Board key format; Board key never changes; Board timestamps | Snapshot fields, name limits and key helper; IDs/timestamps remain backend values. |
| `domain-board` | Board key is unique among a user's existing boards; Deleting a board removes its content | Server responsibilities, not local mutation/uniqueness logic. |
| `domain-column` | Columns have a backend-assigned identifier; A column belongs to exactly one board; Column name; Column timestamps | Snapshot fields and name limits. |
| `domain-column` | Deleting a column removes its cards | Server responsibility, not a client cascade operation. |
| `domain-card` | Cards have a backend-assigned identifier; A card stays in one board; Card title; Card description; Card number is unique per board and never reused; Card display ID; Display ID is not a card's identity; Card labels are a set sorted by name; Card timestamps | Snapshot identity, parent references, labels, number/display ID and text limits; server numbering/mutations remain authoritative and label presentation sorting is deferred. |
| `domain-label` | Labels have a backend-assigned identifier; Labels are shared across a user's boards; Label name; Label color is a palette name; Label timestamps | Snapshot fields, palette enum and name limits. |
| `domain-label` | Label names are unique per user ignoring case; Deleting a label removes it from cards | Server constraints; local case-folding and cascade behavior are deferred. |
| `domain-user` | Users have a backend-assigned identifier; Email identifies exactly one user; Boards and labels belong to exactly one user | Snapshot identity/email and ownership references; email length bounds only, no account operations. |
| `domain-user` | Email follows the RFC 5322 address format; Passwords follow one composition rule | Field-length bounds depend on the shared user rules; full email syntax/password composition are explicitly deferred. |
| `domain-user` | Other users' data is treated as not found | Server authorization constraint; no client-side authorization substitute. |
| `domain-ordering` | Columns have dense positions in their board; Cards have dense positions in their column; Order is defined only by positions | Snapshot position fields, not a reordering algorithm. |
| `text-length` | Text is normalized before validation; Passwords are normalized without trimming; Length is counted in Unicode code points; Invalid characters are rejected; Clients validate with the same rule | Shared text helper behavior and Android/iOS parity; not complete feature-level validation. |
| `text-length` | Backend rejects text outside its length limits; Backend stores and returns normalized text | Backend remains authoritative; helper outputs do not fabricate stored entities or responses. |

## Impact

- Build: root settings/build scripts, version catalog, `build-logic`, module build
  files and verification task registration.
- Kotlin: new core modules; placeholder architecture/navigation in `:shared`;
  feature modules contain no speculative business contracts.
- Native hosts: once-per-startup DI initialization, preserved Android identity
  and iOS framework linkage; no signing or deployment changes.
- Dependencies: only D3-approved architecture libraries and their necessary
  lifecycle/resource integration; no new networking, persistence, monitoring or
  test-framework dependency.
- CI/docs: new GitHub Actions workflow(s), reproducible build instructions and
  manual device acceptance checklist.
- Overrides: use `:shared`, not the skills' `:composeApp`; no desktop/`iosX64`,
  toolchain upgrades, Room, BuildKonfig secrets or blanket integration-test
  exclusions. The user explicitly approved temporary non-Figma scaffolding UI.
