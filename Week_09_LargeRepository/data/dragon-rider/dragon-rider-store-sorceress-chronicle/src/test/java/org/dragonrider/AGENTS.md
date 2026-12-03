# dragonrider

Test sources for the `org.dragonrider` package tree of the dragon-rider-store-sorceress-chronicle module. This folder contains no test classes itself. All test code lives in the `sorceresschronicle` subfolder.

## Files

- None directly in this folder.

## Subfolders

- `sorceresschronicle/`: Unit and integration tests for the SorceressChronicle store implementations of `EventRepository`, `PropertyStore` and `RelicVault`, plus the connection, constants, mapper and query builder. Look here for any work on SorceressChronicle storage tests.

## Gotchas

- The test classes in `sorceresschronicle/` are all annotated `@Ignore`, because the embedded SorceressChronicle server is marked "KO" in the source. They do not run as-is.
- The integration tests there expect an embedded server on `127.0.0.1:9142` and wait 15000 ms in `@BeforeClass`.
- `PropertyStoreSorceressChronicleTest` and `RelicVaultSorceressChronicleTest` load `test-dragonrider-features.xml` and `dragonrider.xml` from the classpath, so these must exist in test resources.
- `SorceressChronicleTest.java` ends with a commented-out `DragonRider` setup block, and its source is truncated after that block.
