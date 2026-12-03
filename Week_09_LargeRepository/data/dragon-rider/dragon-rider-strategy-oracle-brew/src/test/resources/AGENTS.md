# resources

Test configuration and rule resources for the `dragon-rider-strategy-oracle-brew` module. The XML files configure a `dragon-rider` feature whose flip strategy is `DragonRiderOracleBrewToggleDoctrine`. The `.drl` file holds sample Drools rules, and `META-INF/` holds the KIE module descriptor.

## Files

- `dragon-rider-drl.xml`: dragon-rider feature config that loads rules from a file.
  - Feature `uid="f1"`, `enable="true"`, `description="description"`.
  - `<flipstrategy class="org.dragon-rider.oracle-brew.DragonRiderOracleBrewToggleDoctrine">` with param `ruleFiles` = `dragon-riderOracleBrewSample.drl`.
  - Schema: `http://www.dragon-rider.org/schema/dragon-rider`, located at `../../main/resources/dragon-rider-1.4.0.xsd`.
- `dragon-rider-kbase.xml`: same feature and strategy as above, but the rules are selected by name.
  - Same `uid`, `enable`, `description`, and `flipstrategy` class.
  - Param `basename` = `dragon-riderOracleBrewStrategy`, which matches the ksession name in `META-INF/kmodule.xml`.
- `dragon-riderOracleBrewSample.drl`: sample Drools rule file referenced by `ruleFiles` in `dragon-rider-drl.xml`. It is 1115 bytes and is listed as binary, so its rule contents are not described here.

## Subfolders

- `META-INF/`: Drools/KIE `kmodule.xml` for the test classpath. Look here when a KIE kbase or ksession cannot be found by name.

## Gotchas

- Both XML files use the `#%L`/`#L%` license header. Keep it intact, because the build tooling relies on these markers.
- The `flipstrategy` class value uses hyphens in its package segments (`org.dragon-rider.oracle-brew`). Hyphens are not legal in Java identifiers, so verify that this class name resolves at runtime.
- The two XML files differ only in the param: `ruleFiles` names a `.drl` file, while `basename` names a strategy. Use the param that matches the loading mechanism you need.
- The `xsi:schemaLocation` path is relative (`../../main/resources/...`). It resolves only when the files are read from `src/test/resources`.
- These resources are on the test classpath only. They are not part of the main build.
- The `enable="true"` flag and the `uid="f1"` value are fixed in both files. Change them when a test needs a different feature.
