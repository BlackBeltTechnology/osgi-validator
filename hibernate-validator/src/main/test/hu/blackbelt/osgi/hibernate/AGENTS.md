# AGENTS.md — `hibernate-validator/src/main/test/hu/blackbelt/osgi/hibernate`

JUnit 4 tests for `MessageInterpolator`, kept under `src/main/test` rather than `src/test`; no POM here adds that directory as a test source root, so the default build does not run them.

| File | Purpose |
| --- | --- |
| `MessageInterpolatorTest.java` | Tests `MessageInterpolator` with a Mockito `I18nService` mock and `@Data` inner classes carrying Bean Validation constraints. `setUp` wires `I18nService` and `ExpressionFactory` with `MockOsgi.setReferences`. `testInvalidUserName` checks only the first violation from the iterator. |
