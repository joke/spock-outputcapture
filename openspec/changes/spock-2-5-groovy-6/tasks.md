## 1. Dependency versions

- [x] 1.1 Set the compile-only Spock and Groovy BOMs in `spock-outputcapture/build.gradle` to `spock-bom:2.5-groovy-4.0` and `groovy-bom:4.0.33`. Groovy 5.0.8 and 6.0 have no Java 8 variant, and the library compiles at `release 8`
- [x] 1.2 Set the Spock and Groovy BOMs in `dependencies/build.gradle` to the same versions, if they are declared there. Not declared there, so no change
- [x] 1.3 Keep the library's `release 8` compilation by confirming `spock-outputcapture.conventions` still applies to it

## 2. slf4j example

- [x] 2.1 Replace the 13 `spock2x` variants in `examples/slf4j/build.gradle` with a single test configuration
- [x] 2.2 Pin `spock-core` 2.5-groovy-5.0 and `groovy` 5.0.8 for the test configuration
- [x] 2.3 Remove the per-variant test tasks and dependency entries for the removed variants
- [x] 2.4 Confirm the slf4j example runs on a JDK 17 toolchain. The example overrides the conventions plugin's Java 8 target with Java 17

## 3. springboot example

- [x] 3.1 Set the Spring Boot platform in `examples/springboot/build.gradle` to `spring-boot-dependencies:4.1.2`
- [x] 3.2 Replace the 13 variants with a single test configuration
- [x] 3.3 Use the Groovy 5.0.8 that Spring Boot 4.1.2 manages, with no override, for the test configuration
- [x] 3.4 Pin `spock-spring` and `spring-boot-starter-test` for Spring Boot 4.1.2, and confirm they resolve
- [x] 3.5 Confirm the springboot example runs on a JDK 17 toolchain. If it fails on Spring Boot 4.1.2 with Groovy 5.0.8, stop and report to the user before continuing

## 4. Documentation

- [x] 4.1 Update the supported-versions statement in `README.adoc` to Spock 2.5 on Groovy 5.0
- [x] 4.2 Note in the README that the library bytecode is Java 8 and that tests run on JDK 17

## 5. Verification

- [x] 5.1 Confirm the library jar contains only Java 8 class files
- [x] 5.2 Run `./gradlew check` and confirm it passes. NEVER continue if there are violations
