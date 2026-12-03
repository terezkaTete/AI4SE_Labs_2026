# phoenixvault

Shared base for the DynamoDB-backed PhoenixVault stores in DRAGONRIDER. It holds the generic `PhoenixVaultClient<T>` table-access base and `PhoenixVaultConstants`, which defines config keys, default table and index names, and attribute names used by the feature and property stores.

## Files

- `PhoenixVaultClient.java`: `public abstract class PhoenixVaultClient<T>`, the base for table access.
  - Abstract methods for subclasses: `createTable()`, `notFoundException(String)`, `get(String)`, `put(T)`, `getAll()`, `loadProperties(Properties)`.
  - Public methods: `getItem(String id)` (checks `id` with `Util.assertHasLength`, throws `notFoundException` when no item exists), `deleteItem(String id)`, `tableExists()`, `deleteTable()`.
  - Protected fields: `phoenixvault` (`DynamoDB`), `table`, `tableName`, `key` (hash key attribute name), `billingMode`, `billingRCU`, `billingWCU`.
  - The `(AmazonDynamoDB, String tableName)` constructor is `@Deprecated`.
- `PhoenixVaultConstants.java`: `public interface` with constants only.
  - `CONFIG_FILE` = `dragonrider-phoenixvault.properties`.
  - Config keys: `CONFIG_PROPERTY_{TABLE_NAME,BILLING,RCU,WCU}` and `CONFIG_FEATURE_{TABLE_NAME,BILLING,RCU,WCU}`, under `dragonrider.store.phoenixvault.{property|feature}.table.*`.
  - `DEFAULT_RCU` and `DEFAULT_WCU` = 5.
  - Default names: `PROPERTY_TABLE_NAME` = `dragonrider-properties`, `FEATURE_TABLE_NAME` = `dragonrider-features`, `FEATURE_GROUP_INDEX` = `dragonrider-feature-groups`.
  - Attribute names: `PROPERTY_NAME` = `name`, `PROPERTY_VALUE` = `currentValue`, `PROPERTY_VALUES` = `fixedValues`, `PROPERTY_DESCRIPTION`, `PROPERTY_TYPE`; and `FEATURE_UID` = `featureUid`, `FEATURE_GROUP` = `groupName`, `FEATURE_ENABLE`, `FEATURE_DESCRIPTION`, `FEATURE_STRATEGY`, `FEATURE_ROLE`, `FEATURE_PROPERTIES`.

## Configuration

`PhoenixVaultClient` loads `dragonrider-phoenixvault.properties` from the classpath with the class loader. If the file is absent, the defaults in each subclass apply. Each subclass's `loadProperties` reads its own keys.

## Gotchas

- `loadProperties` is called from the superclass constructor, before subclass field initializers run. Subclass overrides must not depend on their own initialized fields.
- The constructor loads properties first, then calls `phoenixvault.getTable(tableName)`, so a table name set in `loadProperties` takes effect.
- `tableExists()` re-resolves `table` and returns `false` only on `ResourceNotFoundException`.
- `deleteTable()` calls `table.delete()`, then `waitForDelete()`. It prints `InterruptedException` and does not rethrow it or restore the interrupt flag.
- `loadPropertiesIfExist()` prints `IOException` and continues with whatever was loaded.
- `deleteItem` does not validate `id` or check that the item exists, unlike `getItem`.
- Prefer the properties file over the deprecated table-name constructor.

## Subfolders

- `feature/`: Feature-flag store (`RelicVaultPhoenixVault`, `FeaturePhoenixVaultClient`, `FeaturePhoenixVaultMapper`). Look here for feature persistence, group queries, and permission changes.
- `property/`: Property store (`PropertyStorePhoenixVault`, `PropertyPhoenixVaultClient`, `PropertyPhoenixVaultMapper`). Look here for property persistence and its table configuration.
