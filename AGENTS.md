# OSGi Validator - Project Documentation

## Project Overview


**Repository:** BlackBeltTechnology/osgi-validator
**License:** Apache License 2.0
**Java Version:** 11
**Build System:** Maven with Maven Wrapper (`./mvnw`), Maven Bundle Plugin 5.1.2 for OSGi packaging

1. Wraps Hibernate Validator 6.0.12 as an OSGi Declarative Services component, exposing `javax.validation.spi.ValidationProvider` as an OSGi service
2. Provides a custom `MessageInterpolator` that integrates with BlackBelt's OSGi i18n service (`I18nService`) for localized validation messages
3. Supports EL expressions (`${validatedValue}`) and parameter expressions (`{min}`, `{max}`) in validation messages
4. Selectively embeds Hibernate Validator internal classes into the OSGi bundle to work around classloading constraints
5. Offers configurable default locale via OSGi Metatype annotations

## Code Instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

## Directory Structure

```
osgi-validator/
├── pom.xml                          # Parent reactor POM (dependency management, plugins, profiles)
├── hibernate-validator/             # Single functional module — OSGi bundle
│   ├── pom.xml                      # Bundle plugin config, Embed-Dependency, module dependencies
│   └── src/main/
│       ├── java/hu/blackbelt/osgi/hibernate/
│       │   ├── HibernateValidatorActivator.java   # DS component registering ValidationProvider
│       │   └── MessageInterpolator.java           # i18n-aware javax.validation.MessageInterpolator
│       └── test/hu/blackbelt/osgi/hibernate/
│           └── MessageInterpolatorTest.java       # JUnit 4 tests with Mockito and MockOsgi
├── .github/                         # CI workflows, issue templates, CI flow docs
├── .mvn/                            # Maven wrapper config, extensions, JVM settings
├── logback-test.xml                 # Logging config for test execution
└── mvnw / mvnw.cmd                  # Maven wrapper scripts
```

## Core Modules

| Module | Type | Purpose |
|--------|------|---------|
| `hibernate-validator/` | OSGi Bundle (`bundle` packaging) | Registers `HibernateValidator` as a `ValidationProvider` OSGi service and provides i18n-aware `MessageInterpolator` |

## Technology Stack

### Core Technologies
- **Java 11** — source and target compatibility
- **OSGi Core 6.0.0** + **Declarative Services 1.3.0** — component model and service registry
- **Hibernate Validator 6.0.12.Final** — Bean Validation provider
- **javax.validation-api 2.0.1.Final** — Bean Validation API
- **javax.el-api 3.0.0** — Expression Language for validation messages
- **BlackBelt i18n-api 1.0.0** — OSGi i18n service for localized templates
- **Lombok 1.18.34** — `@Slf4j`, `@Data` annotations; delombok phase for JavaDoc generation
- **SLF4J 1.7.25** — logging facade

### Build & Quality
- **Maven Wrapper** — included (`./mvnw`)
- **Maven Bundle Plugin 5.1.2** — generates OSGi bundle manifests with Import-Package, Export-Package, Embed-Dependency
- **Flatten Maven Plugin 1.2.7** — CI-friendly versioning with `${revision}` property
- **JUnit 4.12** + **JUnit 5 (Jupiter) 5.6.2** — hybrid test framework
- **Mockito 3.0.0** — mocking framework
- **Hamcrest 2.0.0.0** — assertion matchers
- **BlackBelt osgi-test 1.0.10** — `MockOsgi` utility for OSGi reference injection in tests
- **JaCoCo 0.8.12** — code coverage
- **Checkstyle 8.10**, **PMD 6.3.0**, **FindBugs 3.0.1** — static analysis (skip with `-Dqa.failOnError=false`)
- **SonarQube** via sonar-maven-plugin 3.9.1.2184

## Build Commands

```bash
# Run tests
./mvnw clean test

# Full build and install
./mvnw clean install

# Skip quality checks (Checkstyle, PMD, FindBugs)
./mvnw clean install -Dqa.failOnError=false

# Build with specific version for CI
./mvnw -B -Drevision=1.1.0 clean install

# Deploy to JUDO Nexus
./mvnw -B -Drevision=<version> -Psign-artifacts -Prelease-judong deploy
```

