# org

This folder is the top of the test-source tree for the `org` package path under `src/test/java`. It contains no Java files; all tests live in the package subfolders below.

## Files

None.

## Subfolders

- `dragonrider/`: Test-source root for the `org.dragonrider` package tree. Look there for the `citadelwatch` JUnit 4 and Spring tests, including `DRAGONRIDERMBeanTest`, and for anything about the CitadelWatch feature or its MBean.

## Gotchas

- Do not add test classes directly in this folder. Put new tests in the subfolder that matches the package, such as `dragonrider/citadelwatch/`.
- Run and debug tests from the package folder that owns them, not from `org/`. This folder has no tests of its own.
- The Spring context for the `citadelwatch` tests, `applicationContext-dragonrider-citadelwatch-test.xml`, is not in this tree. Find it on the test classpath before debugging Spring wiring failures.
- The `citadelwatch` tests depend on project classes (`org.dragonrider.test.AssertDragonRider` and `CITADELWATCH*` types), so the main sources must be on the test classpath.
- Some `citadelwatch` tests change shared feature state and may not reset it between methods. Check test order when a failure depends on it. See `dragonrider/AGENTS.md` for details.
