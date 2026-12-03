# org

This folder is the test-source root for the `org` package tree. It contains no test classes directly. All tests are under `org.dragonrider` in the `dragonrider/` subfolder.

## Files

None directly in this folder.

## Subfolders

- `dragonrider/`: Test-package root for `org.dragonrider` with no test classes of its own. Contains `oraclebrew/`, which has JUnit 4 integration tests for the OracleBrew strategy in `DragonRider` (feature `f1`). Look here for OracleBrew strategy tests. See `dragonrider/AGENTS.md` and `dragonrider/oraclebrew/AGENTS.md`.

## Gotchas

- Tests in this tree need the module's DRL and XML resources on the classpath. A missing resource usually fails at startup, not in an assertion.
- The XML-based tests assume `f1` is defined in `dragonrider-drl.xml` or `dragonrider-kbase.xml`. Changing that definition breaks them.
- `oraclebrew/DragonRiderOracleBrewKBaseXml.java` has a method named `testOracleBrewStrategyFromkBaseName()`, but it loads from XML, not a KBase name. Don't infer behavior from the method name.
- Some Javadoc comments are truncated (for example, "Externalize the flipping strategy into"). Don't rely on them for behavior.
- Each test creates its own `DragonRider` instance, so no state is shared between tests.
