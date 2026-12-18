# Proposal

## Why

The mobile app has no dedicated design-system module, leaving upcoming screens without a shared home for Figma-aligned theme, components, and adaptive helpers. A Compose Multiplatform foundation will give Android and iOS features consistent reusable UI while keeping domain and feature behavior separate.

## What Changes

- Add a `:core:designsystem` capability using the existing Compose Material 3 dependency, themed with the approved shared tokens.
- Provide the verified primitives, explicit overlay variants, caller-supplied field validation states, and native window-size-class helpers.
- Adopt course-aligned progress-dialog dismissal guards, loading-button action suppression, toast timing and replacement, growing text fields and controls, and skeleton shimmer from `color/bg/subtle` to `color/bg/surface` with static `color/bg/subtle` under reduced motion; require icon-only accessible names and keyboard/pointer focus behavior.
- Default buttons to Figma Touch visuals while preserving Android and iOS interaction-target sizes.
- Add a non-product component gallery for development and previews while retaining the temporary navigation shell.
- Pin the neutral token repository's JSON snapshot, commit generated Kotlin outputs, and add generated-output freshness checks to CI.
- Preserve the existing 20 domain label identifiers; do not guess Figma mappings for domain-colored chips.
- Make no API, backend, domain, authentication, persistence, offline, or feature-flow changes.

## Capabilities

### New Capabilities
- `design-system`: Mobile token consumption, theme and typography foundations, reusable component states and variants with explicit interaction and accessibility contracts, window-size helpers, and a development component gallery for Android and iOS.

### Modified Capabilities
- None.

## Impact

- Affected areas: new `:core:designsystem` module, app integration, development gallery, pinned token snapshot and generated Kotlin, and mobile CI verification.
- Add `org.jetbrains.compose.material3:material3-window-size-class:1.13.0` through the version catalog for shared window-size classes; no product API changes.
- Shared requirements this change depends on:
  - `domain-label` > `Label color is a palette name`: retain the 20 symbolic IDs; approved Figma mappings are a prerequisite to domain-colored chips.
  - `text-length` > `Clients validate with the same rule`: fields display caller-supplied validation state; this design-system change does not implement text validation.
