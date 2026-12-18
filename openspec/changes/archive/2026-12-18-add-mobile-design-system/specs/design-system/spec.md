# Spec Delta

## Purpose

Defines the mobile-specific visual and interaction contract for reusable components, adaptive layout helpers, and a development gallery across Android and iOS.

## ADDED Requirements

### Requirement: Mobile semantic theme
Mobile design-system components SHALL use the approved shared semantic token values and SHALL follow the operating-system light or dark preference without a theme-selection control.

#### Scenario: Light preference
- **WHEN** the operating system requests a light color scheme
- **THEN** mobile components SHALL present the approved light semantic colors

#### Scenario: Dark preference
- **WHEN** the operating system requests a dark color scheme
- **THEN** mobile components SHALL present the approved dark semantic colors

### Requirement: Mobile typography roles
Mobile typography utilities SHALL expose the approved named Graphite text roles, preserve platform text scaling, and omit the unresolved display role until its complete metrics are approved.

#### Scenario: Platform text scaling
- **WHEN** a user increases the operating-system text scale
- **THEN** mobile typography SHALL remain scalable rather than fixing text to an unscalable size

#### Scenario: Unresolved display role
- **WHEN** a consumer requests a semantic typography role
- **THEN** no display role SHALL be offered until its Figma metrics are approved

### Requirement: Mobile button variants and targets
Mobile buttons SHALL provide the Figma Touch visual size by default and SHALL preserve a minimum interaction target of 48dp on Android and 44pt on iOS.

#### Scenario: Default button size
- **WHEN** a consumer creates a button without selecting a size
- **THEN** the button SHALL use the Touch visual size while preserving the platform interaction target

#### Scenario: Compact button size
- **WHEN** a consumer explicitly selects the Compact size
- **THEN** the button SHALL use Compact visuals without reducing the platform interaction target

### Requirement: Mobile loading buttons suppress activation
A loading mobile button SHALL show a spinner and SHALL NOT invoke its action through touch, pointer, keyboard, or accessibility activation while loading.

#### Scenario: Loading button activation
- **WHEN** a user attempts to activate a loading button through any supported input method
- **THEN** the spinner SHALL remain visible and the button action SHALL NOT run

#### Scenario: Loading ends
- **WHEN** the caller clears loading on an otherwise enabled button
- **THEN** the button SHALL restore its non-loading content and permit activation

### Requirement: Mobile fields display caller-provided state
Single-line and multiline mobile fields SHALL display their caller-provided value, focus, and validation or save-error state without implementing domain validation or changing the shared text contract.

#### Scenario: Caller reports a validation error
- **WHEN** a caller supplies a field error state and message
- **THEN** the field SHALL present its error appearance and caller-provided message

#### Scenario: Caller updates a field value
- **WHEN** a caller supplies a new field value
- **THEN** the field SHALL display that value without normalizing or validating it

### Requirement: Mobile multiline fields grow with content
Title and general multiline fields SHALL grow to show all text without a maximum height or inner scrollbar. Description fields SHALL also grow; their containing body SHALL scroll when content exceeds its available space. Growth SHALL account for initial values, edits, available width, and text scale without changing caller-owned text or validation.

#### Scenario: Existing long title
- **WHEN** a title field first receives a value that wraps to three lines
- **THEN** the field SHALL show all three lines without waiting for user input or scrolling inside the field

#### Scenario: Multiline editing
- **WHEN** the user enters five lines into a general multiline field
- **THEN** the field SHALL grow to show all five lines without an inner scrollbar

#### Scenario: Description exceeds its container
- **WHEN** a description grows beyond the space available in its containing body
- **THEN** the field SHALL keep growing and the containing body SHALL scroll

#### Scenario: Width or text scale changes
- **WHEN** a narrower available width or larger platform text scale causes more lines to wrap
- **THEN** the field SHALL recalculate its height to show all lines without altering the supplied value or validation state

### Requirement: Mobile controls accommodate scaled text
Component text SHALL follow the platform text scale. Figma control heights SHALL be minimum heights so controls grow to fit larger text without vertical clipping. Single-line labels that exceed the available width SHALL remain on one line and end with an ellipsis.

#### Scenario: Button at large text scale
- **WHEN** the platform text scale is 200% and a Touch button is shown
- **THEN** its label SHALL follow the platform text-scaling behavior and the control SHALL grow beyond its 44-unit visual minimum as needed without vertical clipping

#### Scenario: Long navigation label
- **WHEN** a single-line navigation label does not fit the available width
- **THEN** it SHALL end with an ellipsis rather than wrapping

