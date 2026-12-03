# java

Java source root for the `dragon-rider-store-titan-vault` module (Maven layout `src/main/java`). This folder holds no classes. All code lives under `org/`.

## Files

- None directly in this folder.

## Subfolders

- `org/`: Package root for `org`. It contains no Java files and leads to `org/dragonrider/`, where the TitanVault (Couchbase) code is. Read its AGENTS.md before working in the subtree.

## Gotchas

- Do not look for classes in this folder. Follow the package path: `org/dragonrider/` and then `org/dragonrider/titanvault/`.
- Read `org/dragonrider/titanvault/AGENTS.md`, and the AGENTS.md files of its `store/` and `mapper/` subfolders, before changing Couchbase behavior.
- Known issues documented in `titanvault/AGENTS.md`:
  - `initCluster()` has no synchronization.
  - The `nodes(...)` set is shared.
  - Some Javadoc labels were copy-pasted and are wrong.
- Classes referenced from outside this subtree:
  - `org.dragonrider.audit.Event`: the default audit view name is in `TitanVaultConstants.DEFAULT_AUDIT_VIEWTNAME`.
  - `org.dragonrider.utils.Util`: used by `TitanVaultConnection`.
