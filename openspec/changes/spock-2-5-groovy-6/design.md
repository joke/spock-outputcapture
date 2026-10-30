## Context

The build has 13 example test variants across two examples, covering Spock 2.0 to 2.4-M2 on Groovy 2.5, 3.0, and 4.0. The library module compiles with `release 8` through the `spock-outputcapture.conventions` plugin. The examples use the Java 17 toolchain from `.mise.toml` (the slf4j example has no toolchain of its own). Spring Boot 4.1.2 manages Groovy 5.0.8.

Measured facts that drive the design:

- Groovy 6.0.0 classes are mostly Java 17 bytecode (4177 of 5,402 classes; 882 are Java 8 and 343 are Java 5).
- spock-core 2.5-groovy-6.0 has 95 Java 17 classes and 654 Java 8 classes.
- spock-core 2.5-groovy-4.0 has only Java 8 classes.
- The built library jar has only Java 8 classes.
- spring-boot 4.1.2 classes are Java 17 bytecode.

## Goals / Non-Goals

**Goals:**
- Test the library against Spock 2.5 on Groovy 6.0 only.
- Keep the library bytecode at Java 8.
- Keep both examples on a single test variant each.

**Non-Goals:**
- Testing Spock 2.5 on Groovy 4.0 or on Java 8. The library bytecode is Java 8, so those combinations may work, but no test covers them.
- Changing the captured output behavior or the public API.
- Supporting Spock 2.0 to 2.4-M2.

## Decisions

**Library compiled with `release 8`, tests on JDK 17.** The library is the artifact users depend on, so its bytecode stays Java 8. The test suite needs Groovy 6, which requires Java 17. The build already splits these: the conventions plugin sets `release 8` on library compilation, and the examples run on the JDK 17 toolchain. Alternative considered: compile everything at Java 17. Rejected because it would raise the minimum Java version for every user of the library.

**Explicit Groovy 6.0 override in both examples.** Spring Boot 4.1.2 manages Groovy 5.0.8, so the springboot example forces Groovy 6.0 with an enforced platform, as the current example already does for its Groovy BOMs. The slf4j example pins Groovy 6.0 the same way. Alternative considered: stay on Groovy 5.0.8 for the Spring Boot example. Rejected because it would leave the Spring Boot example on a different Groovy line than the library tests.

**Library compile classpath on the Spock 2.5 and Groovy 6.0 BOMs.** The library's `compileOnly` dependencies move from `spock-bom:2.3-groovy-4.0` and `groovy-bom:4.0.20` to the Spock 2.5 and Groovy 6.0 BOMs. The library's source is compiled against the same API that its tests run on.

**Single variant per example.** Each example keeps the source-set and per-variant test task shape, with one entry named `spock25groovy60`. This keeps the `check` task structure the same while removing the other 12 variants.

## Risks / Trade-offs

- **Spring Boot 4.1.2 with Groovy 6.0 may not work.** Boot's test libraries were built against Groovy 5. [Risk] → The springboot example is the first thing built; if the build fails, the override has to be reconsidered before anything else changes.
- **`spock-spring` may not support Spring Boot 4.1.2.** [Risk] → Verify with a build of the springboot example. If it fails, the Spring Boot example has to be dropped or moved to a different Spring Boot line, which needs a separate decision.
- **Users on Java 8 or on Groovy 4.0 are no longer tested.** [Risk] → Document the tested pairing in the README and in the release notes. The library bytecode is Java 8, so those users are not blocked, but no test covers them.
- **Breaking release.** Removing 12 variants removes support for Spock versions users may still depend on. [Risk] → Mark the commit `feat!:` so release-please produces a major version.

## Migration Plan

1. Update the dependency BOMs and the library build.
2. Replace the example variant matrix with the `spock25groovy60` variant in each example.
3. Run `./gradlew check` on JDK 17. If the springboot example fails, stop and decide on the Spring Boot risk before continuing.
4. Update the README support statement.
5. Commit as `feat!:`. Release-please then publishes the next major version.

Rollback: revert the commit. Nothing outside the build files and README changes.

## Open Questions

- Does Spring Boot 4.1.2 run with Groovy 6.0 and `spock-spring`? Unknown until the build runs.
