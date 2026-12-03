# controller

Spring-free servlet-style controllers for the DRAGONRIDER web console. Each class handles one console page or JSON endpoint: it reads request parameters, performs DRAGONRIDER operations, and fills a Thymeleaf `WebContext` for rendering. All classes live in `org.dragonrider.web.controller`.

## Files
- `AbstractController.java` - Base class. Constructor `(DragonRider, String view, TemplateEngine)`. Public `get(req, res)` is the dispatcher entry: sets locale (`i18n`, via `lang` param, session, or cookie), then sets `uptime`, `version`, `secure`, `userName`, `userPermissions` in a new `WebContext`. Protected `KEY_TITLE`, `SDF` (`yyyyMMdd-HHmmss`), `SDFSLOT` (`MM/dd/yyyy HH:mm:ss`), `dragonrider`, `templateEngine`, `successView`.
- `AdminConsoleController.java` - Interface with `process(req, res)` and `getTemplateFile()`. Not implemented in this folder.
- `AuditController.java` - Audit trail page. `get` uses default `EventQueryDefinition`; `post` uses `buildQuery(req)`. Reads `dragonrider.getEventRepository().getAuditTrail(eqd)`. View `WebConstants.VIEW_AUDIT`.
- `FeatureUsageController.java` - Feature usage page. `get`/`post` set date range (`from`, `to`, `fromJS`, `toJS`). Throws `Exception`.
- `FeaturesController.java` - Feature management. `get` handles `operation`/`featureId` params (`enable`, `disable`, add/remove permission, clear permissions, remove property) via `getDragonRider()` and `getRelicVault()`. Imports `ConsoleRenderer.msg`. View `"features"`.
- `HomeController.java` - Home page. `post` handles multipart XML upload (`importFile`), `OP_CREATE_SCHEMA`, and `OP_CLEAR_CACHE` (via `DragonRiderCacheProxy`). `get` sets `homebean` (`HomeBean`). View `"home"`.
- `InfosController.java` - About page. `get` sets title only; `post` only logs. View `"infos"`.
- `NotFoundController.java` - 404 page. View `"404"`.
- `OperationsController.java` - JSON mini-API. `get` dispatches on path segment `pathParts[2]` to `OP_EXPORT`, `OP_FEATURES`, `OP_PROPERTIES`, `OP_FEATUREUSAGE`, `OP_TIMESERIES`, `OP_AUDIT`; unknown values return HTTP 400. Uses `ConsoleOperations.exportFile`. View is `null`.
- `PropertiesController.java` - Property management. `post` handles `OP_CREATE_PROPERTY`, `OP_RMV_PROPERTY`, `OP_EDIT_PROPERTY`, `OP_RENAME_PROPERTY`, `OP_COPY_PROPERTY` via `ConsoleOperations` and `getPropertiesStore()`. View `"properties"`.
- `SettingsController.java` - Settings page. `get` toggles audit with `TOGGLE_AUDIT` and sets `KEY_AUDITENABLE`. View `"settings"`.
- `StaticResourceController.java` - Serves `/static/{css|js|font|img}/{file}` from `FileUtils`, caching content in in-memory maps. Sets content type via `MimetypesFileTypeMap`. View is `null`.
- `TimeSeriesController.java` - Time series page. Same date-range pattern as `FeatureUsageController`. View `WebConstants.VIEW_TIME_SERIES`.

## Gotchas
- Controllers are created by the dispatcher with `(DragonRider, TemplateEngine)` constructors; view names come from `WebConstants` or hard-coded strings. Check the wiring code outside this folder.
- `OperationsController` and `StaticResourceController` parse `req.getPathInfo()` by index (`[2]`, `[3]`). A null or short path causes `ArrayIndexOutOfBoundsException` or NPE in `OperationsController`.
- `StaticResourceController` caches resources in unsynchronized `HashMap`s, which are not thread-safe under concurrent requests.
- `AuditController` and `FeatureUsageController` use `LOGGER` from `FeaturesController` or inherit it; logging categories may be misattributed.
- `AbstractController.i18n` builds `new Locale(lang)` from raw request input without validation.
- `SDF` is a shared, non-thread-safe `SimpleDateFormat`.
- Mutating operations (`FeaturesController`, `PropertiesController`, `HomeController`) act directly on the store; errors are reported through `msgType`/`msgInfo` variables.
