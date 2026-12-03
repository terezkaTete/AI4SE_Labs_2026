# js

Client-side JavaScript for the `dragon-rider-web` static resources. It contains project code for the feature admin UI (`dragon-rider.js`, `base.js`, `dragon-rider-client.js`) and vendored third-party libraries (Bootstrap 2 plugins, Bootstrap datetimepicker, DataTables, and the `jqplot/` and `jquery/` subfolders). Nearly every file uses jQuery's `$`, so jQuery must load first.

## Important files
- `base.js`: on DOM ready, adds `subnavbar-open-right` to every third `li` (index % 3 === 2) inside `.subnavbar`.
- `dragon-rider.js` (project code): feature admin UI helpers.
  - `toggle(flip)`: checkbox handler. Calls `dragon-rider_enable` or `dragon-rider_disable`, which send a GET to the current URL with `op=enable|disable&uid=<checkbox id>`. On error the checkbox is unchecked.
  - `dragon-rider_displayMessage(msgType, msgInfo)`: writes an alert into `#message`.
  - `showCustomProperties(uid)`, `hideCustomProperties(uid)`, `showFeaturePermissions(uid)`, `hideFeaturePermissions(uid)`: toggle elements by id prefix (`detailCustomP-`, `linkCustomP-`, `detailPerm-`, `linkPerm-`, and so on).
  - `dragon-rider_updateModalEditFeature(uid)`: `$.get('api/features/' + uid)`, then fills `#modalEdit`. Calls `dragon-rider_drawPermissions` and `dragon-rider_drawCustomProperties`.
  - `dragon-rider_updateModalDeleteFeature(uid)` and `dragon-rider_updateModalDeleteProperty(uid)`: set `#uid` or `#name` in the delete modals.
  - `show()`, `hide()`, `dragon-rider_drawCustomProperties`, and the permission add/remove functions are called here but not defined in the provided content.
- `dragon-rider-client.js` (project code): prototype-based demo. `DragonRiderClient(apiUrl, apiKey)` with `generalInfos()`. `DragonRiderClientFille(apiUrl, apiKey, oAuth2)` inherits via `DragonRiderClient.call` and overrides `generalInfos()`.
- `bootstrap.js`: Bootstrap 2.x jQuery plugins.
  - `$.fn.alert` (`close`), `$.fn.button` (`setState`, `toggle`, `defaults.loadingText`), and `$.fn.dropdown`.
  - Each exposes `.Constructor` and `.noConflict()`.
  - Data API bound on `document` for `[data-dismiss="alert"]`, `[data-toggle^=button]`, and `[data-toggle=dropdown]`.
  - Truncated after the dropdown plugin.
- `bootstrap-datetimepicker.min.js`: Stefan Petre's datetimepicker (Apache 2.0). `DateTimePicker` prototype: `show`, `hide`, `set`, `setValue`, `getDate`, `setDate`, `getLocalDate`, `setLocalDate`, `setStartDate`, `setEndDate`, `enable`, `disable`. Truncated.
- `jquery.dataTables.min.js`: DataTables 1.10.12 (SpryMedia), minified UMD wrapper. Registers with AMD, CommonJS, or the global `jQuery`. Remainder not described.

## Subfolders
- `jqplot/`: vendored jqPlot 1.0.8 charting core, CSS, and `plugins/`. Look here for chart rendering, plot options, or series and axis plugins.
- `jquery/`: vendored jQuery 1.7.2 (minified) and 1.9.1 (source). Look here for jQuery version or API questions.

## Gotchas
- **Load order:** load jQuery before every script here. Load the jqPlot core before its plugins, and `$.jsDate` before date axes. Do not load both jQuery versions without `jQuery.noConflict(true)`.
- **`dragon-rider.js` will not parse as provided:** function names like `dragon-rider_displayMessage` are hyphenated, which is a SyntaxError in a function declaration. `feature.toggle-doctrine` parses as subtraction. Rename these to valid identifiers (and use `feature['toggle-doctrine']`) before loading the file.
- **Relative URLs:** `dragon-rider.js` requests `api/features/...` relative to the page path. Enable and disable calls use the current page URL.
- **Load-time side effects:** `dragon-rider-client.js` runs code at load. It logs and creates a global `client` for `http://localhost:8082`. `generalInfos` reads `this.nom`, which is never set, so it logs `undefined`.
- **Datetimepicker config:** reads `data-format`, `data-date-viewmode`, `data-date-minviewmode` (`"months"`/`"years"`), `data-date-weekstart`, `data-date-startdate`, `data-date-enddate`, and `data-date-icon`/`data-time-icon`. The constructor throws `Must choose at least one picker` if neither `pickDate` nor `pickTime` is set. The widget is appended to `body`.
- **Bootstrap Data API:** handlers are delegated on `document`, so elements added later with `data-toggle` or `data-dismiss` work without rebinding.
- **`base.js`:** runs on DOM ready and does nothing if there is no `.subnavbar`.
- **Minified files:** do not hand-edit `*.min.js`. Change the upstream source and re-minify.
- **Partial review:** several files are truncated in the reviewed content. Check the full source before relying on functions not listed here.
