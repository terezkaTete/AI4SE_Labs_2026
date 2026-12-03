# property

Amazon DynamoDB-backed property store for DRAGONRIDER. It persists `Property<?>` objects in a DynamoDB table keyed by property name, and it can create that table itself from `dragonrider-phoenixvault.properties`.

## Files

- **PropertyStorePhoenixVault.java**: `public class`, extends `AbstractPropertyStore`. The public entry point.
  - Constructors:
    - `PropertyStorePhoenixVault()` uses `AmazonDynamoDBClientBuilder.defaultClient()` and `PROPERTY_TABLE_NAME`.
    - `PropertyStorePhoenixVault(AmazonDynamoDB)` uses the given client and the default table name.
    - `(String tableName)` and `(AmazonDynamoDB, String tableName)` are `@Deprecated`. Both call `initStore(...)`.
  - `existProperty(String)` calls `getClient().getItem(name)` and returns `false` when `PropertyNotFoundException` is thrown.
  - Holds the internal `PropertyPhoenixVaultClient phoenixvaultClient` field.
- **PropertyPhoenixVaultClient.java**: package-private `class`, extends `PhoenixVaultClient<Property<?>>`. All DynamoDB access goes through it.
  - `put(Property<?>)` writes `PROPERTY_MAPPER.toStore(...)` with `table.putItem`.
  - `get(String)` reads the item and maps it with `fromStore`.
  - `getAll()` scans all attributes into a `Map` keyed by `PROPERTY_NAME`.
  - `getAllNames()` scans only the key attribute and returns a `Set<String>`.
  - `updateProperty(String propName, String newValue)` updates only `PROPERTY_VALUE`.
  - `notFoundException(String)` returns `PropertyNotFoundException`.
  - `loadProperties(Properties)` reads these keys, with defaults in parentheses:
    - `CONFIG_PROPERTY_TABLE_NAME` (`PROPERTY_TABLE_NAME`)
    - `CONFIG_PROPERTY_BILLING` (`PROVISIONED`), parsed with `BillingMode.valueOf`
    - `CONFIG_PROPERTY_RCU` (`DEFAULT_RCU`)
    - `CONFIG_PROPERTY_WCU` (`DEFAULT_WCU`)
  - `createTable()` builds a `CreateTableRequest` with hash key `PROPERTY_NAME` of type `S`. Provisioned throughput is set only when billing is `PROVISIONED`. It then calls `phoenixvault.createTable(request)` and `waitForActive()`. Failures are wrapped in `IllegalStateException`.
  - Deprecated constructor `(AmazonDynamoDB, String tableName)` sets `key = PROPERTY_NAME`.
- **PropertyPhoenixVaultMapper.java**: `public class`, implements `PropertyMapper<Item>`.
  - `toStore(Property<?>)` writes `PROPERTY_NAME`, `PROPERTY_VALUE` (via `asString()`), and `PROPERTY_TYPE`. It writes `PROPERTY_DESCRIPTION` only when non-empty, and `PROPERTY_VALUES` as a string set only when fixed values exist.
  - `fromStore(Item)` rebuilds the object with `PropertyFactory.createProperty(...)`. A missing fixed-values set becomes an empty `HashSet`.

## Configuration

Set these in `dragonrider-phoenixvault.properties` (from the `PropertyStorePhoenixVault` Javadoc):

- `dragonrider.store.phoenixvault.property.table.name={string}`
- `dragonrider.store.phoenixvault.property.table.billing=[PROVISIONED|PAY_PER_REQUEST]`
- `dragonrider.store.phoenixvault.property.table.billing.rcu={int}`
- `dragonrider.store.phoenixvault.property.table.billing.wcu={int}`

## Gotchas

- The table-name constructors are deprecated. Use the properties file instead.
- A manually created table must keep the attribute names (`name`, `value`, `type`, and so on), with `name` as the HASH key of type `S`. The table name, billing mode, and throughput can differ.
- `CONFIG_PROPERTY_BILLING` must exactly match a `BillingMode` enum name, or `valueOf` throws.
- RCU and WCU are only applied when billing is `PROVISIONED`.
- `updateProperty` changes only the value. Type, description, and fixed values are not updated.
- Dependencies: `PhoenixVaultClient` and `PhoenixVaultConstants` (`org.dragonrider.phoenixvault`), `AbstractPropertyStore`, `PropertyMapper`, `PropertyFactory`, `Property`, and the `PropertyNotFoundException` and `PropertyAlreadyExistException` exceptions.

## Subfolders

None.
