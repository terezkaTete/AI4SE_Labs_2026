# resources

Test resources for the `dragon-rider-test` module: Logback logging configurations and a sample DragonRider XML configuration with features, feature groups, and typed properties used by tests.

## Files

- `logback-test.xml`: Logback config for tests. Console appender (`STDOUT`, pattern `%d{HH:mm:ss.SSS} %-5level %class{0} - %msg%n`). `org.springframework` at WARN, `org.dragon-rider` at WARN, root at ERROR. Logback prefers this file over `logback.xml` when both are on the classpath.
- `logback.xml`: Fallback Logback config with the same appender. `org.springframework` at ERROR, `org.dragon-rider` at WARN, root at WARN.
- `test-dragon-rider-features.xml`: Sample DragonRider config (namespace `http://www.dragon-rider.org/schema/dragon-rider`, schema `dragon-rider-1.4.0.xsd`). Parsed by the DragonRider core configuration loader; no Java class in this folder reads it directly.
  - `<features>`: top-level feature `AwesomeFeature` (`uid`, `enable`, `description`), feature `first` with a `<security>` role `USER` and `<custom-properties>`, and two `<feature-group>`s (`GRP0` with `second`; `GRP1` with `forth` and `third`).
  - `<flipstrategy class="org.dragon-rider.strategy.el.ExpressionFlipStrategy">` with param `expression` = `third | second` on `forth` and `third`.
  - `<custom-properties>` on `first`: typed properties using `type="org.dragon-rider.property.PropertyInt"`, `PropertyLogLevel`, `double`, `boolean`, and untyped strings. `digitValue` and `regionIdentifier` carry `<fixedValues>`.
  - `<properties>` at root level: typed properties with built-in types `int`, `short`, `double`, `boolean`, `string`, `float`, `byte`, `biginteger`, `bigdecimal`, `long`, and a `PropertyLogLevel` type.

## Gotchas

- The license headers name different modules (`dragon-rider-rune-ward` in `logback-test.xml`, `dragon-rider-security-spring` in `logback.xml`, `dragon-rider-core` in `test-dragon-rider-features.xml`). These look copied from other modules; don't use them to identify this module's purpose.
- `test-dragon-rider-features.xml` defines the root property name `b` twice (`type="int"` and `type="short"`). Check which one the loader keeps before relying on it.
- Property `i` has `type="byte"` and value `a`, which is not a valid byte literal. Expect a conversion error if this property is read.
- `regionIdentifier` has value `AMER` with fixed values including `SSSS`, and `EAST` appears twice in the fixed-value lists of `a` and `regionIdentifier`. Duplicates and out-of-list values are not validated here.
- Properties without a `type` (such as `ppstring`, `ppListInt`, `f`, `e`) rely on the loader's default type handling.
- Logging levels are the usual place to look when test output is missing. The `org.dragon-rider` logger is WARN in both files, and root is ERROR in tests but WARN in `logback.xml`.
