# main

Main (non-test) sources for the `dragon-rider-store-knot-weaver` module, following the standard Maven `src/main` layout. This folder contains no files of its own; the Java code is under `java/`.

## Files directly in this folder

None.

## Subfolders

- `java/`: Main Java source root (`src/main/java`) containing the `org.dragonrider` package tree. Look here for production Java classes. See `java/AGENTS.md`.

## Gotchas

- Put production Java code under `java/`, in folders that match each class's `package` declaration. Test code belongs in the module's `src/test` folder, not here.
- For store and Neo4j knotweaver details, go to `java/org/dragonrider/AGENTS.md` and `java/org/dragonrider/knotweaver/AGENTS.md`.
