## Why

A review of `OutputCaptureExtension` and `CapturedOutputImpl` found three defects and one documentation error. The fixes are small, and none changes the captured-output behavior that the `output-capture` spec describes.

## What Changes

- Fix the README example, which uses the non-existent annotation `@Share`. It should read `@Shared`.
- Document in the README which field types `@OutputCapture` accepts: `CapturedOutput` or one of its supertypes, such as `Object`. Today this rule appears only in the error text.
- Fix the `InvalidSpecException` message for wrongly typed `@OutputCapture` fields. The message parts are concatenated without separators, so it reads as one run-on line. The message keeps naming the field.
- Make `CapturedOutputImpl` thread-safe. `append` is synchronized, but `toString`, `getLines`, and `clear` are not, so a read can race a write. All four methods share one lock.
- Open question, not yet decided: whether to route output per feature by thread, instead of appending every line to every buffer. This would fix attribution when Spock runs features in parallel, but it changes which output a local field collects from threads a feature starts. It needs a decision before design and specs are written.

## Capabilities

### New Capabilities
<!-- None. -->

### Modified Capabilities
<!-- None yet. The output-capture spec changes only if the routing question above is decided in favor of per-thread routing. -->

## Impact

- `README.adoc`: one annotation name.
- `OutputCaptureExtension.java`: the error message in `visitFieldAnnotation`.
- `CapturedOutputImpl.java`: synchronization of the read methods.
- No change to the public API or to the captured output for single-threaded features.
