# skycharter

Package root `org.dragonrider.spring.skycharter` of the `dragon-rider-store-spring-sky-charter` module, which connects DragonRider's property store to Spring. This folder contains no Java files of its own; the code lives in the subpackages listed below.

## Files

None directly in this folder.

## Subfolders

- **source/**: Spring Cloud Config bootstrap bridge. Look here for `DragonRiderBootstrapConfiguration`, `DragonRiderPropertySourceLocator`, and `DragonRiderPropertySource`, which expose a `DragonRider` store as a `PropertySource` during bootstrap.
- **store/**: Store adapters. Look here for `DragonRiderPropertyStoreSpringConfig`, a read-only `AbstractPropertyStore` backed by a Spring `PropertySource`, and `DragonRiderEnvironmentRepository`, an unimplemented Spring Cloud Config `EnvironmentRepository` stub.

## Gotchas

- This folder has no code to configure or debug. Gotchas for the bootstrap wiring and the store adapters are documented in `source/AGENTS.md` and `store/AGENTS.md`.
- Read those files before changing either subfolder. For example, `DragonRiderEnvironmentRepository.findOne` currently returns `null`, and `DragonRiderPropertyStoreSpringConfig` rejects all writes with `UnsupportedOperationException`.
