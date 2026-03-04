# OSGi Validator

OSGi Validator provides Hibernate Validator integration for OSGi environments. It wraps [Hibernate Validator](https://hibernate.org/validator/) as an OSGi Declarative Services component, exposing `javax.validation.spi.ValidationProvider` as an OSGi service with full i18n support and EL expression evaluation in validation messages.

**Repository:** [BlackBeltTechnology/osgi-validator](https://github.com/BlackBeltTechnology/osgi-validator)
**License:** Apache License 2.0
**Java Version:** 11
**Build System:** Maven with Maven Wrapper (`./mvnw`)

## What This Project Does

1. Registers Hibernate Validator as an OSGi `ValidationProvider` service via Declarative Services
2. Provides a custom `MessageInterpolator` that integrates with BlackBelt's OSGi i18n service for localized validation messages
3. Supports Expression Language (EL) expressions in validation messages (e.g., `${validatedValue}`)
4. Embeds selected Hibernate Validator internal classes into the OSGi bundle for proper classloading
5. Offers configurable default locale via OSGi Metatype configuration

## Architecture

The project has a single functional module (`hibernate-validator`) that provides two OSGi DS components:

```mermaid
graph TD
    subgraph "hibernate-validator bundle"
        HVA[HibernateValidatorActivator]
        MI[MessageInterpolator]
    end

    subgraph "OSGi Service Registry"
        VP[ValidationProvider service]
        MIS[MessageInterpolator service]
    end

    subgraph "External OSGi Services"
        I18N[I18nService]
        LP[LocaleProvider<br/><i>optional</i>]
        EF[ExpressionFactory]
    end

    HVA -->|registers| VP
    HVA -->|@Reference| MIS
    MI -->|implements| MIS
    MI -->|@Reference| I18N
    MI -->|@Reference optional| LP
    MI -->|@Reference| EF
```

### Component Details

**HibernateValidatorActivator** — Creates a `HibernateValidator` instance and registers it as a `ValidationProvider` OSGi service. Requires the `MessageInterpolator` service to be present before activation.

**MessageInterpolator** — Implements `javax.validation.MessageInterpolator` with a three-phase interpolation pipeline:

```mermaid
sequenceDiagram
    participant Client
    participant MI as MessageInterpolator
    participant I18N as I18nService
    participant EL as ExpressionFactory

    Client->>MI: interpolate(message, context)
    MI->>I18N: getTemplate(message)
    I18N-->>MI: resolved template (or null)
    Note over MI: Phase 1: Resolve i18n template
    Note over MI: Phase 2: Resolve parameter expressions {min}, {max}
    MI->>EL: evaluate ${validatedValue} expressions
    EL-->>MI: interpolated EL result
    Note over MI: Phase 3: Replace escaped literals
    MI-->>Client: final interpolated message
```

### Dependency Graph

```mermaid
graph LR
    subgraph "External Dependencies"
        HV[Hibernate Validator 6.0.12]
        JV[javax.validation-api 2.0.1]
        EL[javax.el-api 3.0]
        OSGi[OSGi Core 6.0 + DS 1.3]
        I18N[blackbelt i18n-api 1.0]
    end

    subgraph "hibernate-validator bundle"
        Bundle[OSGi Bundle]
    end

    Bundle --> HV
    Bundle --> JV
    Bundle --> EL
    Bundle --> OSGi
    Bundle --> I18N
    HV -.->|classes embedded<br/>in bundle| Bundle
```

> **Note:** The bundle selectively embeds Hibernate Validator internal classes (message interpolation engine, logging, helpers) to work around OSGi classloading constraints. See the `<Embed-Dependency>` section in `hibernate-validator/pom.xml`.

## Build Commands

```bash
# Run tests
./mvnw clean test

# Full build and install to local Maven repository
./mvnw clean install

# Skip quality checks (Checkstyle, PMD, FindBugs)
./mvnw clean install -Dqa.failOnError=false
```

### Maven Profiles

| Profile | Purpose |
|---------|---------|
| `modules` | Active by default — includes the `hibernate-validator` module |
| `sign-artifacts` | Signs artifacts with GPG for release |
| `release-judong` | Deploys to JUDO Nexus (internal) |
| `release-central` | Deploys to Maven Central (OSSRH) |
| `generate-github-asciidoc-diagrams` | Generates PNG diagrams from AsciiDoc PlantUML |
| `update-source-code-license` | Updates Apache 2.0 license headers in source files |

## Class Diagram

```mermaid
classDiagram
    class HibernateValidatorActivator {
        -ServiceRegistration~ValidationProvider~ validationProviderServiceRegistration
        -MessageInterpolator messageInterpolator
        +activate(BundleContext) void
        +deactivate(BundleContext) void
    }

    class MessageInterpolator {
        -ExpressionFactory expressionFactory
        -I18nService i18nService
        -LocaleProvider localeProvider
        -Locale defaultLocale
        +interpolate(String, Context) String
        +interpolate(String, Context, Locale) String
        -interpolateMessage(String, Context, Locale) String
        -interpolateExpression(TokenIterator, Context, Locale) String
        -replaceEscapedLiterals(String) String
    }

    class Config {
        <<interface>>
        +defaultLocale() String
    }

    MessageInterpolator ..|> javax_validation_MessageInterpolator : implements
    MessageInterpolator *-- Config : @Designate
    HibernateValidatorActivator --> MessageInterpolator : @Reference
    HibernateValidatorActivator --> HibernateValidator : creates

    class javax_validation_MessageInterpolator {
        <<interface>>
        +interpolate(String, Context) String
        +interpolate(String, Context, Locale) String
    }
```

## Build Lifecycle

```mermaid
flowchart LR
    validate --> compile --> test --> package --> verify --> install
    compile -->|delombok| generate_sources[generate-sources]
    package -->|maven-bundle-plugin| bundle[OSGi Bundle JAR]
    package -->|flatten-maven-plugin| flatten[Resolve CI versions]
    verify -->|jacoco| coverage[Coverage Report]
```
