# mobile-diagnostics Specification

## Purpose

Defines safe local Android/iOS diagnostic output for the mobile foundation,
without collecting user data or adopting an external monitoring service.

## Requirements

### Requirement: Development diagnostics contain fixed events only
In development builds, local Android and iOS diagnostics SHALL accept only
predefined event identifiers. Diagnostic output SHALL NOT contain arbitrary
values, passwords, tokens, email addresses, user content or raw exceptions.

#### Scenario: Development event on either platform
- **WHEN** a development build records an approved application event
- **THEN** the platform log contains only its predefined event identifier and fixed non-sensitive metadata

#### Scenario: Sensitive payload cannot be supplied
- **WHEN** application code records an event
- **THEN** the diagnostic interface provides no arbitrary message, user-value or exception payload input

### Requirement: Release diagnostics produce no output
Release builds on Android and iOS SHALL disable this diagnostic output. The
logging foundation SHALL NOT transmit events to an external monitoring service.

#### Scenario: Release event
- **WHEN** an application event is recorded in an Android or iOS release build
- **THEN** this logging foundation produces no diagnostic output

#### Scenario: Local development logging
- **WHEN** a development build emits a diagnostic event
- **THEN** the event is not transmitted to an external service
