# resources

Test resources for the `dragon-rider-herald-hall` module. It holds Spring XML configuration used by tests: a bean/security config and a features/properties definition that the config's beans load.

## Files

- `dragon-rider-herald-hall-config.xml`: Spring beans file (`beans` root, with `util`, `jdbc`, `tx`, and `context` namespaces declared).
  - `util:map id="AUTHORIZED_USERS"`: user/password entries `admin`/`admin` and `clu`/`clu`. The comment says an empty map means no security.
  - Bean `dev` (`org.dragon-rider.DragonRider`): constructor-arg index 0 is `dragon-rider-herald-hall-features.xml`; property `enableAudit` = `true`.
  - Bean `int` (`org.dragon-rider.DragonRider`): property `relic-vault` refs `INT.STORE`.
  - Bean `INT.STORE` (`org.dragon-rider.store.InMemoryRelicVault`): constructor-arg index 0 is `dragon-rider-herald-hall-features.xml`.
- `dragon-rider-herald-hall-features.xml`: root `<dragon-rider>` with two sections.
  - `<features>`: `<feature uid enable description>` entries, optional `<security><role name>`, `<custom-properties>` with typed `<property>` elements, and `<fixedValues><value>` allowed-value lists, plus `<feature-group name>` containers.
    - `AwesomeFeature` (enabled, no roles), `first` (enabled, role `USER`), `GRP0`/`second` (disabled, role `USER`), `GRP1`/`forth` (enabled, roles `ADMINISTRATOR`, `BETA-TESTER`, flip strategy `ExpressionFlipStrategy` with `expression` = `third | second`), `GRP1`/`third` (disabled, same roles).
  - `<properties>`: top-level properties `a` through `g`, with types such as `PropertyLogLevel` on `g`.
  - Custom property types referenced: `org.dragon-rider.property.PropertyInt`, `org.dragon-rider.property.PropertyLogLevel`, plus the primitive types `double` and `boolean`.
- `main.cmd`: listed as a binary file (3404 bytes). Its contents were not inspected, so its purpose is not described here.

## Gotchas

- Both `DragonRider` beans and the `InMemoryRelicVault` load the features file by relative name, so the file must be on the classpath under that exact name.
- Bean `int` sets `relic-vault` with a hyphen, which is not a standard JavaBean property name. Confirm that the target class exposes a matching setter before relying on it.
- Credentials in `AUTHORIZED_USERS` are plain-text test values. An empty map disables security, per the comment.
- Feature `forth` depends on `third` and `second` through its flip expression, so changes to those feature `uid`s affect it.
- `regionIdentifier` and `a` list `EAST` twice in their `fixedValues`, and `digitValue` allows only `0` to `3`. Keep these in mind when writing assertions.
- The features file header names `dragon-rider-core`, but this file lives in `dragon-rider-herald-hall`. The copyright header is copied from another module.
