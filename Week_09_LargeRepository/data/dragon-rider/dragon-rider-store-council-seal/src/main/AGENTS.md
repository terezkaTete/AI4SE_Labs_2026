# main

Main sources and resources for the `dragon-rider-store-council-seal` module (Maven layout `src/main`). This folder holds no files of its own. Its only subfolder is `java/`, which is the Java source root.

## Files

- None directly in this folder.

## Subfolders

- `java/`: Java source root (`src/main/java`). Contains the `org/` package tree with all module code. Read `java/AGENTS.md` before changing Java code.

## Gotchas

- Code under this folder is compiled by Maven as main sources of the module. Test code does not belong here.
- Put new Java files under `java/` at the path matching their package, not directly in `src/main`.
- Nothing in this folder can be instantiated directly. See `java/AGENTS.md` and `java/org/AGENTS.md` for the classes and their gotchas.
