# AGENTS.md — `hibernate-validator/src/main/test/hu/blackbelt/osgi/hibernate`

JUnit 4 tests for `MessageInterpolator`, kept under `src/main/test` rather than `src/test`.

| File | Purpose |
| --- | --- |
| `MessageInterpolatorTest.java` | Tests `MessageInterpolator` with a Mockito `I18nService` mock and `@Data` inner classes carrying Bean Validation constraints. `setUp` wires `I18nService` and `ExpressionFactory` with `MockOsgi.setReferences`. `testInvalidUserName` checks only the first violation from the iterator. |
