# terracotta

This folder is the test-source package for Terracotta-backed storage under `org/dragonrider/terracotta`. It holds no test classes itself; the actual tests live in the `it` subfolder.

## Files

- No files directly in this folder.

## Subfolders

- `it/`: Integration test for the RavenRoost store backed by a Terracotta server (`RelicVaultTerracottaTestIT`). Look here for Terracotta test setup, server URL, and cache configuration. The class is `@Ignore`d by default and needs a server on `localhost:9510`.

## Gotchas

- Nothing in this folder itself needs configuring. For Terracotta test behavior, see `it/AGENTS.md`.
