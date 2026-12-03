# dragon-rider-store-titan-vault

Backend store for DRAGONRIDER that persists feature and property data in Couchbase (TitanVault). Only the feature and property stores are implemented. The event repository store is not yet implemented.

## Important files

- `pom.xml`: Maven module `org.dragon-rider:dragon-rider-store-titan-vault` (jar), parent `dragon-rider-parent` 1.8.3. Targets Java 1.8. Depends on `dragon-rider-core`, `dragon-rider-utils-json` (both `${project.version}`), `com.couchbase.client:java-client` 2.5.2 (`titan-vault.client.version`), `jcl-over-slf4j`, and `logback-classic`. Test scope: `dragon-rider-test` and `junit`.
- `README.md`: Usage guide. Covers the dependency, bucket and index setup, and the Spring-style `@Bean` wiring shown below.

## Key classes (named in README.md; sources are under `src/`)

- `TitanVaultConnection`: Builder-style connection settings. Methods: `addNode(String)`, `userName(String)`, `password(String)`, and optional `propertyBucketName(String)`, `featureBucketName(String)`, `propertyBucketPassword(String)`, `featureBucketPassword(String)`.
- `RelicVaultTitanVault(TitanVaultConnection)`: Feature store. Wired into `DragonRider` with `setRelicVault(...)`.
- `PropertyStoreTitanVault(TitanVaultConnection)`: Property store. Wired into `DragonRider` with `setPropertiesStore(...)`.
- `DragonRider` (from `dragon-rider-core`): The host object that receives both stores through setters.

## Setup requirements

- Default buckets: `dragon-riderFeatures` (features) and `dragon-riderProperties` (properties). Both must be Flushable.
- Each bucket needs a primary index:
  ```
  CREATE PRIMARY INDEX `dragon-riderFeatures-index` ON `dragon-riderFeatures` USING GSI;
  CREATE PRIMARY INDEX `dragon-riderProperties-index` ON `dragon-riderProperties` USING GSI;
  ```
- Bucket-name and bucket-password settings are optional. Their lines in the README example are commented out, so the defaults apply unless you uncomment them.

## Subfolders

- `src/`: Source root. Production code is in `src/main/`, tests in `src/test/`. Read `src/AGENTS.md` before navigating into either.

## Gotchas

- The README snippet uses hyphenated identifiers (`dragon-rider`, `dragon-rider.setRelicVault(...)`). These are not valid Java names. Use a name such as `dragonRider` in real code.
- Create the buckets and primary indexes before starting the store. The README lists them as setup steps, and the code shown does not create them.
- The `dragon-rider-test` dependency is test-scoped, so it is not on the runtime classpath.
- Known issues in the main code (unsynchronized `initCluster()`, shared `nodes(...)` set, wrong Javadoc labels) are recorded in `src/AGENTS.md` and its subfolders.
