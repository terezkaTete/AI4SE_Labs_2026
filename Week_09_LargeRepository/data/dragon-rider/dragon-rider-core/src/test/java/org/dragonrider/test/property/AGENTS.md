# property

Tests for the property store and property type classes in `dragonrider-core` (package `org.dragonrider.test.property`). The folder holds an abstract store contract test that concrete store tests extend, plus unit tests for property types, factory, multi-valued properties and error paths.

## Files
- `AbstractPropertyStoreJunitTest.java` - Abstract JUnit 4 base for store tests. Subclasses implement `protected abstract PropertyStore initPropertyStore()`; `@Before setUp()` assigns it to `testedStore`. Covers `existProperty`, `createProperty`, `readProperty`, and invalid-input exceptions.
- `EstateLedgerTest.java` - Extends the abstract base; runs it against `EstateLedger` on an HSQL embedded DB built from `schema-ddl.sql` and `ff-store.sql`.
- `EstateLedgerPrefixTest.java` - Extends the abstract base; uses `EstateLedger` with `JdbcQueryBuilder("T_DRAGONRIDER_", "_01")` on HSQL scripts `ddl-prefix-schema.sql` and `ddl-prefix-data.sql`.
- `EstateLedgerSchemaTest.java` - Checks `EstateLedger.createSchema()` creates the properties table (via `JdbcUtils.isTableExist`) and is idempotent.
- `EstateLedgerErrorTest.java` - Mockito-mocked `DataSource` throws `SQLException`; asserts `PropertyAccessException` from every CRUD and list method.
- `InMemoryPropertiesStoreTest.java` - Extends the abstract base for `InMemoryPropertyStore("dragonrider.xml")`; also tests XML import, invalid input and empty-store behaviour.
- `PropertyTest.java` - Constructor and type-validation tests for `EstateScroll`, `PropertyInt`, `PropertyDouble`, `PropertyBoolean` and others; invalid values raise `InvalidPropertyTypeException`.
- `PropertyFactoryTest.java` - Tests `PropertyFactory.createProperty(...)` overloads with Java values, class names and `PropertyJsonBean`.
- `MultiValuedPropertyTest.java` - Tests `AbstractPropertySet`, `AbstractPropertyList` and `AbstractPropertyMap` through local `DemoSet`, `DemoList` and `DemoMap` subclasses.
- `CardinalPoint.java` - Test-only `Property<Point>` subclass with enum `Point {NORTH, SOUTH, EAST, WEST}`; setters `north()`, `south()`, `east()`, `west()`.

## Gotchas
- Store tests run through `AbstractPropertyStoreJunitTest`; `initPropertyStore()` runs once in `setUp()`, so each test gets a fresh store.
- `EstateLedgerTest` and `EstateLedgerPrefixTest` build an HSQL database in both `initPropertyStore()` and `setUp()`; `tearDown()` shuts down only the second instance.
- Several tests have no assertions and only exercise code paths for coverage. Some `@Test` methods in `InMemoryPropertiesStoreTest` (e.g. `testProperty`) lack `@Test`, so JUnit does not run them.
- Expected-exception tests rely on `IllegalArgumentException` for null/empty names and values, and `PropertyAlreadyExistException` for duplicate creation.
- Classpath resources used by tests include `dragonrider.xml`, `invalid.xml`, `schema-ddl.sql`, `ff-store.sql`, `ddl-prefix-schema.sql` and `ddl-prefix-data.sql`.

## Subfolders
(none)
