# dragonrider

Root package `org.dragonrider` of the `dragon-rider-store-spring-sky-charter` module. This folder contains no Java files of its own. All code sits in the `spring/` subtree, which connects DragonRider's property store to Spring.

## Files

None directly in this folder.

## Subfolders

- **spring/**: Package `org.dragonrider.spring`. It has no Java files of its own and holds the `skycharter/` subpackage. Look here for Spring integration code. Full details are in `spring/AGENTS.md`.

## Gotchas

- This folder has no code to configure or debug. Read `spring/AGENTS.md` and then `spring/skycharter/AGENTS.md` before changing anything below this level.
- Known pitfalls are in the deeper folders: `DragonRiderEnvironmentRepository.findOne` currently returns `null`, and `DragonRiderPropertyStoreSpringConfig` rejects all writes with `UnsupportedOperationException`.
