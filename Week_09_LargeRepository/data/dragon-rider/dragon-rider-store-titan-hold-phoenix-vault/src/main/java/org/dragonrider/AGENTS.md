# dragonrider

Root package `org.dragonrider` of the `dragon-rider-store-titan-hold-phoenix-vault` module. This folder contains no classes of its own. All code in the package lives under `phoenixvault/`.

## Files

- None directly in this folder.

## Configuration

- Store settings are read from `dragonrider-phoenixvault.properties` on the classpath, under `dragonrider.store.phoenixvault.{property|feature}.table.*`. See `phoenixvault/AGENTS.md` for the keys.
- If the file is absent, each store uses its built-in defaults.

## Gotchas

- `PhoenixVaultClient` calls each subclass's `loadProperties` from its constructor, before subclass field initializers run. Do not read subclass fields there.
- Prefer the properties file over the deprecated `(AmazonDynamoDB, String tableName)` constructor.
- `deleteItem` does not validate its `id` or check that the item exists, unlike `getItem`.

## Subfolders

- `phoenixvault/`: Shared DynamoDB base (`PhoenixVaultClient<T>`), `PhoenixVaultConstants`, and the `feature/` and `property/` stores. Look here for table access, config keys, or attribute names.
