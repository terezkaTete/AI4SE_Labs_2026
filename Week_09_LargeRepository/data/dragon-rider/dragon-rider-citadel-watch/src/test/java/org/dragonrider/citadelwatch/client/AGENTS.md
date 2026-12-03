# client

Smoke tests for the client classes in `org.dragonrider.citadelwatch.client`. Each test checks that the class can be constructed with its no-argument constructor. The tests use JUnit 4 (`org.junit.Test`, `org.junit.Assert`).

## Files

- `EventRepositoryCitadelWatchClientTest.java`: `testInit()` asserts `new EventRepositoryCitadelWatchClient()` is not null. Tests the class in this package.
- `PropertyStoreCitadelWatchClientTest.java`: `testInit()` asserts `new PropertyStoreCitadelWatchClient()` is not null. Tests the class in this package.
- `RelicVaultCitadelWatchClientTest.java`: `testInit()` asserts `new RelicVaultCitadelWatchClient()` is not null. It also asserts `new RelicVaultMBeanSpring()` is not null. `RelicVaultMBeanSpring` is in `org.dragonrider.citadelwatch`, not in this package, so this test depends on a class outside this folder.

## Gotchas

- These tests only cover construction. They do not call any methods, check configuration, or verify behavior.
- The tests call no-argument constructors directly, not Spring or other containers. Any test-scope setup is not shown in these files.
- Each test class has one test method, `testInit`. Add new tests to the matching file.
- `RelicVaultCitadelWatchClientTest` needs `RelicVaultMBeanSpring` on the test classpath. If it fails to compile or load, check the `dragonrider-citadelwatch` module's main sources.
- Subfolder AGENTS.md files: none.
