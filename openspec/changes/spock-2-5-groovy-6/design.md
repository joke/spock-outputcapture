## Context

The build had 13 example test variants across two examples, covering Spock 2.0 to 2.4-M2 on Groovy 2.5, 3.0, and 4.0. The library module compiles with `release 8` through the `spock-outputcapture.conventions` plugin. The examples use the Java 17 toolchain from `.mise.toml` (the slf4j example has no toolchain of its own). Spring Boot 4.1.2 manages Groovy 5.0.8.

Measured facts that drive the design:

- Groovy 5.0.8 classes are mostly Java 11 bytecode (3817 of 4,952 classes; 792 are Java 8 and 343 are Java 5).
- Groovy 6.0.0 classes are mostly Java 17 bytecode (4177 of 5,402 classes; 882 are Java 8 and 343 are Java 5).
- spock-core 2.5-groovy-5.0 has 95 Java 11 classes and 654 Java 8 classes.
- spock-core 2.5-groovy-6.0 has 95 Java 17 classes and 654 Java 8 classes.
- spock-core 2.5-groovy-4.0 has only Java 8 classes.
- The built library jar has only Java 8 classes.
- spring-boot 4.1.2 classes are Java 17 bytecode, and it manages Groovy 5.0.8.

## Goals / Non-Goals

**Goals:**
- Test the library against Spock 2.5 on Groovy 5.0.8 only, the Groovy line that Spring Boot 4.1.2 manages.
- Keep the library bytecode at Java 8.
- Keep both examples on a single test configuration each.

**Non-Goals:**
- Testing Spock 2.5 on Groovy 4.0 or on Java 8. The library bytecode is Java 8, so those combinations may work, but no test covers them.
- Changing the captured output behavior or the public API.
- Supporting Spock 2.0 to 2.4-M2.

## Decisions

**Library compiled with `release 8`, tests on JDK 17.** The library is the artifact users depend on, so its bytecode stays Java 8. The test suite needs Groovy 5.0.8, which requires Java 11 or newer. The build already splits these: the conventions plugin sets `release 8` on library compilation, and the examples run on the JDK 17 toolchain. Alternative considered: compile everything at Java 17. Rejected because it would raise the minimum Java version for every user of the library.

**Groovy line taken from Spring Boot 4.1.2.** Spring Boot 4.1.2 manages Groovy 5.0.8, so the springboot example uses that version without an override, and the slf4j example pins the same version. Alternative considered: pin Groovy 6.0 with an enforced override, as the first draft did. Rejected because it needed an override that Boot does not require, and it left the examples on a Groovy line that Boot does not manage.

**Library compile classpath on the Spock 2.5-groovy-4.0 and Groovy 4.0.33 BOMs.** The library compiles with `release 8`, so Gradle requests Java 8 variants of its compile-only dependencies. Groovy 5.0.8 and 6.0 have no Java 8 variant, so the library's `compileOnly` dependencies resolve to Spock 2.5-groovy-4.0 and Groovy 4.0.33, which are both Java 8 bytecode. The library uses only the `GroovyObject` class and Spock's standard-stream and extension APIs, which are the same in both lines. Only the compile-time classpath changes: the jar contains no Groovy or Spock classes, and the examples still run the tests on Groovy 5.0.8. Alternatives considered: compiling against a newer Groovy needs a Java 11 or 17 target for the library, which breaks the Java 8 goal; forcing the Java 8 attribute off the compile classpath hides the mismatch.

**Examples override the conventions plugin's Java 8 target.** The slf4j example keeps the `spock-outputcapture.conventions` plugin, which sets `release 8` on every module. The example sets Java 17 for its compile tasks, because its test classpath includes Groovy 5.0.8, which needs at least Java 11. The springboot example does not apply the plugin and compiles with the Java 17 toolchain.

**Single test configuration per example.** Each example runs its tests on the default `test` task, with `useJUnitPlatform()` set. The `spock25groovy60` source set and its per-variant test task are removed, so each example has no variant task and the other 12 variants are gone.

## Risks / Trade-offs

- **`spock-spring` may not support Spring Boot 4.1.2.** [Risk] → Verified: the springboot example passes with Spring Boot 4.1.2 and `spock-spring` 2.5-groovy-5.0.
- **Users on Java 8 or on Groovy 4.0 are no longer tested.** [Risk] → Document the tested pairing in the README and in the release notes. The library bytecode is Java 8, so those users are not blocked, but no test covers them.
- **Breaking release.** Removing 12 variants removes support for Spock versions users may still depend on. [Risk] → Mark the commit `feat!:` so release-please produces a major version.

## Migration Plan

1. Update the library's compile-only BOMs (done: Spock 2.5-groovy-4.0 and Groovy 4.0.33).
2. Replace the example variant matrix with one test configuration in each example (done).
3. Run `./gradlew check` on JDK 17. The slf4j and springboot examples pass on Groovy 5.0.8.
4. Update the README support statement (done: Spock 2.5 on Groovy 5.0).
5. Commit as `feat!:`. Release-please then publishes the next major version.

Rollback: revert the commit. Nothing outside the build files and README changes.

## Open Questions

- None. The Groovy line is Groovy 5.0.8, the springboot example resolves it without an override, and both examples pass. The earlier Groovy 6 pairing and its override are superseded.
