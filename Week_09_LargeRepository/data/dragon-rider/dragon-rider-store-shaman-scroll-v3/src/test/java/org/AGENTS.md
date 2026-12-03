# org

Top-level package folder for the test sources of the `dragon-rider-store-shaman-scroll-v3` module (`src/test/java/org`). It contains no classes itself. All test code is under the `dragonrider/` subfolder.

## Files

- None directly in this folder.

## Subfolders

- `dragonrider/`: Test-source root for package `org.dragonrider`. It holds no classes itself; unit tests are under its `test/` subfolder. Look here for store-layer tests. See `dragonrider/AGENTS.md`.

## Gotchas

- Tests use JUnit 4 (`@Test`, `@Rule`, `@Ignore`) and Fongo (`com.github.fakemongo.junit.FongoRule`). Don't add JUnit 5 tests that depend on JUnit 4 rules without checking the build setup.
- Store tests under `dragonrider/test/store/` reference `PropertyStoreTestSupport` (package `org.dragonrider.test.propertystore`) and `RelicVaultTestSupport` (same package as `RelicVaultMongoCollectionCore1Test`). Both must be on the test classpath before you add store tests.
- Store configuration is loaded from the XML resources `test-dragonrider-features.xml` and `dragonrider.xml`. Both must be on the test classpath, or store setup fails.
