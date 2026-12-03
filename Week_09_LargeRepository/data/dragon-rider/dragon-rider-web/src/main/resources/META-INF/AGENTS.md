# META-INF

This is the `META-INF` resource directory of the `dragon-rider-web` module (`src/main/resources`). Maven copies its contents into the packaged output under `META-INF/`. In this snapshot it contains no files of its own, only the `tags` subfolder.

## Files

None directly in this folder.

## Gotchas

- Packaged `META-INF` metadata is copied from this directory during the build, so edits here affect the artifact, not just the source tree.
- The JSP tag library descriptor is in `tags/`, not here. Its `uri` and `short-name` are used by JSP `<%@ taglib %>` directives, so read `tags/AGENTS.md` before changing them.
- Tag handler classes are not in this folder. Search the `dragon-rider-web` module for the class names declared in the `.tld`.

## Subfolders

- `tags/`: contains `dragon-rider.tld`, the JSP tag library descriptor for `dragon-rider-web`. Look here when you need to change, register, or debug custom JSP tags. See `tags/AGENTS.md`.
