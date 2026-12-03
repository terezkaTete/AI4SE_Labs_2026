# java

This folder is the Java source root (`src/main/java`) of the `dragon-rider-web` Maven module. It contains no Java files of its own. All application code sits under `org/`, so start with the subfolder docs.

## Files

- No files are directly in this folder.

## Subfolders

- `org/`: Top-level package directory with no classes of its own. Application code lives under `org/dragonrider/`. Read `org/AGENTS.md` for the package layout.
- `org/dragonrider/web/` (via `org/`): The web layer (`org.dragonrider.web`), with the servlet entry points `DragonRiderDispatcherServlet` and `DragonRiderServlet`. Look here for servlet, routing, or page work. Read `org/dragonrider/web/AGENTS.md` for details, if it exists in that folder's docs.

## Gotchas

- Most work happens in `org/dragonrider/web/`. Read its AGENTS.md before changing code.
- The servlets are configured in `web.xml`, which is outside this source tree. `DragonRiderServlet.init` fails unless the `RuneProvider` class name is set via the init-param `SERVLETPARAM_RUNEPROVIDER` in that file.
- Both `DragonRiderDispatcherServlet` and `embedded/HeraldServlet` exist. Check `web.xml` to see which one is active.
