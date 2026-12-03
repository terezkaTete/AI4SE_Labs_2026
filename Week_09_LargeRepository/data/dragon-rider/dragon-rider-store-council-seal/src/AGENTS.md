# src

Source root for the `dragon-rider-store-council-seal` module, split into `main/` (production code and resources) and `test/` (tests and test fixtures). This folder has no files of its own, so work happens in the subfolders.

## Files

- None directly in this folder.

## Subfolders

- `main/`: Main sources and resources (Maven `src/main`). Its only subfolder is `java/`, the Java source root. Read `main/AGENTS.md` and then `main/java/AGENTS.md` before changing production code.
- `test/`: Test sources and resources (Maven `src/test`). Contains `java/`, the test source root with the `org.dragonrider` test packages, and `resources/`, which holds the `dragon-rider.xml` fixture. Read `test/AGENTS.md` before writing or running tests.

## Gotchas

- Production code goes under `main/java/` and test code under `test/java/`. Do not put test classes in `main`.
- No code or config lives directly in `src`, so there are no folder-level gotchas here.
- CouncilSeal store tests need the setup in `test/java/org/dragonrider/cache/store/AGENTS.md`: `@Ignore` annotations, port `8800`, and the `dragonrider.xml` classpath requirement.
- The XML fixture at `test/resources/dragon-rider.xml` references its schema by a relative path (`../../main/resources/dragon-rider-1.4.0.xsd`). Schema validation only works when the file is read from its position in the source tree.
- The fixture contains duplicate `fixedValues` entries (`EAST` appears three times in `a` and `regionIdentifier`). Tests that count allowed values must account for them.
