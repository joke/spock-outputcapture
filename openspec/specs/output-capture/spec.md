# output-capture Specification

## Purpose
TBD - created by archiving change baseline-output-capture. Update Purpose after archive.

## Requirements

### Requirement: Output capture field declaration
The library SHALL accept `@OutputCapture` only on fields whose type `CapturedOutput` can be assigned to. A field of any other type SHALL cause the specification to fail with an `InvalidSpecException` that names the field.

#### Scenario: Field typed as CapturedOutput
- **WHEN** a specification declares `@OutputCapture CapturedOutput localLogs`
- **THEN** the specification runs and `localLogs` receives a `CapturedOutput` instance

#### Scenario: Field of an unrelated type
- **WHEN** a specification declares `@OutputCapture String logs`
- **THEN** the specification fails with an `InvalidSpecException` that names the field `logs`

### Requirement: Shared fields capture the whole specification
A field annotated with both `@Shared` and `@OutputCapture` SHALL collect the output written during the entire specification, from shared initialization until cleanup.

#### Scenario: Shared field collects output from all features
- **WHEN** a feature logs `Hello World` and a later feature in the same specification logs `Hello Universe`
- **THEN** the shared field contains both `Hello World` and `Hello Universe`

#### Scenario: Shared field collects output from the feature that created the log
- **WHEN** a feature writes `Hello Test` to `System.out` and a later feature checks the shared field
- **THEN** the shared field contains `Hello Test`

### Requirement: Non-shared fields capture the current feature
A field annotated with `@OutputCapture` and not `@Shared` SHALL start each feature with an empty buffer and SHALL collect only the output written during that feature.

#### Scenario: Empty logs at the start of a feature
- **WHEN** a feature starts and nothing has been written to the standard streams during that feature
- **THEN** `getLines()` on the field returns an empty list

#### Scenario: Local field does not contain output of another feature
- **WHEN** feature A logs `Hello World` and feature B then logs `Hello Test`
- **THEN** the local field in feature B contains `Hello Test` and does not contain `Hello World`

#### Scenario: Local field contains output of the whole specification
- **WHEN** a feature writes `Hello Universe` to a logger
- **THEN** the local field of that feature contains `Hello Universe`

### Requirement: Capture of both standard streams
The library SHALL capture everything written to `System.out` and `System.err` during the captured period into every active `CapturedOutput` buffer.

#### Scenario: Standard output is captured
- **WHEN** code writes a message to `System.out` during a feature
- **THEN** the local field contains that message

#### Scenario: Standard error is captured
- **WHEN** code writes a message to `System.err` during a feature
- **THEN** the local field contains that message

### Requirement: CapturedOutput content access
A `CapturedOutput` SHALL return all captured text from `toString()`. `getLines()` SHALL return the captured text split into lines on any of `\r\n`, `\n`, or `\r`, and SHALL return an empty list when nothing has been captured.

#### Scenario: Lines of captured output
- **WHEN** the captured text is `INFO first\nINFO second`
- **THEN** `getLines()` returns the two entries `INFO first` and `INFO second`

#### Scenario: No captured output
- **WHEN** nothing has been captured
- **THEN** `getLines()` returns an empty list

### Requirement: Clearing captured output
Calling `clear()` on a `CapturedOutput` SHALL discard all text captured so far. Output written after the call SHALL be captured normally.

#### Scenario: Output after clear
- **WHEN** a feature logs `Hello Test`, calls `clear()`, and then logs `Hello again Test`
- **THEN** the field does not contain `Hello Test` and contains `Hello again Test`
