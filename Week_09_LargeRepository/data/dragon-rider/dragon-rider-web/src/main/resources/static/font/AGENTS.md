# font

Holds the Font Awesome icon font files served as static web assets from `dragon-rider-web`. The folder contains only binary font data, with no Java classes, configuration, or code.

## Files

- `FontAwesome.otf`: OpenType build of the icon font (61896 bytes). Desktop-style format, not normally referenced by web CSS.
- `fontawesome-webfont.woff`: WOFF web font (43572 bytes). Typically the preferred format for browsers.
- `fontawesome-webfont.ttf`: TrueType build of the icon font (79076 bytes).
- `fontawesome-webfont.eot`: Embedded OpenType build (37405 bytes) for legacy Internet Explorer.
- `fontawesome-webfont.svg`: SVG font with glyph outlines (197829 bytes). Largest file, mainly for legacy use.
- `fontawesome-webfont.svgz`: Gzip-compressed copy of the SVG font (21845 bytes).
- `fontawesome-webfontd41d.eot`: EOT variant with a different name (42272 bytes). The `d41d` suffix matches the start of the MD5 of empty input, which suggests a cache-busting or generated artifact. Verify its origin before relying on it.

## Gotchas

- Nothing in this folder is instantiated or configured by code. Files are served as-is from `static/`, so they are reachable under the `/font/` URL path, assuming the default Spring Boot static-resource mapping.
- The font files are referenced by CSS or HTML elsewhere in the module, not from this folder. Look for `@font-face` rules or `font/` URLs in the stylesheets before renaming or removing files.
- Keep the file names and formats together. Browsers pick among `woff`, `ttf`, `eot`, and `svg` through `@font-face` `src` fallbacks, so removing one can break a fallback.
- Do not edit binary files with text tools. Replace them as whole files from the upstream Font Awesome release.
