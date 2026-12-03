# test

Test source and resource root for the `dragon-rider-herald-hall` module (`src/test`). It holds the Java test tree under `java/` and the Spring XML configuration and feature definitions under `resources/`.

## Files

None directly in this folder.

## Subfolders

- `java/`: Test classes in the `org` package tree, including the Herald Hall CLI tests under `org/dragonrider/heraldhall/`. Read `java/AGENTS.md` and its children when writing or debugging tests.
- `resources/`: Spring XML test config (`dragon-rider-herald-hall-config.xml`) and the features/properties definition (`dragon-rider-herald-hall-features.xml`). Read it when a test needs beans, users, or feature flags.

## Gotchas

- Test packages mirror production packages under `src/main/java`. Add each new test at the matching `org/` path and give any new folder its own AGENTS.md.
- Tests under `org/dragonrider/` need the classpath resource `dragonrider-heraldhall-config.xml`. They also depend on the `dev` environment, `admin`/`admin` credentials, and the `first`/`GRP1` feature and group names.
- The base test class sets `System.out` and `System.err` to `null` after each class. Do not rely on console output in tests that run after that point.
- Both `DragonRider` beans and the `InMemoryRelicVault` bean load `dragon-rider-herald-hall-features.xml` by relative name. The file must be on the classpath under that exact name.
- Bean `int` sets `relic-vault` with a hyphen, which is not a standard JavaBean property name. Confirm that `org.dragon-rider.DragonRider` has a matching setter before relying on it.
- `AUTHORIZED_USERS` holds plain-text test credentials (`admin`/`admin`, `clu`/`clu`). The config comment says an empty map disables security.
- Feature `forth` uses the flip expression `third | second`, so changing the `uid` of `second` or `third` affects it.
- `regionIdentifier` and `a` list `EAST` twice in their `fixedValues`. `digitValue` allows only `0` to `3`. Account for these when writing assertions.
- The features file header names `dragon-rider-core`, though the file lives in `dragon-rider-herald-hall`. The copyright header was copied from another module.
- `main.cmd` (3404 bytes, binary) was not inspected, so its purpose is undocumented here.
