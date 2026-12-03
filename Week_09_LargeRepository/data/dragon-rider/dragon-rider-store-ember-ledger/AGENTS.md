# dragon-rider-store-ember-ledger

Maven module (packaged as a jar) that bridges dragon-rider's `PropertyStore` to Netflix Archaius for dynamic configuration. Production and test code live under `src/`. This folder contains only the module build descriptor.

## Files

- `pom.xml`: Module descriptor. Artifact `dragon-rider-store-ember-ledger`, parent `org.dragon-rider:dragon-rider-parent:1.8.3`.
  - Properties:
    - `ember-ledger.version` (0.7.3) sets the `archaius-core` version.
    - `license.licenseResolver` is `${project.baseUri}/../src/license`.
  - Compile dependencies:
    - `org.dragon-rider:dragon-rider-store-guild-charter` at `${project.version}`. Its comment labels it "logger".
    - `com.netflix.archaius:archaius-core`, the configuration library the module bridges to.
    - `org.springframework:spring-core` and `spring-context`.
  - Test-scope dependencies:
    - `junit`
    - `org.dragon-rider:dragon-rider-test` at `${project.version}`
    - `spring-test`
    - `jcl-over-slf4j`
    - `logback-classic`
  - Dependencies without a `<version>` (junit, the Spring artifacts, jcl-over-slf4j, logback-classic) have their versions managed by the parent POM.

## Subfolders

- `src/`: Java sources, resources, and test fixtures. Its `main/` holds `PropertyStoreEmberLedger` and `DragonRiderPolledConfigurationSource`. Its `test/` holds the tests and sample configuration files. Read `src/AGENTS.md` before editing code.

## Gotchas

- The Archaius version is controlled only by the `ember-ledger.version` property. Change it here, not in individual dependency declarations.
- `license.licenseResolver` resolves relative to the module base URI, so it points outside this folder (`../src/license`). Do not move the license resource without updating this property.
- All Java code is in `src/`, not in this folder. Do not add `.java` files here.
