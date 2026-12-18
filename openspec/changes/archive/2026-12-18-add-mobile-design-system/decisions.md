# Decisions: add-mobile-design-system

Confirmed with the user on 2026-12-14.
Course-aligned mobile interaction and accessibility revisions confirmed on 2026-12-17.

## Summary

Add a Figma-backed Compose Multiplatform design-system foundation in a dedicated `:core:designsystem` module, using the existing Material 3 dependency and a development-only component gallery. Consume pinned, generated tokens from a separate neutral source. Adopt course-aligned interaction and accessibility contracts while keeping feature flows and shared domain behavior out of this change.

## Decisions

### D1 — Canonical token source
- **Question**: Where should shared design tokens live, and how should clients consume them?
- **Decision**: Use a dedicated neutral token repository with a small documented JSON schema. Figma remains the visual authority; JSON updates are manually reviewed. Pin snapshots in each client, generate and commit native CSS/Kotlin outputs, and check generated-output freshness in CI. Do not fetch tokens or Figma at runtime.
- **Alternatives**: Keep separate client token definitions; consume Figma or the token repository at runtime.
- **Why**: Keep cross-platform semantic values aligned while making client builds reproducible and independent of runtime services.
- **Depends on**: —

### D2 — Theme, scaling, and font
- **Question**: How should the mobile theme respond to system settings and map design units?
- **Decision**: Follow the operating system's light/dark preference without a theme-selection control. Keep shared semantic color values identical across web and mobile. Map one Figma unit to one Compose dp/sp; keep text scalable with platform settings. Self-host Inter only after verifying its source and redistribution license. Do not map the unresolved display typography role to a semantic style.
- **Alternatives**: Add a user-selected theme; independently tune shared colors or design-unit scaling; bundle Inter before license verification.
- **Why**: Preserve the approved Figma values while respecting platform text scaling and redistribution requirements.
- **Depends on**: D1

### D3 — Mobile component base and module
- **Question**: Should mobile primitives use Material 3 or be custom-built, and where should they live?
- **Decision**: Add a dedicated `:core:designsystem` module and theme the existing Compose Material 3 components to the approved design tokens.
- **Alternatives**: Build custom primitives on Compose Foundation.
- **Why**: Material 3 is already in the mobile version catalog; the user selected reusing and theming the existing component foundation.
- **Depends on**: D1, D2

### D4 — Mobile sizes, adaptation, and gallery
- **Question**: How should button sizes, adaptive layout, and component previews work?
- **Decision**: Default buttons to the Figma Touch visual size of 44 design units while preserving 48dp Android and 44pt iOS interaction targets. Use shared classes from `org.jetbrains.compose.material3:material3-window-size-class:1.13.0` without new Atlante-specific width cutoffs. Add a non-product component gallery for development and previews while retaining the temporary navigation shell.
- **Alternatives**: Default to Compact; create new app-specific width thresholds; omit the gallery or replace the temporary shell.
- **Why**: Keep visual sizing aligned with Figma, preserve platform interaction targets, and provide a preview surface without adding feature screens.
- **Depends on**: D3

### D5 — Shared primitive scope and caller responsibilities
- **Question**: Which reusable components and state responsibilities belong in this foundation?
- **Decision**: Include verified foundations and primitives only: theme and typography, buttons, single-line and multiline fields, semantic chips, banners, icons, explicit sheet/dialog variants, toast, skeleton, checkbox, and navigation-item primitive. Fields display caller-provided validation/error state; callers provide localized text through existing localization mechanisms. Use the course-aligned interaction and motion rules in D8; do not invent additional motion or automatic overlay breakpoints.
- **Alternatives**: Include feature composites and feature-specific copy; let fields implement domain validation; infer overlay layouts from new thresholds.
- **Why**: Keep the foundation reusable and avoid duplicating domain and feature behavior.
- **Depends on**: D1, D2, D3

### D6 — Domain label colors
- **Question**: How should the design system represent label colors while Figma defines fewer options than the shared contract?
- **Decision**: Preserve all 20 existing domain label-color identifiers and do not change backend or wire/API enums. Until Figma mappings are approved for all 20, expose only the three verified semantic chip tones and do not present them as the complete domain-label palette.
- **Alternatives**: Collapse identifiers to the three visible Figma choices; guess mappings.
- **Why**: Avoid breaking the existing shared contract or inventing unsupported visual mappings.
- **Depends on**: D5

### D7 — Accessibility and compatibility
- **Question**: What acceptance and compatibility guarantees apply to this change?
- **Decision**: Preserve native semantics and designed focus states. Require every icon-only interactive component to accept a non-null accessible description supplied by its caller from localized string resources and expose it to TalkBack and VoiceOver. Keep the exact Figma checkbox-mark path but use existing `color/text/on-accent` paint in both themes. Keep the toast Close icon geometry and use existing `color/bg/canvas` paint in both themes, matching toast text. These are approved Mobile-specific paint mappings and introduce no tokens. Show Figma Highlighted states for pointer hover or keyboard focus, not touch input alone. Controls grow for scaled text, with Figma heights acting as minima; single-line labels truncate with an ellipsis. Defer manual accessibility acceptance and do not claim a WCAG conformance audit. Keep this additive: do not change APIs, domain behavior, authentication, persistence, offline behavior, or feature flows.
- **Alternatives**: Claim formal accessibility acceptance in this change; modify shared product behavior alongside the primitives.
- **Why**: Keep the scope to the design-system foundation while retaining accessibility affordances in the components.
- **Depends on**: D5

