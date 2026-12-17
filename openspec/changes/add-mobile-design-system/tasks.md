# Tasks

## 1. Module and token foundation

- [ ] 1.1 Review the `atlante-design-tokens` proposal and align the client snapshot and generator with its approved JSON schema; verify the root and schema before integration.
- [ ] 1.2 Create and register `:core:designsystem` using existing Compose Multiplatform and Material 3 dependencies; verify Gradle configuration and a module build succeed.
- [ ] 1.3 Add the reviewed, pinned JSON snapshot and deterministic Kotlin token generator; document the update/check workflow and verify generation is reproducible and the freshness task passes.
- [ ] 1.4 Expose the semantic theme and approved Graphite typography roles; add tests for system light/dark, platform text scaling, and omission of the unresolved display role.
- [ ] 1.5 Verify Inter's source and redistribution license and the display role's complete Figma metrics; add font/style assets only when approved, otherwise verify platform fallbacks and omission remain in effect.

## 2. Mobile primitives

- [ ] 2.1 Implement Touch-default and Compact button variants with Android 48dp and iOS 44pt interaction targets; test visual variants, focus, disabled state, and platform targets, plus loading spinner presentation, action suppression across supported input methods, and reactivation when loading ends.
- [ ] 2.2 Implement single-line and multiline fields that render caller-provided values, localized messages, and validation/save-error states without normalizing or validating text; verify title/general multiline auto-growth for initial values, edits, width and text-scale changes, no inner scrollbar, and description-container scrolling.
- [ ] 2.3 Implement Accent, Success, and Warning semantic chips; verify tests keep them distinct from the 20 domain-label identifiers and block guessed mappings unless all Figma mappings are approved.
- [ ] 2.4 Implement feedback banners, checkbox, and navigation-item primitives; add tests for supplied visual and selection state without feature-specific data or copy.
- [ ] 2.5 Implement single-toast presentation, close controls, replacement, persistent errors, and success expiry at 4 seconds (±0.5s), extended by Android's longer recommended accessibility timeout; use controlled-time tests for Android/iOS expiry, explicit closure, replacement, and cancellation of stale timers.
- [ ] 2.6 Implement explicit sheet/dialog layout and tone variants; verify ordinary platform dismissal, Progress dialog Back/Escape/scrim guards without underlying activation, and dismissal when the caller ends progress.
- [ ] 2.7 Implement the approved skeleton shimmer with a 1.2-second (±0.1s) cycle; verify Android Remove animations and iOS Reduce Motion switch visible skeletons to the static skeleton color.
- [ ] 2.8 Require localized caller-provided descriptions for icon-only controls and preserve native semantics; verify TalkBack/VoiceOver naming, designed focus and pointer/keyboard Highlighted states without touch-only highlighting, 200% text scaling without vertical clipping, growing control heights, and single-line ellipsis.

## 3. Adaptive helpers and integration

- [ ] 3.1 Implement adaptive helpers from platform window-size classes without Atlante-specific width cutoffs; add tests for each supported class transition.
- [ ] 3.2 Add the non-product component gallery and representative previews while retaining the temporary navigation shell; exercise loading, toast, progress, growing-text, reduced-motion, accessible-name, keyboard, and large-text states on Android and iOS without claiming a formal accessibility audit.
- [ ] 3.3 Add generated-token freshness and design-system module build/test gates to mobile CI; run relevant Android and iOS build/test tasks and verify the freshness check passes.
