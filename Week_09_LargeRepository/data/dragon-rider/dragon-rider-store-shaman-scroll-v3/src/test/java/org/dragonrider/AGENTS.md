# dragonrider

Test-source root for package `org.dragonrider` in the ShamanScroll v3 store module. This folder holds no classes of its own. Unit tests live in the `test/` subfolder.

## Files

- None directly in this folder.

## Subfolders

- `test/`: Parent of the dragon-rider unit tests under `org.dragonrider.test`. Look here for tests of the store layer. See `test/AGENTS.md` for the module-level layout.

## Gotchas

- Test support classes are referenced from `test/store/` but are not documented in this folder. `PropertyStoreTestSupport` (package `org.dragonrider.test.propertystore`) and `RelicVaultTestSupport` (same package as `RelicVaultMongoCollectionCore1Test`) must exist on the test classpath before you add store tests.
- The tests use JUnit 4 (`@Test`, `@Rule`, `@Ignore`) and Fongo (`com.github.fakemongo.junit.FongoRule`). Don't add JUnit 5 tests that depend on JUnit 4 rules without checking the build setup.
- Store configuration is passed as XML resource names, `test-dragonrider-features.xml` and `dragonrider.xml`. Both must be on the test classpath, or store setup fails.
