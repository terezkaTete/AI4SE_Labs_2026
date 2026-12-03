# org

This folder is the `org` package root of the `dragon-rider-citadel-watch` module's Java sources. It holds no source files of its own and contains only the `dragonrider` package, which provides the CITADELWATCH feature-management code.

## Files

- None directly in this folder.

## Subfolders

- `dragonrider/`: The `org.dragonrider` package root. It has no source files of its own, and its `citadelwatch/` subpackage holds the Spring-managed JMX MBeans (`DRAGONRIDERMBean`, `RelicVaultMBeanSpring`). Look here for CITADELWATCH feature management. Read `dragonrider/AGENTS.md` and its `citadelwatch/AGENTS.md` for details.

## Gotchas

- This folder contains no behavior. Start debugging in `dragonrider/citadelwatch/`.
- `DragonRider` is referenced from `org.dragonrider`, but no source file for it exists in this folder or in `dragonrider/` itself.
- `citadelwatch/` has known runtime issues. For example, `RelicVaultMBeanSpring.internalStore` is never assigned, so its operations throw `NullPointerException`. Read `citadelwatch/AGENTS.md` before debugging those operations.
