# utils

Static helper classes for `org.dragonrider` core: reflection-free generation of constants, IO/host lookup, JDBC helpers, hand-written JSON, property-type mapping, time, assertions, and a small Optional-style helper. Most classes are non-instantiable utilities with private constructors.

## Files

- `GeneratorUtils.java`: Generates a `DragonRiderConstants` Java interface from features, groups, and properties. Key methods: `generateInterfaceConstantsSource(DragonRider)`, `exportInterfaceConstants(DragonRider)` (returns UTF-8 `InputStream`), `generateInterfaceConstantFile(DragonRider, File)`. Uses `getRelicVault()` and `getPropertiesStore()`.
- `IOUtil.java`: Host name lookup. `resolveHostName()`, `isUseInetAddress()`, `setUseInetAddress(boolean)`. Static flag, shared across the JVM.
- `JdbcUtils.java`: Low-level JDBC helpers working on `DataSource` and `Connection`. `isTableExist(ds, table[, schema])`, `executeUpdate(ds, sql)`, `buildStatement(conn, query, params...)`, `closeResultSet`, `closeStatement`, `closeConnection(conn, previousAutoCommit)`. Throws `FeatureAccessException`. The file is truncated in the source, so later methods are not listed.
- `JsonUtils.java`: Hand-written JSON serialization without Jackson. `valueAsJson`, `collectionAsJson`, `mapAsJson`, `cacheJson` (reads `DragonRiderCacheProxy`), `permissionsAsJson`, `toggledoctrineAsJson` (`ToggleDoctrine`), `customPropertiesAsJson`.
- `MappingUtil.java`: Maps short type names (e.g. `"int"`) to `Property*` class names via a static `PROPERTY_TYPES` map. `mapPropertyType`, `mapSimpleType(String|Class)`, `fromMap`/`toMap` (`k=v&k2=v2` format). Also contains a method that instantiates a `ToggleDoctrine` from a class name (remainder of file not shown).
- `OptionalEx.java`: Tiny conditional helper. `OptionalEx.ifPresent(Optional, Consumer)` runs the consumer if present and returns an `OptionalEx` whose `orElse(Runnable)` runs only when the value was absent.
- `TimeUtils.java`: `getTodayMidnightTime()` and `getTomorrowMidnightTime()` return epoch millis.
- `Util.java`: Assertions (`assertNotNull`, `assertHasLength`, `assertNotEmpty`, `assertTrue`, `assertNull`, `assertEvent`, `assertParamHasLength`, `assertParamHasNotNull`) that throw `IllegalArgumentException`. Also collection factories `set(...)` and `list(...)`. Uses `org.dragonrider.audit.Event`.
- `package-info.java`: Package Javadoc only.

## Gotchas

- `GeneratorUtils` formats the timestamp with `yyyy-MM-DD`. In `SimpleDateFormat`, `DD` is day-of-year, not day-of-month, so the generated header date is likely wrong.
- `GeneratorUtils` writes `\r\n` line endings. `generateInterfaceConstantFile` uses `FileWriter` (platform default charset) and does not close the writer in a `finally`. `exportInterfaceConstants` uses UTF-8.
- Generated constant names replace spaces with `_` and uppercase the key, prefixed with `FEATURE_`, `FEATURE_GROUP_`, or `PROPERTY_`.
- `IOUtil.setUseInetAddress(false)` makes `resolveHostName()` always throw `IllegalArgumentException`. The flag is static and global.
- `JdbcUtils.isTableExist` lowercases the table name when `storesLowerCaseIdentifiers()` is true.
- `JdbcUtils.executeUpdate` rolls back on `SQLException`. `closeConnection` restores `autoCommit` only when a non-null previous value is passed.
- `JsonUtils.valueAsJson` wraps `String` in quotes without escaping. Other objects use `toString()`, so they must produce valid JSON themselves.
- `MappingUtil.mapPropertyType` lowercases the lookup key. The `"string"` entry maps to `EstateScroll`, not a `PropertyString` class.
- `MappingUtil.PROPERTY_TYPES` is a mutable static `HashMap`, filled once in a static initializer.
- `Util.assertNotNull(String, Object...)` treats a leading `String` argument as the parameter name, not as a value to check. Overload resolution can surprise callers.
- `TimeUtils` sets hour, minute, and second to 0 but does not clear milliseconds, so the returned value keeps the current millisecond part.
