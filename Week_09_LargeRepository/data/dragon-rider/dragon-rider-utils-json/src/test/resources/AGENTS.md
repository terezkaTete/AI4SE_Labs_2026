# resources

Test resources for `dragon-rider-utils-json`. This folder holds the XML fixture `test-dragon-rider-parser.xml`, which defines sample features, feature groups, security roles, custom properties and flip strategies for parser tests.

## Files

- `test-dragon-rider-parser.xml`: root `<features>` document with sample definitions.
  - `<feature uid description enable>`: a flag. `enable` is the string `"true"` or `"false"`. Examples: `sayHello`, `sayGoodBye`, `first`.
  - `<feature-group name>`: wraps features `Groupe1` and `strategies`.
  - `<security><role name>`: access roles. `sayGoodBye` uses `USER`, `feat2` uses `Users`.
  - `<custom-properties><property name value type>`: typed or untyped values.
    - `type` names used: `org.dragon-rider.property.PropertyLogLevel` (`myLogLevel`) and `org.dragon-rider.property.PropertyInt` (`digitValue`).
    - `ppListInt` is a comma-separated string `"12,13,14"` with no `type`.
  - `<fixedValues><value>`: allowed values for a property (`digitValue`, `regionIdentifier`).
  - `<flipstrategy class>` with `<param name value>` children. The classes referenced are:
    - `org.dragon-rider.strategy.el.ExpressionFlipStrategy` (`expression`)
    - `org.dragon-rider.strategy.time.ReleaseDateFlipStrategy` (`releaseDate`)
    - `org.dragon-rider.strategy.PonderationStrategy` (`weight`)
    - `org.dragon-rider.strategy.ClientFilterStrategy` (`grantedClients`)
    - `org.dragon-rider.strategy.ServerFilterStrategy` (`grantedServers`)
    - `org.dragon-rider.strategy.time.OfficeHourStrategy` (per-weekday ranges, `publicHolidays`, `specialOpenings`)

  The reading code is not in this folder. Find the parser in the sibling source tree and in tests that load this file by name.

## Gotchas

- The fixture is test data, not production config. Several values are intentionally odd, so do not "fix" them when tests fail. Check the test expectations first.
- `regionIdentifier` lists `EAST` twice in `fixedValues`.
- `sunday` in `OfficeHourStrategy` is an empty string, which likely means a closed day.
- `releaseDate` uses `2013-07-14-14:00`, which is not ISO-8601.
- Descriptions `"null"` (on `feat5`, `feat7`) are literal strings, not missing values.
- Role names are inconsistent: `USER` versus `Users`.
- `feat6` and `feat7` filter on client and server names through `grantedClients` and `grantedServers`. These are comma-separated lists.
- The license header names the module `dragon-rider-web`, not `dragon-rider-utils-json`. This is a copy-paste artifact.
- Typed properties (`PropertyInt`, `PropertyLogLevel`) depend on the `type` attribute. Untyped values are read as strings.

## Subfolders

None.
