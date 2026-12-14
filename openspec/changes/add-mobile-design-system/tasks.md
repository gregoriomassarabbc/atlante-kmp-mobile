# Tasks

## 1. Module and token foundation

- [ ] 1.1 Review the `atlante-design-tokens` proposal and align the client snapshot and generator with its approved JSON schema; verify the root and schema before integration.
- [ ] 1.2 Create and register `:core:designsystem` using existing Compose Multiplatform and Material 3 dependencies; verify Gradle configuration and a module build succeed.
- [ ] 1.3 Add the reviewed, pinned JSON snapshot and deterministic Kotlin token generator; document the update/check workflow and verify generation is reproducible and the freshness task passes.
- [ ] 1.4 Expose the semantic theme and approved Graphite typography roles; add tests for system light/dark, platform text scaling, and omission of the unresolved display role.
- [ ] 1.5 Verify Inter's source and redistribution license and the display role's complete Figma metrics; add font/style assets only when approved, otherwise verify platform fallbacks and omission remain in effect.

## 2. Mobile primitives

- [ ] 2.1 Implement Touch-default and Compact button variants with Android 48dp and iOS 44pt interaction targets; add tests for visual variants, focus, disabled state, and platform target sizes.
- [ ] 2.2 Implement single-line and multiline fields that render caller-provided values, localized messages, and validation/save-error states; add tests proving field presentation does not normalize or validate caller input.
- [ ] 2.3 Implement Accent, Success, and Warning semantic chips; verify tests keep them distinct from the 20 domain-label identifiers and block guessed mappings unless all Figma mappings are approved.
- [ ] 2.4 Implement feedback banners, toast, skeleton, checkbox, navigation-item, and explicit sheet/dialog variants; add tests for supplied state and explicit layout/tone selection.

## 3. Adaptive helpers and integration

- [ ] 3.1 Implement adaptive helpers from platform window-size classes without Atlante-specific width cutoffs; add tests for each supported class transition.
- [ ] 3.2 Add the non-product component gallery and representative previews while retaining the temporary navigation shell; verify gallery examples and component variants on Android and iOS.
- [ ] 3.3 Add generated-token freshness and design-system module build/test gates to mobile CI; run relevant Android and iOS build/test tasks and verify the freshness check passes.
