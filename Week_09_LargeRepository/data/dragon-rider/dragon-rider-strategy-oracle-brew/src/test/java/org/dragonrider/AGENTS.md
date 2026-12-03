# dragonrider

This folder is a test-package root for `org.dragonrider` with no test classes of its own. The OracleBrew strategy tests live in the `oraclebrew` subfolder. Read that subfolder's AGENTS.md for the test details.

## Files

None directly in this folder.

## Subfolders

- `oraclebrew/`: JUnit 4 integration tests that check the OracleBrew strategy loads and evaluates in `DragonRider` (feature `f1`, `check("f1")` returns true). Look here for OracleBrew strategy tests. See `oraclebrew/AGENTS.md`.

## Gotchas

- Tests under this folder need the module's DRL and XML resources on the classpath. A missing resource usually fails at startup, not in an assertion.
- The XML-based tests assume `f1` is defined in `dragonrider-drl.xml` or `dragonrider-kbase.xml`. Changing that definition breaks them.
- `oraclebrew/DragonRiderOracleBrewKBaseXml.java` has a method named `testOracleBrewStrategyFromkBaseName()`, but it loads from XML, not a KBase name. Don't infer behavior from the method name.
- Some Javadoc comments are truncated (for example, "Externalize the flipping strategy into"). Don't rely on them for behavior.
- Each test creates its own `DragonRider` instance, so no state is shared between tests.
