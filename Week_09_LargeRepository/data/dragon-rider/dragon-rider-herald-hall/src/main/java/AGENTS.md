# java

This folder is the Java source root (`src/main/java`) of the `dragon-rider-herald-hall` module. It holds no Java files directly; all code lives under the package tree beneath `org/`.

## Files

- No files are directly in this folder.

## Subfolders

- `org/`: the `org` package root. It contains no Java files and only leads to `org/dragonrider/`. Look here to find the package path or to start navigating into the code.

## Gotchas

- Java packages map to folders. The package `org.dragonrider.heraldhall` lives at `org/dragonrider/heraldhall/` under this folder.
- The program entry point is `org.dragonrider.heraldhall.MainHeraldHall.main(String[])`, per `org/dragonrider/AGENTS.md`. Start there when tracing program flow.
- Nothing in this package is injected. Objects are created directly in code, not by a container.
- The Spring config `dragonrider-heraldhall-config.xml` must be on the classpath, per `org/dragonrider/heraldhall/AGENTS.md`. See that file for details.
