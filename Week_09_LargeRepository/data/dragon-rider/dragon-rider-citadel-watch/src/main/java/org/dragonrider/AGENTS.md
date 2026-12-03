# dragonrider

This folder is the `org.dragonrider` package root for the dragon-rider feature-management code. It has no source files of its own. Its only content is the `citadelwatch` subpackage, which exposes feature management as JMX MBeans.

## Files

- None directly in this folder.

## Subfolders

- `citadelwatch/`: Spring-managed JMX MBeans (`DRAGONRIDERMBean`, `RelicVaultMBeanSpring`) that wrap the `DragonRider` and `RelicVault` APIs. Look here for CITADELWATCH feature management. Read its AGENTS.md for details and gotchas.

## Gotchas

- This folder contains no behavior. Find the implementation in `citadelwatch/`.
- `DragonRider` is referenced from `org.dragonrider`, but this folder has no source file for it.
- `citadelwatch/` has known issues that affect runtime behavior. For example, `RelicVaultMBeanSpring.internalStore` is never assigned, so its operations throw `NullPointerException`. See `citadelwatch/AGENTS.md` before debugging.
