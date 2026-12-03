# jqplot

Vendored jqPlot 1.0.8 (revision 1250) charting library: a jQuery plugin core (`$.jqplot`, `$.fn.jqplot`) and its stylesheet. The core is loaded first, and the `plugins/` subfolder adds renderers and interaction features on top of it. The provided JS is truncated, so only its opening section is described here.

## Important files
- `jquery.jqplot.min.js`: minified core (jqPlot by Chris Leonello, with jsDate). Defines the public entry points, global config, hook arrays, and the canvas pool. Only the first ~172 KB of the file were reviewed; the remainder (for example `ElemContainer`, the plot prototype and its renderers) is not described.
- `jquery.jqplot.min.css`: base styles for the plot container and its parts: `.jqplot-target`, axis ticks and labels (`.jqplot-<axis>-tick`, `.jqplot-<axis>-label`), `table.jqplot-table-legend`, `table.jqplot-cursor-legend`, `.jqplot-title`, tooltips (`.jqplot-cursor-tooltip`, `.jqplot-highlighter-tooltip`, `.jqplot-canvasOverlay-tooltip`), `.jqplot-point-label`, `.jqplot-error`, `.jqplot-error-message`, and `.jqplot-noData-container`.

### Key API in `jquery.jqplot.min.js`
- `$.fn.jqplot(...)`: jQuery entry point. Array arguments are treated as data series sets and plain-object arguments as options; the i-th matched element gets the i-th set (the last is reused). Gives the element an id `jqplot_target_N` if it has none, and stores the plot in `.data("jqplot")`.
- `$.jqplot(id, data, options)`: creates, initializes, and draws a plot on `#id`, then calls `themeEngine.init` and returns the plot. If only `options.data` is set, it is used as data. Any previous `jqplot-error` class is removed first.
- `$.jqplot.config`: defaults including `defaultWidth` (400), `defaultHeight` (300), `catchErrors` (false), `errorMessage`, `errorBackground`/`errorBorder`/`errorFont*` (applied on error), `enablePlugins` (false), `addDomReference`, `UTCAdjust`, `defaultTickFormatString` ("%.1f"), `defaultColors`, `defaultNegativeColors`, `dashLength`/`gapLength`/`dotGapLength`, `srcLocation` ("jqplot/src/"), `pluginLocation` ("jqplot/src/plugins/").
- Hook arrays (`$.jqplot.<name>Hooks`): `preInitHooks`, `postInitHooks`, `preParseOptionsHooks`, `postParseOptionsHooks`, `preDrawHooks`, `postDrawHooks`, `preDrawSeriesHooks`, `postDrawSeriesHooks`, `preDrawLegendHooks`, `addLegendRowHooks`, `preSeriesInitHooks`, `postSeriesInitHooks`, `preParseSeriesOptionsHooks`, `postParseSeriesOptionsHooks`, `eventListenerHooks`, `preDrawSeriesShadowHooks`, `postDrawSeriesShadowHooks`. Plugins register through these.
- `$.jqplot.CanvasManager`: pools canvases in static `canvases`/`free` arrays. Methods: `getCanvas`, `initCanvas`, `freeCanvas`, `freeAllCanvases`.
- Utilities: `$.jqplot.log` (wraps `console.log`), `$.jqplot.arrayMax`, `$.jqplot.arrayMin`, `$.jqplot.support_canvas()`, `$.jqplot.support_canvas_text()`, `$.fn.emptyForce()`, `$.fn.removeChildForce()`.
- `$.jqplot.version` = "1.0.8", `$.jqplot.revision` = "1250".

## Subfolders
- `plugins/`: vendored jqPlot plugin scripts (renderers, axis renderers, cursor, overlay, text/canvas helpers). Look there when adding or changing a series type, axis, or interaction; see its AGENTS.md for file-level details and load order.

## Gotchas
- **Load order:** jQuery must load before this core (the file is a closure over `jQuery`). Load this core before any file in `plugins/`, and the `$.jsDate` helper before date axes.
- **Plugins off by default:** `$.jqplot.config.enablePlugins` is false in the core. Plugin code that checks it (for example `CanvasOverlay`'s `options.show`) will be disabled unless it is enabled.
- **Errors are swallowed only with `catchErrors`:** with `catchErrors: false` (the default), exceptions from init, draw, or theme init propagate to the caller. With `true`, the message (or `config.errorMessage`) is appended to the target as `div.jqplot-error-message`, the target gets `jqplot-error`, and the error styles from `config.error*` are applied inline.
- **Targets need an element in the DOM:** `$.jqplot` looks up `#id` and throws if it is missing. Explicit width and height matter, since the defaults are 400 and 300.
- **Suspicious expression:** `L.jqplot.use_excanvas` references the undeclared identifier `$support` (`!$support.leadingWhitespace`). It is only evaluated when earlier conditions are false, so check this before relying on the excanvas path.
- **Minified files:** edit the upstream jqPlot sources and re-minify rather than hand-editing this file.
