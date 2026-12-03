# src

Source root of the `dragon-rider-strategy-oracle-brew` module, split into production code (`main/`) and test code (`test/`) in the standard Maven layout. This folder contains no files of its own. Look in the subfolders for any Java class, resource, or test.

## Files

- None directly in this folder.

## Subfolders

- `main/`: Production sources and resources. Read `main/AGENTS.md` for the Java tree under `main/java/org/dragonrider`, which holds the OracleBrew strategy code.
- `test/`: Test sources and test resources. Read `test/AGENTS.md` when you need test classes, XML feature configs, DRL rule files, or the KIE descriptor.

## Gotchas

- Put production code in `main/java/` and test code in `test/java/`. Do not add classes directly under `src`.
- The OracleBrew service is a global static singleton. The first initialization wins, and configuration passed to later constructors or `init` calls is ignored. When debugging configuration, check the first initialization. See `main/AGENTS.md` and `main/java/org/dragonrider/oraclebrew/AGENTS.md`.
- Tests need the module's DRL and XML resources on the test classpath. A missing resource usually fails at startup, not in an assertion.
- The XML tests assume feature `f1` is defined in `dragonrider-drl.xml` or `dragonrider-kbase.xml`. Changing that definition breaks them.
- The `flipstrategy` class in the test XML files is `org.dragon-rider.oracle-brew.DragonRiderOracleBrewToggleDoctrine`. Hyphens are not legal in Java package names, so confirm it resolves at runtime.
- The `xsi:schemaLocation` in the test XML files is relative (`../../main/resources/...`). It resolves only when the files are read from `src/test/resources`.
- Keep the `#%L`/`#L%` license headers in the XML files intact. The build tooling relies on them.
