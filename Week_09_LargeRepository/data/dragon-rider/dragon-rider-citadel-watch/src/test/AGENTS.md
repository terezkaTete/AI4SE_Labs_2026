# test

Test-source root for the `dragon-rider-citadel-watch` module (`src/test`). It contains no test files of its own. Test code lives in `java/`, and the Spring and DragonRider configuration used by tests lives in `resources/`.

## Files directly in this folder

None.

## Subfolders

- `java/`: Test source tree. All Java test classes live under `org/dragonrider/`, including the `citadelwatch` JUnit 4 and Spring tests such as `DRAGONRIDERMBeanTest`. Look here for test code. See `java/AGENTS.md`.
- `resources/`: Spring context `applicationContext-dragon-rider-citadel-watch-test.xml` and DragonRider feature definitions in `test-dragon-rider-citadel-watch.xml`. Look here when debugging Spring wiring, JMX export, or feature enablement in tests. See `resources/AGENTS.md`.

## Gotchas

- Both `java/` and `resources/` must be on the test classpath. Tests fail to load their configuration if either is missing.
- The package names differ between the two subtrees. `java/AGENTS.md` uses `org.dragonrider...`, while the XML in `resources/` uses `org.dragon-rider...`. Hyphens are not valid in Java package names, so verify the actual class and package names before editing either subtree.
- The Spring context filename also differs. `java/AGENTS.md` refers to `applicationContext-dragonrider-citadelwatch-test.xml`, which is not in the tree, and `resources/` contains `applicationContext-dragon-rider-citadel-watch-test.xml`. Confirm which file the tests actually load.
- Run and debug tests from the package folder that owns them, not from this folder.
