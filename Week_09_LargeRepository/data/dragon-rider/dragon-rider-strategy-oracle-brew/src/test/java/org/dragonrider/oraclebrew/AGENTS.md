# oraclebrew

JUnit 4 tests that check the OracleBrew strategy loads and evaluates correctly in DragonRider. Each test creates a `DragonRider` instance, either programmatically with a `Feature` or from an XML config, and asserts that feature `f1` exists and `check("f1")` returns true.

## Files
- `DragonRiderOracleBrewDRLFilesProgrammatic.java`: `testOracleBrewStrategyFromDRLFiles()`. Builds `Feature("f1", true)` with `setToggleDoctrine(new DragonRiderOracleBrewToggleDoctrine(Util.set("dragonriderOracleBrewSample.drl")))`, then calls `createFeature`, `exist`, and `check`. Uses `org.dragonrider.utils.Util.set`.
- `DragonRiderOracleBrewDRLFilesXml.java`: `testOracleBrewStrategyDRLFiles()`. Creates `new DragonRider("dragonrider-drl.xml")` and asserts `exist("f1")` and `check("f1")`. Feature `f1` is expected to come from the XML, with no code-side feature creation.
- `DragonRiderOracleBrewKBaseProgrammatic.java`: `testOracleBrewStrategyFromkBaseName()`. Uses `new DragonRiderOracleBrewToggleDoctrine("dragonriderOracleBrewStrategy")` (a KBase name string) on a programmatically created `Feature("f1", true)`.
- `DragonRiderOracleBrewKBaseXml.java`: `testOracleBrewStrategyFromkBaseName()`. Creates `new DragonRider("dragonrider-kbase.xml")` and asserts `exist("f1")` and `check("f1")`. Despite its method name, it loads from XML, not a KBase name.

## Classes and resources used but not in this folder
- `org.dragonrider.DragonRider`: entry point. Methods used: constructors `DragonRider()` and `DragonRider(String xmlConfig)`, `createFeature(Feature)`, `exist(String)`, `check(String)`.
- `org.dragonrider.core.Feature`: constructor `Feature(String name, boolean)`, `setToggleDoctrine(...)`.
- `DragonRiderOracleBrewToggleDoctrine`: not defined in these files. It is used with a `Set` of DRL file names and with a single KBase name `String`. Look in the main sources of the same module.
- Config resources the tests depend on: `dragonrider-drl.xml`, `dragonrider-kbase.xml`, `dragonriderOracleBrewSample.drl`, and the KBase named `dragonriderOracleBrewStrategy`. Their locations are not shown here.

## Gotchas
- These are integration-style tests, not unit tests. Each one needs the module's rule/DRL and XML resources on the classpath. A missing resource is likely to fail at startup, not in an assertion.
- The two XML tests assume `f1` is defined in their XML file. If that definition changes, both fail.
- The programmatic tests call `createFeature` before `check`. Only the XML tests skip this step.
- Each test creates its own `DragonRider` instance. No state is shared between tests in this folder.
- Several Javadoc comments are truncated ("Externalize the flipping strategy into"). Don't rely on them for behavior.
