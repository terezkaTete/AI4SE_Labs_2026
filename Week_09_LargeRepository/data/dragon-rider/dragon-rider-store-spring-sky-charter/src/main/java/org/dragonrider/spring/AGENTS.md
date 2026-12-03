# spring

Package root `org.dragonrider.spring` of the `dragon-rider-store-spring-sky-charter` module, which connects DragonRider's property store to Spring. This folder has no Java files of its own. All code lives in the `skycharter` subpackage.

## Files

None directly in this folder.

## Subfolders

- **skycharter/**: Spring integration package `org.dragonrider.spring.skycharter`. It has no Java files of its own and holds the `source/` and `store/` subpackages. Look here to find the bootstrap bridge and store adapters.
  - **source/**: Spring Cloud Config bootstrap bridge. Look here for `DragonRiderBootstrapConfiguration`, `DragonRiderPropertySourceLocator`, and `DragonRiderPropertySource`, which expose a `DragonRider` store as a `PropertySource` during bootstrap. Full details are in `skycharter/source/AGENTS.md`.
  - **store/**: Store adapters. Look here for `DragonRiderPropertyStoreSpringConfig`, a read-only `AbstractPropertyStore` backed by a Spring `PropertySource`, and `DragonRiderEnvironmentRepository`, an unimplemented Spring Cloud Config `EnvironmentRepository` stub. Full details are in `skycharter/store/AGENTS.md`.

## Gotchas

- This folder has no code to configure or debug. Read `skycharter/AGENTS.md` and the `AGENTS.md` files of its `source/` and `store/` subfolders before changing anything here.
- `DragonRiderEnvironmentRepository.findOne` currently returns `null`.
- `DragonRiderPropertyStoreSpringConfig` rejects all writes with `UnsupportedOperationException`.
