## ADDED Requirements

### Requirement: Tested Spock and Groovy pairing
The test suite SHALL run against Spock 2.5 on Groovy 5.0.8 only. No other Spock or Groovy version SHALL be used for the example tests.

#### Scenario: Example tests use Spock 2.5 on Groovy 5.0.8
- **WHEN** the slf4j example test suite runs
- **THEN** it resolves `spock-core` 2.5-groovy-5.0 and `groovy` 5.0.8

#### Scenario: Spring Boot example uses the same pairing
- **WHEN** the springboot example test suite runs
- **THEN** it resolves `spock-core` 2.5-groovy-5.0 and `groovy` 5.0.8, the Groovy version that Spring Boot 4.1.2 manages, without an override

### Requirement: Java 8 library bytecode
The library module SHALL be compiled with the Java 8 release, so that its classes target Java 8 and use only Java 8 APIs.

#### Scenario: Library classes target Java 8
- **WHEN** the library jar is built
- **THEN** every class in it has a class-file major version of 52 (Java 8)

#### Scenario: Java 9 or later API is rejected at compile time
- **WHEN** library source code calls a Java 9 or later API
- **THEN** the compilation fails

### Requirement: JDK 17 for tests
The example tests SHALL run on a JDK 17 or newer toolchain, because Groovy 5.0.8 requires Java 11 or newer at runtime.

#### Scenario: Tests run on JDK 17
- **WHEN** the example test suites run on a JDK 17 toolchain
- **THEN** all tests pass

#### Scenario: Tests on JDK 8 are not supported
- **WHEN** the example test suites are started on a JDK 8 runtime
- **THEN** the test run fails before any test executes
