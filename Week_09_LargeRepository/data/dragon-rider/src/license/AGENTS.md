# license

This folder holds licensing resources for the dragon-rider repository. It contains a properties file that maps license identifiers to display names and a subfolder with the Apache License 2.0 texts. No Java code lives here.

## Files

- `licenses.properties`: Maps license IDs to display names. Currently has one entry: `apache_v2= Apache 2`. Add new licenses as `<id>=<display name>` lines, using the same key naming style.

## Subfolders

- `apache_v2/`: Apache License 2.0 full text (`license.txt`) and standard source header (`header.txt`). Look here when you need the license text or the header to copy into new source files. Do not edit `license.txt`.

## Notes

- Nothing in this folder is compiled or executed by the Maven build. Its contents are reference and resource data only.
- The properties file uses the standard Java `key=value` format. Note the space after `=` in `apache_v2= Apache 2`: the value is read with a leading space unless it is trimmed by the consumer. Check how the reading code handles whitespace before relying on the exact display string.
- No public APIs, annotations, or configuration keys are defined in this folder.
