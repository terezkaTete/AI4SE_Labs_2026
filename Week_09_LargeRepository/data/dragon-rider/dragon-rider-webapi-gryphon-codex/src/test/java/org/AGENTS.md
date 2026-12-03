# org

Root of the test source tree for the `org` package prefix under `src/test/java` in the `dragon-rider-webapi-gryphon-codex` module. It has no test classes of its own and only groups the `org.dragonrider` test packages.

## Files

None. This folder contains only subfolders.

## Subfolders

- `dragonrider/`: Test root for the `org.dragonrider` package, which holds the `web/` test tree. Look here for tests under `org.dragonrider`. See `dragonrider/AGENTS.md`.

## Gotchas

- Do not add test classes directly to this folder. Place them under the directory that matches their `package` declaration, for example `dragonrider/web/...` for `org.dragonrider.web`.
- Check the `package` line of a test file before locating a class by its path. The file `web/api/test/ApiKeyBeanTest.java` under `dragonrider/` declares `org.dragonrider.web.api.filter`, so its path and package differ.
- Embedded test servers in the `web` tree use hardcoded endpoints. Changing shared server setup in `dragonrider/web/api/test/it/` also affects the store tests. See `dragonrider/AGENTS.md` and its subfolder files for details.
- Keep the Apache License 2.0 `#%L` header in new test files, as the existing tests do.
