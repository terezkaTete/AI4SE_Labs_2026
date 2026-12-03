# dragon-rider-citadel-watch

This folder is the Maven module that exposes DRAGONRIDER features as a JMX MBean, so they can be enabled, disabled, and given authentication roles at runtime. The MBean is registered as `org.dragon-rider.citadel-watch:type=DRAGONRIDER`. The source code lives in `src/`.

## Files

- `pom.xml`: Maven coordinates `org.dragon-rider:dragon-rider-citadel-watch` (packaging `jar`), parent `dragon-rider-parent` 1.8.3. Compile dependencies: `dragon-rider-core` and `spring-context`. Test dependencies: `junit`, `dragon-rider-test`, `spring-test`, `jcl-over-slf4j`, `logback-classic`. The `license.licenseResolver` property points to `../src/license`.
- `README.md`: Usage reference. It lists the MBean's exposed API and the two Spring XML setups described below. It does not name the MBean class.

## MBean API (from README.md)

- Attribute `getFeaturesStatus()`: `Map<String, Boolean>` of feature IDs to enabled state (`@ManagedAttribute`).
- Operation `enableFeature(String featureID)`: `void`.
- Operation `disableFeature(String featureID)`: `void`.
- Operation `getFeatureAuthRoles(String featureID)`: `Set<String>`.
- Operation `addAuthRoleToFeature(String authRole, String featureID)`: `Set<String>`. Note the argument order.
- Operation `removeAuthRoleFromFeature(String authRole, String featureID)`: `Set<String>`. Note the argument order.

All operations use `@ManagedOperation` (Spring JMX annotations).

## Registration (from README.md)

- **No MBean exporter yet:** define `exporter` (`org.springframework.jmx.export.MBeanExporter`, `lazy-init="false"`, `autodetect` true) with `assembler` (`MetadataMBeanInfoAssembler`) and `namingStrategy` (`MetadataNamingStrategy`). Both reference an `AnnotationJmxAttributeSource` bean named `citadel-watchAttributeSource`. Then add `<context:component-scan>`.
- **Exporter already defined:** only `<context:component-scan>` is needed.

## Subfolders

- `src/`: Source root with production code under `src/main/` and tests under `src/test/`. Start at `src/AGENTS.md`.

## Gotchas

- The exporter bean must have `lazy-init="false"`, or the MBean is not exported.
- The README's `component-scan` base package is `org.dragon-rider.citadel-watch`, which is not a valid Java package name. `src/AGENTS.md` says the Java code is under `org.dragonrider.citadelwatch`. Verify the package before configuring scanning.
- The README's `ObjectName` uses `org.dragon-rider.citadel-watch`, which is set by the annotations and not by the package name.
- Operations that change roles use `(authRole, featureID)` argument order, while `getFeatureAuthRoles` takes only `featureID`.
