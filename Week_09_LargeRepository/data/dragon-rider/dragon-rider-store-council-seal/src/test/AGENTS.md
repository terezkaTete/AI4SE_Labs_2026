# test

Test sources and resources for the `dragon-rider-store-council-seal` module. This folder has no files of its own. It splits into a Java test source root and a resources folder.

## Files

- None directly in this folder.

## Subfolders

- `java/`: Test source root for the module's Java tests. It has no test classes itself. Its `org/` subtree holds the `org.dragonrider` test packages. See `java/AGENTS.md`.
- `resources/`: Test resources, including a sample `dragon-rider.xml` that exercises feature and property parsing against `dragon-rider-1.4.0.xsd`. Its AGENTS.md describes the file as belonging to the dragon-rider core module. Look here when a test needs that XML fixture. See `resources/AGENTS.md`.

## Gotchas

- No code or config lives directly in this folder, so no folder-level gotchas apply.
- CouncilSeal store test setup (`@Ignore` annotations, port `8800`, and the `dragonrider.xml` classpath requirement) is documented in `java/org/dragonrider/cache/store/AGENTS.md`. Read it before running or changing those tests.
- `resources/dragon-rider.xml` references its schema by a relative path (`../../main/resources/dragon-rider-1.4.0.xsd`). Schema validation only works when the file is read from its position in the source tree.
- The XML fixture has duplicate `fixedValues` entries (`EAST` appears three times in `a` and `regionIdentifier`). Tests that count allowed values must account for them.
