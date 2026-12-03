# dragonrider

Root test package for the `org.dragonrider` test sources of the `dragonrider-webapi-gryphoncodex` module. It contains no test classes itself and only groups the `web` test tree.

## Files

No files are directly in this folder.

## Subfolders

- `web/`: Test root for the `org.dragonrider.web` package, which holds the `api/` and `store/` test packages. Look here for any web-layer test. See `web/AGENTS.md`.

## Gotchas

- Place new test classes in the directory that matches their package declaration. Do not add classes directly to this folder.
- Check the `package` line of a test file before locating a class by its path. `web/api/test/ApiKeyBeanTest.java` declares `org.dragonrider.web.api.filter`, so its path and package differ.
- Embedded test servers in the `web` tree use hardcoded endpoints. Changing shared server setup in `web/api/test/it/` also affects the store tests. Details are in `web/AGENTS.md` and its subfolder files.
- Keep the Apache License 2.0 `#%L` header in new test files, as the existing tests do.
