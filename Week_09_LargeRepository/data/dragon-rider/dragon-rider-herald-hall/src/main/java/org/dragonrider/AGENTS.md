# dragonrider

This folder is the `org.dragonrider` package root in the `dragon-rider-herald-hall` module. It has no source files of its own. Its only content is the `heraldhall` subpackage, which holds the interactive `dragonrider` console.

## Files

- No files are directly in this folder.
- `heraldhall` uses `org.dragonrider.DragonRider`, `RelicVault` and `PropertyStore`. This folder's context does not describe those classes.

## Subfolders

- `heraldhall/`: the interactive `dragonrider` command-line console. It contains command dispatch, option definitions and terminal output. Look here for console commands, prompts, option parsing or display changes. Its own AGENTS.md also covers its nested `ansi/` and `util/` folders.

## Gotchas

- The entry point is `heraldhall.MainHeraldHall.main(String[])`. Start there when tracing program flow.
- Nothing in this package is injected. Objects are created directly, and the Spring config `dragonrider-heraldhall-config.xml` must be on the classpath. See `heraldhall/AGENTS.md` for details.
