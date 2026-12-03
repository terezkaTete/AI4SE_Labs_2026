# jquery

Vendored jQuery builds used as client-side JavaScript for the web module. The folder holds two versions: `jquery-1.7.2.min.js` (minified) and `jquery-1.9.1.js` (unminified). Treat both as third-party code and avoid editing them.

## Important files

- `jquery-1.7.2.min.js`: minified jQuery 1.7.2 (header: `jQuery v1.7.2`). Its API is not described here beyond what the header states, because only part of the file was available.
- `jquery-1.9.1.js`: jQuery 1.9.1 source (header: `jQuery v1.9.1`). Its `sourceMappingURL` points to `jquery.min.map`, which is not in this folder.

## Key API (jquery-1.9.1.js)

- `jQuery` / `$`: global entry point. `b.fn = b.prototype` holds instance methods and `b.fn.init` builds the object.
- `init(selector, context, rootjQuery)`: accepts an HTML string (creates nodes via `parseHTML`), `#id` (`getElementById`), a DOM node, a function (treated as `ready`), or another jQuery object. When the first argument is HTML and the second is a plain object, that object's keys are applied as attributes or methods.
- Instance methods: `size`, `toArray`, `get`, `pushStack`, `each`, `ready`, `slice`, `first`, `last`, `eq`, `map`, `end`.
- Static methods: `extend`, `noConflict`, `holdReady`, `ready`, `isFunction`, `isArray`, `isWindow`, `isNumeric`, `type`, `isPlainObject`, `isEmptyObject`, `error`, `parseHTML`, `parseJSON`, `parseXML`, `noop`, `globalEval`, `camelCase`, `nodeName`, `each`, `trim`, `makeArray`, `inArray`, `merge`.

## Gotchas

- Loading both files on one page replaces the global `jQuery` and `$`. Use `jQuery.noConflict(true)` to restore the previous globals when both versions are needed.
- `ready(fn)` is deferred until `document.body` exists (it retries via `setTimeout`). `holdReady(true)` increments `readyWait` and delays the ready event until released with `holdReady(false)`.
- `parseJSON` uses native `JSON.parse` when available. Otherwise it validates the input with a regex and falls back to `Function("return " + ...)`. Invalid input calls `error`, which throws.
- `parseXML` throws `Invalid XML` on parse errors (1.9.1 checks for a `parsererror` element).
- `error(msg)` throws `Error(msg)`. `globalEval` runs code in the global scope.
- Both files contain legacy IE code paths (`ActiveXObject`, `attachEvent`, `execScript`). Keep this in mind when debugging old browser behavior.
