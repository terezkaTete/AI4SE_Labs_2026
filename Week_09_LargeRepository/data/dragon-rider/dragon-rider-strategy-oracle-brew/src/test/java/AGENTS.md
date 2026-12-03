# java

This folder is the root of the Java test-source tree for the module. It holds no test classes itself; all tests live under the package subfolders, starting with `org/`. Read the subfolder AGENTS.md files for the test classes.

## Files

None directly in this folder.

## Subfolders

- `org/`: Test-source root for the `org` package tree. It contains no test classes directly and leads to `org.dragonrider` tests, including OracleBrew strategy tests in `org/dragonrider/oraclebrew/`. See `org/AGENTS.md`, `org/dragonrider/AGENTS.md`, and `org/dragonrider/oraclebrew/AGENTS.md`.

## Gotchas

- Tests under this tree need the module's DRL and XML resources on the classpath. A missing resource usually fails at startup, not in an assertion.
- The XML-based tests assume `f1` is defined in `dragonrider-drl.xml` or `dragonrider-kbase.xml`. Changing that definition breaks them.
- `DragonRiderOracleBrewKBaseXml.testOracleBrewStrategyFromkBaseName()` loads the strategy from XML, not from a KBase name. Don't infer behavior from the method name.
- Some Javadoc comments are truncated, so don't rely on them for behavior.
- Each test creates its own `DragonRider` instance, so no state is shared between tests.
