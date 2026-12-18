# Mobile design system

## Pinned tokens

`tokens/` vendors the unmodified canonical JSON and schema from `atlante-design-tokens`
commit `b9e3c17d7a0716b6f606fc3978eb4b6736a3ff48`. `tokens/source.properties` records
the revision, schema version, and SHA-256 checksums. The JSON retains the reviewed
Figma file, variable, and text-style provenance.

The Gradle generator validates the version 1.0.0 snapshot against its local schema
and resolves semantic aliases. It generates both color modes, spacing, radii, and
only complete semantic typography roles. Figma units become `dp` for dimensions
and `sp` for scalable text metrics; no font-scale multiplier is applied.

Font-family metadata does not authorize redistribution: generated typography uses
the platform default font until Inter's source/license is approved. No Inter
binaries, incomplete display role, or guessed domain-label mappings are included.

Inter's official site, <https://rsms.me/inter/>, identifies
<https://github.com/rsms/inter> as its source. Its `LICENSE.txt` at revision
`353b61b9f4430d5f420d56605a6e7993e0941470`, reviewed on 2026-12-17, uses
SIL Open Font License 1.1. Bundling requires the copyright notice and license;
the font cannot be sold on its own, and modified versions must respect the
license's naming and redistribution conditions. This verifies the upstream
license, not approval of a particular binary or distribution package. No font
asset has been selected or bundled, and all semantic roles retain `FontFamily.Default`.
The pinned Figma snapshot has a display-size primitive but no complete semantic
display role, so generation deliberately does not promote it to a text style.

## Theme boundary

`GraphiteTheme(darkTheme = systemDarkPreference)` passes the selected semantic
palette explicitly to its content and provides the scalable body text style.
It does not replace platform density, multiply font scale, or install a custom
composition-local state channel. Reusable Material 3 wrappers receive this
palette rather than inventing unsupported secondary, tertiary, or scrim aliases.

Button hover, press, and keyboard-focus appearances are explicit Figma states.
The stock Material 3 ripple/state layer is disabled on this wrapper so it cannot
blend a second, unapproved hover color over the approved fill. Loading replaces
the visible label with the approved 12-unit spinner and blocks activation, as
required by the confirmed interaction contract; the Figma loading export's
hidden spinner does not override that decision.

Fields keep caller-owned strings and error messages unchanged. They combine the
Material 3 outlined decoration/container with the native Compose text editor:
the legacy stateless `OutlinedTextField` overload does not expose Figma's padding,
whereas its decoration API does, without a second local copy of application text.
Multiline editing has no line cap. `GraphiteDescriptionBody` gives the containing
body ownership of vertical scrolling, including when a growing field exceeds
the viewport.

`GraphiteChipTone` is a semantic presentation type, not a `LabelColor` adapter.
The module has no domain dependency, palette converter, or fallback mapping.
Callers must select Accent, Success, or Warning explicitly; label text, including
any of the 20 domain identifier spellings, cannot select or override that tone.
Domain-colored chips remain gated on approval of every Figma mapping.

The checked checkbox retains the exact Figma vector path; its paint uses
`textOnAccent` in both modes under the approved Mobile-specific mapping.

`GraphiteToastState` owns one transient presentation, not domain or screen state.
Each `show` creates a distinct identity even for identical copy. The host scopes
its timer to that identity and guards dismissal so stale work cannot remove a
replacement. Errors persist; success expires after four seconds, extended only
on Android by its accessibility recommendation for text, icons, and controls.
Callers supply localized message and Close text.

The toast uses a Material 3 Surface and IconButton rather than Snackbar's fixed
internal layout, preserving the approved 12-unit padding, 8-unit gap, and trailing
18-unit Close glyph. Its native minimum target can grow the toast beyond 44 units.
Close paint is `bgCanvas` in both modes; its Figma vector is unchanged.

`GraphiteIconButton` requires caller-localized, non-null accessible text and retains
Material 3 button semantics, focus, keyboard activation, and native interaction
targets. Tests inspect these semantics on Android and iOS; actual TalkBack and
VoiceOver listening remains part of the deferred manual acceptance.

`GraphiteAdaptiveContent` takes the host's shared Material window-size class and
selects the caller's compact, medium, or expanded content. The approved
`material3-window-size-class` dependency is exposed through the module API because
its class appears in the public signature. No local width cutoffs are defined.

Skeletons shimmer from `bgSubtle` toward `bgSurface` every 1,200 milliseconds.
Native reduced-motion observers update already-visible placeholders, removing
the animation and drawing static `bgSubtle`.

