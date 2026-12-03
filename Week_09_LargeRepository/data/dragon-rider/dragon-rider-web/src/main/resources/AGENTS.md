# resources

Classpath resources for the `dragon-rider-web` module: message bundles, embedded CSS and JS for standalone pages, HTML page skeletons, and server configuration files. Static web assets live in `static/` and Thymeleaf templates in `views/`. Both are described in their own AGENTS.md files.

## Files

- `dragon-rider-messages.properties`: default message bundle. Keys are grouped by view (`navbar.*`, `home.*`, `feature.*`, `property.*`, `modal.*`, `404.*`). Other locales fall back to it when a key is missing.
- `dragon-rider-messages_en.properties`, `_de`, `_es`, `_fr`, `_ja`, `_pt_BR`: locale variants of the same keys. They are incomplete. For example, `navbar.main.timeseries` and `navbar.main.audit` are absent from `_de` and `_fr`, and `modal.clearcache.*` is absent from `_de`, `_fr`, and `_ja`.
- `dragon-rider-embedded.css`: Bootstrap 2.3.2 build with a header note "Adapted for F44J". Provides the grid (`.span1`–`.span12`, `.row-fluid`), print rules, and base typography.
- `dragon-rider-embedded.js`: minified jQuery 1.9.1 build (`jquery` property `"1.9.1"`). Served to embedded pages alongside the CSS.
- `dragon-rider-template.html` and `dragon-rider-monitoring.html`: standalone page skeletons with the same `<head>` and navbar. They reference `{SERVLET_CONTEXT}?rsc=css` and `{SERVLET_CONTEXT}?rsc=js`, and each embeds a base64 PNG logo.
- `dragon-rider.xml`: XML configuration file. Its contents are not described here, so read it before changing keys.
- `jetty.xml`: Jetty configuration file. Its contents are not described here, so read it before changing settings.

## Subfolders

- `META-INF/`: packaged metadata directory. Contains `tags/`, which holds `dragon-rider.tld` (JSP tag library). See `META-INF/AGENTS.md`.
- `static/`: CSS, JS, fonts, and images served as-is by URL path. See `static/AGENTS.md`.
- `views/`: Thymeleaf templates (`view-*.html`) and shared fragments. See `views/AGENTS.md`.

## Gotchas

- The `{SERVLET_CONTEXT}` tokens in the two standalone HTML files are not Thymeleaf expressions. They appear to be replaced by Java code that is not in this folder, so check the serving code in `dragon-rider-web` before editing them.
- `?rsc=css` and `?rsc=js` are resolved by server code outside this folder. Verify the mapping before renaming `dragon-rider-embedded.*`.
- `dragon-rider-embedded.css` and `.js` are upstream builds (Bootstrap and jQuery). Replace them with upstream releases rather than editing them.
- Message files contain non-ASCII text (`es`, `fr`, `ja`, `pt_BR`, `de`). `_es` and `_fr` start with a UTF-8 BOM. Confirm the message source encoding in `dragon-rider-web`. If the files are read as ISO-8859-1, the text will be garbled.
- Views use `#{...}` keys. A renamed or missing key shows as a placeholder in the page. Search the module for a key before renaming it.
- `view-navbar.html` offers the locale switch `?lang=en|es|fr|de|ja`. `pt_BR` has a bundle but is not in that switcher.
- Build copies this folder to the classpath output. Edits to properties or XML affect the packaged artifact and need a rebuild.
