# citadelwatch

JUnit 4 and Spring tests for the `org.dragonrider.citadelwatch` package. The main test exposes the DragonRider feature state over a JMX connector and checks it through the `org.dragonrider:type=DRAGONRIDER` MBean.

## Files

- `DRAGONRIDERMBeanTest.java`: Spring-run JUnit test of the DragonRider MBean over RMI. Runs with `@RunWith(SpringJUnit4ClassRunner.class)` and `@ContextConfiguration("classpath:applicationContext-dragonrider-citadelwatch-test.xml")`, and autowires `DragonRider dragonrider`.
  - `setUp()` starts a `CITADELWATCHConnectorServer` on `ManagementFactory.getPlatformMBeanServer()` using `service:citadelwatch:rmi://`, then connects a `CITADELWATCHConnector` client. `tearDown()` closes both.
  - Tests read the `FeaturesStatus` attribute, and invoke `enableFeature` and `disableFeature` with a `String` parameter.
  - `should_retrieve_changed_features_status` calls `dragonrider.enable("citadelwatchDisabledFeature")` directly before reading the map.
  - `should_get_feature_auth_roles` also exists; the rest of its body is not shown here.
  - Uses `org.dragonrider.test.AssertDragonRider` for `assertThatFeatureIsEnabled` and `assertThatFeatureIsDisabled`.
- `SampleCITADELWATCH.java`: Not a test. Has a `main` method with an empty body. Its only content is commented-out JMX sample code copied from an external tutorial. Nothing in it runs.

## Test features

The expected feature names in these tests are `citadelwatchEnabledFeature`, `citadelwatchDisabledFeature` and `citadelwatchFeatureWithAuth`. Their initial states are asserted in `should_retrieve_features_status`. The context file they depend on is `applicationContext-dragonrider-citadelwatch-test.xml`, which is not in this folder.

## Subfolders

- `client/`: JUnit smoke tests that check the no-argument constructors of the classes in `org.dragonrider.citadelwatch.client`. Look there for client-class tests.

## Gotchas

- `CITADELWATCH*` types (`CITADELWATCHConnector`, `CITADELWATCHServiceURL`, and so on) are imported from `javax.management.remote`, but they are not standard JDK classes. They must come from project code on the classpath.
- `tearDown()` only null-checks the connector client. It calls `citadelwatchConnectionServer.stop()` unconditionally, so a failed `setUp()` before the server is created causes a `NullPointerException` in teardown.
- Tests change shared feature state through `enableFeature`, `disableFeature` and `dragonrider.enable`. No reset is shown in this file, so state may carry between test methods that share the Spring context.
- The MBean is registered on the platform MBeanServer, so the test needs a JVM where `ManagementFactory.getPlatformMBeanServer()` works.
- `should_retrieve_changed_features_status` asserts the map size is `3`. If the feature set changes, this assertion breaks.
