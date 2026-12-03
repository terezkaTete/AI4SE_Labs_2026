# java

Java source root for the `dragon-rider-store-council-seal` module (Maven layout `src/main/java`). This folder holds no classes itself. All module code is in the package tree under `org/`.

## Files

- None directly in this folder.

## Subfolders

- `org/`: Root of the package tree `org.dragonrider`, which holds all module code. Start here for any code change, then see `org/AGENTS.md`.

## Gotchas

- Maven compiles everything under this folder as main sources of the module. Add new Java files here (under the matching package path), not in `src/test/java` or other modules.
- Each Java file's `package` declaration must match its directory path below `src/main/java`, for example `org/dragonrider/councilseal/` for `org.dragonrider.councilseal`.
- Nothing in this folder is instantiated directly. Look in `org/dragonrider/` for classes.
- `new CouncilSealConnection(...)` contacts Consul immediately through `statusClient().getPeers()` and fails or hangs without a reachable Consul agent.
- `CouncilSealConnection.getValue` throws `IllegalArgumentException` for a missing key and never returns null. Call `existKey` first when absence is expected.
- Keys in `DRAGONRIDER/FEATURES_DICTIONARY` and `DRAGONRIDER/PROPERTIES_DICTIONARY` must stay in sync with what exists in Consul.
