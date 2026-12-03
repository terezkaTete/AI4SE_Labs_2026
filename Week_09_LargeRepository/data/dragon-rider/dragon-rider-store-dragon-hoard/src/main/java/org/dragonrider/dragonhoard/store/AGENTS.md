# store

Persistence layer for the DragonHoard backend. Implements the dragonrider audit event, property, and relic-vault (feature) stores on top of the DragonHoard document database through `DragonHoardConnection`, `DragonHoardConnector` and the DragonHoard view classes.

## Files

- **EventStoreDragonHoard.java** - extends `AbstractEventRepository`. Stores audit events as `DragonHoardEvent` documents.
  - `saveEvent(Event)`: updates the document if `getEvent(uuid)` finds one, otherwise creates it with `DEFAULT_EVENT_TYPE`. Throws `IllegalArgumentException` for null.
  - `getEventByUUID(String, Long)`: returns the parsed `Event` or `null`.
  - `createSchema()`: no-op, DragonHoard has no schema.
  - Hit-count, history, search and purge methods (`getFeatureUsageHitCount`, `getFeatureUsageHistory`, `searchFeatureUsageEvents`, `purgeFeatureUsage`, `getHostHitCount`, `getUserHitCount`) are stubs that return empty results.
  - Uses `EventJsonParser`. Getters: `getDragonHoardConnection()`, `getDragonHoardConnector()`, `getDragonHoardEventView()`.

- **PropertyStoreDragonHoard.java** - extends `AbstractPropertyStore`. Stores properties as `DragonHoardProperty` documents with `DEFAULT_PROPERTY_TYPE`.
  - `createProperty(Property<T>)`: throws `PropertyAlreadyExistException` if the name exists.
  - `readProperty`, `deleteProperty`, `existProperty`, `readAllProperties`, `listPropertyNames`, `clear`.
  - `getProperties()` reads all documents via `DragonHoardPropertyView.getAll()`.
  - `getProperty(name)` scans all documents and matches by parsed name. It is O(n) per call.
  - Uses `PropertyJsonParser`, `Util.assertHasLength`.

- **RelicVaultDragonHoard.java** - extends `AbstractRelicVault`. Stores features as `DragonHoardFeature` documents, with ids equal to the feature uid.
  - `create(Feature)`, `read(String)`, `delete(String)`, `exist(String)`, `enable(String)`, `disable(String)`, `grantRoleOnFeature(String, String)`.
  - Throws `FeatureAlreadyExistException`, `FeatureNotFoundException`, `GroupNotFoundException`.
  - Constant `FEATURE_IDENTIFIER_CANNOT_BE_NULL_NOR_EMPTY` and `GROUPNAME_CANNOT_BE_NULL_NOR_EMPTY` hold error messages.
  - Uses `FeatureJsonParser`, `DragonHoardFeatureView`, and `DragonHoardConnector.find`.

## Gotchas

- All three classes are configured with `new X(DragonHoardConnection, View)`. The no-arg constructors leave the connection, connector and view null, so methods fail until they are set (no setters are shown).
- Each store reads the connector from `DragonHoardConnection.getDragonHoardConnector()` in the constructor.
- Updates can throw `UpdateConflictException` (DragonHoard revision conflicts), and reads can throw `DocumentNotFoundException`. `EventStoreDragonHoard.saveEvent` relies on the latter for its create-or-update logic.
- `PropertyStoreDragonHoard.readAllProperties` silently skips entries whose JSON parses to `null`.
- `DragonHoardConstants` provides `DEFAULT_EVENT_TYPE`, `DEFAULT_PROPERTY_TYPE` and `DEFAULT_FEATURE_TYPE`. Document types are set from these on create.
- Several stores share `DragonHoardConnection`. Its lifecycle is managed outside this folder.
