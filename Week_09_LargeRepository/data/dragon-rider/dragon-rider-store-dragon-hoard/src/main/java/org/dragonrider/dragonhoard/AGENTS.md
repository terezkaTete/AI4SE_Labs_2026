# dragonhoard

Java package `org.dragonrider.dragonhoard` for connecting to the DragonHoard (CouchDB-compatible) database through the Ektorp library. It holds the connection wrapper, default constants, and the Ektorp repository "view" classes for the event, property and feature document types.

## Files

- `DragonHoardConnection.java`: Builds an Ektorp connection to DragonHoard. Holds `dbName` (default `DEFAULT_DBNAME`), `host`, `port` (default `DEFAULT_DATABASE_PORT`), `userName`, `password`, `enableSsl`, `maxConnections` (100), `connectionTimeout` (0), `url`, `createDatabaseIfNotExists`, and the three type names.
  - Constructors: no-arg, `(String url)`, and the 9-arg `(dbName, host, port, userName, password, enableSsl, maxConnections, connectionTimeout, createDatabaseIfNotExists)`.
  - Fluent setters: `url`, `dbName`, `host`, `port`, `userName`, `password`, `enableSsl`, `featureType`, `propertyType`, `eventType`. Each returns `this`.
  - Uses Ektorp `StdHttpClient`, `StdDragonHoardConnector`, `StdDragonHoardInstance`. Exposes `getDragonHoardConnector()` used by the store classes.
- `DragonHoardConstants.java`: `final` utility class with a private constructor. Defines `DEFAULT_EVENT_TYPE` (`dragonrider_event`), `DEFAULT_FEATURE_TYPE` (`dragonrider_feature`), `DEFAULT_PROPERTY_TYPE` (`dragonrider_property`), `DEFAULT_DBNAME` (`dragonrider`), `SSL_PROTOCOL` (`https`), `PLAINTEXT_PROTOCOL` (`http`), `SSL_PORT` (443), `DEFAULT_DATABASE_PORT` (5984).
- `DragonHoardEventView.java`: `@View(name = "all")` Ektorp repository for `document.DragonHoardEvent`. Map function emits `doc._id` for docs with `type == DEFAULT_EVENT_TYPE`.
- `DragonHoardFeatureView.java`: `@View(name = "all")` repository for `document.DragonHoardFeature`. Map function emits `doc._rev` as key and `doc._id` as value for `type == DEFAULT_FEATURE_TYPE`. A commented-out older map is kept above it.
- `DragonHoardPropertyView.java`: `@View(name = "all")` repository for `document.DragonHoardProperty`. Map function emits `doc._id` for `type == DEFAULT_PROPERTY_TYPE`.

Each view class extends `DragonHoardRepositorySupport<T>` and takes a `DragonHoardConnector` in its constructor.

## Related

- `document/`: the CouchDB document classes these views load.
- `store/`: the persistence implementations that use these connections and views.

## Gotchas

- `DragonHoardConnection` is a mutable builder. Setters return `this`, so call them before creating the connector. Nothing in this folder shows when or how the connector is built.
- The 9-arg constructor sets `host` and `url` differently from the no-arg path. Check whether `url` or `host` is used when building the connector. That logic is not visible in the truncated file.
- Each view's `@View` map function embeds the type constant with string concatenation, so changing a constant changes the design document that is written to the database.
- `DragonHoardFeatureView` keys its "all" view by `_rev`, not `_id`. The commented line above it shows the earlier `null` key. Keep this in mind when querying features.
- The `dragonrider_*` type constants are the discriminators used by the views and by `store/` when it creates documents. Changing them orphans existing data.
- `enableSsl` only controls the protocol choice through `SSL_PROTOCOL` and `PLAINTEXT_PROTOCOL`. The default `SSL_PORT` is not applied automatically in the visible code.

## Subfolders

- `document/`: CouchDB document classes (`DragonHoardEvent`, `DragonHoardFeature`, `DragonHoardProperty`). Look here when changing stored fields or document types.
- `store/`: store implementations (`EventStoreDragonHoard`, `PropertyStoreDragonHoard`, `RelicVaultDragonHoard`). Look here for CRUD logic, error handling and configuration.