### Requirement: Mobile semantic chips preserve domain colors
Mobile design-system chips SHALL expose only the verified Accent, Success, and Warning semantic tones until approved mappings exist for every shared domain-label color identifier.

#### Scenario: Semantic chip tone
- **WHEN** a consumer selects one of the verified semantic tones
- **THEN** the chip SHALL present that tone without claiming it is a domain-label color mapping

#### Scenario: Unmapped domain color
- **WHEN** a domain-label color identifier has no approved Figma mapping
- **THEN** the design system SHALL NOT silently substitute one of the three semantic tones

### Requirement: Mobile toast presentation and replacement
Only one mobile toast SHALL be visible at a time. Every toast SHALL provide a close control. A new toast SHALL replace the current one and start its own timeout. Error toasts SHALL remain until closed or replaced.

#### Scenario: Persistent error
- **WHEN** an error toast has been showing for a minute without user action or a replacement
- **THEN** it SHALL still be visible with its close control

#### Scenario: Close an error toast
- **WHEN** the user activates the error toast's close control
- **THEN** the toast SHALL disappear

### Requirement: Mobile toast close controls meet native targets
Toast close controls SHALL retain the Figma icon geometry and use `color/bg/canvas` paint in both themes. The 18-unit glyph SHALL sit at the trailing edge inside a minimum 48dp Android / 44pt iOS interaction target. Toasts SHALL preserve 12-unit outer padding and an 8-unit content gap and MAY exceed the 44-unit Figma frame to accommodate the target.

#### Scenario: Toast Close icon uses theme-aware contrast
- **WHEN** a toast appears in either theme
- **THEN** its Close icon SHALL use `color/bg/canvas` paint and retain its Figma geometry

#### Scenario: Toast Close target fits platform minimum
- **WHEN** a toast appears on Android or iOS
- **THEN** its trailing 18-unit Close glyph SHALL have a minimum 48dp Android or 44pt iOS interaction target, retaining 12-unit outer padding and 8-unit content gap, with the toast height allowed to exceed 44 units

#### Scenario: Replacement toast
- **WHEN** a success toast is triggered while an error toast is showing
- **THEN** only the success toast SHALL remain and its timeout SHALL start from its own appearance

### Requirement: Mobile success toast timing
Success toasts SHALL close automatically after 4 seconds (±0.5s). On Android, a longer timeout recommended by the platform accessibility settings SHALL take precedence. On iOS, the timeout SHALL remain 4 seconds (±0.5s).

#### Scenario: Default success timeout
- **WHEN** a success toast appears without a longer Android accessibility timeout
- **THEN** it SHALL close after 4 seconds (±0.5s) unless closed or replaced earlier

#### Scenario: Android accessibility timeout
- **WHEN** Android recommends a one-minute accessibility timeout for a success toast
- **THEN** the toast SHALL remain for the recommended minute unless closed or replaced earlier

#### Scenario: iOS success timeout
- **WHEN** a success toast appears on iOS
- **THEN** it SHALL close after 4 seconds (±0.5s) unless closed or replaced earlier

### Requirement: Mobile skeleton motion respects accessibility
Skeleton placeholders SHALL use `color/bg/subtle` as their static base and shimmer toward the existing `color/bg/surface` token in a loop of 1.2 seconds (±0.1s). When Android Remove animations or iOS Reduce Motion is enabled, they SHALL show static `color/bg/subtle` without shimmer.

#### Scenario: Default skeleton motion
- **WHEN** a skeleton is visible and the platform does not request reduced motion
- **THEN** it SHALL shimmer from `color/bg/subtle` toward `color/bg/surface` with a 1.2-second (±0.1s) cycle

#### Scenario: Reduced motion on either platform
- **WHEN** Android Remove animations or iOS Reduce Motion is enabled while skeletons are visible
- **THEN** skeletons SHALL show static `color/bg/subtle` without motion

### Requirement: Mobile progress dialogs cannot be dismissed by input
While a Progress dialog is shown, system Back gestures or buttons, Escape, and scrim taps SHALL NOT dismiss it or activate content behind it. The caller SHALL end progress to dismiss it. Ordinary dialogs SHALL retain platform dismissal behavior.

#### Scenario: Back during progress
- **WHEN** a Progress dialog is open and the user invokes system Back
- **THEN** the dialog SHALL stay open and content behind it SHALL remain unchanged

#### Scenario: Escape or scrim during progress
- **WHEN** a Progress dialog is open and the user presses Escape or taps its scrim
- **THEN** the dialog SHALL remain open without activating underlying content

