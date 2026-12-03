# mapper

Interfaces that define the contract for converting DRAGONRIDER beans to and from storage-driver objects. This folder holds no implementations; concrete mappers live in storage modules.

## Files

- `Mapper.java`: generic base interface `Mapper<JAVA_OBJ, STORE_OBJ>`. Methods:
  - `STORE_OBJ toStore(JAVA_OBJ bean)`: converts a framework bean to a store/driver object.
  - `JAVA_OBJ fromStore(STORE_OBJ bean)`: converts a store/driver object back to a framework bean.
- `EventMapper.java`: `EventMapper<STORE_OBJ> extends Mapper<Event, STORE_OBJ>`, for `org.dragonrider.audit.Event`. No extra methods.
- `FeatureMapper.java`: `FeatureMapper<STORE_OBJ> extends Mapper<Feature, STORE_OBJ>`, for `org.dragonrider.core.Feature`. No extra methods.
- `PropertyMapper.java`: `PropertyMapper<STORE_OBJ> extends Mapper<Property<?>, STORE_OBJ>`, for `org.dragonrider.property.Property`. No extra methods.
- `package-info.java`: package Javadoc only, no code.

## Gotchas

- Interfaces only. Nothing here is instantiated, and no lifecycle, configuration keys, or annotations are defined. Look in the storage-specific modules for implementations.
- `PropertyMapper` is typed on `Property<?>`, so implementations must handle wildcard generics when converting.
- The `toStore`/`fromStore` direction names describe the store side: `toStore` produces the driver object, `fromStore` produces the framework bean.
- No thread-safety guarantees are stated in these files; they depend on each implementation.
