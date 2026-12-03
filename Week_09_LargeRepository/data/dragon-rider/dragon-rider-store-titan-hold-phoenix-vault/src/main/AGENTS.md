# main

Main source tree of the `dragon-rider-store-titan-hold-phoenix-vault` Maven module. It contains the Java source root and the DynamoDB table definitions for the phoenix vault store, and holds no files of its own.

## Files

- None directly in this folder.

## Subfolders

- `java/`: Java source root (`src/main/java`) with all application code, in package `org.dragonrider`. Look here for store classes such as `PhoenixVaultClient<T>` and `PhoenixVaultConstants`. See `java/AGENTS.md`.
- `config/`: JSON CreateTable request bodies for the `dragonridergonriderfeatures` and `dragonridergonriderproperties` tables. Look here for key schemas, GSI definitions, or throughput settings. See `config/AGENTS.md`.

## Gotchas

- The `config/` files are table schemas only. Nothing in this folder configures application code, so Java access code for these tables lives under `java/`.
- Table and index names are hardcoded in the `config/` files. Any Java code that refers to these tables must use the same names.
- Changing a table's key schema or GSI after creation generally requires recreating the table, so edit `config/` files only for new tables or migrations.
- For instantiation, config keys, and thread-safety details, read `java/AGENTS.md` and the AGENTS.md files below it.
