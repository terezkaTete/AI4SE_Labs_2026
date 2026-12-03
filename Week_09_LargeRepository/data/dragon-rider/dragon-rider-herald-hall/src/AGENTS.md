# src

This folder is the `src` root of the `dragon-rider-herald-hall` module. It contains the production code (`main/`), the tests and test resources (`test/`), and the license header template (`license/`). It has no files of its own.

## Files

- None directly in this folder.

## Subfolders

- `main/`: Production source tree. All Java code is under `main/java/`, in the `org.dragonrider.heraldhall` package tree. The entry point is `org.dragonrider.heraldhall.MainHeraldHall.main(String[])`. Read `main/AGENTS.md`, then `main/java/AGENTS.md`.
- `test/`: Test source and resources. Java tests are under `test/java/`, including the Herald Hall CLI tests in `org/dragonrider/heraldhall/`. Spring XML test config and the features definition are under `test/resources/`. Read `test/AGENTS.md` when writing or debugging tests.
- `license/`: License header template (`header.ftl`) and license settings (`licenses.properties`). Read `license/AGENTS.md` before changing header text or license configuration.

## Gotchas

- Pick the subfolder by purpose: production code goes in `main/`, tests in `test/`, and header changes in `license/`.
- Test packages mirror production packages. Add a new test at the matching `org/` path under `test/java/`.
- The config file names differ between folders. `main/AGENTS.md` names `dragonrider-heraldhall-config.xml` as the config that must be on the classpath. `test/AGENTS.md` lists `dragon-rider-herald-hall-config.xml` under `test/resources/`, but says tests under `org/dragonrider/` need `dragonrider-heraldhall-config.xml`. Confirm which file is actually on the classpath before debugging bean loading.
- The features file `dragon-rider-herald-hall-features.xml` must be on the classpath under that exact name. `DragonRider` and `InMemoryRelicVault` beans load it by relative name.
- `main/AGENTS.md` says objects are created directly in code, not by a container, but the Spring config must still be on the classpath.
- In `test/`, the base test class sets `System.out` and `System.err` to `null` after each class. Don't rely on console output in tests that run after that point.
- Test credentials in `test/resources` are plain text (`admin`/`admin`, `clu`/`clu`). Don't reuse them outside tests.
- The features file header names `dragon-rider-core`, though the file is in `dragon-rider-herald-hall`. The header was copied from another module, so don't use it to identify the module.
- In `license/header.ftl`, placeholders `${file.name}` and `${projectName}` are case-sensitive, and blank lines are part of every rendered header. Check the output on one file before applying a change widely.
