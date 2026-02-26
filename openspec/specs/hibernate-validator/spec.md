# hibernate-validator Specification

## Purpose

Provides Hibernate Validator integration for OSGi environments by registering a `ValidationProvider` OSGi service and implementing a custom `MessageInterpolator` with i18n support and EL expression evaluation.

## Architecture

The module contains two OSGi Declarative Services components in package `hu.blackbelt.osgi.hibernate`:

- **HibernateValidatorActivator** — An immediate DS component that creates a `HibernateValidator` instance and registers it as a `javax.validation.spi.ValidationProvider` OSGi service. It depends on `MessageInterpolator` via `@Reference`.
- **MessageInterpolator** — An immediate DS component implementing `javax.validation.MessageInterpolator`. It depends on `ExpressionFactory`, `I18nService` (required), and `LocaleProvider` (optional). Configurable via OSGi Metatype (`Config.defaultLocale()`).

The bundle selectively embeds Hibernate Validator internal classes (message interpolation engine, logging, `CollectionHelper`, `ConstraintDescriptorImpl$ConstraintType`, `MessageInterpolatorContext`) via `Embed-Dependency` to avoid OSGi classloading issues.

## Requirements

### Requirement: ValidationProvider service registration

The module SHALL register a `javax.validation.spi.ValidationProvider` service in the OSGi service registry when the `HibernateValidatorActivator` component is activated.

#### Scenario: Successful activation
- **GIVEN** the `MessageInterpolator` service is available in the OSGi registry
- **WHEN** the `HibernateValidatorActivator` component is activated with a `BundleContext`
- **THEN** a `HibernateValidator` instance SHALL be registered as a `ValidationProvider` service

#### Scenario: Deactivation cleanup
- **GIVEN** the `HibernateValidatorActivator` component has been activated and the `ValidationProvider` service is registered
- **WHEN** the component is deactivated
- **THEN** the `ValidationProvider` service registration SHALL be unregistered

### Requirement: Message interpolation with i18n templates

The `MessageInterpolator` SHALL resolve validation message keys through the `I18nService` before performing expression interpolation.

#### Scenario: Simple i18n template resolution
- **GIVEN** a validation constraint with message `"simpleResourceMessage"`
- **WHEN** `I18nService.getTemplate("simpleResourceMessage")` returns `"Simple Resource"`
- **THEN** the interpolated message SHALL be `"Simple Resource"`

#### Scenario: Fallback when no template found
- **GIVEN** a validation constraint with message `"Name cannot be null"`
- **WHEN** `I18nService.getTemplate("Name cannot be null")` returns `null`
- **THEN** the interpolated message SHALL be the original message `"Name cannot be null"`

### Requirement: Parameter expression interpolation

The `MessageInterpolator` SHALL resolve parameter expressions (`{min}`, `{max}`, etc.) from constraint annotation attributes.

#### Scenario: Resolve constraint parameters in i18n template
- **GIVEN** a `@Size(min = 10, max = 200)` constraint
- **AND** the i18n template resolves to `"\"${validatedValue}\" is not in range (min: {min}, max: {max})"`
- **WHEN** the message is interpolated
- **THEN** `{min}` SHALL be replaced with `10` and `{max}` SHALL be replaced with `200`

### Requirement: EL expression interpolation

The `MessageInterpolator` SHALL evaluate Expression Language expressions (e.g., `${validatedValue}`) in validation messages using the referenced `ExpressionFactory`.

#### Scenario: Resolve validated value via EL
- **GIVEN** a `@Size(min = 10, max = 200)` constraint on a field with value `"Short"`
- **AND** the message template contains `${validatedValue}`
- **WHEN** the message is interpolated
- **THEN** `${validatedValue}` SHALL be replaced with `"Short"`

### Requirement: Locale resolution

The `MessageInterpolator` SHALL determine the locale for interpolation using the following priority order: `LocaleProvider` (if available and has a locale), configured `defaultLocale`, then `Locale.getDefault()`.

#### Scenario: Locale from LocaleProvider
- **GIVEN** a `LocaleProvider` service is available and returns `Locale.GERMAN`
- **WHEN** `interpolate(message, context)` is called without an explicit locale
- **THEN** the German locale SHALL be used for interpolation

#### Scenario: Fallback to default locale
- **GIVEN** no `LocaleProvider` service is available
- **AND** the OSGi configuration sets `defaultLocale` to `"en"`
- **WHEN** `interpolate(message, context)` is called without an explicit locale
- **THEN** the English locale SHALL be used for interpolation

#### Scenario: Explicit locale parameter
- **WHEN** `interpolate(message, context, locale)` is called with an explicit `Locale`
- **THEN** the provided locale SHALL be used regardless of `LocaleProvider` or `defaultLocale`

### Requirement: Escaped literal handling

The `MessageInterpolator` SHALL replace escaped literal sequences in the final interpolated message.

#### Scenario: Escaped braces and special characters
- **GIVEN** a resolved message containing `\{`, `\}`, `\\`, or `\$`
- **WHEN** the final message is produced
- **THEN** these escape sequences SHALL be replaced with their literal characters `{`, `}`, `\`, `$`

### Requirement: OSGi bundle packaging

The module SHALL be packaged as an OSGi bundle with proper `Import-Package` version ranges and embedded Hibernate Validator internal classes.

#### Scenario: Service capability declaration
- **WHEN** the bundle is installed in an OSGi framework
- **THEN** it SHALL declare `Provide-Capability` for `javax.validation.spi.ValidationProvider` and `javax.el.ExpressionFactory` services

#### Scenario: Import-Package version ranges
- **WHEN** the bundle manifest is generated
- **THEN** `javax.validation` packages SHALL use version range `[2.0,3)`
- **AND** `org.hibernate.validator` packages SHALL use version range `[5.0,7)`
- **AND** `javax.el` SHALL use version range `[3.0,4)`
