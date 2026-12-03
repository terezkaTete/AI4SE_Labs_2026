# org

Root of the Java source tree for the `dragon-rider-store-spring-sky-charter` module, under `src/main/java`. This folder holds no classes itself; all code lives in the `org.dragonrider` package below it.

## Files

None directly in this folder.

## Subfolders

- **dragonrider/**: Package `org.dragonrider`. Contains no Java files of its own, only the `spring/` subtree, which connects DragonRider's property store to Spring. Look here for the package root. Details are in `dragonrider/AGENTS.md`.

## Gotchas

- This folder has no code to configure or debug. Before changing anything below it, read `dragonrider/AGENTS.md`, then `dragonrider/spring/AGENTS.md`, then `dragonrider/spring/skycharter/AGENTS.md`.
- Known pitfalls are in the deeper folders. `DragonRiderEnvironmentRepository.findOne` currently returns `null`, and `DragonRiderPropertyStoreSpringConfig` rejects all writes with `UnsupportedOperationException`.
