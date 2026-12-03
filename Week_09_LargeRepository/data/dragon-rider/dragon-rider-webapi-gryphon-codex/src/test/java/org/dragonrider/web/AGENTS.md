# web

Root test folder for the `org.dragonrider.web` test sources in the `dragonrider-webapi-gryphoncodex` module. It has no test classes of its own and only groups the `api` and `store` test packages.

## Files

No files are directly in this folder.

## Subfolders

- `api/`: Tests for the `org.dragonrider.web.api` package, including `ApiKey`, Basic-auth encoding, Jackson marshalling, the sample JAX-RS application, and the `embedded/`, `filter/`, and `it/` test packages. Look here for any API-layer test. See `api/AGENTS.md`.
- `store/`: JUnit 4 tests for the HTTP-backed `RelicVault` store (`RelicVaultHttpTest`), run against an embedded Jersey/Grizzly server. Look here for store tests. See `store/AGENTS.md`.

## Gotchas

- Put new test classes in the subfolder that matches their package (`api/` or `store/`), not in this folder.
- Embedded test servers use hardcoded endpoints: port `3388` on `localhost` under `api/test/`, and `localhost:9998` with context `/dragonrider` in `store/RelicVaultHttpTest`. The ports differ, but parallel runs of the same test on one host will collide.
- `store/RelicVaultHttpTestIT` extends `AbstractWebResourceTestIT` from `api/test/it/`. Changing that class's server setup or port also changes the store tests.
- `api/test/ApiKeyBeanTest.java` declares package `org.dragonrider.web.api.filter` although it sits in a different directory. Check the package declaration before locating a class by path.
- Test files carry an Apache License 2.0 `#%L` header. Keep it in new files.
