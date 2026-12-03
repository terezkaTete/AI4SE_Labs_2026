# taglib

Servlet/JSP tag handlers that show or hide page content based on DragonRider feature status. Each tag evaluates a `featureid` against the `DragonRider` bean in the page's scope chain, then includes or skips its body.

## Files

- `AbstractFeatureTag.java`: Base `TagSupport` for all feature tags. Constructor calls `init()`.
  - `doStartTag()`: Finds the `DragonRider` bean via `pageContext.findAttribute(getDragonRiderAttributeName())`, evaluates the feature, exposes the result, and returns `EVAL_BODY_INCLUDE` or `SKIP_BODY`.
  - `eval(DragonRider, PageContext)`: Builds the execution context and restores the original context in `finally` when shared-session mode is on.
  - `evalWithExecutionContext(...)`: Abstract hook implemented by subclasses.
  - `displayError(String)`: Prints an inline red HTML error; it does not throw.
  - Attributes: `featureid`, `var`, `scope`, `shareHttpSession`. Constant `dragonriderAttributeName` comes from `ConsoleConstants.DRAGONRIDER_SESSIONATTRIBUTE_NAME`.
- `FeatureTagEnable.java`: `<dragonrider:enable>`. Body shown when `dragonrider.check(featureid, ctx)` is true.
- `FeatureTagDisable.java`: `<dragonrider:disable>`. Body shown when the feature is not enabled (`!dragonrider.check(...)`).
- `package-info.java`: Package Javadoc only.

## Behavior and gotchas

- **Bean lookup:** The `DragonRider` bean must exist in some JSP scope under `DRAGONRIDER_SESSIONATTRIBUTE_NAME`. If it is missing, the tag writes an error message into the page and does not throw.
- **Unknown features:** If the feature does not exist and `dragonrider.isAutocreate()` is false, an error is written into the page. Autocreate lets unknown features pass through to `check`.
- **Shared session mode:** With `shareHttpSession=true`, a new `ToggleContext` is built from the current context. It adds `LOCALE` from `request.getLocalName()` and every request parameter as a comma-joined string. The original context is restored afterward.
- **Context restore:** Without `shareHttpSession`, the current context is used directly and is not restored.
- **Result exposure:** When `var` is set, the boolean result is stored with `pageContext.setAttribute(var, result, scope)`. The body is still governed by the same result.
- **Exceptions:** Only `IOException` is wrapped, as `JspException("Error occur when processing TAG DRAGONRIDER")`.
- **Instantiation:** Tag handlers are created and pooled by the JSP container. Tag library descriptors (TLD) are not in this folder.
- **Dependencies:** `org.dragonrider.DragonRider`, `org.dragonrider.core.ToggleContext`, `org.dragonrider.core.Feature`, `org.dragonrider.core.RelicVault` (Javadoc only), and `org.dragonrider.web.embedded.ConsoleConstants`.
