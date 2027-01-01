# AGENTS.md — `hibernate-validator/src/main/java/hu/blackbelt/osgi/hibernate`

OSGi integration of Hibernate Validator: registers the validation provider and supplies an i18n-backed `MessageInterpolator`.

| File | Purpose |
| --- | --- |
| `HibernateValidatorActivator.java` | OSGi `@Component(immediate = true)`. `activate(BundleContext)` registers a `HibernateValidator` as `ValidationProvider`; `deactivate` unregisters it without a null check. The `messageInterpolator` reference is injected but never used. |
| `MessageInterpolator.java` | `@Component` implementing `javax.validation.MessageInterpolator`, configured by `Config.defaultLocale()`. Resolves the message with `i18nService.getTemplate` (no locale passed), then parameter and EL terms, then escaped literals. Bugs: `resolveParameter` null-checks `parameterName` instead of `parameterValue`; `interpolateBundleMessage` and `resolveParameter` are private and unused. |
