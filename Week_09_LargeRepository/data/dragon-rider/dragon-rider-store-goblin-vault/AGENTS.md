# dragon-rider-store-goblin-vault

Maven module (`org.dragon-rider:dragon-rider-store-goblin-vault`, jar) that stores dragon-rider features and properties in HBase through the GOBLINVAULT store. This folder holds the build descriptor (`pom.xml`), the table layout notes (`README.MD`), and the source tree (`src/`).

## Files

- `pom.xml`: Module descriptor. Parent `org.dragon-rider:dragon-rider-parent:1.8.3`. Property `goblin-vault.version` (1.3.1) sets the `org.apache.hbase:hbase-client` version, which excludes `jdk.tools:jdk.tools`. Compile dependencies: `dragon-rider-core` (logger) and `dragon-rider-utils-json`. Test-scope dependencies: `dragon-rider-test`, `junit`, `jcl-over-slf4j`, `logback-classic`. Compiler source and target are 1.8.
- `README.MD`: Transcript of HBase shell sessions showing the table layout. Not read by the build. Sample values are examples, not canonical data.

## Data model (from README.MD)

- `dragon-rider_features`: row key is the feature UID (e.g. `first`).
  - Family `f`: `f:UID`, `f:DESCRIPTION`, `f:ENABLE` (raw byte `\xFF`, not text), `f:GROUPNAME`, `f:ROLES` (JSON array, e.g. `["USER"]`), `f:STRATEGY`.
  - Family `p`: one column per property name (e.g. `p:myLogLevel`). Each value is a JSON object with `name`, `description`, `type`, `value`, `fixedValues`.
- `dragon-rider_properties`: row key is the property UID (e.g. `a`).
  - Family `p` (single family, `VERSIONS => '1'`, `TTL => 'FOREVER'`): `p:UID`, `p:CLAZZ`, `p:DESCRIPTION`, `p:FIXEDVALUES` (JSON array), `p:VALUE`.
- The JSON `type` field holds a class name under `org.dragon-rider.property`, e.g. `PropertyInt`, `PropertyBoolean`, `PropertyDouble`, `PropertyLogLevel`, `EstateScroll`.

## Subfolders

- `src/`: Source root. `src/main/` holds production code in package `org.dragonrider` (including `goblinvault/GoblinVaultConnection` and `GoblinVaultConstants`) and `src/main/resources/dragon-rider-1.4.0.xsd`. `src/test/` holds tests and fixtures. Start with `src/AGENTS.md`.

## Gotchas

- The build targets Java 1.8.
- `goblin-vault.version` changes only the hbase-client version. The module does not override the parent's other settings.
- GOBLINVAULT tests are `@Ignore`d, so `mvn test` skips them. Running them needs a live instance at host `goblinvault`, port `2181` (see `src/AGENTS.md`).
- Read `f:ENABLE` as bytes. The README shows it as `\xFF`, not as a string.
- The `type` values in the JSON use the package name `org.dragon-rider.property`, which contains a hyphen. Match it exactly as stored.
