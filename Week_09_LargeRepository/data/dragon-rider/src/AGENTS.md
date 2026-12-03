# src

This folder is the source root of the dragon-rider repository. It has no files of its own. Its only subfolder with documented contents is `license/`, which holds licensing resources.

## Files

None directly in this folder.

## Subfolders

- `license/`: Licensing resources: `licenses.properties` (license IDs mapped to display names) and `apache_v2/` (Apache License 2.0 text and source header). Look here when you need license metadata or the header to copy into new source files. See `license/AGENTS.md`.

## Gotchas

- `src` contains no Java code of its own. Nothing in `license/` is compiled or executed by the Maven build.
- `license/licenses.properties` is read with standard Java properties parsing. The entry `apache_v2= Apache 2` has a space after `=`. Java `Properties` strips leading whitespace from values, so the loaded value should be `Apache 2`. Check the reading code before relying on the exact string, since it is not in this folder.
- Do not edit `license/apache_v2/license.txt`.
