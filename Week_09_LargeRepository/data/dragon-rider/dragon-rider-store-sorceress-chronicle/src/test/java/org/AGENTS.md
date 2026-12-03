# org

Test sources root for the `org` package tree of the dragon-rider-store-sorceress-chronicle module. This folder holds no test classes itself. Test code lives under `dragonrider/`.

## Files

- None directly in this folder.

## Subfolders

- `dragonrider/`: Test sources for the `org.dragonrider` package tree, which currently contain only the `sorceresschronicle/` subfolder. Look here for SorceressChronicle store tests (`EventRepository`, `PropertyStore`, `RelicVault`, connection, constants, mapper, query builder). See `dragonrider/AGENTS.md` for details.

## Gotchas

- Test code is nested two levels down: `org/dragonrider/sorceresschronicle/`. Put new test classes in the package that matches the class under test.
- The SorceressChronicle test classes are annotated `@Ignore` because the embedded server is marked "KO" in the source, so they do not run as-is.
- The integration tests expect an embedded server on `127.0.0.1:9142` and wait 15000 ms in `@BeforeClass`.
- Two of those tests load `test-dragonrider-features.xml` and `dragonrider.xml` from the classpath, so these resources must exist in test resources.
- `SorceressChronicleTest.java` ends with a commented-out `DragonRider` setup block and is truncated after it.
