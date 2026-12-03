# src

Source root of the `dragon-rider-web` Maven module, split into production code under `main/` and tests under `test/`. This folder has no files of its own, so the work happens in the subfolders.

## Files

- None directly in this folder.

## Subfolders

- `main/`: Production sources and classpath resources. Holds the `org.dragonrider` Java packages under `main/java/`, including the web layer in `org/dragonrider/web/`, and the resources under `main/resources/`. Read `main/AGENTS.md` first, then `main/java/AGENTS.md` or `main/resources/AGENTS.md` as needed.
- `test/`: Test resources root. Holds no files directly. Java tests live under `test/java/`, which mirrors the main package layout. Read `test/AGENTS.md` first, then `test/java/AGENTS.md`.

## Gotchas

- Place new tests under `test/java/` in the folder matching the main class's package. Do not put test classes in `test/` itself.
- Tests use JUnit 4, Mockito, and Spring's `MockPageContext`.
- Tests that verify `DragonRider` calls use a Mockito spy, so do not make `DragonRider` `final`.
- The servlets are declared in `web.xml`, which is not in this source tree. Check that file to see which servlet is active when `DragonRiderDispatcherServlet` and `embedded/HeraldServlet` both exist.
- `DragonRiderServlet.init` fails unless the init-param `SERVLETPARAM_RUNEPROVIDER` is set to a `RuneProvider` class name.
- Everything under `main/resources/` is copied to the classpath at build time. Changes to properties or XML files take effect only after a rebuild.
- The `{SERVLET_CONTEXT}` tokens and the `?rsc=css` / `?rsc=js` mappings are resolved by server code outside `main/resources/`. Verify that code before renaming `dragon-rider-embedded.*` or changing those tokens.
