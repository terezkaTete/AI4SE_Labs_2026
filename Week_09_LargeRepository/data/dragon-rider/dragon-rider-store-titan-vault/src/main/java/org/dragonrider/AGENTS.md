# dragonrider

Root package folder for `org.dragonrider`. It has no Java files of its own. Its code lives in subpackages, and the TitanVault (Couchbase) backend is under `titanvault/`.

## Files

- None directly in this folder.

## Subfolders

- `titanvault/`: Couchbase connection and configuration (`TitanVaultConnection`, `TitanVaultConstants`). Look here for cluster nodes, bucket names and passwords, and default ports. Its own AGENTS.md covers the `store/` and `mapper/` subfolders.

## Referenced packages

- `org.dragonrider.audit.Event`: used as the default audit view name in `TitanVaultConstants.DEFAULT_AUDIT_VIEWTNAME`.
- `org.dragonrider.utils.Util`: used by `TitanVaultConnection`.

## Gotchas

- Packages under `org.dragonrider` are reached through `titanvault/`. For Couchbase behavior, read `titanvault/AGENTS.md` and the AGENTS.md files of its subfolders.
- The Couchbase gotchas (no synchronization in `initCluster()`, shared `nodes(...)` set, copy-pasted Javadoc labels) are documented in `titanvault/AGENTS.md`.
