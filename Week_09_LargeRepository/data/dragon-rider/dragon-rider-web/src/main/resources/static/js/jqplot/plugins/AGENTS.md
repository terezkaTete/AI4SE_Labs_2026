# plugins

Vendored jqPlot 1.0.8r1250 plugin scripts (minified, by Chris Leonello) that add series renderers, axis renderers, canvas/text helpers, and interaction plugins to the `$.jqplot` namespace. Each file is a self-contained jQuery IIFE that must load after the jqPlot core.

## Important files
- `jqplot.BezierCurveRenderer.min.js`: `BezierCurveRenderer` (extends `LineRenderer`; `setGridData`, `makeGridData`, `draw` using `bezierCurveTo`, no-op `drawShadow`) and `BezierAxisRenderer` (extends `LinearAxisRenderer`; `init` widens `_dataBounds` from control points).
- `jqplot.barRenderer.min.js`: `BarRenderer` (extends `LineRenderer`). Options: `barPadding` (8), `barMargin` (10), `barDirection` ("vertical"/"horizontal"), `barWidth`, `waterfall`, `groups`, `varyBarColor`, `highlightMouseOver/Down`. Methods: `calcSeriesNumbers`, `setBarWidth`, `draw`. Registers hooks in `preSeriesInitHooks`, `postInitHooks`, `postDrawHooks`, `eventListenerHooks`.
- `jqplot.blockRenderer.min.js`: `BlockRenderer` (HTML divs per point, `css`, `escapeHtml` default false, `insertBreaks`, `varyBlockColors`; `moveBlock(index, x, y, speed)`) and `BlockCanvas`.
- `jqplot.bubbleRenderer.min.js`: `BubbleRenderer`. Points are `[x, y, radius, label?]`; label may be a string or `{label, color}`. Options: `autoscaleBubbles`, `autoscaleMultiplier`, `bubbleAlpha`, `bubbleGradients`, `showLabels`, `escapeHtml` (true). Uses `DivCanvas`.
- `jqplot.canvasAxisLabelRenderer.min.js`: `CanvasAxisLabelRenderer`. Options: `label`, `angle` (defaults to -90 on non-x axes), `fontFamily`, `fontSize` ("11pt"), `textColor`. Methods: `draw`, `getWidth`, `getHeight`, `pack`. Output has class `jqplot-<axis>-label`.
- `jqplot.canvasAxisTickRenderer.min.js`: `CanvasAxisTickRenderer`. Options: `mark`, `showMark`, `showGridline`, `showLabel`, `formatter`, `formatString`, `prefix`, `fontSize` ("10pt"). Methods: `setTick`, `draw`, `pack`. Output has class `jqplot-<axis>-tick`.
- `jqplot.canvasOverlay.min.js`: `CanvasOverlay`. Object types: `line`, `horizontalLine`, `dashedHorizontalLine`, `verticalLine`, `dashedVerticalLine`, `rectangle`, each passed via `options.objects`. Methods: `addLine`, `addRectangle` and the other `add*` methods, `removeObject` (by name or index), `getObject`/`get`, `clear`, `draw`. `options.show` defaults to `$.jqplot.config.enablePlugins`.
- `jqplot.canvasTextRenderer.min.js`: `CanvasTextRenderer`, a stroke-based vector font. Methods: `setText`, `getWidth`, `getHeight`, `measure`, `draw`; `normalizeFontSize` handles px/pt/em/%.
- `jqplot.categoryAxisRenderer.min.js`: `CategoryAxisRenderer` (extends `LinearAxisRenderer`). Options: `sortMergedLabels`, `groupLabels`, `groups`. Methods: `createTicks`, `draw`, `set`, `pack`.
- `jqplot.ciParser.min.js`: `$.jqplot.ciParser(data)`. Parses JSON, converting `/Date(ms)/` strings to numbers; handles `PriceTicks` and `PriceBars` keys.
- `jqplot.cursor.min.js`: `Cursor` plugin. Options: `style`, `zoom`, `zoomProxy`, `clickReset`, `dblClickReset`, `showTooltip`, `tooltipFormatString`, `showVerticalLine`, `showHorizontalLine`, `constrainZoomTo`, `showCursorLegend`. Methods: `resetZoom`, `doZoom`. Listens to `jqplotMouseMove`, `jqplotMouseDown`, `jqplotClick`, and others; triggers `jqplotZoom` and `jqplotResetZoom`.
- `jqplot.dateAxisRenderer.min.js`: `DateAxisRenderer` (extends `LinearAxisRenderer`) plus `DateTickFormatter` (default `"%Y/%m/%d"`, via `$.jsDate.strftime`). `tickInterval` accepts a number (seconds) or a string like `"2 days"`. Methods: `init`, `reset`, `createTicks`.
- Not reviewed in this pass (content not provided): `jqplot.dragable`, `jqplot.enhancedLegendRenderer`, `jqplot.funnelRenderer`, `jqplot.highlighter`, `jqplot.json2`, `jqplot.logAxisRenderer`, `jqplot.mekkoAxisRenderer`, `jqplot.mekkoRenderer`, `jqplot.meterGaugeRenderer`, `jqplot.mobile`, `jqplot.ohlcRenderer`, `jqplot.pieRenderer`, `jqplot.pointLabels`, `jqplot.pyramidAxisRenderer`, `jqplot.pyramidGridRenderer`, `jqplot.pyramidRenderer`, `jqplot.trendline`. Read each file before relying on its API.

## Subfolders
None.

## Gotchas
- **Load order:** these scripts extend core jqPlot objects (`LineRenderer`, `LinearAxisRenderer`, `ElemContainer`, `ColorGenerator`) and need `$.jsDate` for date axes. Load the core and dependencies first.
- **Data is mutated in place:** `CategoryAxisRenderer` replaces x/y values with 1-based indexes. `DateAxisRenderer.init` converts values to millisecond timestamps. `BarRenderer` (waterfall/groups) edits `this.data` and `_plotData`, and inserts `[null, null]` rows between groups. Copy input data before passing it in.
- **Renderers rely on internals:** they read `_xaxis`/`_yaxis.series_u2p`, `gridData`, `_plotData`, `_stackData`, and `plugins.*`. Renaming these in core breaks the plugins.
- **HTML injection:** `BlockRenderer` defaults `escapeHtml` to false, so label text is inserted as HTML. `BubbleRenderer` defaults to true.
- **BlockRenderer** sets `plugins.pointLabels.show = false` during draw.
- **Minified files:** edit the upstream jqPlot sources and re-minify rather than hand-editing these.