### D8 — Course-aligned component behavior
- **Question**: Which course interaction contracts should the mobile foundation adopt?
- **Decision**:
  - Keep overlay layout and tone explicit. Use a black scrim at 32% opacity in both themes (D9). A Progress dialog ignores system Back, Escape, and scrim taps until the caller ends progress; ordinary dialogs retain platform dismissal behavior.
  - A loading button shows a spinner and does not invoke its action while loading.
  - Show one toast at a time; a new toast replaces the current one and starts its own timeout. Place an 18-unit Close glyph at the trailing edge inside a minimum 48dp Android / 44pt iOS interaction target, preserving 12-unit outer padding and an 8-unit content gap; the toast may grow beyond its 44-unit Figma frame to accommodate that target. Every toast has a close control. Success toasts close after 4 seconds (±0.5s), extended on Android when the platform accessibility timeout recommends longer; iOS uses 4 seconds (±0.5s). Error toasts persist until closed or replaced.
  - Title and general multiline text fields grow with their content without a maximum or inner scrollbar. Description fields also grow; their containing body scrolls when the available space is exceeded. Growth applies to initial values, edits, and changes in available width or text scale without changing caller-owned text or validation.
  - Skeletons use `color/bg/subtle` as the static base and shimmer toward the existing `color/bg/surface` token every 1.2 seconds (±0.1s). Android Remove animations or iOS Reduce Motion disables shimmer and shows static `color/bg/subtle`.
  - Preserve the separate token source, existing button defaults, Android 48dp/iOS 44pt interaction targets, platform window-size classes, and deferred domain-label palette mappings.
- **Alternatives**: Retain generic visual-state requirements without explicit interaction contracts.
- **Why**: Align the selected mobile design-system behaviors with the course while preserving the chosen Atlante architecture and sizing.
- **Depends on**: D4, D5, D7

### D9 — Mobile overlay scrim
- **Question**: What scrim should mobile sheets and dialogs use?
- **Decision**: Use a black scrim at 32% opacity in both light and dark themes. This is a Mobile-specific decision, not a Figma-derived value or a shared design token.
- **Alternatives**: Infer scrim paint or opacity from Figma, or add a shared token.
- **Why**: Figma does not specify a verified overlay scrim; this provides a clear, consistent Mobile behavior without expanding the shared token contract.
- **Depends on**: D1, D5

### D10 — Mobile side-sheet placement
- **Question**: How should the Side sheet be placed within the app window?
- **Decision**: Anchor the Side sheet to the leading (start) edge and fill the available safe-area height.
- **Alternatives**: Anchor it to the trailing edge or let each caller choose; use a fixed 640-unit height aligned to the top or center.
- **Why**: The user selected leading-edge placement and safe-area filling; the available Figma component export specifies a 450-by-640 size but not app-window anchoring.
- **Depends on**: D5

## Facts

- The mobile client is Compose Multiplatform for Android and iOS, and currently has no `:core:designsystem` module — source: mobile project inspection (`settings.gradle.kts`, `App.kt`, `ShellScreens.kt`).
- Compose Material 3 is already present in the version catalog — source: `gradle/libs.versions.toml`.
- The mobile scaffolding preserves 48dp Android and 44pt iOS interaction-target constraints — source: mobile project findings and scaffolding.
- The mobile design-system breakdown calls for shared theme, base components, adaptive helpers, and previews, excluding feature screens — source: `docs/breakdown/chunks/06-mob-design-system.md` in `atlante-shared-specs`.
- Figma has light/dark semantic colors, spacing/radius/typography tokens, and verified component states — source: Figma file `O61wxesxW9PyN7Yu84gHqm`, nodes `2317:2`, `2326:4`, and `2326:8`.
- The inspected Figma shared-label picker exposes Accent, Success, and Warning only, while the shared `domain-label` specification defines 20 identifiers — source: Figma node `2326:4`; `atlante-shared-specs` spec `domain-label`.
- The shared text-validation rules already exist and must not be reimplemented by mobile fields — source: `atlante-shared-specs` spec `text-length`.
- No existing mobile OpenSpec design-system capability was present when this change was started — source: `openspec list --json` and `openspec/specs/` inspection.
- Course reference for progress dismissal, toast timing, text growth, reduced motion, and accessibility: `https://github.com/philipplackner/cardigan-mobile/blob/09-design-system/openspec/specs/design-system/spec.md`. Loading-button action suppression additionally aligns with the course web contract: `https://github.com/philipplackner/cardigan-frontend/blob/09-design-system/openspec/specs/web-design-system/spec.md`.

## Out of scope

- Feature screens or composites, including authentication, boards, tasks, columns, and shared-label CRUD.
- Changes to shared domain/API contracts, backend behavior, authentication, persistence, offline behavior, or feature-specific validation/copy.
- Runtime token downloads, Figma CI access, automatic overlay breakpoints, or a formal accessibility audit.

## Deferred

- Align the client snapshot and local generator with the agreed versioned schema in `atlante-design-tokens` — settle before: implementation
- Approve Figma presentation mappings for all 20 domain label identifiers before implementing domain-colored chips — settle before: implementation
- Verify Inter source and redistribution license before bundling font assets — settle before: implementation
- Define complete Figma metrics for the display typography role before mapping it to a semantic text style — settle before: implementation
