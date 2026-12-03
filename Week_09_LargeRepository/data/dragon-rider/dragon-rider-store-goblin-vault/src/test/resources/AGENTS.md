# resources

Test resources for the `dragon-rider-store-goblin-vault` module. This folder holds a DragonRider feature/property configuration fixture and a Goblin Vault site configuration fixture used by tests.

## Files

- `dragon-rider.xml`: DragonRider configuration fixture (namespace `http://www.dragon-rider.org/schema/dragon-rider`, validated against `../../main/resources/dragon-rider-1.4.0.xsd`). Declares:
  - `<features>` with standalone features `AwesomeFeature` and `first`, plus `feature-group`s `GRP0` (feature `second`, disabled) and `GRP1` (features `forth`, `third`).
  - `first` has `<custom-properties>` with typed properties (`type` such as `org.dragon-rider.property.PropertyInt`, `double`, `boolean`, `org.dragon-rider.property.PropertyLogLevel`), untyped string/list values (e.g. `ppListInt` = `12,13,14`), and `<fixedValues>` lists on `digitValue` and `regionIdentifier`.
  - `forth` uses `<flipstrategy class="org.dragon-rider.strategy.el.ExpressionFlipStrategy">` with param `expression` = `third | second`.
  - Each feature has `<security><role name=.../>` entries (`USER`, `ADMINISTRATOR`, `BETA-TESTER`).
  - Top-level `<properties>` (`a` through `g`) mirror the same value types.
- `goblin-vault-site.xml`: Hadoop-style `<configuration>` file with `<name>`/`<value>` pairs read by the Goblin Vault module:
  - `goblin-vault.cluster.distributed` = `false`
  - `goblin-vault.zookeeper.quorum` = `192.168.80.166`
  - `goblin-vault.zookeeper.property.clientPort` = `2181`

## Gotchas

- Both files are fixtures; their values are test data, not defaults. Do not change them to match production settings without updating the tests that read them.
- `dragon-rider.xml` references the XSD by a relative path (`../../main/resources/dragon-rider-1.4.0.xsd`). Moving the file or the schema breaks schema validation.
- The `dragon-rider.xml` fixture intentionally contains repeated `fixedValues` entries (`EAST` appears three times in `a` and `regionIdentifier`) and a `feature` referenced by a flip expression that is defined in another group. Do not "clean up" these duplicates.
- The `zookeeper.quorum` address is a fixed IP. Tests needing a live ZooKeeper must override it.
- Property types are given as fully qualified class names in `type` attributes; a missing `type` means an untyped string value.

## Subfolders

None.
