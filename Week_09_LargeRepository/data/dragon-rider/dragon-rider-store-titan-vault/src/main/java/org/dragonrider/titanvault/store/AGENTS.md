# store

Persistence layer for the TitanVault backend: Couchbase-backed implementations of the DragonRider property and relic (feature) stores, plus a View-query helper. Classes here are plain Java objects that must be wired with a `TitanVaultConnection`.

## Important files

- `PropertyStoreTitanVault.java`: extends `AbstractPropertyStore`. Implements `existProperty`, `createProperty`, `readProperty`, `deleteProperty`, `readAllProperties`, `listPropertyNames`, `clear`. Uses `PropertyTitanVaultMapper` (`toStore`/`fromStore`) and `PropertyJsonParser.parseProperty`.
- `RelicVaultTitanVault.java`: extends `AbstractRelicVault`. Implements `exist`, `enable`, `disable`, `create`, `delete`, `read`, `readAll`, `update`, `grantRoleOnFeature`, `removeRoleFromFeature`, `enableGroup`, `disableGroup`, `existGroup`. Uses `FeatureTitanVaultMapper` and `FeatureJsonParser.parseFeature`.
- `EventRepositoryTitanVault.java`: `queryView(Bucket, design, view)` runs a Couchbase `ViewQuery` and prints each row's id and value to stdout. Does not depend on the connection.
- Note: the `RelicVaultTitanVault` file is truncated in the source provided; remaining methods are not documented here.

## Wiring and configuration

- Both stores have a no-arg constructor and a constructor taking `TitanVaultConnection conn`. `PropertyStoreTitanVault` also has `getTitanVaultConnection()` and `setTitanVaultConnection(...)`.
- Buckets are obtained lazily from the connection: `getPropertiesBucket()` (properties store) and the feature bucket on the relic store. The connection must be set before the first call, or `Util.assertNotNull` fails.
- Bucket names come from `getDragonRiderPropertyBucketName()` and `getDragonRiderFeatureBucketName()` and are used in N1QL `SELECT * FROM <bucket>` queries in `readAll`/`readAllProperties`.

## Gotchas

- `createSchema()` throws `UnsupportedOperationException`; buckets must already exist in Couchbase.
- `PropertyStoreTitanVault.clear()` calls `bucketManager().flush()`, which deletes all documents in the bucket.
- `createProperty` rejects values not in `getFixedValues()` (when that list is non-empty) with `IllegalArgumentException`.
- `create`/`createProperty` fail if the key already exists; `update` fails if it does not.
- Cached bucket references: the bucket is stored in a field after first access and is not re-fetched.
- Enable/disable and group operations are read-modify-write with no locking; concurrent updates can overwrite each other.
- `EventRepositoryTitanVault.queryView` writes to `System.out` rather than a logger.
- Source headers are inconsistent: `PropertyStoreTitanVault` and `RelicVaultTitanVault` carry `dragonrider-store-springcouchbase` in their license headers, while `EventRepositoryTitanVault` says `dragonrider-store-titanvault`. Typos such as "Couchebase" and "thourhg" appear in comments.

## Subfolders

None.
