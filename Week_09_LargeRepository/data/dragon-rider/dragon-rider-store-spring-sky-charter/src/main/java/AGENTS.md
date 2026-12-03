# java

This folder is the Java source root of the `dragon-rider-store-spring-sky-charter` module (`src/main/java`). It has no classes of its own. All code is under `org/`, in the `org.dragonrider` package.

## Files

None directly in this folder.

## Subfolders

- **org/**: Package root for `org.dragonrider`. Contains no Java files of its own, only the `dragonrider/` subtree. Look here first to find the package layout. Details are in `org/AGENTS.md`.

## Gotchas

- Nothing in this folder needs configuring or debugging directly. Read the AGENTS.md files on the path to the code you're changing, in order: `org/AGENTS.md`, then `org/dragonrider/AGENTS.md`, then `org/dragonrider/spring/AGENTS.md`, then `org/dragonrider/spring/skycharter/AGENTS.md`.
- Known pitfalls are in the deeper folders:
  - `DragonRiderEnvironmentRepository.findOne` currently returns `null`.
  - `DragonRiderPropertyStoreSpringConfig` rejects all writes with `UnsupportedOperationException`.