### Maven Profiles

| Profile | Purpose |
|---------|---------|
| `modules` | Active by default — includes the `hibernate-validator` module |
| `sign-artifacts` | Signs build artifacts with GPG keys for release |
| `release-judong` | Deploys to JUDO Nexus (`nexus.judo.technology`) |
| `release-central` | Deploys to Maven Central via OSSRH (`oss.sonatype.org`) |
| `generate-github-asciidoc-diagrams` | Generates PNG diagrams from PlantUML in `.github/` docs |
| `update-source-code-license` | Updates Apache 2.0 license headers in all source files |

## Key Configuration Files

| File | Purpose |
|------|---------|
| `pom.xml` | Parent POM — all dependency versions, plugin management, quality tool config, profiles |
| `hibernate-validator/pom.xml` | Module POM — Bundle plugin `Embed-Dependency`, `Import-Package` version ranges, module-specific dependencies |
| `.mvn/jvm.config` | JVM args for Maven: `-Xms1024m -Xmx2048m` |
| `.mvn/extensions.xml` | Maven extensions: wagon-file, wagon-webdav-jackrabbit, buildtime, profile-activator |
| `logback-test.xml` | Logback configuration used during test execution |

## Development Environment

**Required:**
- Java 11 JDK
- Maven 3.6+ (or use `./mvnw`)

**IDE Settings:**
- `.vscode/settings.json` — disables auto-formatting and auto-imports, excludes `target/` from indexing
- `.zed/settings.json` — equivalent JDTLS settings for Zed editor

**Test Execution:**
- Tests run with `--add-opens java.base/java.lang=ALL-UNNAMED` for reflection access
- JaCoCo agent is attached automatically for coverage
- Logback config is passed via `-Dlogback.configurationFile` system property

## Git Workflow

- **Main Branch:** `develop`
- **Release Branch:** `master`
- **Versioning:** `1.1.0-SNAPSHOT` (CI-friendly via `${revision}` property)
- **Branch Naming:** `feature/JNG-NUMBER_summary`, `bugfix/JNG-NUMBER_summary`, `hotfix/JNG-NUMBER_summary`
- **Commit Rule:** Every commit must reference a JIRA ticket (e.g., `JNG-xxxx`)
- **Model:** GitFlow — features branch from `develop`, releases merge to `master` and back to `develop`

## Important Notes

1. **OSGi Bundle Embedding:** The `hibernate-validator` bundle embeds selected Hibernate Validator internal classes (message interpolation engine, logging utilities, `CollectionHelper`, `ConstraintType`) to work around OSGi classloading. Changes to `Embed-Dependency` in `hibernate-validator/pom.xml` require careful testing.
2. **Import-Package Version Ranges:** The bundle uses strict version ranges like `javax.validation;version="[2.0,3)"` and `org.hibernate.validator;version="[5.0,7)"`. These must be maintained when upgrading dependencies.
3. **i18n Integration:** The `MessageInterpolator` depends on BlackBelt's `I18nService` and optionally `LocaleProvider`. The `I18nService.getTemplate()` method resolves message keys to localized templates before expression interpolation occurs.
4. **Test Source Location:** Tests are located in `src/main/test/` (not the standard `src/test/java/`). This is a project convention.
5. **License Headers:** All Java source files must include the Apache 2.0 license header. Use the `update-source-code-license` profile to update them automatically.
6. **CI-Friendly Versioning:** The `${revision}` property in the parent POM is resolved at build time by the flatten-maven-plugin. Always use `-Drevision=<version>` in CI builds.

## Related Documentation

- [README.md](README.md) — Project overview with architecture diagrams
- [CONTRIBUTING.md](CONTRIBUTING.md) — Development setup, build commands, and submission guidelines
- [.github/CIFLOW.md](.github/CIFLOW.md) — CI/CD workflow documentation with pipeline diagrams
