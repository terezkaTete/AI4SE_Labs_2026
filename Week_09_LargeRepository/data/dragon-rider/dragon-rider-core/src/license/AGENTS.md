# license

Holds the license header template and license-related properties for `dragon-rider-core`. The files in this folder are the source for generated or checked license headers. The files alone do not show which build plugin or module reads them.

## Files
- `header.ftl`: FreeMarker template for the license header text. It renders a single line, `${file.name} (${projectName}) by Cedrick LUNVEN`, followed by blank lines. Placeholders: `file.name` (the source file name) and `projectName` (the project name). Edit the template text here, not in individual source files.
- `licenses.properties`: properties file with license-related settings. Its keys and values were not available when this file was written, so check the file directly before relying on any key.

## Gotchas
- `header.ftl` is a template, not Java code. It has no classes, methods, or annotations, and it is not compiled.
- The template includes a hard-coded author name (Cedrick LUNVEN). Changing the author means editing `header.ftl`.
- The trailing blank lines in `header.ftl` are part of the template output. Remove them if generated headers should not contain extra lines.
- No subfolders exist under this folder.
