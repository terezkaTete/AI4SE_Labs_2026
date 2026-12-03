# views

Thymeleaf server-side templates (XHTML-style `.html` files) for the DRAGONRIDER Administration Console. Each `view-*.html` renders one admin page, or a reusable fragment (header, navbar, messages, modals) that other views include. Templates are rendered by Spring MVC controllers in `dragon-rider-web`; they contain no Java code.

## Files

- `view-header.html`: fragment `head` (th:fragment="head"). Shared `<head>` with meta tags, icons, Bootstrap/font-awesome/style CSS, jQuery 1.9.1, `base.js`, `dragon-rider.js`. Sets `<title>` from `${TITLE}`. Included by every page via `th:include="header :: head"`.
- `view-navbar.html`: fragments `navbar` (top bar: brand, `${version}`, locale switcher using `?lang=en|es|fr|de|ja`) and subnavbars `subnavbar`, `subnavbarfeatures`, `subnavbarproperties`, `subnavbarsupervision`, `subnavbaraudit`, `subnavbarback`. Subnavbars show `${uptime}` and link to `@{home}`, `@{features}`, `@{properties}`, `@{featureUsage}`, `@{settings}`, `@{infos}`.
- `view-messages.html`: fragment `messagebar`. Renders a flash alert when `${msgInfo}` is set, with CSS class `alert-${msgType}`.
- `view-home.html`: dashboard (`th:include="navbar :: subnavbar"`). Reads `${homebean.*}` (relic-vault, propertyStore, monitoring, security, nbFeature, nbProperties, and others). Shows a `static/img/db/db-<value>.png` icon, or `disabled.png` when the value is `'disabled'`. Includes the `modal-home` fragments.
- `view-features.html`: feature table (DataTables `#featureTable`) over `${listOfFeatures}`. Reads `feat.uid`, `group`, `description`, `permissions`, `toggle-doctrine`, `customProperties`, `enable`. Toggle checkbox calls `toggle(this)`. Includes the feature modals.
- `view-properties.html`: property table (DataTables `#propertyTable`) over `${listOfProperties}`. Reads `curProp.name`, `value`, `type`, `fixedValues`, `description`. Includes `modal-properties` fragments.
- `view-modal-features.html`: fragments `modal-import` (POST `@{home}`, multipart field `flipFile`, hidden `op=import`), `modal-edit` (POST `@{features}`, field `uid` readonly, `groupList`, strategy presets such as `org.dragon-rider.strategy.PonderationStrategy`). Also other feature modals.
- `view-modal-home.html`: fragments `modal-createSchema` (hidden `op=createSchema`) and `modal-clearCache` (hidden `op=clearCache`), both POST to `@{home}`.
- `view-modal-properties.html`: fragments `modal-createProperty` (POST `@{properties}`, hidden `op=createProperty`, fields `featureid`, `name`, `pDesc`, `pType`, `pValue`) and related `modal-updateProperty`, `modal-deleteProperty`, `modal-rename`, `modal-copy`.
- `view-featureUsage.html`: usage dashboard with jqPlot charts. Pie data from `api/featureUsage/pieHitRatio` and `api/featureUsage/pieUserRatio`. Date form POSTs to `@{featureUsage}` with `slotfrom`/`slotto`. Uses `${from}`, `${to}`, `${fromJS}`, `${toJS}`.
- `view-audit.html`: audit trail table over `${auditTrail}` (`event.date`, `action`, `type`, `name`, `user`, `hostName`, `source`, `uuid`, `timestamp`). POSTs the date filter to `@{audit}`. Detail link is `@{api} + '/audit/' + uuid + '?key=' + timestamp`.
- `view-settings.html`: audit on/off switch bound to `${auditEnable}`, calls `dragon-rider_toggleAudit()`.
- `view-infos.html`: static "About" page listing integrated technologies (static logo images and external links).
- `view-404.html`: error page using i18n keys `404.title`, `404.subtitle`, `404.back`.
- `view-timeSeries.html`: time-series chart page using jqPlot (`jqplot.cursor.min.js` and related plugins).

## Gotchas

- Templates are named `view-*.html`, but the view name passed to Thymeleaf is the name without the prefix (`view-` and `.html` are part of the file name). Fragment references such as `header :: head` and `modal-properties :: modal-createProperty` use the name without the `view-` prefix, so `view-modal-properties.html` is referenced as `modal-properties`. Check the Thymeleaf resolver configuration in `dragon-rider-web` before assuming otherwise.
- Asset paths are relative `static/...` and are resolved through `@{...}`. Images and JS must exist under the web static resources.
- All text comes from `#{...}` message keys, so a missing key shows as a placeholder in the page. Locale is set by `?lang=`.
- Templates depend on model attributes that the controllers must supply. A missing attribute renders empty or fails in SpEL (for example `feat.toggle-doctrine.class.simpleName` when `toggle-doctrine` is null, which the `th:if` guards).
- `view-featureUsage.html` calls `dragon-rider_renderPie`, `dragon-rider_computePieHitRatio`, and `dragon-rider_getBarHitRatio`, which are defined in `static/js/dragon-rider.js`. Do not rename them without updating that file.
- Some page DOM ids repeat (`id="detail"`, `id="x"`, `id="myModalLabel"`) across fragments. Use class or name selectors when scripting.
- Several pages load jQuery or Bootstrap again from external CDNs (`view-audit.html`), which may conflict with the local `header` includes.
