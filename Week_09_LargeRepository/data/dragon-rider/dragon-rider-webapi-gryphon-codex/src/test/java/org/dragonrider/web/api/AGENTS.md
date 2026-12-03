# api

This folder holds the test sources for the `org.dragonrider.web.api` package in the `dragonrider-webapi-gryphoncodex` module. It has no test classes of its own; all tests live in the `test/` subfolder.

## Files

No files are directly in this folder.

## Subfolders

- `test/`: Root test package `org.dragonrider.web.api.test`, with JUnit 4 tests for `ApiKey`, Basic-auth Base64 encoding, and Jackson marshalling, plus the sample JAX-RS application (`SampleDragonRiderJersey2Application`). Look here for any test in this package. Its subfolders `embedded/`, `filter/`, and `it/` are covered by the `test/AGENTS.md` file.

## Gotchas

- Put new test classes in `test/` (or a deeper subfolder), not in this folder. This folder only groups packages.
- `test/ApiKeyBeanTest.java` declares package `org.dragonrider.web.api.filter`, which does not match its directory. Check package declarations before relying on the directory layout to find a class.
- Port `3388` and host `localhost` are hardcoded in `SampleDragonRiderJersey2Application` and in `test/embedded/`. Parallel test runs on one host will collide.
- `test/JacksonMarshallingTest` depends on `DragonRiderJacksonMapper` in `org.dragonrider.web.api`, which is in the main sources, not in this test tree.
- Test files carry an Apache License 2.0 `#%L` header. Keep it in new files.
