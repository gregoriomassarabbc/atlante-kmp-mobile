# mobile-app-shell Specification

## Purpose

Defines native Android/iOS launch and the temporary navigation demonstration
used to validate the shared mobile application foundation before product screens.

## Requirements

### Requirement: Native hosts launch the shared placeholder
The Android and iOS applications SHALL launch the same shared placeholder on
supported phones and tablets without requiring an account or backend connection.
The initial screen SHALL display `Atlante scaffolding`.

#### Scenario: Android cold launch without connectivity
- **WHEN** the Android application is cold-launched without network connectivity
- **THEN** `Atlante scaffolding` is displayed without an authentication or network prompt

#### Scenario: iOS cold launch without connectivity
- **WHEN** the iOS application is cold-launched without network connectivity
- **THEN** `Atlante scaffolding` is displayed without an authentication or network prompt

### Requirement: Temporary navigation demonstrates forward and back
The initial screen SHALL offer `Open navigation check`, which opens
`Navigation check`. That screen SHALL offer `Back` to return to the initial
screen. Android back navigation from the second screen SHALL also return to
the initial screen.

#### Scenario: Forward navigation
- **WHEN** the user selects `Open navigation check` on either platform
- **THEN** the `Navigation check` screen is displayed

#### Scenario: Visible back action
- **WHEN** the user selects `Back` on the second screen on either platform
- **THEN** the initial `Atlante scaffolding` screen is displayed

#### Scenario: Android system back
- **WHEN** the user invokes Android back navigation from the second screen
- **THEN** the initial `Atlante scaffolding` screen is displayed

### Requirement: Cold launch resets the temporary demonstration
After application termination, a cold launch SHALL begin at the initial screen.
The scaffolding SHALL NOT persist a route, credential, account or product data.
Temporary navigation SHALL NOT perform backend requests or request permissions.

#### Scenario: Relaunch after termination
- **WHEN** the user terminates the application from `Navigation check` and cold-launches it again
- **THEN** the initial screen is displayed rather than restoring the second screen

#### Scenario: Local-only demonstration
- **WHEN** the user navigates forward and back
- **THEN** no backend request, permission request or persistent product-data write occurs

### Requirement: Temporary screens remain accessible on phones and tablets
The temporary screens SHALL use a fixed light appearance and English resource
copy. Content SHALL respect safe areas. TalkBack and VoiceOver SHALL expose
meaningful button roles and labels in logical reading order.

#### Scenario: Screen-reader navigation
- **WHEN** TalkBack or VoiceOver traverses either screen
- **THEN** the heading and navigation action are read in logical order and the action is announced as a labeled button

### Requirement: Temporary screens support the largest accessibility text setting
At the largest accessibility text-size setting available on each tested Android
phone/tablet and iPhone/iPad, headings and navigation actions SHALL remain
readable without text clipping, and actions SHALL remain reachable without
unsafe-area overlap, using scrolling when necessary.

#### Scenario: Largest accessibility text setting
- **WHEN** each screen is displayed at the OS's largest accessibility text-size setting on a tested Android phone/tablet or iPhone/iPad
- **THEN** its heading and action text are not clipped, and the navigation action can be reached and activated without unsafe-area overlap, scrolling if necessary

### Requirement: Temporary navigation actions meet minimum hit-area sizes
Each navigation action SHALL have a hit area of at least 48 by 48 dp on Android
and 44 by 44 points on iOS.

#### Scenario: Navigation hit areas
- **WHEN** the navigation action's hit area is measured on either screen
- **THEN** it is at least 48 by 48 dp on Android or 44 by 44 points on iOS
