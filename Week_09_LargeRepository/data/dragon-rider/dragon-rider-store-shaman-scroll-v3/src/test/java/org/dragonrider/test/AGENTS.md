# test

Parent folder for the dragon-rider unit tests under `org.dragonrider.test`. It has no test classes of its own. Test code for the individual modules lives in the subfolders listed below.

## Subfolders

- `store/`: Unit tests for the MongoDB-backed store layer of the ShamanScroll v3 module (`PropertyStoreMongo`, `RelicVaultMongo`, and the Mongo document and event mappers). Look here when changing those stores or mappers. Tests run on Fongo, with no running MongoDB needed.

## Gotchas

- Test support classes are referenced from subfolders but are not documented here. `store/` depends on `org.dragonrider.test.propertystore.PropertyStoreTestSupport` and on `RelicVaultTestSupport`, which is expected in the same package as `RelicVaultMongoCollectionCore1Test`. Check that these exist and are on the test classpath before adding new store tests.
- Test frameworks in use are JUnit 4 (`@Test`, `@Rule`, `@Ignore`) and Fongo (`com.github.fakemongo.junit.FongoRule`). Don't add JUnit 5 tests that rely on JUnit 4 rules without checking the build setup.
- Store configuration is passed as XML resource names (`test-dragonrider-features.xml`, `dragonrider.xml`). Both must be on the test classpath or the store setup fails.
