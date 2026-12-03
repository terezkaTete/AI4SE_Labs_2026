# main

This folder is the `src/main` tree of the `dragon-rider-herald-hall` module, the production (non-test) source root. It has no files of its own, and all Java code is under `java/`.

## Files

- No files are directly in this folder.

## Subfolders

- `java/`: the Java source root (`src/main/java`). It contains the `org.dragonrider.heraldhall` package tree. Look here for any Java class in this module. See `java/AGENTS.md`.

## Gotchas

- Start in `java/` for code. Nothing in this folder is compiled or loaded directly.
- The program entry point is `org.dragonrider.heraldhall.MainHeraldHall.main(String[])`, per `java/AGENTS.md`.
- Nothing is injected. Objects are created directly in code, not by a container.
- The Spring config `dragonrider-heraldhall-config.xml` must be on the classpath, per `java/AGENTS.md`.
