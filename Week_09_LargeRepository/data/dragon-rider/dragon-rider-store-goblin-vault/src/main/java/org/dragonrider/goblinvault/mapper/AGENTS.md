# mapper

Maps dragonrider domain objects (audit `Event`, `Feature`, `Property`) to HBase `Put` objects for writing, and HBase `Result` objects back to domain objects for reading, in the GOBLINVAULT store. Column families and qualifiers come from `org.dragonrider.goblinvault.GoblinVaultConstants`.

## Files

- **GoblinVaultEventMapper.java**: `implements EventMapper<Put>`. Audit event mapping.
  - `Put toStore(Event evt)`: row key is `evt.getUuid()`. Writes all fields to `B_AUDIT_CF` (`B_EVENT_UID`, `_SOURCE`, `_NAME`, `_ACTION`, `_TYPE`, `_DURATION`, `_HOSTNAME`, `_USER`, `_VALUE`, `_DATE`, `_TIME`, `_KEYS`). The date is formatted as `yyyyMMdd`; custom keys are serialized with `MappingUtil.fromMap`.
  - `Event fromStore(Result)`: returns `null` for a null result. Reads the same columns except `B_EVENT_DATE`, and deserializes custom keys with `MappingUtil.toMap`.
  - `Event fromStore(Put)`: throws `NotImplementedException`.
- **GoblinVaultFeatureMapper.java**: `implements FeatureMapper<Put>`. Feature mapping.
  - `Put toStore(Feature fp)`: row key is `fp.getUid()`. Core columns in `B_FEATURES_CF_CORE`: `B_FEAT_UID`, `B_FEAT_DESCRIPTION`, `B_FEAT_ENABLE`, `B_FEAT_GROUPNAME`, `B_FEAT_ROLES` (`JsonUtils.permissionsAsJson`), `B_FEAT_STRATEGY` (`JsonUtils.toggledoctrineAsJson`). Each non-null custom property is written to `B_FEATURES_CF_PROPERTIES`, keyed by its name, as `toJson()`.
  - `Feature fromStore(Result)`: reads the core columns and parses JSON with `FeatureJsonParser.parsePermissions` and `parseFlipStrategyAsJson(uid, ...)`. The string `"null"` in the group column becomes `null`. Custom properties are parsed with `PropertyJsonParser.parseProperty`.
  - `Feature fromStore(Put)`: throws `NotImplementedException`.
- **GoblinVaultPropertyMapper.java**: `implements PropertyMapper<Put>`. Property mapping.
  - `Put toStore(Property<?> prop)`: row key is `prop.getName()`. Writes `B_COL_PROPERTY_ID`, `_CLAZZ` (type), `_VALUE` (`asString()`), `_DESCRIPTION` and, only when `getFixedValues()` is non-null, `_FIXED` as JSON, all in `B_FEATURES_CF_PROPERTIES`.
  - `Property<?> fromStore(Result)`: builds the property with `PropertyFactory.createProperty(name, type, value)`, then sets the description and calls `add2FixedValueFromString` for each fixed value.
  - `Property<?> fromStore(Put)`: throws `NotImplementedException`.

## Gotchas

- Mappers are plain classes with no constructor arguments, configuration keys, or annotations. Callers instantiate them directly.
- Only the `Result` overloads of `fromStore` work. The `fromStore(Put)` overloads always throw. Write-side code must use `toStore`.
- `GoblinVaultEventMapper.KDF` is a `static` `SimpleDateFormat`, which is not thread-safe. Concurrent calls to `toStore` can produce wrong or corrupted date keys.
- `GoblinVaultEventMapper.fromStore(Result)` reads `duration` and `timestamp` with `Bytes.toLong` and does not map the `_DATE` column back.
- `GoblinVaultFeatureMapper.fromStore(Result)` iterates `result.getFamilyMap(B_FEATURES_CF_PROPERTIES)` without a null check. A row with no property family will throw an NPE.
- `GoblinVaultPropertyMapper.fromStore(Result)` parses the fixed values with `FeatureJsonParser.parsePermissions`, not a dedicated fixed-values parser. The JSON format must match what `toStore` writes.
- Null fields are written as null cell values (`addColumn(..., null)`), not skipped, in the feature and property mappers. Only the custom properties loop skips null values.
- Writes use the row key as the identifier: the event UUID, the feature UID, or the property name.
