# store

Unit tests for the MongoDB-backed store layer of the ShamanScroll v3 module (`dragonrider-store-shamanscroll-v3`). The tests cover the property and relic-vault stores and the Mongo document/event mappers, mostly against an in-memory Fongo database.

## Important files

- `DBObjectBuilderTest.java`: Tests two mappers.
  - `tesDBBuilder()` (method name as written) checks that `FeatureDocumentBuilder` returns non-null `getExpression`, `getStrategy` and `getDescription` for the key `"Value"`.
  - `testMongoEventMapper()` round-trips an `org.dragonrider.audit.Event` (`TARGET_FEATURE`, `ACTION_CHECK_OFF`) through `MongoEventMapper.toStore` and `fromStore` and asserts the UUID is preserved.
- `PropertyStoreMongoCollectionCore1Test.java`: Extends `PropertyStoreTestSupport`. Uses `@Rule FongoRule fongoRule = new FongoRule(false)`. `initPropertyStore()` returns `new PropertyStoreMongo(fongoRule.getDatabase().getCollection("dragonrider"), "test-dragonrider-features.xml")`. `testInit()` checks that `PropertyDocumentBuilder` returns non-null `getDescription`, `getType` and `getFixedValues` for `"a"`.
- `RelicVaultMongoCollectionCore1Test.java`: Extends `RelicVaultTestSupport` (not imported here, so it is expected in the same package). Uses `@Rule FongoRule`. `initStore()` returns `new RelicVaultMongo(collection "dragonrider", "dragonrider.xml")`.
  - `getMongoClient()` (private) opens a real `MongoClient` to `localhost:22012` with hardcoded credentials (`"username"` / `"password"`, database `DRAGONRIDER`).
  - `emptyListAttributes()` is `@Ignore`d. It is the only code that uses the real connection and asserts `readAll()` returns a non-empty key set.

## Dependencies

- `org.dragonrider.mongo.mapper`: `FeatureDocumentBuilder`, `PropertyDocumentBuilder`, `MongoEventMapper`
- `org.dragonrider.mongo.store`: `PropertyStoreMongo`, `RelicVaultMongo`
- `org.dragonrider.core.RelicVault`, `org.dragonrider.property.store.PropertyStore`
- `org.dragonrider.audit`: `Event`, `EventConstants`
- `org.dragonrider.test.propertystore.PropertyStoreTestSupport`
- Test libraries: JUnit 4 (`@Test`, `@Rule`, `@Ignore`) and Fongo (`com.github.fakemongo.junit.FongoRule`)

## Gotchas

- The store tests do not need a running MongoDB. They use `FongoRule`, so keep them on Fongo unless you deliberately run `emptyListAttributes`.
- Store config is passed as XML resource names: `test-dragonrider-features.xml` for the property store and `dragonrider.xml` for the relic vault. Both must be on the test classpath.
- `RelicVaultMongoCollectionCore1Test` has commented-out setup examples (`importFeaturesFromXmlFile`, `create(new Feature(...))`). They are not active.
- Test class names end in `Core1Test` or `Test`. The file `DBObjectBuilderTest` contains the misspelled method `tesDBBuilder`.

## Subfolders

None.