#### Scenario: Caller ends progress
- **WHEN** the caller ends the progress represented by the dialog
- **THEN** the Progress dialog SHALL close

#### Scenario: Ordinary dialog
- **WHEN** the user invokes a platform-supported dismissal action on an ordinary dialog
- **THEN** the dialog SHALL retain the platform's normal dismissal behavior

### Requirement: Mobile adaptive helpers use platform window-size classes
Mobile adaptive helpers SHALL use the platform's window-size classes and SHALL NOT introduce new Atlante-specific width cutoffs for phone or tablet layouts.

#### Scenario: Window-size class changes
- **WHEN** a platform reports a different window-size class after a window resize
- **THEN** adaptive helpers SHALL expose the layout variant associated with that class

### Requirement: Mobile component gallery is non-product
The mobile app SHALL provide a development gallery for browsing supported components and verified states on Android and iOS without adding feature screens or replacing the temporary navigation shell.

#### Scenario: Development gallery
- **WHEN** a developer opens the gallery on Android or iOS
- **THEN** the developer SHALL be able to inspect supported components and their states

#### Scenario: Product navigation remains unchanged
- **WHEN** the development gallery is not being used
- **THEN** the app SHALL retain the existing temporary navigation shell

### Requirement: Mobile pointer and keyboard highlight
Components with a Figma Highlighted state SHALL show it during pointer hover or keyboard focus, but SHALL NOT show it for touch input alone.

#### Scenario: Pointer hover
- **WHEN** a trackpad or mouse pointer hovers over a component with a Highlighted state
- **THEN** the component SHALL show its Highlighted appearance

#### Scenario: Keyboard focus
- **WHEN** keyboard navigation focuses a component with a Highlighted state
- **THEN** the component SHALL show its Highlighted appearance

#### Scenario: Touch-only input
- **WHEN** a user touches a component without pointer hover or keyboard focus
- **THEN** touch alone SHALL NOT enable its Highlighted appearance

## MODIFIED Requirements

### Requirement: Mobile feedback and utility states
Mobile banners, toast, skeleton, checkbox, and navigation-item primitives SHALL expose the verified Figma visual states without introducing feature-specific data or copy.

The checked checkbox SHALL retain the exact Figma mark path and use `color/text/on-accent` paint in both themes.

#### Scenario: Checkbox selection
- **WHEN** a caller supplies checked or unchecked state
- **THEN** the checkbox SHALL present the matching state

#### Scenario: Checked mark uses theme-aware contrast
- **WHEN** a checkbox is checked in either theme
- **THEN** its exact Figma mark path SHALL use `color/text/on-accent` paint

#### Scenario: Feedback banner
- **WHEN** a caller selects error, warning, or success feedback
- **THEN** the banner SHALL present the corresponding semantic variant

### Requirement: Mobile overlays use explicit variants
Mobile sheets and dialogs SHALL use an explicit supported layout and tone variant, SHALL use a black scrim at 32% opacity in both themes, and SHALL NOT infer a layout from new Atlante-specific width thresholds. Side sheets SHALL be anchored to the leading (start) edge and fill the available safe-area height.

#### Scenario: Explicit sheet layout
- **WHEN** a consumer requests a side or bottom sheet
- **THEN** the sheet SHALL use the requested layout

#### Scenario: Side sheet placement
- **WHEN** a consumer requests the Side sheet layout
- **THEN** the sheet SHALL be anchored to the leading (start) edge and fill the available safe-area height

#### Scenario: Explicit dialog tone and layout
- **WHEN** a consumer requests a centered or bottom neutral or warning dialog
- **THEN** the dialog SHALL use the requested tone and layout

#### Scenario: Overlay scrim in either theme
- **WHEN** a sheet or dialog is shown in light or dark theme
- **THEN** it SHALL use a black scrim at 32% opacity

### Requirement: Mobile components preserve native accessibility semantics
Mobile interactive components SHALL preserve native semantics, caller-provided accessible names, and designed focus states. Icon-only interactive components SHALL require a non-null accessible description supplied by the caller from localized string resources and expose it to TalkBack and VoiceOver.

#### Scenario: Interactive component has an accessible name
- **WHEN** a caller supplies an accessible name for an interactive component
- **THEN** the platform accessibility system SHALL expose that name for the component

#### Scenario: Keyboard or accessibility focus
- **WHEN** an interactive component receives platform focus
- **THEN** it SHALL present its designed focus state

#### Scenario: Icon-only accessible name
- **WHEN** TalkBack or VoiceOver focuses an icon-only control whose caller supplied the localized description "Close"
- **THEN** it SHALL announce the control with the accessible name "Close"
