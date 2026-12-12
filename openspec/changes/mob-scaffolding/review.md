# Artifact review (light): mob-scaffolding

**Verdict:** Ready
**Reviewed:** 2026-12-12, schema `careful-planning`, repo kind `code`

| Pass | Blocker | Major | Minor |
|---|---|---|---|
| Testability | 0 | 1 | 0 |
| Security | 0 | 0 | 0 |
| Hidden assumptions | 0 | 0 | 0 |
| Design contract | 0 | 0 | 0 |

Ready follows the prescribed blocker-based verdict rule; T1 has been applied.
The table records findings identified during review, not remaining open findings.
No findings remain open or were rejected.

## Findings

### T1: Accessibility acceptance lacks measurable text and touch-target bounds
**Severity:** major · **Status:** applied with edits
**Location:** specs/mobile-app-shell/spec.md > Temporary screens remain accessible on phones and tablets > requirement and Enlarged text scenario
**Current text:** "Content SHALL respect safe areas and remain usable with enlarged text on phones and tablets. TalkBack and VoiceOver SHALL expose meaningful button roles and labels in logical reading order; actions SHALL have usable touch targets."
**Failure scenario:** An implementer can pass the manual check at a slightly enlarged font size while navigation becomes unreachable at the OS's largest accessibility text setting. A visually readable button with a small hit area can also pass because no minimum target size is specified.
**Fix:** Replace the quoted sentences with:

> Content SHALL respect safe areas. At the largest accessibility text-size setting available on each tested Android phone/tablet and iPhone/iPad, headings and navigation actions SHALL remain readable without text clipping, and actions SHALL remain reachable, using scrolling when necessary. TalkBack and VoiceOver SHALL expose meaningful button roles and labels in logical reading order. Each navigation action SHALL have a hit area of at least 48 by 48 dp on Android and 44 by 44 points on iOS.

Replace the Enlarged text scenario and add a target-size scenario:

```markdown
#### Scenario: Largest accessibility text setting
- **WHEN** each screen is displayed at the OS's largest accessibility text-size setting on a tested Android phone/tablet or iPhone/iPad
- **THEN** its heading and action text are not clipped, and the navigation action can be reached and activated without unsafe-area overlap, scrolling if necessary

#### Scenario: Navigation hit areas
- **WHEN** the navigation action's hit area is measured on either screen
- **THEN** it is at least 48 by 48 dp on Android or 44 by 44 points on iOS
```

Carry these checks into tasks 6.4 and 8.3 and the manual acceptance checklist.
**Wrong implementation caught:** A fixed-height layout tested only at modest font
scaling, or a text-sized button whose hit area is smaller than the platform bound.

## Trust boundaries

- **User text to native normalization:** Malformed UTF-16, prohibited controls or over-limit text could be accepted differently across platforms. The design requires raw-input checks, field-specific bounds, no truncation and identical fixtures through actual Android/iOS NFC adapters; this stops the realistic attacks within the approved helper scope.
- **Application callers to platform logs:** A caller could leak input or exceptions through diagnostics. Fixed event identifiers, a payload-free API and input-free validation errors prohibit this; release silence must also be checked on the actual platforms, not only with fakes.
- **Native build mode to shared DI:** Incorrect release selection could enable development output in production. Native Android/Swift selectors and explicit Android/iOS release smoke checks address this; the review does not assume fake logger tests prove native selection.
- **CI to repository and build dependencies:** Untrusted workflow inputs or dependency changes could gain write access or expose secrets. The design specifies minimal permissions, approved pinned dependencies, no service/signing secrets and user-authorized publication. No specific privileged-input execution mechanism is proposed, so no concrete unstopped attack is identified.
- **Network, authentication, imported files, deep links, IPC and persistent storage:** These are excluded from this local demonstration. No new trust boundary in these areas is designed; server authorization and future protected token storage are not being replaced by client models.

## Coverage

- Read all six change artifacts: decisions, proposal, design, tasks and both delta specs. None are missing.
- Checked all six original delta requirements and fourteen original scenarios. Applying T1 adds one scenario and splits out text-size and hit-area requirements, bringing the totals to eight requirements and fifteen scenarios. T1 addressed the material testability gap; the remaining outcomes are observable. Fixed-light/English behavior has no dedicated scenario, but is explicit and covered by resource/layout implementation and manual acceptance work; it is not a separate high-damage finding.
- Completed and recorded Testability, Security, Hidden assumptions and Design contract in that order before consulting any previous report. No previous report existed. Security, Hidden assumptions and Design contract produced no additional material findings; accessibility uncertainty is counted only under Testability.
- Read `openspec/config.yaml`, repository instructions and the referenced `mob-scaffolding` chunk. Read the seven depended-on shared specifications through the registered store: domain-board, domain-column, domain-card, domain-label, domain-user, domain-ordering and text-length. No upstream defect requiring a finding was identified.
- The local main-spec inventory is empty and `mob-scaffolding` is the only active change. New core/feature/build-logic paths are intentional additions, not missing existing APIs.
- Read the named settings/root/shared/Android build files, version catalog, Xcode project, shared starter app/test and Swift app/view as existing architecture examples. Confirmed existing assembly, Android KMP plugin, platform targets and host linkage; did not review implementation correctness.
- This light review did not inspect unrelated code, every starter source file, Figma, external library releases or live runner availability. Dependency/runner selection is explicitly gated by implementation preflight. No builds, attack payloads, runtime tests or external service checks were run; this is an artifact review, not implementation acceptance.
- Settled decisions were preserved, including temporary non-Figma UI, phone/tablet scope, native NFC adapters, minimal MVI, approved libraries and manual UI checks without a new test framework.

## Applied changes

Applied T1 at the user's request, with a structural edit to keep requirements
within strict validation's length guidance:

- `specs/mobile-app-shell/spec.md`: measurable largest-text-setting acceptance,
  unclipped/reachable content and platform minimum hit areas; replaced the text
  scenario and added a hit-area scenario. Text-size and hit-area rules are
  separate requirements with unchanged recommended behavior.
- `design.md`: aligned layout guidance and the future manual acceptance checklist.
- `tasks.md`: carried the checks into tasks 6.4 and 8.3 without changing checkboxes.
- `proposal.md`: aligned the accessibility checklist scope.
- `review.md`: marked T1 applied and retained the Ready verdict.

`decisions.md`, shared specs, application code and unrelated existing worktree
changes remain untouched. No non-standard artifact was made stale and no
accepted risk or contradiction with `decisions.md` was recorded.

Validation: `openspec validate mob-scaffolding --strict` passed before edits and
after the final changes. The intermediate requirement-length warning was fixed
by splitting the requirements; no pre-existing validation failure was found.
