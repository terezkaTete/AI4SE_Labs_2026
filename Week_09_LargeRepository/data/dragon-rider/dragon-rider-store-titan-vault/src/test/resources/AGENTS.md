# resources

Test resource folder for the `dragon-rider-store-titan-vault` module. It holds a sample feature configuration file, `dragon-rider.xml`, used as test input for feature definitions, groups, security roles, and flip strategies.

## Files

- `dragon-rider.xml`: Sample feature configuration in the `http://www.dragon-rider.org/schema/dragon-rider` namespace, validated against `dragon-rider-1.2.0.xsd` (declared via `xsi:schemaLocation`). Root element is `<features>`.
  - `<feature uid="..." enable="..." description="...">`: a feature definition. Four top-level or grouped features are defined:
    - `AwesomeFeature`: enabled, no security, not in a group.
    - `first`: enabled, top-level, restricted to role `USER`.
    - `second`: disabled, in group `GRP0`, restricted to role `USER`.
    - `forth`: enabled, in group `GRP1`, restricted to roles `ADMINISTRATOR` and `BETA-TESTER`.
    - `third`: disabled, in group `GRP1`, restricted to roles `ADMINISTRATOR` and `BETA-TESTER`.
  - `<feature-group name="...">`: groups features. `GRP0` contains `second`; `GRP1` contains `forth` and `third`.
  - `<flipstrategy class="org.dragon-rider.strategy.el.ExpressionFlipStrategy">`: attached to `forth`. Its `<param name="expression" value="third | second" />` configures the expression.
  - `<security><role name="..." /></security>`: lists the roles allowed to access a feature.

## Gotchas

- The `enable` attribute is a string-valued flag in the XML. `AwesomeFeature` and `first` are true; `second` and `third` are false.
- `forth` has a flip strategy, so its effective state depends on the expression `third | second`, not on its own `enable` value alone.
- The license header at the top of the file names `dragon-rider-core`, not this module. Do not treat it as a signal of which module owns or loads this file.
- The schema URL is an external reference. Validation requires the `dragon-rider-1.2.0.xsd` schema to be resolvable, either online or from the classpath.
- Feature `uid` values are used as identifiers (`first`, `second`, `third`, `forth`, `AwesomeFeature`). Keep them unique when adding entries.
- This folder only holds test input. The Java classes that parse this file and evaluate `ExpressionFlipStrategy` are not in this folder.
