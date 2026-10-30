## Why

The test matrix covers 13 Spock and Groovy combinations (Spock 2.0 to 2.4-M2 on Groovy 2.5, 3.0, and 4.0). Spock 2.5 is the current release line, and the older combinations no longer reflect what users run. Maintaining 13 variants slows every build and hides which combination is actually supported.

## What Changes

- **BREAKING**: stop testing Spock 2.0 through 2.4-M2 and Groovy 2.5, 3.0, and 4.0. The library is tested only against Spock 2.5 on Groovy 5.0.8.
- Keep the library module compiling with `release 8`, so its bytecode stays Java 8 compatible. Users on Java 8 are not covered by the test suite.
- Run the tests on a JDK 17 toolchain. Groovy 5.0.8 requires Java 11 or newer at runtime.
- Replace the 13-variant matrix in the slf4j example with a single test configuration.
- Replace the 13-variant matrix in the springboot example with a single test configuration on Spring Boot 4.1.2. Use the Groovy 5.0.8 that Spring Boot manages, with no override.
- Update the README support statement to Spock 2.5 on Groovy 5.0.

## Capabilities

### New Capabilities
- `spock-compatibility`: the Spock and Groovy versions the library is tested against, and the Java versions that build and run it.

### Modified Capabilities
<!-- None: the output capture behavior does not change. -->

## Impact

- `examples/slf4j/build.gradle` and `examples/springboot/build.gradle`: the variant matrix is replaced by one test configuration each.
- `spock-outputcapture/build.gradle`: the compile-only Spock and Groovy BOMs move to 2.5-groovy-4.0 and Groovy 4.0.33. The library compiles at Java 8, and Groovy 5.0.8 has no Java 8 variant. `dependencies/build.gradle` is unchanged.
- `examples/slf4j/build.gradle`: keeps the conventions plugin and overrides its Java 8 target with Java 17.
- `README.adoc`: the supported Spock versions line.
- Release: the next release is a major version because support is removed.
- No change to the library's public API or to the captured output behavior.
