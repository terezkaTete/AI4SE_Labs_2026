# static

Static web assets for the `dragon-rider-web` module, served from `src/main/resources/static`. This folder has no files of its own. It groups the stylesheets, scripts, fonts, and images that the web UI loads by URL path.

## Files
None directly in this folder. See the subfolder AGENTS.md files for details.

## Subfolders
- `css/`: Bootstrap 2.x, Font Awesome 3.2.1, DataTables, and datetimepicker styles, plus the app's `style.css` and `dashboard.css`. Look here for layout, theme, or icon class questions.
- `js/`: Project scripts (`dragon-rider.js`, `base.js`, `dragon-rider-client.js`) and vendored libraries (Bootstrap plugins, datetimepicker, DataTables, `jqplot/`, `jquery/`). Look here for client-side behavior and the feature admin UI.
- `font/`: Font Awesome font files (`woff`, `ttf`, `eot`, `svg`, `svgz`, `otf`). Look here when icon glyphs are missing or when changing `@font-face` sources.
- `img/`: PNG and GIF images, including the Glyphicons sprites and the main logo. Look here for image assets referenced from CSS or templates.

## Gotchas
- Nothing here is Java. There are no beans, controllers, or config keys in this folder. Files are served as-is. With the default Spring Boot static mapping, `static/css/style.css` is served at `/css/style.css`, and the same applies to `/js/`, `/font/`, and `/img/`. Check the web module configuration if URLs do not resolve.
- Relative paths resolve from the referencing file. CSS `url()` and `@font-face` entries use `../font/`, `../img/`, and `../images/`, so moving a stylesheet or removing a sibling folder breaks them.
- `css/jquery.dataTables.min.css` loads `../images/sort_*.png`. No `images/` folder is described in this module's AGENTS.md files, so verify that it exists before relying on DataTables sort icons.
- Search the whole `dragon-rider-web` module for a file name before renaming, moving, or deleting anything here. Templates and stylesheets reference these files by path.
- Vendored files are upstream builds: `*.min.css`, `*.min.js`, `css/font-awesome-3.2.1.css`, `css/bootstrap*.css`, the `font/` files, and the vendored `js/` libraries. Replace them with upstream releases rather than editing them.
- Project-authored files are `css/style.css`, `css/dashboard.css`, `js/base.js`, `js/dragon-rider.js`, and `js/dragon-rider-client.js`.
- Load order matters. jQuery must load before the scripts in `js/`, and the Bootstrap CSS files must load before `style.css` and `dashboard.css`, which override Bootstrap defaults.
- `js/dragon-rider.js` does not parse as provided because it uses hyphenated function names. See `js/AGENTS.md` before loading it.
- `font/fontawesome-webfontd41d.eot` is an unexplained variant. Verify its origin before using it.
