# design-system Specification

## Purpose

Defines the mobile-specific visual and interaction contract for reusable components, adaptive layout helpers, and a development gallery across Android and iOS.

## Requirements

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

### Requirement: Mobile fields display caller-provided state
Single-line and multiline mobile fields SHALL display their caller-provided value, focus, and validation or save-error state without implementing domain validation or changing the shared text contract.

#### Scenario: Caller reports a validation error
- **WHEN** a caller supplies a field error state and message
- **THEN** the field SHALL present its error appearance and caller-provided message

#### Scenario: Caller updates a field value
- **WHEN** a caller supplies a new field value
- **THEN** the field SHALL display that value without normalizing or validating it

### Requirement: Mobile semantic chips preserve domain colors
Mobile design-system chips SHALL expose only the verified Accent, Success, and Warning semantic tones until approved mappings exist for every shared domain-label color identifier.

#### Scenario: Semantic chip tone
- **WHEN** a consumer selects one of the verified semantic tones
- **THEN** the chip SHALL present that tone without claiming it is a domain-label color mapping

#### Scenario: Unmapped domain color
- **WHEN** a domain-label color identifier has no approved Figma mapping
- **THEN** the design system SHALL NOT silently substitute one of the three semantic tones

### Requirement: Mobile feedback and utility states
Mobile banners, toast, skeleton, checkbox, and navigation-item primitives SHALL expose the verified Figma visual states without introducing feature-specific data or copy.

#### Scenario: Checkbox selection
- **WHEN** a caller supplies checked or unchecked state
- **THEN** the checkbox SHALL present the matching state

#### Scenario: Feedback banner
- **WHEN** a caller selects error, warning, or success feedback
- **THEN** the banner SHALL present the corresponding semantic variant

### Requirement: Mobile overlays use explicit variants
Mobile sheets and dialogs SHALL use an explicit supported layout and tone variant and SHALL NOT infer a layout from new Atlante-specific width thresholds.

#### Scenario: Explicit sheet layout
- **WHEN** a consumer requests a side or bottom sheet
- **THEN** the sheet SHALL use the requested layout

#### Scenario: Explicit dialog tone and layout
- **WHEN** a consumer requests a centered or bottom neutral or warning dialog
- **THEN** the dialog SHALL use the requested tone and layout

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

### Requirement: Mobile components preserve native accessibility semantics
Mobile interactive components SHALL preserve native semantics, caller-provided accessible names, and designed focus states.

#### Scenario: Interactive component has an accessible name
- **WHEN** a caller supplies an accessible name for an interactive component
- **THEN** the platform accessibility system SHALL expose that name for the component

#### Scenario: Keyboard or accessibility focus
- **WHEN** an interactive component receives platform focus
- **THEN** it SHALL present its designed focus state
