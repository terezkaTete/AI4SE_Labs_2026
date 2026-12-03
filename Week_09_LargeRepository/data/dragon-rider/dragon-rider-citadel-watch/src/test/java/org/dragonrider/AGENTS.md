# dragonrider

This folder is the test-source root for the `org.dragonrider` package tree under `src/test/java`. It has no Java files of its own; the tests are in subfolders, one per package.

## Files

None.

## Subfolders

- `citadelwatch/`: JUnit 4 and Spring tests for `org.dragonrider.citadelwatch`, including the `DRAGONRIDERMBeanTest` JMX/RMI test. Look there for anything about the CitadelWatch feature state or its MBean.

## Gotchas

- This folder has no test classes or config of its own. Run and debug tests from the subfolder that owns the package.
- The Spring context that `citadelwatch` tests load, `applicationContext-dragonrider-citadelwatch-test.xml`, is not in this folder or in `citadelwatch/`. Find it on the test classpath before debugging Spring wiring failures.
- `citadelwatch` tests use `org.dragonrider.test.AssertDragonRider` and `CITADELWATCH*` types from `javax.management.remote`. Those come from project code, so this test tree needs the main sources on the classpath.
- Test methods in `citadelwatch` change shared feature state and may not reset it between methods. Keep this in mind when test order matters.
