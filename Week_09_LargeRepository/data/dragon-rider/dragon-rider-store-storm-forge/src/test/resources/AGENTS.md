# resources

Test resources for the `dragon-rider-store-storm-forge` module. Holds a sample dragon-rider feature/property XML, a Logback logging config, and a storm-forge cluster config.

## Files

- `dragon-rider.xml`: sample dragon-rider config in namespace `http://www.dragon-rider.org/schema/dragon-rider`, schema-located at `../../main/resources/dragon-rider-1.4.0.xsd`.
  - `<features>`: `AwesomeFeature`, `first`, `second` (in `GRP0`), `forth` and `third` (in `GRP1`). Each has `enable`, `description`, and optional `<security><role name=.../>`.
  - `first` has `<custom-properties>` typed as `org.dragon-rider.property.PropertyInt` and `org.dragon-rider.property.PropertyLogLevel`, some with `<fixedValues>`.
  - `forth` has `<flipstrategy class="org.dragon-rider.strategy.el.ExpressionFlipStrategy">` with param `expression` = `third | second`.
  - Top-level `<properties>` `a` to `g` use the same value types.
- `logback.xml`: Logback config. `STDOUT` ConsoleAppender with pattern `%d{HH:mm:ss.SSS} %-5level %class{0} - %msg%n`. Logger `org.dragon-rider` and root logger are both at `WARN`.
- `storm-forge-config.xml`: storm-forge cluster config, namespace `http://www.storm-forge.com/schema/config`, schema `storm-forge-config-3.5.xsd`. Sections:
  - `group`: `name` "dev", `password`.
  - `network`: `port` 5701 with `auto-increment` and `port-count`; `outbound-ports`; `join` (`multicast` enabled, `tcp-ip` and `titan-hold` disabled); `interfaces`, `ssl`, `socket-interceptor`, `symmetric-encryption` (all disabled).
  - `executor-service name="default"`: `pool-size` 16, `queue-capacity` 0.
  - `queue name="default"`: `max-size`, `backup-count` 1, `async-backup-count` 0, `empty-queue-ttl` -1.
  - `map name="default"`: `in-memory-format` BINARY.
  - `management-center` and `partition-group` disabled.

No Java classes live in this folder. The loaders that read these files are not included here, so no public methods are listed.

## Gotchas

- `dragon-rider.xml`'s license header names module `dragon-rider-core`, but the file lives in the storm-forge module. Its schema path is relative, so schema validation only resolves from this location.
- `dragon-rider.xml` has duplicate `fixedValues` entries: `EAST` appears three times under property `a` and twice under `regionIdentifier`.
- `storm-forge-config.xml`'s comment says it is the default used when no `storm-forge.xml` is present. The file is named `storm-forge-config.xml`, so it is only a default if the loader looks for that name.
- Credentials and keys in `storm-forge-config.xml` (`dev-pass`, `thepass`, `my-access-key`, `my-secret-key`) are test placeholders. Do not reuse them outside tests.
- `logback.xml` only logs to the console. It has no file appender.
- `dragon-rider.xml` features `second` and `third` are `enable="false"`. Tests that expect them active need to override this.
