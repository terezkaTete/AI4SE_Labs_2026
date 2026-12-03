# java

Root of the test source tree for the `dragon-rider-webapi-gryphon-codex` module (`src/test/java`). This folder holds no test classes itself. It only contains the `org/` package prefix, which leads to the `org.dragonrider` tests.

## Files

None. This folder contains only subfolders.

## Subfolders

- `org/`: Package prefix `org` of the test tree, which contains the `dragonrider/` test root for `org.dragonrider` and its `web/` tests. Look here for any test under the `org` package. See `org/AGENTS.md`.

## Gotchas

- Do not add test classes directly to this folder. Put each test under the directory that matches its `package` declaration, for example `org/dragonrider/web/...` for `org.dragonrider.web`.
- Check the `package` line of a test file before locating a class by its path. The file `web/api/test/ApiKeyBeanTest.java` under `dragonrider/` declares `org.dragonrider.web.api.filter`, so its path and package differ.
- Embedded test servers in the `web` tree use hardcoded endpoints. Changing shared server setup in `dragonrider/web/api/test/it/` also affects the store tests. See `org/AGENTS.md`, `dragonrider/AGENTS.md`, and their subfolder files for details.
- Keep the Apache License 2.0 `#%L` header in new test files, as the existing tests do.
