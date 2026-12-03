# css

Static stylesheets for the dragon-rider web UI. This folder holds the Bootstrap 2.x framework and its plugins, the Font Awesome icon CSS, the DataTables styles, and the application's own `style.css` and `dashboard.css`. Nothing here is Java code, so there are no classes, methods, or config keys.

## Files
- `style.css`: App-wide theme. Sets body font (Open Sans 13px), navbar (`.navbar-inner`, `.navbar-fixed-top`), subnavbar (`.subnavbar`, `.subnavbar .container > ul > li.active`), footer (`.footer`, `.footer-inner`), and table styling (`.table`, `.table-bordered th`). Uses `../img/` images.
- `dashboard.css`: Home dashboard styles: `.shortcuts`/`.shortcut` tiles, `.stats`/`.stat`/`.stat-value`, `.news-items`, `.action-table`, `#big_stats`, `.homebean-info`, `.circle`. Responsive overrides sit in `@media` blocks at 950, 979, 767 and 480px.
- `bootstrap.min.css`: Bootstrap 2.x base: reset, typography, `.container` (940px), `.row`/`.row-fluid` and `.span1`–`.span12` grid, `.clearfix`, `.hide-text`, `.input-block-level`.
- `bootstrap-responsive.min.css`: Bootstrap 2.x responsive layer: `.hidden`, `.visible-phone|tablet|desktop`, `.hidden-phone|tablet|desktop`, and grid/navbar adjustments at 480, 767 and 979px.
- `bootstrap-datetimepicker.min.css`: Styles for the datepicker widget (`.bootstrap-datetimepicker-widget`, `td.day`, `td.active`, `td span.active`, `.timepicker-hour|minute|second`). Copyright Stefan Petre, Apache 2.0.
- `font-awesome-3.2.1.css`: Font Awesome 3.2.1 icon classes (`[class^="icon-"]`, `.icon-large`, `.icon-2x` to `.icon-5x`, `.icon-spin`, `.icon-border`, `.icons-ul`). Loads `../font/fontawesome-webfont.*`.
- `jquery.dataTables.min.css`: jQuery DataTables styles: `table.dataTable`, sort indicators (`.sorting`, `.sorting_asc`, `.sorting_desc` and `_disabled` variants), and modifier classes (`.selected`, `.stripe`, `.hover`, `.row-border`, `.cell-border`, `.order-column`, `.display`). Loads `../images/sort_*.png`.

## Gotchas
- Files are served as static resources, so templates reference them by URL path (for example `/css/style.css`). Java does not load or instantiate them.
- `url()` paths resolve relative to this folder. Fonts need a sibling `../font/` folder and images need `../img/` and `../images/`, all under `static/`. They are not in this folder, so check they exist when a icon or background is missing.
- `.clearfix`, `.hide-text` and `.input-block-level` are defined in `bootstrap.min.css`, `bootstrap-responsive.min.css` and `bootstrap-datetimepicker.min.css`. The load order in the templates decides which definition wins.
- `style.css` and `dashboard.css` override Bootstrap defaults, for example `.navbar-fixed-top { position: static }` and `.wrapper { position: absolute; top: 130px }`. Check these overrides before changing layout.
- Known defects in `dashboard.css`:
  - `.action-table .td-actions .btn:last-child` sets `margin-rigth` (misspelled), so it has no effect.
  - `.stats .stat` declares `font-weight : bold`, which is missing the colon and is ignored.
  - `.dragonridergonridersdragonrideres .dragonriderstore` uses a parent class that is not defined in this file; the defined wrapper is `.dragonridergonriderstores`. Verify against the markup.
- Do not hand-edit the `*.min.css` and `font-awesome-3.2.1.css` files. Replace them with upstream versions instead.
