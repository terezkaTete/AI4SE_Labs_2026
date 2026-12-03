# resources

Test resources for the `dragon-rider-citadel-watch` module. These files configure a Spring context and DragonRider feature definitions used by tests in this module.

## Files

- `applicationContext-dragon-rider-citadel-watch-test.xml`: Spring application context for tests.
  - `exporter` (`org.springframework.jmx.export.MBeanExporter`, `lazy-init="false"`): exports beans to JMX. Set `autodetect` to `true`, with `assembler` and `namingStrategy` references.
  - `citadel-watchAttributeSource` (`AnnotationJmxAttributeSource`): reads JMX annotation metadata.
  - `assembler` (`MetadataMBeanInfoAssembler`): builds management interfaces from annotations.
  - `namingStrategy` (`MetadataNamingStrategy`): takes the ObjectName from annotations.
  - `dragon-rider` (`org.dragon-rider.DragonRider`): constructor arg `0` = `test-dragon-rider-citadel-watch.xml`; property `autocreate` = `false`.
  - `<context:component-scan base-package="org.dragon-rider.citadel-watch" />`: scans for components.

- `test-dragon-rider-citadel-watch.xml`: DragonRider `<features>` definitions loaded by the `dragon-rider` bean.
  - `citadel-watchEnabledFeature`: `enable="true"`.
  - `citadel-watchDisabledFeature`: `enable="false"`.
  - `citadel-watchFeatureWithAuth`: `enable="false"`, with `<security>` roles `ROLE_USER` and `ROLE_ADMIN`.

## Gotchas

- The `exporter` bean must stay `lazy-init="false"`, or JMX exporting will not happen.
- `dragon-rider` loads `test-dragon-rider-citadel-watch.xml` by its classpath name. Keep that file on the test classpath and keep the constructor arg in sync with the filename.
- `autocreate` is `false`, so the features in the XML are not created automatically. Check this setting when a feature seems to be missing.
- Feature `uid` values use the `citadel-watch` prefix. Tests that reference them must use the exact strings.
- The `org.dragon-rider` package names contain hyphens in the XML (`org.dragon-rider.DragonRider`, `org.dragon-rider.citadel-watch`). Hyphens are not valid in Java package names, so verify that these values resolve to real classes and packages.
