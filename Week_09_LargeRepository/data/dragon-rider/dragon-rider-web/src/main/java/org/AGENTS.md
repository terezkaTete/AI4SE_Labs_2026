# org

This folder is the top-level `org` package directory of the `dragon-rider-web` module. It holds no Java classes or files of its own. All application code is under `org/dragonrider/`.

## Files

- No files are directly in this folder.

## Subfolders

- `dragonrider/`: The `org.dragonrider` package root. It has no classes of its own. Read `dragonrider/AGENTS.md` for the package layout and pointers.
- `dragonrider/web/`: The web layer (`org.dragonrider.web`), reached through `dragonrider/`. It contains the servlet entry points `DragonRiderDispatcherServlet` and `DragonRiderServlet`, plus subfolders for beans, controllers, Thymeleaf, JSP tags, and utilities. Look here for servlet, routing, or page work. Read `dragonrider/web/AGENTS.md` for details.

## Gotchas

- Most work in this tree happens in `dragonrider/web/`. Read its AGENTS.md before changing code.
- The servlets are configured in `web.xml`, which is outside this folder. `DragonRiderServlet.init` fails unless the `RuneProvider` class name (`SERVLETPARAM_RUNEPROVIDER`) is set as an init-param there.
- Both `DragonRiderDispatcherServlet` and `embedded/HeraldServlet` exist. Check `web.xml` to see which one is active.
