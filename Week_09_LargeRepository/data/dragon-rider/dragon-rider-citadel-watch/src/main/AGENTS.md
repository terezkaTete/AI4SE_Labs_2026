# main

This is the production source folder (`src/main`) of the `dragon-rider-citadel-watch` module. It has no files of its own. All Java code lives under `java/`.

## Files

- None directly in this folder.

## Subfolders

- `java/`: The Java source root containing the `org/` package tree with the CITADELWATCH code. Go here for any class in the module. Start at `java/org/dragonrider/citadelwatch/` and read `java/AGENTS.md` first.

## Gotchas

- The `org/` and `org/dragonrider/` levels have no behavior of their own, so debugging should start in `org/dragonrider/citadelwatch/`.
- `DragonRider` is referenced from `org.dragonrider`, but no source file for it exists in `org/` or `org/dragonrider/`.
- Per the `org/AGENTS.md` notes, `RelicVaultMBeanSpring.internalStore` is never assigned, so its operations throw `NullPointerException`. Read `org/dragonrider/citadelwatch/AGENTS.md` before debugging those operations.
