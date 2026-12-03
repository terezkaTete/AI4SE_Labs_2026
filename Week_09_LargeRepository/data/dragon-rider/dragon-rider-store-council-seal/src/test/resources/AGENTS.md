# resources

Test resources for the dragon-rider core module. This folder holds a sample `dragon-rider.xml` configuration used to exercise feature and property parsing against the `dragon-rider-1.4.0.xsd` schema.

## Files

- `dragon-rider.xml` - Sample configuration in the `http://www.dragon-rider.org/schema/dragon-rider` namespace. The schema is referenced relatively as `../../main/resources/dragon-rider-1.4.0.xsd`. Contents:
  - `<features>`: a top-level feature `AwesomeFeature` (enabled, with description) and a feature `first` that has:
    - `<security>` with role `USER`.
    - `<custom-properties>` with typed properties: `ppint` (`org.dragon-rider.property.PropertyInt`, value `12`), `ppdouble` (`12.5`), `ppboolean` (`true`), `ppstring` (`hello`), `ppListInt` (`12,13,14`), `myLogLevel` (`org.dragon-rider.property.PropertyLogLevel`, `DEBUG`).
    - `digitValue` (`PropertyInt`) and `regionIdentifier` with `<fixedValues>` lists constraining allowed values.
  - `<feature-group name="GRP0">` containing feature `second` (disabled, role `USER`).
  - `<feature-group name="GRP1">` containing:
    - feature `forth` (enabled) with `<flipstrategy class="org.dragon-rider.strategy.el.ExpressionFlipStrategy">` and param `expression` = `third | second`, roles `ADMINISTRATOR` and `BETA-TESTER`.
    - feature `third` (disabled), roles `ADMINISTRATOR` and `BETA-TESTER`.
  - `<properties>`: global properties `a` (with `fixedValues`), `b`, `c`, `d`, `e`, `f`, and `g` (`PropertyLogLevel`).

## Gotchas

- The file's XML comment header says `dragon-rider-core`; the file is test data, not production config.
- Property `type` attributes are optional. When omitted, the value is given as a plain string in the XML (e.g. `ppdouble`, `ppstring`).
- `fixedValues` contains duplicate entries (`EAST` appears three times in `a` and `regionIdentifier`; `digitValue` and `regionIdentifier` are the only ones using it in custom-properties). Tests that count allowed values must account for this.
- Feature `uid` values (`first`, `second`, `third`, `forth`) and the `expression` in `forth` refer to each other; renaming one requires updating the expression.
- Role names such as `USER`, `ADMINISTRATOR`, and `BETA-TESTER` are literal strings in the file. Keep them in sync with any test security setup.
- Because the schema path is relative, validation only works when the file is read from its current folder position in the source tree.
