# main

Maven main source tree for the `dragon-rider-store-titan-vault` module. It holds production code only, with no resources or classes directly in this folder. All Java code is under `java/`.

## Files

- None directly in this folder.

## Subfolders

- `java/`: Java source root (`src/main/java` layout). Contains no classes itself. Go to `java/org/dragonrider/titanvault/` for the Couchbase (TitanVault) code, and read the AGENTS.md files along that path first.

## Gotchas

- This folder is a pass-through. Do not search it for classes; navigate to `java/`, then follow the package path `org/dragonrider/`.
- Before changing Couchbase behavior, read `java/org/dragonrider/titanvault/AGENTS.md` and the AGENTS.md files of its `store/` and `mapper/` subfolders.
- Known issues recorded in `titanvault/AGENTS.md`:
  - `initCluster()` has no synchronization.
  - The `nodes(...)` set is shared.
  - Some Javadoc labels were copy-pasted and are wrong.
- External dependencies used by the TitanVault code:
  - `org.dragonrider.audit.Event`. The default audit view name is `TitanVaultConstants.DEFAULT_AUDIT_VIEWTNAME`.
  - `org.dragonrider.utils.Util`, used by `TitanVaultConnection`.