`GraphiteDialog` requires Centered/Bottom layout and Neutral/Warning tone.
Progress consumes Back, Escape, scrim and Close dismissal until its caller ends
progress. `GraphiteSheet` requires Side/Bottom layout. Side follows the leading
edge, including RTL, and fills the available safe-area height under the approved
Mobile mapping, rather than retaining the source example's 640-unit height.
Bottom retains the source 390-unit maximum width and 440-unit minimum height.
Both families use caller-owned content/actions and the approved black 32% native
scrim in either theme; that scrim is not a generated design token. Modal content
preserves the caller's layout direction across the native window boundary.

## Development gallery

The shared app contains an opt-in, non-product component gallery with representative
light, dark/loading and large-text previews. It follows OS appearance without
changing the default fixed-light temporary navigation shell or establishing a
production theme/language policy. Gallery labels and example messages use shared
string resources; they are development copy, not Atlante feature copy.

After installing the debug Android app, launch it with:

```shell
adb shell am start -S -n com.gregorio.atlante/.MainActivity --ez designSystemGallery true
```

For the debug iOS host, add `-designSystemGallery` to the Xcode launch arguments
or pass it to `xcrun simctl launch <simulator-id> com.gregorio.atlante.Atlante`.
Release hosts ignore these opt-ins and do not register the gallery ViewModel.
Launching either host normally still opens the temporary shell.

The gallery exposes loading, caller-owned growing text and save errors, semantic
chips/banners, selection, all four named icon controls, replacing/persistent toasts,
native/static skeletons, both dialog layouts/tones, Progress, and both sheet
layouts. Its static-skeleton control never overrides an OS reduced-motion request
to enable animation. Progress's footer demonstrates explicit caller completion,
not a product operation or timeout.

## Native component checks

Run `./gradlew :core:designsystem:iosSimulatorArm64Test
:core:designsystem:connectedAndroidDeviceTest` with an Android device/emulator
and an ARM iOS simulator available. UI tests do not run on the host JVM.
The Android motion test changes the real animator-duration setting and restores
its original value. The iOS test posts the real UIKit preference notification,
substituting only the external preference read. Both inspect a visible skeleton
after the update; the shared tests verify shimmer timing and static rendering.
These automated checks do not claim manual OS-settings or screen-reader acceptance.

Run `:shared:connectedAndroidDeviceTest :shared:iosSimulatorArm64Test` for gallery
UI plus real-ViewModel checks of loading/reactivation, keyboard activation, toast
closure, Progress completion, and raw growing-text edits at 200% text scale.
Assembly tests also verify that release DI omits the gallery.

Icon tests rasterize Figma stroke landmarks and unfilled regions at 3x density on
both native renderers. They check system-qualified resources and explicitly decode
the exported dark vectors through the public resource API. Android light/dark OS
qualification is checked on-device. The iOS `runComposeUiTest` Skiko scene remains
light when simulator OS appearance changes, so its dark-vector rendering check is
not an OS-qualification test. The actual Swift-host gallery was separately launched
in light/dark appearance and inspected; no internal resource/theme hooks are used.

Mobile CI checks the generator tests and plugin validation, token freshness, module
assembly and host tests, and the native iOS component suite on its selected simulator.
The existing Android CI job has no emulator; Android UI and platform-adapter tests
still require the explicit connected-device command above.

## Updating

1. Review an approved source revision and its Figma evidence in the token repository.
2. Export that revision's `tokens.json` and `schema/design-tokens.schema.json` into
   this module's `tokens/` directory, preserving the original bytes.
3. Update `tokens/source.properties` with the full revision, schema version and both
   SHA-256 checksums. A new schema version requires an explicit generator update.
4. Run `./gradlew :core:designsystem:updateDesignTokens` and review the source and
   generated Kotlin diff together.
5. Run `./gradlew -p build-logic test` and
   `./gradlew :core:designsystem:checkDesignTokens :core:designsystem:build`.

`generateDesignTokens` writes only to the build directory. `checkDesignTokens`
compares that output with the checked-in Kotlin file without repairing stale
output; the module's `check` task depends on it. No build or app execution contacts
Figma, downloads tokens, or requires another checkout.

## Icon provenance

Shared vector resources are lossless path conversions of the approved SVG exports
from Figma file `O61wxesxW9PyN7Yu84gHqm`. Dimensions and stroke geometry are retained.
The `drawable-dark` qualifier selects the exported dark variant.

| Resource | Component node | Light variant | Dark variant |
|---|---|---|---|
| `ic_board` | `2337:2` | `2337:3` | `2337:7` |
| `ic_eye` | `2340:2` | `2340:3` | `2340:7` |
| `ic_warning` | `2371:222` | `2371:223` | `2371:227` |
| `ic_close` | `2372:222` | `2372:223` | `2372:226` |

The gallery supplies localized descriptions for all four interactive icon controls;
native semantics/keyboard tests and the appearance checks above cover their delivery.
Manual TalkBack/VoiceOver acceptance remains deferred.
