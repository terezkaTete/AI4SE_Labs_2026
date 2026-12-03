# main

Source root (`src/main`) of the `dragon-rider-web` Maven module. This folder has no files of its own. Production Java code and classpath resources are in the subfolders.

## Files

- No files are directly in this folder.

## Subfolders

- `java/`: Java source root containing the `org.dragonrider` packages. The web layer with the servlets is in `org/dragonrider/web/`. Read `java/AGENTS.md` first.
- `resources/`: Classpath resources, including message bundles, embedded Bootstrap and jQuery assets, HTML page skeletons, `dragon-rider.xml`, and `jetty.xml`. Its subfolders are `static/`, `views/`, and `META-INF/`. Read `resources/AGENTS.md` first.

## Gotchas

- The servlets are declared in `web.xml`, which is not in this source tree. `DragonRiderServlet.init` fails unless the init-param `SERVLETPARAM_RUNEPROVIDER` is set to the `RuneProvider` class name.
- `DragonRiderDispatcherServlet` and `embedded/HeraldServlet` both exist. Check `web.xml` to see which one is active.
- Everything under `resources/` is copied to the classpath at build time. Edits to properties or XML files take effect only after a rebuild.
- The `{SERVLET_CONTEXT}` tokens in the standalone HTML files and the `?rsc=css` / `?rsc=js` mappings are resolved by server code outside `resources/`. Verify that code before renaming `dragon-rider-embedded.*` or changing those tokens.
