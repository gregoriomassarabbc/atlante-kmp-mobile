# Design

## Context

See `proposal.md` for motivation and `specs/design-system/spec.md` for the mobile behavior contract. The app is Compose Multiplatform for Android and iOS, already includes Compose Material 3 and Kotlin serialization JSON, and has no `:core:designsystem` module. The neutral token repository is `/Users/MassaG03/smp/agentic-bootcamp/atlante-design-tokens` and has an OpenSpec proposal for a versioned primitive/semantic JSON schema with explicit modes and aliases. The client generator must align with that contract before implementation consumes the snapshot.

## Goals / Non-Goals

**Goals:**
- Provide a shared Compose boundary for theme, primitives, adaptive helpers, and development previews on Android and iOS.
- Keep design token values reproducible in the app without runtime access to Figma or another repository.
- Preserve native interaction targets and keep feature/domain logic with feature callers.
- Make overlay dismissal, loading activation, toast timing, text growth, reduced motion, and accessible naming explicit rather than relying on component-library defaults.

**Non-Goals:**
- Add product screens or change the temporary navigation shell.
- Add backend/domain behavior, automatic app-specific width cutoffs, or a theme-selection control.
- Bundle Inter or map all domain-label colors before the deferred approvals.

## Decisions

### Add a shared design-system module using Material 3

Create `:core:designsystem` as a Compose Multiplatform library and expose a small public API for theme, tokens, components, and adaptive helpers. Theme existing Material 3 components with the approved colors, typography, and shapes rather than introducing a second custom widget foundation. This reuses the dependency already present in the version catalog; the trade-off is that Material 3 defaults require explicit overrides to match Figma.

### Generate Kotlin adapters from a pinned token snapshot

Keep the reviewed JSON snapshot in the mobile repository and generate committed Kotlin token values from it as a build task using the existing Kotlin/Gradle toolchain and JSON support. Provide a verification task that fails when generated sources differ from the snapshot, and run it in mobile CI. Resolve the exact schema and source repository with the neutral-token proposal; the app must not download tokens or access Figma at runtime.

### Keep app-specific wiring outside reusable components

Have the app shell supply the operating-system theme preference and platform window-size class to the design-system boundary. Adaptive helpers select only from those platform classes, with no new Atlante-specific width thresholds. Keep the 44-unit Touch visual size separate from Android's 48dp and iOS's 44pt minimum interaction targets.

### Provide a non-product gallery

Add a development gallery that renders representative components and their verified states while leaving the temporary navigation shell intact. Use the project's existing Compose preview facilities where they apply; do not add feature routes or replace app navigation.

### Keep caller-owned validation and label semantics

Fields display value, focus, validation/error state, and localized copy supplied by their callers; they do not normalize or validate domain text. Expose only the verified Accent, Success, and Warning semantic chip tones until all 20 domain-label color mappings are approved. Preserve native semantics, accessible names, and designed focus states.

### Apply course-aligned interaction and accessibility contracts

Keep overlay layout selection explicit and prevent Progress dialog dismissal through Back, Escape, or scrim taps; consume those dismissal inputs without activating underlying content. The caller ends progress, while ordinary dialogs retain their platform dismissal behavior. A loading button replaces its non-loading presentation with a spinner and suppresses its action across touch, pointer, keyboard, and accessibility activation.

Let platform adapters supply reduced-motion preference and Android's recommended accessibility timeout without introducing new layout thresholds. Own a single current toast and its timer in the reusable presentation layer: replacement cancels the previous timeout, every toast has a close control, success uses 4 seconds (±0.5s) or Android's longer recommended timeout, and error has no automatic expiry. iOS success expiry remains 4 seconds (±0.5s).

Measure title and general multiline fields to show their complete content; description fields grow while their containing body owns scrolling. Recalculate for initial content, edits, width changes, and text-scale changes. Treat Figma control heights as minima, grow controls around scaled text, and ellipsize single-line labels. Require caller-provided localized descriptions for icon-only interactive components. Preserve native semantics and expose Figma Highlighted states for pointer hover or keyboard focus, never touch alone.

Use the approved skeleton colors with a 1.2-second (±0.1s) shimmer cycle; switch to a static skeleton when Android Remove animations or iOS Reduce Motion is enabled. Do not infer additional animation behavior from this rule.

### Verify behavior independently of product flows

Use focused tests with controlled time for toast expiry, accessibility timeout selection, replacement, and stale-timer cancellation. Verify progress dismissal guards, loading activation guards, required accessibility names, text growth and clipping, pointer/keyboard highlight, and reduced-motion changes using existing test facilities. Exercise native accessibility, larger text, keyboard input, and representative gallery states on Android and iOS. These checks do not constitute the deferred formal accessibility acceptance or a WCAG audit.

### Gate font assets on licensing

Use the approved typography roles with platform text scaling. Do not bundle Inter until the source and redistribution license are verified; retain platform font fallbacks in the meantime.

## Risks / Trade-offs

- [The token-repository schema proposal may change during review] → Align the client snapshot and generator with the approved schema before implementation; keep the build independent of runtime services.
- [Material 3 defaults can diverge from Figma] → Override theme values and component dimensions from approved tokens, then inspect the gallery on Android and iOS.
- [Touch visuals can be smaller than platform interaction targets] → Keep visual dimensions and minimum interaction targets as separate constraints in component implementations.
- [Window-size APIs may differ by platform or host] → Normalize platform window-size classes at the app boundary and keep reusable helpers independent of raw width thresholds.
- [Inter redistribution is not verified] → Use platform font fallbacks until approval.
- [Figma label mappings are incomplete] → Keep domain-colored chips gated and preserve the three semantic chip tones as distinct from the domain palette.
- [Material 3 defaults may dismiss progress, constrain text, or retain animations] → Explicitly configure dismissal, minimum heights, field measurement, semantics, and reduced-motion behavior; verify the observable contracts rather than assuming library defaults satisfy them.
- [A replaced toast's old timeout could dismiss its successor] → Cancel the previous timer and scope expiry to the current toast; test replacement with controlled time.

## Migration Plan

No persisted data or API migration is required. Add the module and wire it into the existing app composition incrementally; retain the temporary navigation shell and keep it usable if the gallery is removed. Rollback consists of removing the module wiring and its app dependency; no user data or external service is affected.

## Open Questions

- Is the token-repository JSON schema proposal approved as written? Confirm before implementing the snapshot and generator integration.
- What are the approved Figma mappings for all 20 label colors? Resolve before domain-colored chips are implemented.
- Is Inter's source and redistribution license approved? Resolve before adding font assets.
- What complete metrics will Figma define for the display typography role? Resolve before exposing that semantic role.
