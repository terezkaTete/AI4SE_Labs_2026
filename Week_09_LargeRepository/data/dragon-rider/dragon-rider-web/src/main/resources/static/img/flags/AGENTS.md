# flags

Static image assets of country and language flags for `dragon-rider-web`. The folder holds only PNG files and no code.

## Files

- `flagEnglish.png`: flag image for English (about 680 bytes).
- `flagFrance.png`: flag image for France (about 175 bytes).
- `flagGermany.png`: flag image for Germany (about 168 bytes).
- `flagJapanese.png`: flag image for Japanese (about 2.2 KB).
- `flagMexico.png`: flag image for Mexico (about 2.8 KB).

## Gotchas

- No classes, methods, configuration keys, or annotations are defined here. Code that uses these images is not in this folder.
- The folder is under `src/main/resources/static`, so it is on the classpath. With default Spring Boot static resource handling, each file is served at `/img/flags/<filename>`. Check the web module's configuration if these URLs do not resolve.
- Filenames are case-sensitive. Reference them exactly as named, such as `flagJapanese.png`, not `flagJapan.png`.
- The folder has no subfolders and no AGENTS.md files below it.
