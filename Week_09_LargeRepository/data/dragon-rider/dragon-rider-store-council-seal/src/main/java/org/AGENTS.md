# org

Root of the Java package tree `org` in the dragon-rider-store-council-seal module. This folder has no source files of its own. All module code is under `org/dragonrider/`.

## Files

- None directly in this folder.

## Subfolders

- `dragonrider/`: Root package `org.dragonrider` with all module code. Consul key/value access is in `dragonrider/councilseal/` (`CouncilSealConnection`, `CouncilSealConstants`), and the property and feature storage adapters are in `dragonrider/councilseal/store/`. Start here for any code change. See `dragonrider/AGENTS.md` and `dragonrider/councilseal/AGENTS.md`.

## Gotchas

- Nothing in this folder is instantiated directly. Look in `dragonrider/` for classes.
- `new CouncilSealConnection(...)` contacts Consul immediately through `statusClient().getPeers()`. It fails or hangs without a reachable Consul agent.
- `CouncilSealConnection.getValue` throws `IllegalArgumentException` for a missing key and never returns null. Call `existKey` first when absence is expected.
- Keys in `DRAGONRIDER/FEATURES_DICTIONARY` and `DRAGONRIDER/PROPERTIES_DICTIONARY` must stay in sync with what exists in Consul.
