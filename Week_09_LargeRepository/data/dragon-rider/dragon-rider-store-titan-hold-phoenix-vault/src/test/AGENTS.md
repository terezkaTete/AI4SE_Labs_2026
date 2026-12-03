# test

Test sources and test resources for the `dragon-rider-store-titan-hold-phoenix-vault` module. This folder holds no files of its own. Test code lives under `java/` and test configuration under `resources/`.

## Important files

None directly in this folder.

## Subfolders

- `java/`: Root test source tree (Java package directories). Tests are under `java/org/`, starting at `java/org/dragonrider/`. See `java/AGENTS.md`.
- `resources/`: Test configuration. Contains `dragon-rider-phoenix-vault.properties`, which sets Phoenix Vault table names and billing for tests. See `resources/AGENTS.md`.

## Gotchas

- Put test classes under `java/` and test configuration under `resources/`. Nothing in this folder is read directly.
- Java package directories under `java/` must match each class's package declaration.
- The `dragon-rider.store.phoenix-vault.*` keys in `resources/dragon-rider-phoenix-vault.properties` are read by the test code, so renaming a key without updating that code can cause silent fallback to defaults or a startup failure.
- The properties file uses `PROVISIONED` billing, so its `.rcu` and `.wcu` values apply. Switching to a pay-per-request mode makes them ignored.
- Keep the Apache 2.0 license header in `dragon-rider-phoenix-vault.properties` when editing it.
