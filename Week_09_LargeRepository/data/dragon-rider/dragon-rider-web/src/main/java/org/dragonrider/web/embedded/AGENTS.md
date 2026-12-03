# embedded

Servlet layer of the DragonRider embedded web console: a single servlet (`HeraldServlet`) dispatches user operations to static helpers in `ConsoleOperations`, and `ConsoleRenderer` builds HTML/CSS/JS responses from templates. Constants used across the package live in `ConsoleConstants`.

## Important files

- `HeraldServlet.java` - `public class HeraldServlet extends HttpServlet`. Single entry point for GET/POST. `init(ServletConfig)` reads init-param `PROVIDER_PARAM_NAME` (a class name), instantiates it via `Class.forName(...).newInstance()` as a `RuneProvider`, and uses it to obtain the `DragonRider` instance. Dispatches on request params `op`, `ope`, `view`, and `rsc`; uses `commons-fileupload` for multipart import.
- `ConsoleOperations.java` - `public final class`, private constructor, static methods only. `createFeature(DragonRider, HttpServletRequest)`, `updateProperty(...)`, `createProperty(...)`, `updateFeatureDescription(...)`, `importFile(...)`, `exportFile(...)`. Operates on `dragonrider.getRelicVault()`, `Feature`, `Property<?>`, `PropertyStore`.
- `ConsoleRenderer.java` - `public final class`, static methods (`renderPage`, `renderPageMonitoring`, `renderMessageBox`, `renderMsgGroup`, `renderMsgProperty`, `msg`). Caches template, CSS and JS in static fields; maps simple type names (e.g. `Integer`) to `org.dragonrider.property.Property*` classes; renders audit rows from `EventRepository`/`EventQueryDefinition`.
- `ConsoleConstants.java` - public constants: request params (`OPERATION="op"`, `SUBOPERATION="ope"`, `VIEW="view"`, `RESOURCE="rsc"`, `FEATID="uid"`, `STRATEGY="strategy"`, `STRATEGY_INIT="initParams"`, `PERMISSION="permission"`), operation names (`OP_CREATE_FEATURE="create"`, `OP_EDIT_FEATURE="update"`, `OP_RMV_FEATURE="delete"`, `OP_TOGGLE_GROUP="toggleGroup"`, `OP_IMPORT`, `OP_EXPORT`, `OP_MONITORING`, etc.), template keys (`KEY_FEATURE_ROWS`, `KEY_AUDIT_ROWS`, `KEY_VERSION`, ...), and resource files (`dragonrider-embedded.css`, `dragonrider-embedded.js`, `dragonrider-template.html`, `dragonrider-monitoring.html`).
- `package-info.java` - package Javadoc only ("servlet and tags to work with Features").

## Gotchas

- `HeraldServlet` instantiates the `RuneProvider` reflectively; the init-param named by `PROVIDER_PARAM_NAME` must be set and must have a public no-arg constructor, or init fails.
- `ConsoleOperations` throws `IllegalArgumentException` for an unknown strategy class, a strategy that cannot be instantiated, or malformed `initParams` (expected `param1=val1;param2=val2`).
- `createFeature` does nothing if `uid` is missing or empty; the strategy must implement `ToggleDoctrine`.
- Permission checkboxes are read from request parameters prefixed with `PREFIX_CHECKBOX` when `permission` equals `PERMISSION_RESTRICTED`.
- `updateProperty` treats a missing `uid` as the property name (rename/edit case).
- `ConsoleRenderer` caches template, CSS and JS in static fields after first load; `SimpleDateFormat SDF` is a shared static instance and is not thread-safe.
- `DRAGONRIDER_VERSION` is read from the package implementation version, so it is `null` when running from classes without a packaged manifest.
- Static caches and the shared `DragonRider` instance mean concurrent requests share state; no synchronization is visible in these files.

## Subfolders

(none)
