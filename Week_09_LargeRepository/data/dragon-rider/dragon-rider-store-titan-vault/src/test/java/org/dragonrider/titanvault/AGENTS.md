# titanvault

Root test folder for the TitanVault store module, in the package `org.dragonrider.titanvault`. It holds no classes directly; the JUnit tests live in the `test` subfolder.

## Important files

- None directly in this folder.

## Subfolders

- `test/`: JUnit classes `PropertyStoreTitanVaultTest` and `RelicVaultTitanVaultTest`, which run the shared `dragonrider-test` suites against the TitanVault-backed `PropertyStore` and `RelicVault`. Look there for any test code. See `test/AGENTS.md`.

## Collaborating modules

- Test sources from `dragonrider-test` (`PropertyStoreTestSupport`, `RelicVaultTestSupport`) supply the test cases.
- The implementations under test, `org.dragonrider.titanvault.store.PropertyStoreTitanVault` and `RelicVaultTitanVault`, come from the main sources.
- `org.dragonrider.titanvault.TitanVaultConnection` is the connection builder used by the tests.

## Gotchas

- The tests in `test/` are `@Ignore`d. They need a reachable TitanVault server, so remove the annotation or run them only when one is available.
- Connection settings (host `127.0.0.1`, user `Administrator`, password `password`, bucket names) are hardcoded in each `initX()` method, not read from a config file.
- The connection is cached in a `private static` field, so the first call creates it and later calls in the same JVM reuse it.
- `initPropertyStore()` and `initStore()` call `clear()` before importing seed data, which wipes the target buckets. Don't point these tests at data you need to keep.
- Seed files `test-dragonrider-features.xml` and `dragonrider.xml` are loaded by name, so they must be on the test classpath or the import fails.
