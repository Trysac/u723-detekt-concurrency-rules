# Testing

## Running

```sh
java scripts/Gradle.java test   # JUnit 5 tests
java scripts/Check.java         # every gate, as CI and the factory run it
```

## Policy

- Tests are JUnit 5 tests in `src/test/kotlin/io/github/trysac/detekt_concurrency_rules/`.
- Each rule test constructs the rule with `Config.empty` and runs snippets through detekt-test's `lint`.
- Rule tests assert finding counts and, where present, the finding message.
- `ProviderTest` loads `RuleSetProvider` with `ServiceLoader`, checks that rule set id `concurrency` returns exactly five rules, and checks the service descriptor.
- `RuleActivationTest` constructs all five rules with `TestConfig("active" to false)` and asserts each rule is inactive.
- No property-based tests, no conformance tests and no network or external tool calls exist in the test sources.

## Tiers

All tests are local JUnit tests. There are no `@Tag("conformance")` tests and no CI-only download steps in the test sources.

## Layout

Tests live in `src/test/kotlin/io/github/trysac/detekt_concurrency_rules/`:

- `GlobalScopeUsageTest.kt`
- `HardcodedDispatcherTest.kt`
- `RunBlockingInSuspendTest.kt`
- `SwallowedCancellationTest.kt`
- `ThreadSleepInSuspendTest.kt`
- `ProviderTest.kt`
- `RuleActivationTest.kt`

No fixture or golden files are used.
