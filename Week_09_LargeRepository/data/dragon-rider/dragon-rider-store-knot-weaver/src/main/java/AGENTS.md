# java

Main Java source root for the `dragon-rider-store-knot-weaver` module (`src/main/java`). This folder contains no Java files of its own. All code lives in package folders below it, currently `org/`.

## Files directly in this folder

None.

## Subfolders

- `org/`: Top-level package folder for the `org.dragonrider` tree. It contains no classes itself. Look here to navigate to the package code. See `org/AGENTS.md`.

## Gotchas

- Java package names follow folder paths under this root. A class file placed directly here would have no package, so put new code in a folder that matches its `package` declaration.
- Store-specific details are in deeper files: `org/dragonrider/AGENTS.md` and `org/dragonrider/knotweaver/AGENTS.md`.
- Renaming enum values or key constants in the knotweaver code can break existing Neo4j data. Query parameters use the `{name}` placeholder form, not `$name`.
