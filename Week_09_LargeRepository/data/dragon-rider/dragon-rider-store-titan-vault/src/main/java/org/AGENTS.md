# org

Java package root for `org` in the `dragon-rider-store-titan-vault` module. It holds no classes itself. All code is under the `dragonrider/` subpackage.

## Files

- None directly in this folder.

## Subfolders

- `dragonrider/`: Root package for `org.dragonrider`, with no Java files of its own. Look here to find the TitanVault (Couchbase) backend, which lives in `titanvault/`.
  - `titanvault/`: Couchbase connection and configuration (`TitanVaultConnection`, `TitanVaultConstants`). Look here for cluster nodes, bucket names, passwords, and default ports. Its AGENTS.md also covers the `store/` and `mapper/` subfolders.

## Referenced packages (outside this folder)

- `org.dragonrider.audit.Event`: default audit view name in `TitanVaultConstants.DEFAULT_AUDIT_VIEWTNAME`.
- `org.dragonrider.utils.Util`: used by `TitanVaultConnection`.

## Gotchas

- Do not look for classes directly in this folder. Follow `dragonrider/` and then `titanvault/`.
- Known Couchbase issues are documented in `dragonrider/titanvault/AGENTS.md`:
  - `initCluster()` has no synchronization.
  - The `nodes(...)` set is shared.
  - Some Javadoc labels were copy-pasted and are wrong.
- Read `titanvault/AGENTS.md` and its subfolder AGENTS.md files before changing Couchbase behavior.
