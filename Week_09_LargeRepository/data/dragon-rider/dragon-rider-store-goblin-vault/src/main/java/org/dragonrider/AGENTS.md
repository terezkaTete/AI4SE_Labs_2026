# dragonrider

Package root for the `org.dragonrider` store module in `dragon-rider-store-goblin-vault`. This folder has no Java classes of its own. The code lives in the `goblinvault/` subfolder.

## Files

- None directly in this folder.

## Subfolders

- `goblinvault/`: Connection and configuration layer for the GOBLINVAULT (HBase) store. It contains `GoblinVaultConnection` (HBase `Configuration`, connectivity checks, table creation and truncation) and `GoblinVaultConstants` (config keys, table, column-family, and qualifier names). Look here for connection setup, config keys, or table names. Its own AGENTS.md describes the `mapper/` and `store/` subfolders.
