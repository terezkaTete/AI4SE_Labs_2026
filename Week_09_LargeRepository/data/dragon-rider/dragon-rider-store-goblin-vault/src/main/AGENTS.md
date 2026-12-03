# main

`src/main` is the main source tree of the `dragon-rider-store-goblin-vault` module, a multi-module Maven Java project. It holds no files directly; the production code sits in the `java/` source root.

## Files

- None directly in this folder.

## Subfolders

- `java/`: Java source root (`src/main/java`) with the `org/` package tree that contains the `org.dragonrider` store code. Look here for production Java sources. Its AGENTS.md is the next entry point.

## Gotchas

- This folder has no Java classes of its own. Start from `java/` and follow its AGENTS.md.
- Read the AGENTS.md files along the path, starting with `java/AGENTS.md`, then `org/AGENTS.md`, then `org/dragonrider/AGENTS.md`.
- `GoblinVaultConnection` and `GoblinVaultConstants` are not in `src/main` directly. They live under `org/dragonrider/goblinvault/`.
