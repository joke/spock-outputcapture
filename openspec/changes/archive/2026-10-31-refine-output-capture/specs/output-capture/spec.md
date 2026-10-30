## MODIFIED Requirements

### Requirement: Non-shared fields capture the current feature
A field annotated with `@OutputCapture` and not `@Shared` SHALL start each feature with an empty buffer. It SHALL collect only the output written to `System.out` or `System.err` by the thread that runs the feature. Output written by other threads, including threads of other features running in parallel, SHALL NOT appear in the field.

#### Scenario: Empty logs at the start of a feature
- **WHEN** a feature starts and nothing has been written to the standard streams during that feature
- **THEN** `getLines()` on the field returns an empty list

#### Scenario: Local field does not contain output of another feature
- **WHEN** feature A logs `Hello World` and feature B then logs `Hello Test`
- **THEN** the local field in feature B contains `Hello Test` and does not contain `Hello World`

#### Scenario: Local field contains output written by its own feature
- **WHEN** a feature writes `Hello Universe` to a logger
- **THEN** the local field of that feature contains `Hello Universe`

#### Scenario: Parallel features keep their output apart
- **WHEN** features A and B run in parallel, A writes `Hello A`, and B writes `Hello B`
- **THEN** the local field of A contains `Hello A` and not `Hello B`, and the local field of B contains `Hello B` and not `Hello A`

#### Scenario: Output from a thread started by the feature
- **WHEN** a feature starts a thread that writes `Hello Worker` to `System.out`, and the feature waits for that thread
- **THEN** the local field does not contain `Hello Worker`, and the shared field contains it
