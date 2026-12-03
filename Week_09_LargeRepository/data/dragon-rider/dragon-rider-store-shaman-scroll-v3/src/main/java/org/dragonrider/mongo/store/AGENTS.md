# store

Purpose: MongoDB-backed implementations of the ShamanScroll v3 persistence contracts in dragonrider: relic (feature) vault, property store, and event repository. Classes here are thin adapters over `com.mongodb` collections and the `org.dragonrider` store/audit abstractions.

## Important files

- `RelicVaultMongo.java`: extends `AbstractRelicVault`; feature storage. Public methods: `enable(String featId)`, `disable(String featId)`; private `updateStatus(uid, enable)` (throws `IllegalArgumentException` on null/empty id, `FeatureNotFoundException` if missing, then `updateOne` with `$set`). Constants: `FEATURE_IDENTIFIER_CANNOT_BE_NULL_NOR_EMPTY`, `GROUPNAME_CANNOT_BE_NULL_NOR_EMPTY`. Uses `MongoFeatureMapper` and `FeatureDocumentBuilder` from `mongo.mapper`. Default collection: `ShamanScrollConstants.DEFAULT_FEATURE_COLLECTION`.
- `PropertyStoreMongo.java`: extends `AbstractPropertyStore`; property storage. Methods: `existProperty`, `createProperty` (throws `PropertyAlreadyExistException`), `readProperty`, `updateProperty`, `deleteProperty`, `clear`. Uses `MongoPropertyMapper` and `PropertyDocumentBuilder`. Default collection: `DEFAULT_PROPERTY_COLLECTION`. Can import from XML via `importPropertiesFromXmlFile`.
- `EventRepositoryMongo.java`: extends `AbstractEventRepository`; audit events. `saveEvent(Event)` inserts via `MongoEventMapper`. `getEventCollection()` and `createSchema()` create the collection if absent. Query methods (`getFeatureUsageHitCount`, `getFeatureUsageHistory`, `searchFeatureUsageEvents`, `getHostHitCount`, `getUserHitCount`, `getSourceHitCount`, `purgeFeatureUsage`) are currently stubs returning empty results. Default collection: `DEFAULT_EVENT_COLLECTION`.
- `package-info.java`: package Javadoc only.

## Constructors and configuration

All three classes take the same constructor shapes, with no config files or annotations:
- `(MongoClient)`: uses `ShamanScrollConstants.DEFAULT_DBNAME`.
- `(MongoClient, String dbName)`
- `(MongoClient, String dbName, String collectionName)` (RelicVault, PropertyStore)
- `(MongoDatabase)` / `(MongoDatabase, String collectionName)`
- `(MongoCollection<Document>)`
- RelicVault and PropertyStore also have a no-arg constructor; `PropertyStoreMongo` and `RelicVaultMongo` accept an XML file path alongside the collection.

Instantiate in code; nothing here is discovered by annotation or classpath scanning.

## Gotchas

- Constructor behavior differs. `(MongoClient, ...)` calls `getXCollection()`, which creates the collection if missing. `(MongoCollection)` and `(MongoDatabase, ...)` do not create anything. The no-arg constructors leave the collection null until `getXCollection()` is called, and then they throw `IllegalStateException` if no client is set.
- `RelicVaultMongo(MongoDatabase db, MongoClient client)` sets `mongoClient` only after the collection is already resolved, so `createSchema()` is not triggered by that path.
- `EventRepositoryMongo.saveEvent` uses the `eventsCollection` field directly, not `getEventCollection()`, so it throws a `NullPointerException` if the repository was built with the no-arg-style path and no collection was set.
- `EventRepositoryMongo` query methods return empty objects and do not query Mongo. Do not assume audit reporting works.
- `PropertyStoreMongo.MONGO_SET` and `RelicVaultMongo.MONGO_SET` come from the static import of `ShamanScrollConstants`.
- `PropertyStoreMongo.PMAPPER` and `EventRepositoryMongo.EMAPPER` are used for mapping. Mapping is entirely in `org.dragonrider.mongo.mapper`.
- Thread safety is not addressed in these classes. Collection fields are mutable and set in constructors and `createSchema()`.
- The `MongoClient`/`MongoCollection` API is the legacy 3.x driver style; confirm the driver version in the parent POM before upgrading.

## Subfolders

None.
