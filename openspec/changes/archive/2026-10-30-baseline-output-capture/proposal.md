## Why

The project has no OpenSpec capability specs yet, so nothing records what `spock-outputcapture` promises to its users. A baseline makes the current behavior explicit, so later changes can be checked against it.

## What Changes

- Document the current output capture behavior as the baseline specification. No behavior changes.
- Cover `@OutputCapture` field handling, shared versus per-feature capture, capture of `System.out` and `System.err`, and the `CapturedOutput` API.

## Capabilities

### New Capabilities
- `output-capture`: capturing `System.out` and `System.err` into `CapturedOutput` fields for Spock specifications and features.

### Modified Capabilities
<!-- None: this change documents existing behavior and changes no requirements. -->

## Impact

- Adds `openspec/changes/baseline-output-capture/` and, once archived, `openspec/specs/output-capture/spec.md`.
- No code, API, or dependency changes.
