# license

This folder holds the license header template and license configuration used for source files in the `dragon-rider-herald-hall` module. Edit it when you need to change the license header text or the license settings.

## Files
- `header.ftl`: FreeMarker template for the license header. It uses the placeholders `${file.name}` and `${projectName}` and hardcodes the attribution `by Cedrick LUNVEN`. The file has trailing blank lines after the header line.
- `licenses.properties`: Properties file with license configuration. Its keys are not documented here, so open the file directly before editing it.

## Gotchas
- This folder contains no Java classes or build configuration. The tool that renders `header.ftl` and reads `licenses.properties` is defined outside this folder, and that tool must supply `file.name` and `projectName`.
- Placeholder names are case-sensitive. A misspelled `${...}` variable will not match the value the renderer supplies.
- The author name is fixed in the template text. Changing attribution means editing `header.ftl`.
- Blank lines in `header.ftl` are part of the template output, so they affect every rendered header. Check the output on one file before applying a change broadly.
