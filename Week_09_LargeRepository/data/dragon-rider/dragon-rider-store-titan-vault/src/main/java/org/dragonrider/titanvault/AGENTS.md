# titanvault

Connection and configuration entry point for the TitanVault (Couchbase) backend. It holds the cluster settings, bucket names, credentials, and default ports and names. Persistence and document mapping live in the subfolders.

## Files

- **TitanVaultConnection.java**: Wrapper that owns the Couchbase `Cluster` and bucket references. It is configured through a fluent API and started with `initCluster()`.
  - Constructors: `TitanVaultConnection()` and `TitanVaultConnection(String name)`, where `name` is stored as the connection string.
  - Fluent setters, each returning `this`: `nodes(Set<String>)`, `addNode(String)`, `titanvaultEnvironment(CouchbaseEnvironment)`, `featureBucketName`, `propertyBucketName`, `auditBucketName`, `featureBucketPassword`, `propertyBucketPassword`, `auditBucketPassword`, `auditView(String)`.
  - `initCluster()`: creates the `CouchbaseCluster` only when `titanvaultCluster` is null. With a connection string, it logs "Initializing connectivity from ConnectionString..." and uses the environment if one is set. The rest of the method is truncated in the source, so the node-based path and bucket opening are not documented here.
  - Uses `org.dragonrider.utils.Util`, SLF4J `Logger`, and the Couchbase SDK (`Bucket`, `Cluster`, `CouchbaseCluster`, `CouchbaseEnvironment`).
- **TitanVaultConstants.java**: Static constants only, with a private constructor.
  - Ports: `WEB_ADMIN` 8091, `WEB_API` 8092, `BUCKET_INTERNAL` 11209, `BUCKET_EXTERNAL` 11210, `BUCKET_EXTERNAL_SSL` 11207, `SSL_PROXY` 11214. These are not referenced in the visible part of `TitanVaultConnection`.
  - `DEFAULT_FEATURE_BUCKETNAME` = `"dragonriderFeatures"`, `DEFAULT_PROPERTY_BUCKETNAME` = `"dragonriderProperties"`, `DEFAULT_AUDIT_BUCKETNAME` = `"dragonriderAudit"`.
  - `DEFAULT_AUDIT_VIEWTNAME` = `Event.class.getCanonicalName()` (`org.dragonrider.audit.Event`).

## Defaults in TitanVaultConnection

- All three bucket passwords default to `""`. `userName` and `password` default to `null`.
- Bucket names default to the constants above. The audit view name defaults to `DEFAULT_AUDIT_VIEWTNAME`.
- `clusterNodes` starts as an empty `HashSet`. `nodes(...)` replaces it with the caller's set without copying, and `addNode` adds to it.

## Subfolders

- `store/`: Couchbase-backed property and relic stores, plus a View query helper. Look here for read/write behavior and the classes that take a connection.
- `mapper/`: Converts `Feature` and `Property` to and from `JsonDocument`. Look here for the document shape, the `_class` marker, and document keys.

## Gotchas

- `initCluster()` checks `titanvaultCluster == null` without synchronization. The visible code does not guard concurrent first calls.
- Settings are plain fields with no locking. Set them before calling `initCluster()`.
- `nodes()` keeps a reference to the caller's `Set`, so later changes to that set also change the connection's nodes.
- Javadoc in both classes contains copy-pasted labels, such as "sorceresschronicle parameter" for the ports and "Name of the Bucket" on password and view fields. Do not rely on them for meaning.
