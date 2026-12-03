# java

Java source root (`src/main/java`) of the `dragon-rider-store-goblin-vault` module. This folder has no Java files of its own. All code sits under the `org/` package tree, which leads to the `org.dragonrider` store code.

## Files

- None directly in this folder.

## Subfolders

- `org/`: Top-level package folder with no classes of its own. Go here to reach `org/dragonrider/`, the `org.dragonrider` store package, and then `dragonrider/goblinvault/` for the GOBLINVAULT (HBase) connection and configuration code. Its AGENTS.md is the entry point for that path.

## Gotchas

- Do not expect Java classes in this folder or in `org/`. `GoblinVaultConnection` and `GoblinVaultConstants` live under `org/dragonrider/goblinvault/`.
- Read the AGENTS.md files along the path, starting with `org/AGENTS.md`. `org/dragonrider/AGENTS.md` describes the `goblinvault/` subfolder, and that file describes its `mapper/` and `store/` subfolders.
