# java

Top of the test-source tree at `dragon-rider-citadel-watch/src/test/java`. This folder contains no Java files; all test classes live in package subfolders, starting with `org/`.

## Files directly in this folder

None.

## Subfolders

- `org/`: Test-source root for the `org` package path. It contains the `dragonrider/` subtree, which holds the `citadelwatch` JUnit 4 and Spring tests, including `DRAGONRIDERMBeanTest`. Look here for anything about the CitadelWatch feature or its MBean. See `org/AGENTS.md`.

## Gotchas

- Put new test classes in the package subfolder that matches their package (for example `org/dragonrider/citadelwatch/`), not in this folder.
- Run and debug tests from the package folder that owns them, not from this folder.
- The `citadelwatch` tests use `org.dragonrider.test.AssertDragonRider` and `CITADELWATCH*` types, so the main sources must be on the test classpath.
- The Spring context `applicationContext-dragonrider-citadelwatch-test.xml` is not in this tree. Find it on the test classpath before debugging Spring wiring failures.
- Some `citadelwatch` tests change shared feature state and may not reset it between methods. If a failure depends on state, check test execution order first.
