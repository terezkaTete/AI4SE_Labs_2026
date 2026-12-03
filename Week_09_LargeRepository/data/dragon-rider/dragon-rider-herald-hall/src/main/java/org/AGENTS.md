# org

This folder is the `org` package root of the `dragon-rider-herald-hall` module's `src/main/java` tree. It contains no Java files of its own, only the `dragonrider` package, which holds the code.

## Files

- No files are directly in this folder.

## Subfolders

- `dragonrider/`: the `org.dragonrider` package root. It contains no source files itself. Its `heraldhall/` subfolder holds the interactive `dragonrider` console. Look here when you need the package structure or the path to the console code. See `dragonrider/AGENTS.md` for details.

## Gotchas

- Java packages map to folders, so the package `org.dragonrider.heraldhall` lives at `org/dragonrider/heraldhall/` under this folder.
- The program entry point is `org.dragonrider.heraldhall.MainHeraldHall.main(String[])`, per `dragonrider/AGENTS.md`. Start there when tracing program flow.
- Nothing in this package is injected. Objects are created directly. The Spring config `dragonrider-heraldhall-config.xml` must be on the classpath. See `dragonrider/heraldhall/AGENTS.md` for the details.
