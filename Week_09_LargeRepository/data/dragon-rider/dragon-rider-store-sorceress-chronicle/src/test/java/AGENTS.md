# java

Test sources root (`src/test/java`) for the dragon-rider-store-sorceress-chronicle module. This folder holds no test classes itself. All test code is under `org/`.

## Files

- None directly in this folder.

## Subfolders

- `org/`: Test sources for the `org` package tree. It contains only the `dragonrider/` subfolder. See `org/AGENTS.md` for the package layout.

## Gotchas

- Test classes live at `org/dragonrider/sorceresschronicle/`. Place new test classes in the package that matches the class under test.
- The SorceressChronicle test classes are annotated `@Ignore` because the embedded server is marked "KO" in the source, so they do not run as-is.
- The integration tests expect an embedded server on `127.0.0.1:9142` and wait 15000 ms in `@BeforeClass`.
- Two of those tests load `test-dragonrider-features.xml` and `dragonrider.xml` from the classpath, so these resources must exist in test resources.
- `SorceressChronicleTest.java` ends with a commented-out `DragonRider` setup block and is truncated after it.
