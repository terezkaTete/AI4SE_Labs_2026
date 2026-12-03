# resources

Test resource folder for the `dragon-rider-core` module. It holds `dragon-rider.xml`, a sample configuration that exercises features, feature groups, security roles, flip strategies, and typed custom properties. The XML schema it references is at `../../main/resources/dragon-rider-1.4.0.xsd`.

## Important files

- `dragon-rider.xml`: root `<dragon-rider>` configuration in the `http://www.dragon-rider.org/schema/dragon-rider` namespace. Validated against `dragon-rider-1.4.0.xsd` via `xsi:schemaLocation`.
  - `<features>`: feature definitions.
    - `AwesomeFeature` (no group, enabled, no security or custom properties).
    - `first` (enabled, role `USER`, custom properties).
    - `GRP0` group: `second` (disabled, role `USER`).
    - `GRP1` group: `forth` (enabled, roles `ADMINISTRATOR` and `BETA-TESTER`, flip strategy) and `third` (disabled, same roles).
  - Feature attributes: `uid`, `enable`, `description`.
  - `<security><role name="..."/></security>`: roles that gate a feature.
  - `<flipstrategy class="org.dragon-rider.strategy.el.ExpressionFlipStrategy">`: `forth` uses `<param name="expression" value="third | second"/>`.
  - `<custom-properties>` on `first`: `<property name value [type]>`, with optional `<fixedValues><value>…</value></fixedValues>`.
    - Typed: `ppint` (`PropertyInt`), `myLogLevel` (`PropertyLogLevel`), `digitValue` (`PropertyInt`, fixed values 0–3).
    - Untyped: `ppdouble`, `ppboolean`, `ppstring`, `ppListInt` (comma-separated `12,13,14`), `regionIdentifier` (fixed values).
  - `<properties>`: top-level properties `a` through `g`. `a` has fixed values, `g` is typed `PropertyLogLevel`, and the rest are plain values.

## Gotchas

- This file is a fixture. The loader and the classes it references (`PropertyInt`, `PropertyLogLevel`, `ExpressionFlipStrategy`) are not in this folder, so check their code before assuming how values are parsed or validated.
- Fixed-value lists contain duplicates: `EAST` appears three times in `properties/a` and twice in `regionIdentifier`. Tests that count or enumerate allowed values will see these duplicates.
- `regionIdentifier` has the current value `AMER` and a fixed value `SSSS`, which looks like a placeholder.
- `digitValue` is `PropertyInt` with fixed values `0`–`3`. Changing the fixed-value list or the current value can break tests that assume the current set.
- `second` and `third` are disabled, and `forth` depends on them through its flip expression. Keep this in mind when changing `enable` flags.
- Keep the `xsi:schemaLocation` relative path valid. It resolves from `src/test/resources` to `src/main/resources`.
- Element and attribute names follow the 1.4.0 schema. Any schema change requires updating this file.
