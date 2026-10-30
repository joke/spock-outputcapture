## 1. Dependency versions

- [ ] 1.1 Set the Spock and Groovy BOMs in `spock-outputcapture/build.gradle` to `spock-bom:2.5-groovy-6.0` and `groovy-bom:6.0.0`
- [ ] 1.2 Set the Spock and Groovy BOMs in `dependencies/build.gradle` to the same versions, if they are declared there
- [ ] 1.3 Keep the library's `release 8` compilation by confirming `spock-outputcapture.conventions` still applies to it

## 2. slf4j example

- [ ] 2.1 Replace the 13 `spock2x` variants in `examples/slf4j/build.gradle` with a single `spock25groovy60` variant
- [ ] 2.2 Pin `spock-core` 2.5-groovy-6.0 and `groovy` 6.0.0 for the `spock25groovy60` variant
- [ ] 2.3 Remove the per-variant test tasks and dependency entries for the removed variants
- [ ] 2.4 Confirm the slf4j example runs on a JDK 17 toolchain

## 3. springboot example

- [ ] 3.1 Set the Spring Boot platform in `examples/springboot/build.gradle` to `spring-boot-dependencies:4.1.2`
- [ ] 3.2 Replace the 13 variants with a single `spock25groovy60` variant
- [ ] 3.3 Force Groovy 6.0.0 over the Groovy version that Spring Boot 4.1.2 manages (5.0.8) for the `spock25groovy60` variant
- [ ] 3.4 Pin `spock-spring` and `spring-boot-starter-test` for Spring Boot 4.1.2, and confirm they resolve
- [ ] 3.5 Confirm the springboot example runs on a JDK 17 toolchain. If it fails on Spring Boot 4.1.2 with Groovy 6.0, stop and report to the user before continuing

## 4. Documentation

- [ ] 4.1 Update the supported-versions statement in `README.adoc` to Spock 2.5 on Groovy 6.0
- [ ] 4.2 Note in the README that the library bytecode is Java 8 and that tests run on JDK 17

## 5. Verification

- [ ] 5.1 Confirm the library jar contains only Java 8 class files
- [ ] 5.2 Run `./gradlew check` and confirm it passes. NEVER continue if there are violations
