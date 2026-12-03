# web

Root web layer of the DragonRider console (`org.dragonrider.web`). It hosts the servlet entry points that put the `DragonRider` instance in the HTTP session, route requests by path to controllers, and provide the shared `RuneProvider`-based initialization used by the rest of the package.

## Files

- `DragonRiderDispatcherServlet.java`: `extends DragonRiderServlet`. Routes GET/POST by the first path segment (`getTargetView`, default `home`).
  - `doGet`: `/static/...` goes to `staticResourceController.get`; `api` goes to `operationsController.get`; unknown views become `VIEW_404`; otherwise sets `text/html` and calls the mapped controller's `get`.
  - `doPost`: `api` goes to `operationsController.post`; mapped views call `post`; otherwise `VIEW_404`.
- `DragonRiderServlet.java`: `extends HttpServlet`. `init(ServletConfig)` prints a banner, initializes DragonRider, builds the Thymeleaf engine, and registers controllers.
  - Protected fields: `dragonrider`, `runeprovider`, `templateEngine`, `staticResourceController`, `operationsController`, and static `mapOfControllers` (view name to `AbstractController`).
  - Init-param `SERVLETPARAM_RUNEPROVIDER` holds a class name. It is loaded with `Class.forName`, and its static `getInstance()` must return a `RuneProvider`.
  - Constants: `SERVLETPARAM_CSS`, `CSS_SESSIONATTRIBUTE_NAME`, `DRAGONRIDER_SESSIONATTRIBUTE_NAME`.
  - Registers `HomeController`, `InfosController`, `FeaturesController`, `PropertiesController`, `SettingsController`, `NotFoundController`, `AuditController`, `FeatureUsageController`, `TimeSeriesController`.
- `package-info.java`: package Javadoc only.

## Subfolders

- `bean/`: view-model `HomeBean` and shared `WebConstants` (view names, content types, `OP_*` operations). Look here for constant values.
- `console/`: `CustomMessageResolver` (properties-based messages) and `ImageProvider` (base64 flag images). Look here for console message or image issues.
- `controller/`: `AbstractController` and the page and JSON controllers. Look here to change a page or endpoint.
- `embedded/`: `HeraldServlet`, an alternate embedded console servlet, plus `ConsoleOperations`, `ConsoleRenderer`, and `ConsoleConstants`. Look here for the embedded console.
- `taglib/`: `FeatureTagEnable` and `FeatureTagDisable` JSP tags with `AbstractFeatureTag`. Look here for JSP feature-gating.
- `thymeleaf/`: `CustomMessageResolver` (Thymeleaf variant), `DRAGONRIDERDialect`, and the enable/disable attribute processors. Look here for Thymeleaf templates.
- `utils/`: `FileUtils` (classpath resource and image loading) and `WebUtils` (cookie and session helpers). Look here for resource loading or session access.

## Gotchas

- Servlets are configured in `web.xml`, which is outside this folder. Init-params such as the `RuneProvider` class name must be set there, or `init` fails.
- `DragonRiderServlet.init` skips `initializeDRAGONRIDER` when `dragonrider` is already non-null. Subclasses may set it first.
- `mapOfControllers` is a static, unsynchronized `HashMap`, populated once in `init`. Keys are `getSuccessView()` values, so a controller's view name is its routing key.
- `doGet` routes `/static/` only when the path length is greater than 1. Otherwise it falls through to the controller map.
- Both `DragonRiderDispatcherServlet` and `embedded/HeraldServlet` exist. Check `web.xml` to see which one is active.
