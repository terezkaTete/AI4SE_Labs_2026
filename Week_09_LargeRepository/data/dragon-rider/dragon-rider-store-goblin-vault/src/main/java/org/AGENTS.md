# org

Top-level Java package folder (`org/`) of the `dragon-rider-store-goblin-vault` module. It holds no classes itself and only leads to the `org.dragonrider` store code.

## Files

- None directly in this folder.

## Subfolders

- `dragonrider/`: Package root for the `org.dragonrider` store module. It has no Java classes of its own. Look here only to reach `dragonrider/goblinvault/`, which holds the GOBLINVAULT (HBase) connection and configuration code. Its AGENTS.md is the starting point for that layer.

## Gotchas

- Do not expect Java classes in this folder. Classes such as `GoblinVaultConnection` and `GoblinVaultConstants` live under `org/dragonrider/goblinvault/`.
- Work from the nested AGENTS.md files. `dragonrider/AGENTS.md` describes the `goblinvault/` subfolder, and that file in turn describes its `mapper/` and `store/` subfolders.
