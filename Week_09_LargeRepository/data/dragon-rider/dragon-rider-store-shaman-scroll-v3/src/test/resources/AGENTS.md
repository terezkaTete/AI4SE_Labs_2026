# resources

Test resource folder for the dragon-rider feature-toggle configuration. It holds `dragon-rider.xml`, a sample feature definition file in the `http://www.dragon-rider.org/schema/dragon-rider` namespace, used as test input for feature and security settings.

## Files

- `dragon-rider.xml`: Sample feature configuration (copyright header names module `dragon-rider-core`). Root element `<features>` declares the default namespace and `xsi:schemaLocation` pointing to `dragon-rider-1.2.0.xsd`.
  - `<feature uid=... enable=... description=...>`: a single feature toggle. Features in this file: `AwesomeFeature` (top level, enabled), `first` (top level, enabled), `second` (in `GRP0`, disabled), `forth` (in `GRP1`, enabled), `third` (in `GRP1`, disabled, no `description`).
  - `<feature-group name=...>`: groups features. Groups in this file: `GRP0`, `GRP1`.
  - `<security><role name=... /></security>`: roles allowed to access a feature. Used roles: `USER`, `ADMINISTRATOR`, `BETA-TESTER`.
  - `<flipstrategy class="org.dragon-rider.strategy.el.ExpressionFlipStrategy">` with `<param name="expression" value="third | second" />`: a dynamic flip strategy on `forth`, whose expression references other feature uids.

## Gotchas

- Feature uids are referenced by name inside `flipstrategy` expressions (`third`, `second`). Renaming a uid here breaks those expressions.
- `enable` is a string attribute in XML; `"true"` and `"false"` are the values used here.
- The `flipstrategy` class is named by its fully qualified class name. Tests depending on it need that class on the classpath.
- The schema reference points to version 1.2.0. Keep this file consistent with the schema version the parser expects.
- This file is test input only. Check the test sources in sibling folders for how it is loaded; this folder's files do not show the loader.
