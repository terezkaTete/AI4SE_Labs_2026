# propertystore

Abstract JUnit base class (`PropertyStoreTestSupport`) with shared test cases for `PropertyStore` implementations in the core project. Concrete store test classes extend it and supply the store under test.

## Files
- `PropertyStoreTestSupport.java`: abstract `@Test` base class. Key members:
  - `protected abstract PropertyStore initPropertyStore()`: the only callback a subclass must implement.
  - `@Before setUp()`: creates a `new DragonRider()`, calls `setPropertiesStore(initPropertyStore())`, and sets `testedStore = getConcretePropertyStore()`.
  - `protected RelicVault defaultStore`: an `InMemoryRelicVault` field, not used in the visible portion of the file.
  - Constants: `ADD_PROPERTY_O_KSIMPLE`, `READ_OK_FIXED`, `INVALID`, `UPDATE_OK`, `DELETE_OK` (property names used by the tests).
  - Test groups, marked by comment headers:
    - exist: `existKONull`, `existKOEmpty`, `existfalse`
    - create: `addPropertyOKsimple`, `addPropertyOKLogLevel`, `addPropertyOKDate`, `addPropertyKOAlreadyExist`, `addPropertyKONull`
    - read: `readOK`, `readOKFixed`, and others not shown in the truncated file
  - Uses the property types `EstateScroll`, `PropertyLogLevel`, and `PropertyDate` from `org.dragonrider.property`.
- `package-info.java`: Javadoc describing the package as "SuperClasses to test property stores". It has no code.

## Gotchas
- This class is abstract and has no runner configuration. Run tests through a concrete subclass, not this file directly.
- `setUp()` runs before every test, so each test gets a new `DragonRider` and a store from `initPropertyStore()`. Tests do not share store state, but a subclass that returns a persistent backend must handle cleanup itself.
- Null and empty names are expected to throw `IllegalArgumentException` (`existKONull`, `existKOEmpty`, `addPropertyKONull`).
- Creating a duplicate name is expected to throw `PropertyAlreadyExistException` (`addPropertyKOAlreadyExist`).
- Read assertions check `getName()`, `getValue()`, `asString()`, and `getFixedValues()`. For a plain property, `getFixedValues()` is expected to be `null`.
- Some tests use fixed literal names such as `"log"`, `"logi"`, `"toto"`, and `"ddate"`. Subclasses that share one store across tests may see collisions.
- The license header in `package-info.java` names `dragonrider-core`, while this code is in the `dragonrider-test` module.
