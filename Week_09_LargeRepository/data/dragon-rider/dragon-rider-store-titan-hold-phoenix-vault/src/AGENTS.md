# src

This folder is the source root for the `dragon-rider-store-titan-hold-phoenix-vault` Maven module. It holds no files of its own and divides into the main application code, the test sources, and the Maven site skin.

## Important files

- None directly in this folder.

## Subfolders

- `main/`: Application code (`main/java/`, package `org.dragonrider`) and DynamoDB table definitions (`main/config/`). Look here for store classes such as `PhoenixVaultClient<T>` and `PhoenixVaultConstants`. See `main/AGENTS.md`.
- `test/`: Test sources (`test/java/org/dragonrider/`) and test configuration (`test/resources/`, including `dragon-rider-phoenix-vault.properties`). Look here for tests or test settings. See `test/AGENTS.md`.
- `site/`: Maven site skin. Its Velocity template `dragon-rider-site.vm` defines the link, image, banner, navigation, breadcrumb, and menu macros. Look here to change generated site rendering or static site assets. See `site/AGENTS.md`.

## Gotchas

- Nothing in this folder is read directly. Make changes in the subfolder that owns the code or resource.
- Java application code goes under `main/java/` and test code under `test/java/`. Package directories must match each class's package declaration.
- Table and index names are hardcoded in `main/config/`. Java code and test properties that refer to these tables must use the same names.
- The `dragon-rider.store.phoenix-vault.*` keys in `test/resources/dragon-rider-phoenix-vault.properties` are read by test code. Renaming a key without updating that code can cause silent fallback to defaults or a startup failure.
- `site/dragon-rider-site.vm` depends on variables supplied by the Maven site renderer and cannot be rendered on its own. Its source was truncated, so read the full file before editing the `menuItem` macro.
- For instantiation, configuration, lifecycle, and thread-safety details, read the AGENTS.md files in each subfolder.
