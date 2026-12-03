# feature

Feature-flag storage for the DynamoDB-backed PhoenixVault store. It maps `org.dragonrider.core.Feature` objects to and from DynamoDB `Item`s and exposes the store as a `RelicVault`. Table name, billing, and index settings come from `dragonrider-phoenixvault.properties`.

## Files

- `RelicVaultPhoenixVault.java`: public entry point, `extends AbstractRelicVault`.
  - Constructors:
    - `RelicVaultPhoenixVault()` uses `AmazonDynamoDBClientBuilder.defaultClient()` and `FEATURE_TABLE_NAME`.
    - `RelicVaultPhoenixVault(AmazonDynamoDB)` uses a custom client and the default table name.
    - `(String tableName)` and `(AmazonDynamoDB, String)` are `@Deprecated`.
  - Constructors call `initStore(client, tableName)`. Its logger is a slf4j `LOGGER`.
  - Properties: `dragonrider.store.phoenixvault.feature.table.name`, `.table.billing` (`PROVISIONED` or `PAY_PER_REQUEST`), `.table.billing.rcu`, `.table.billing.wcu`.
- `FeaturePhoenixVaultClient.java`: package-private DynamoDB data access, `extends PhoenixVaultClient<Feature>`.
  - Overrides `put`, `get`, `getAll`, and `notFoundException` (returns `FeatureNotFoundException`).
  - Group operations: `getAllGroups()`, `getFeaturesByGroup(group)`, and `getItemsByGroup(group)` query the GSI `FEATURE_GROUP_INDEX`.
  - Mutations: `updateFeatureAvailability(uid, enable)`, `updateFeatureAvailabilityInGroup(group, enable)`, `addFeaturePermission(uid, role)`, `removeFeaturePermission(uid, role)`.
  - The `key` field is set to `FEATURE_UID` in the constructor.
  - Uses `FEATURE_MAPPER` (a `FeaturePhoenixVaultMapper`) for all conversions.
- `FeaturePhoenixVaultMapper.java`: `implements FeatureMapper<Item>`.
  - `toStore(Feature)` writes `FEATURE_UID` and `FEATURE_ENABLE`. It also writes description, group, strategy JSON, roles, and custom properties, each only when present.
  - `fromStore(Item)` reads them back. Missing roles become an empty `HashSet`.
- Constants come from `org.dragonrider.phoenixvault.PhoenixVaultConstants` (`FEATURE_UID`, `FEATURE_ENABLE`, `FEATURE_ROLE`, `FEATURE_GROUP`, `FEATURE_GROUP_INDEX`, `FEATURE_STRATEGY`, `FEATURE_PROPERTIES`, `FEATURE_DESCRIPTION`, `FEATURE_TABLE_NAME`).
- Collaborators: `org.dragonrider.core.Feature`, `org.dragonrider.exception.{FeatureNotFoundException, GroupNotFoundException}`, `org.dragonrider.utils.json.{FeatureJsonParser, PropertyJsonParser}`, `org.dragonrider.utils.JsonUtils`.

## Gotchas

- **Table schema:** Attribute names must match the `PhoenixVaultConstants` values. The Javadoc example uses hash key `featureUid` and GSI hash key `groupName`. Billing and index throughput may differ, but names may not.
- **Deprecated table name:** The `String` table-name constructors are deprecated. Prefer the properties file.
- **Group lookup:** `getItemsByGroup` throws `GroupNotFoundException` when the index query returns nothing. `getAllGroups()` instead returns an empty set.
- **Empty strings:** `toStore` calls `permissions.remove("")` on the Feature's own set, mutating it, because DynamoDB rejects empty strings in string sets. Blank description and group are not stored.
- **Permission changes:** `addFeaturePermission` and `removeFeaturePermission` read the item, modify the set in Java, then write it back. There is no conditional write or locking, so concurrent changes to the same feature can overwrite each other.
- **Full scans:** `getAll()` and `getAllGroups()` scan the whole table.
- **Group updates:** `updateFeatureAvailabilityInGroup` issues one `updateItem` per matching feature, not a batch.
- **Custom properties:** When `props` is null on read, `customProperties` is left unset on the Feature.
