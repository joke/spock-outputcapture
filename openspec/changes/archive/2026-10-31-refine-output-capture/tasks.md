## 1. Documentation

- [x] 1.1 Change `@Share` to `@Shared` in the usage example in `README.adoc`
- [x] 1.2 Add one sentence to `README.adoc` stating the accepted field types: `CapturedOutput` or a supertype such as `Object`, with `String` as a rejected example

## 2. Error message

- [x] 2.1 Rewrite the wrong-type message in `visitFieldAnnotation` in `OutputCaptureExtension.java` as the multi-line text in design.md, keeping the field name
- [x] 2.2 Add a test to an example spec that declares `@OutputCapture` on a `String` field and asserts the `InvalidSpecException` message names the field and contains both declaration forms

## 3. Thread safety

- [x] 3.1 Synchronize `toString`, `getLines`, and `clear` in `CapturedOutputImpl.java` on the same lock as `append`

## 4. Per-thread routing

- [x] 4.1 Add a `ThreadLocal` in `OutputCaptureExtension.java` that holds the non-shared buffers of the feature running on the current thread
- [x] 4.2 Set the `ThreadLocal` in the initializer interceptor to the non-shared buffers created for the feature instance
- [x] 4.3 Clear the `ThreadLocal` in a cleanup interceptor added per feature, so a finished feature cannot receive later output
- [x] 4.4 Change the listener to append each line to the shared buffers, and to the non-shared buffers only from the `ThreadLocal` of the writing thread
- [x] 4.5 Add a test in an example spec where two features run on separate threads, each writing its own marker, and assert each local field contains only its own marker
- [x] 4.6 Add a test in an example spec where a feature starts a worker thread that writes `Hello Worker` and waits for it, and assert the local field does not contain `Hello Worker` while the shared field does
- [x] 4.7 Confirm the initializer and cleanup interceptors run on the feature's thread, using the tests in 4.5 and 4.6

## 5. Verification

- [x] 5.1 Run `./gradlew check` and confirm it passes. NEVER continue if there are violations
