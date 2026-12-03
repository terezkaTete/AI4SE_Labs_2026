# test

This folder holds the test sources and test resources for the `dragon-rider-strategy-oracle-brew` module. It has no files of its own. Test classes live under `java/`, and configuration and rule files live under `resources/`.

## Subfolders

- `java/`: Root of the Java test-source tree. It leads to the `org.dragonrider` tests, including the OracleBrew strategy tests in `org/dragonrider/oraclebrew/`. Read `java/AGENTS.md`, then `org/AGENTS.md`, `org/dragonrider/AGENTS.md`, and `org/dragonrider/oraclebrew/AGENTS.md` for the test classes.
- `resources/`: Test XML configs for the `dragon-rider` feature (`uid="f1"`), a sample `.drl` rule file, and `META-INF/` with the KIE descriptor. Look here when a test needs rules, a feature config, or a KIE kbase/ksession. See `resources/AGENTS.md`.

## Gotchas

- Tests need the module's DRL and XML resources on the test classpath. A missing resource usually fails at startup, not in an assertion.
- The XML-based tests assume feature `f1` is defined in `dragonrider-drl.xml` or `dragonrider-kbase.xml`. Changing that definition breaks them.
- `DragonRiderOracleBrewKBaseXml.testOracleBrewStrategyFromkBaseName()` loads the strategy from XML, not from a KBase name. Don't infer behavior from the method name.
- The `flipstrategy` class in the XML files is `org.dragon-rider.oracle-brew.DragonRiderOracleBrewToggleDoctrine`. Hyphens are not legal in Java package names, so confirm it resolves at runtime.
- The `xsi:schemaLocation` in the XML files is relative (`../../main/resources/...`). It resolves only when the files are read from `src/test/resources`.
- Some Javadoc comments are truncated, so don't rely on them for behavior.
- Each test creates its own `DragonRider` instance, so no state is shared between tests.
- Keep the `#%L`/`#L%` license headers in the XML files intact. The build tooling relies on them.
