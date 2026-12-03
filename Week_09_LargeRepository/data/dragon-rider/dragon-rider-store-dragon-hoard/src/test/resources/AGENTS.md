# resources

Test resources for the `dragon-rider-store-dragon-hoard` module. This folder holds a sample dragon-rider feature configuration that tests can load to exercise the feature, group, flip-strategy and security elements.

## Important files

- `dragon-rider.xml`: sample feature configuration in the `http://www.dragon-rider.org/schema/dragon-rider` namespace, validated against `dragon-rider-1.2.0.xsd`. The license header names `dragon-rider-core` as its module.
  - `<feature uid enable description>`: `AwesomeFeature` (enabled, no security) and `first` (enabled, role `USER`) are top-level features.
  - `<feature-group name>`: `GRP0` contains `second` (disabled, role `USER`). `GRP1` contains `forth` and `third`.
  - `forth` (enabled): has `<flipstrategy class="org.dragon-rider.strategy.el.ExpressionFlipStrategy">` with `<param name="expression" value="third | second" />`. Roles are `ADMINISTRATOR` and `BETA-TESTER`.
  - `third` (disabled): roles `ADMINISTRATOR` and `BETA-TESTER`. It has no `description`.

## Gotchas

- The `uid` values are the identifiers used in flip expressions. The expression in `forth` refers to `third` and `second`, so renaming or removing either uid breaks that expression.
- `enable` and other attributes are plain XML strings (`"true"`/`"false"`), not Java booleans.
- The parsing and evaluation classes (including `ExpressionFlipStrategy`) are not in this folder. Look in the `dragon-rider-core` module for them.
- Keep the namespace and schema version in this file consistent with the dragon-rider version the tests use.
- Changing this file changes the fixture for every test that loads it. Check those tests before editing feature states or roles.
