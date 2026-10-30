## Context

`OutputCaptureExtension` receives every line written to `System.out` and `System.err` through Spock's `StandardStreamsCapturer` and appends it to each buffer it holds. `CapturedOutputImpl` backs each buffer with a `StringBuffer`. The `output-capture` spec defines the observable behavior, and this change keeps that behavior.

The extension and buffer classes are small, and the examples cover their behavior. The three fixes below are local to two Java files and one README line.

## Goals / Non-Goals

**Goals:**
- Correct the README annotation name.
- Make the wrong-type error message readable and keep naming the field.
- Make all `CapturedOutputImpl` read and write methods safe to call from different threads.

**Non-Goals:**
- Per-thread routing of output to local fields. It is deferred until the spec wording is agreed.
- Any change to the public `CapturedOutput` API.

## Decisions

**README: `@Shared`.** The annotation is `@Shared`. Line 19 of `README.adoc` says `@Share`, which does not compile. This is a text fix with no alternatives.

**README: accepted field types.** The README states that `@OutputCapture` goes on a field typed `CapturedOutput` or on an untyped field. It should state the rule the code enforces: the declared type must be `CapturedOutput` or a supertype of it, such as `Object`. Subtypes such as `CapturedOutputImpl` and unrelated types such as `String` are rejected. The rule is stated in one sentence after the usage example, with the `String` case as the example of a rejected type. Alternative considered: list every accepted type. Rejected because the rule covers all cases, and the list would go stale.

**Error message: one message, built from parts with explicit newlines.** The current message concatenates its parts with no separators, so the output is one unreadable line. The new message keeps the field name and lists the two accepted declarations on separate lines:

```text
Wrong type for field <name>.
@io.github.joke.spockoutputcapture.OutputCapture can only be placed on fields whose type CapturedOutput can be assigned to.
Choose either
@io.github.joke.spockoutputcapture.OutputCapture logs
or
@io.github.joke.spockoutputcapture.OutputCapture CapturedOutput logs
```

Alternative considered: a shorter message without the example declarations. Rejected because the two example forms are what users need to fix the error.

**Thread safety: one lock for every method.** `append`, `toString`, `getLines`, and `clear` synchronize on the same object. Alternative considered: switch to `StringBuilder` and keep the lock only on writes. Rejected because a read of `StringBuilder` while another thread writes is still a race, so reads need the lock too.

**Per-thread routing for non-shared fields.** The listener currently appends every line to every buffer. The new design routes each line by thread:
- The initializer interceptor sets a `ThreadLocal` to the non-shared buffers created for the feature instance.
- A cleanup interceptor added per feature clears the `ThreadLocal`.
- The listener appends each line to the shared buffers always, and to the non-shared buffers only from the `ThreadLocal` of the writing thread.

Shared fields keep receiving every line, because `@Shared` means the whole specification. Alternative considered: keep the current listener and filter by feature name. Rejected because two features can share a name across specifications, and the thread identifies the writer directly. Verified by task 4.7: in Spock 2.5 the initializer, the feature, and the cleanup block run on the same thread, so the `ThreadLocal` set in the initializer is the one cleared after cleanup.

## Risks / Trade-offs

- **Output from threads a feature starts is not in its local field.** [Risk] A test that expects worker output in a local field fails after this change. → Mitigation: the spec states the rule, and task 4.6 tests it. Shared fields still contain the output.
- **Error text is asserted by no test today.** [Risk] A later edit could reintroduce the run-on message. → Mitigation: a test asserts the message names the field and contains both declaration forms.
- **Locking on every read.** [Risk] Reads from a busy test may wait on writes. → Mitigation: a test log is small, and the lock is held only for the copy, so the cost is negligible.

## Migration Plan

No migration. The change is a patch-level fix with no API change. Rollback: revert the commit.

## Open Questions

- None for the routing rule: the spec wording is agreed. `@Shared` fields stay global. The interceptor-thread assumption is verified by task 4.7.
