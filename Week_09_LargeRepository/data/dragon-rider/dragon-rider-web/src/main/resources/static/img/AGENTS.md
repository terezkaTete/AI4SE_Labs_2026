# img

Static image assets for the `dragon-rider-web` module, served from `src/main/resources/static/img`. The folder holds only binary image files (PNG and GIF) and no Java classes, templates, or configuration.

## Files

- `dragon-rider.png` (about 12.6 KB): main application image. Binary; do not edit as text.
- `bodybg.png` (about 15.6 KB): background image, likely used for page body styling. Usage is not defined in this folder.
- `subnavbg.png` (about 19 KB): background image, likely used for a sub-navigation bar. Usage is not defined in this folder.
- `disabled.png` (about 1.3 KB): image for a disabled state. Usage is not defined in this folder.
- `btn_donate_LG.gif` (about 1.7 KB): donate button image (GIF).
- `pixel.gif` (43 bytes): 1x1 tracking/spacer GIF.
- `glyphicons-halflings.png` (about 12.5 KB): Glyphicons sprite sheet (dark icons).
- `glyphicons-halflings-white.png` (about 8.6 KB): Glyphicons sprite sheet (white icons), typically used on dark backgrounds.

## Subfolders

None.

## Gotchas

- Files are binary. Do not edit them as text; replace them by writing a new file with the same name.
- Nothing in this folder references these images. Consumers (HTML templates, CSS, Java controllers) live elsewhere in `dragon-rider-web`. Search that module for the file names before renaming, moving, or deleting any image.
- With default Spring Boot static resource handling, files are served at `/img/<filename>`. Check the web module's configuration if URLs do not resolve.
- Filenames are case-sensitive. Reference them exactly as named.
