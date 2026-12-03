# dragonrider

This folder is the `org.dragonrider` package root of the `dragon-rider-web` module. It has no Java classes of its own; all web-layer code lives in the `web/` subpackage.

## Files

- No source files directly in this folder. The only package Javadoc is in `web/package-info.java`.

## Subfolders

- `web/`: The web layer (`org.dragonrider.web`). Contains the servlet entry points (`DragonRiderDispatcherServlet`, `DragonRiderServlet`) and subfolders for beans, controllers, Thymeleaf, JSP tags, and utilities. Look here for any servlet, routing, or page work. Read `web/AGENTS.md` for details.

## Gotchas

- Work in this folder usually means working in `web/`. Read `web/AGENTS.md` before changing code.
- The servlets are configured in `web.xml`, which is outside this folder. Init-params such as the `RuneProvider` class name (`SERVLETPARAM_RUNEPROVIDER`) must be set there, or `DragonRiderServlet.init` fails.
- Both `DragonRiderDispatcherServlet` and `embedded/HeraldServlet` exist. Check `web.xml` to see which one is active.
