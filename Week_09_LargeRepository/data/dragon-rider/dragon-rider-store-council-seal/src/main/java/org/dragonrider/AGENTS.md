# dragonrider

Root package `org.dragonrider` of the dragon-rider-store-council-seal module. This folder has no source files of its own, so the code lives in subpackages. Work in the subfolder that matches your task.

## Files

- None directly in this folder.

## Subfolders

- `councilseal/`: Consul-backed key/value access. `CouncilSealConnection` (a `KeyValueDriver<String, String>`) wraps a `com.orbitz.consul.Consul` client, and `CouncilSealConstants` defines the `DRAGONRIDER/` key prefixes. Look here for anything that reads, writes, or deletes Consul keys, or that changes the key layout. It also contains `store/`, the property and feature storage adapters. See `councilseal/AGENTS.md`.

## Gotchas

- This folder has no classes to instantiate. Constructor and runtime behavior is in `councilseal/AGENTS.md`.
- `new CouncilSealConnection(...)` contacts Consul immediately through `statusClient().getPeers()`. Creating it without a reachable Consul agent fails or hangs.
- `CouncilSealConnection.getValue` throws `IllegalArgumentException` for a missing key and never returns null. Call `existKey` first when absence is expected.
- Keys listed in `DRAGONRIDER/FEATURES_DICTIONARY` and `DRAGONRIDER/PROPERTIES_DICTIONARY` must stay in sync with what exists in Consul.
