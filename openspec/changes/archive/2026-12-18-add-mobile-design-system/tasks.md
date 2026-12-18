# Tasks

## 1. Module and token foundation

- [x] 1.1 Review the `atlante-design-tokens` proposal and align the client snapshot and generator with its approved JSON schema; verify the root and schema before integration.
- [x] 1.2 Create and register `:core:designsystem` using existing Compose Multiplatform and Material 3 dependencies; verify Gradle configuration and a module build succeed.
- [x] 1.3 Add the reviewed, pinned JSON snapshot and deterministic Kotlin token generator; document the update/check workflow and verify generation is reproducible and the freshness task passes.
- [x] 1.4 Expose the semantic theme and approved Graphite typography roles; add tests for system light/dark, platform text scaling, and omission of the unresolved display role.
- [x] 1.5 Verify Inter's source and redistribution license and the display role's complete Figma metrics; add font/style assets only when approved, otherwise verify platform fallbacks and omission remain in effect.

## 2. Mobile primitives

- [x] 2.1 Implement Touch-default and Compact button variants with Android 48dp and iOS 44pt interaction targets; test visual variants, focus, disabled state, and platform targets, plus loading spinner presentation, action suppression across supported input methods, and reactivation when loading ends.
- [x] 2.2 Implement single-line and multiline fields that render caller-provided values, localized messages, and validation/save-error states without normalizing or validating text; verify title/general multiline auto-growth for initial values, edits, width and text-scale changes, no inner scrollbar, and description-container scrolling.
- [x] 2.3 Implement Accent, Success, and Warning semantic chips; verify tests keep them distinct from the 20 domain-label identifiers and block guessed mappings unless all Figma mappings are approved.
- [x] 2.4 Implement feedback banners, checkbox, and navigation-item primitives; preserve the exact Figma checkbox-mark path while using `color/text/on-accent` paint in both themes, and test supplied visual/selection states and theme-aware paint without feature-specific data or copy.
- [x] 2.5 Implement single-toast presentation with a trailing 18-unit Close glyph in a minimum 48dp Android / 44pt iOS interaction target, preserving 12-unit outer padding and an 8-unit content gap while allowing height beyond the 44-unit Figma frame; use `color/bg/canvas` paint in both themes while retaining Figma icon geometry, replacement, persistent errors, and success expiry at 4 seconds (±0.5s), extended by Android's longer recommended accessibility timeout; verify both-platform targets/height plus controlled-time and both-theme paint tests for expiry, explicit closure, replacement, and cancellation of stale timers.
- [x] 2.6 Implement explicit sheet/dialog layout and tone variants with a black 32% scrim in both themes; anchor Side sheets to the leading edge and fill the available safe-area height; verify ordinary platform dismissal, Progress dialog Back/Escape/scrim guards without underlying activation, and dismissal when the caller ends progress.
- [x] 2.7 Implement shimmer from `color/bg/subtle` to `color/bg/surface` with a 1.2-second (±0.1s) cycle; verify Android Remove animations and iOS Reduce Motion switch visible skeletons to static `color/bg/subtle`.
- [x] 2.8 Require localized caller-provided descriptions for icon-only controls and preserve native semantics; verify TalkBack/VoiceOver naming, designed focus and pointer/keyboard Highlighted states without touch-only highlighting, 200% text scaling without vertical clipping, growing control heights, and single-line ellipsis.
- [x] 2.9 Export the approved Board (Figma node 2337:2), Eye (2340:2), Warning (2371:222), and Close (2372:222) icon variants into shared Compose resources; record source-node provenance and verify appearance on Android/iOS plus caller-localized descriptions for interactive icon-only uses. Do not substitute stock icons.

## 3. Adaptive helpers and integration

- [x] 3.1 Add `org.jetbrains.compose.material3:material3-window-size-class:1.13.0` through the version catalog for `commonMain`, then implement adaptive helpers using its window-size classes without Atlante-specific width cutoffs; add tests for each supported class transition.
- [x] 3.2 Add the non-product component gallery and representative previews while retaining the temporary navigation shell; exercise loading, toast, progress, growing-text, reduced-motion, accessible-name, keyboard, and large-text states on Android and iOS without claiming a formal accessibility audit.
- [x] 3.3 Add generated-token freshness and design-system module build/test gates to mobile CI; run relevant Android and iOS build/test tasks and verify the freshness check passes.
