# mongo

This folder is the MongoDB backend package for `dragonrider-store-shamanscroll-v3`. It holds the shared constants for database names, collection names, and document field names, which the `mapper` and `store` subfolders use.

## Files
- `ShamanScrollConstants.java`: constants holder. It is a `public class` with a private no-arg constructor, so it cannot be instantiated. Reference values as `ShamanScrollConstants.NAME`.
  - Database and collections: `DEFAULT_DBNAME` (`"dragonrider"`), `DEFAULT_FEATURE_COLLECTION` (`"dragonrider_feature"`), `DEFAULT_PROPERTY_COLLECTION` (`"dragonrider_property"`), `DEFAULT_EVENT_COLLECTION` (`"dragonrider_event"`).
  - Feature document keys: `FEATURE_UUID` (`"_id"`), `FEATURE_ENABLE`, `FEATURE_DESCRIPTION`, `FEATURE_STRATEGY`, `FEATURE_EXPRESSION`, `FEATURE_GROUPNAME` (`"groupname"`), `FEATURE_CUSTOMPROPERTIES` (`"customProperties"`), `FEATURE_ROLES`.
  - Property document keys: `PROPERTY_NAME`, `PROPERTY_DESCRIPTION`, `PROPERTY_FIXEDVALUES` (`"fixedValues"`), `PROPERTY_TYPE`, `PROPERTY_VALUE`.
  - Update operator: `MONGO_SET` (`"$set"`), statically imported by the store classes.

## Gotchas
- The constant values are the field names stored in MongoDB. Changing a value changes the persisted document format and can make existing documents unreadable by the mappers.
- `FEATURE_UUID` is `"_id"`, so the feature identifier is Mongo's primary key.
- The Javadoc on the collection constants and `DEFAULT_DBNAME` says "Default event name" or "Default mon dg name". Those comments are copy-paste errors. Trust the values.
- The default names apply only when a store is built without an explicit collection or database name. Constructors that take a name override them.

## Subfolders
- `mapper/`: converts `Feature`, `Property`, and `Event` objects to and from `org.bson.Document`. Look here for document shape or field parsing problems.
- `store/`: MongoDB-backed `RelicVaultMongo`, `PropertyStoreMongo`, and `EventRepositoryMongo`. Look here for CRUD behavior, collection creation, or constructor wiring.
