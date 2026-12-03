# chart

Classes that model data for feature-toggle audit charts (bar, pie, time series). They are plain beans that serialize themselves to JSON-like strings for display. Package description: "Provides a set of beans to display feature toggle metrics graphically (bar, pie, serie...)".

## Files

- `AbstractChart.java`: abstract base (`Serializable`) holding `title` (default `"N/A"`). Methods: `getTitle()`, `setTitle(String)`. Constructors: no-arg and `AbstractChart(String title)`.
- `BarChart.java`: histogram. Extends `AbstractChart`. Holds `List<Serie<Integer>> chartBars`. Methods: `getChartBars()`, `toJson()`, `toString()` (delegates to `toJson()`). Constructor: `BarChart(String title)`.
- `PieChart.java`: pie chart. Extends `AbstractChart`. Holds `List<Serie<Integer>> sectors`. Methods: `getSectors()`, `toJson()`, `toString()`. Constructor: `PieChart(String t)`.
- `Serie.java`: generic chart item `Serie<V>` with `label` (default `"n/a"`), `value`, and `color` (default `"FFFFFF"`, hex without `#`). Methods: getters/setters for all three; `toString()` emits `{ "label", "value", "color" }` with `#` prefixed to color. Constructors: `Serie(String l)`, `Serie(String l, V v)`, `Serie(String l, V v, String color)`.
- `TimeSeriesChart.java`: time-series chart extending `AbstractChart`. Depends on `org.dragonrider.audit.Event`, `org.dragonrider.audit.MutableHitCount`, and `org.dragonrider.utils.JsonUtils`.
  - Constructors: `TimeSeriesChart()` (no-arg, slots must be set later via `initSlots`) and `TimeSeriesChart(long from, long to, TimeUnit units)`.
  - `initSlots(long from, long to, TimeUnit units)`: builds slot labels and the date format for MINUTES, HOURS, DAYS, or a seconds default.
  - `addEvent(Event evt)`: creates the serie on first sight of `evt.getName()`, then increments the `MutableHitCount` for the slot matching `evt.getTimestamp()`.
  - `createNewSerie(String idSerie)`: creates a serie pre-populated with a `MutableHitCount` for every slot.
  - `toString()`: emits `slots`, `serieNames`, `serieColors`, and `serieValues` as JSON.
- `package-info.java`: package Javadoc only (version 1.2).

## Gotchas

- `BarChart`, `PieChart`, and `Serie` build JSON by string concatenation without escaping. Labels or titles containing `"` or `\` produce invalid JSON.
- `TimeSeriesChart` uses `HashMap` and `ArrayList` with no synchronization. Don't share instances across threads without external locking.
- `TimeSeriesChart.addEvent` silently drops events whose timestamp does not match a pre-built slot. Call `initSlots` (or use the parameterized constructor) first. Otherwise nothing is recorded.
- `TimeSeriesChart.toString()` relies on `series.values()` iteration order. The order of names, colors, and values is consistent only within one call.
- `TimeSeriesChart.sdf` is reassigned by `initSlots`, so the slot-label format depends on the most recent call.
- `BarChart` and `PieChart` do not expose setters for their lists; `Serie` values are mutable through `getChartBars()` and `getSectors()`.
- `Serie.toString()` prints `value` without quoting, so a non-numeric `V` produces invalid JSON.
