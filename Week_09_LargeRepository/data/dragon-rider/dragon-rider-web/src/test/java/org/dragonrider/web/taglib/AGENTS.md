# taglib

Unit tests for the JSP tag handlers in `org.dragonrider.web.taglib`. The tests cover `FeatureTagEnable`, which renders its body based on a DragonRider feature toggle. They run with JUnit 4, Mockito, and Spring's `MockPageContext`.

## Files

- `FeatureTagEnableTest.java`: JUnit 4 test class for `FeatureTagEnable`.
  - `setUp()` (`@Before`) creates a Mockito `spy` of `new DragonRider()`, calls `createFeature("my-awesome-feature")` and `enable("my-awesome-feature")`, and stores the spy in a `MockPageContext` under `ConsoleConstants.DRAGONRIDER_SESSIONATTRIBUTE_NAME`. It sets the request local name to `localhost`, then configures the tag with `setPageContext`, `setFeatureid("my-awesome-feature")`, and `setShareHttpSession(false)`.
  - `it_should_render_feature_using_current_execution_context`: with sharing off, `doStartTag()` returns `Tag.EVAL_BODY_INCLUDE` and calls `dragonrider.check("my-awesome-feature", <current ToggleContext>)`.
  - `it_should_render_feature_using_new_execution_context_because_of_http_session_sharing`: with `setShareHttpSession(true)`, `check` is not called with the current context. It is called with a new, non-empty `ToggleContext` whose `getString("LOCALE")` is `"localhost"`.
- Classes under test (main sources, not in this folder): `FeatureTagEnable`.
- Collaborators: `org.dragonrider.DragonRider`, `org.dragonrider.core.ToggleContext`, `org.dragonrider.web.embedded.ConsoleConstants`.

## Gotchas

- `FeatureTagEnable` is tested with a `DragonRider` instance that must be found in the page context under the session attribute name. Without it, the tag has no toggle source to check.
- The tag must have a page context set (`setPageContext`) before `doStartTag()`.
- Test setup depends on `DragonRider` being spied, so `check` calls can be verified. Keep `DragonRider` non-final, or the spy and `Mockito.verify` will fail.
- With `shareHttpSession` enabled, the tag evaluates the feature in a new context built from the request, not the session's current context. The test expects the `LOCALE` key to carry the request local name.
- Assertions use `assertSame` on `getCurrentContext()` to confirm the tag does not replace the current execution context.
- Tests share no state across methods because `setUp()` runs before each test.
