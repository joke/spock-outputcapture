## 1. Documentation

- [ ] 1.1 Change `@Share` to `@Shared` in the usage example in `README.adoc`
- [ ] 1.2 Add one sentence to `README.adoc` stating the accepted field types: `CapturedOutput` or a supertype such as `Object`, with `String` as a rejected example

## 2. Error message

- [ ] 2.1 Rewrite the wrong-type message in `visitFieldAnnotation` in `OutputCaptureExtension.java` as the multi-line text in design.md, keeping the field name
- [ ] 2.2 Add a test to an example spec that declares `@OutputCapture` on a `String` field and asserts the `InvalidSpecException` message names the field and contains both declaration forms

## 3. Thread safety

- [ ] 3.1 Synchronize `toString`, `getLines`, and `clear` in `CapturedOutputImpl.java` on the same lock as `append`

## 4. Verification

- [ ] 4.1 Run `./gradlew check` and confirm it passes. NEVER continue if there are violations
