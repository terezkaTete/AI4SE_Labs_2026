# runeward

Spring AOP integration for DragonRider feature flipping. A `@Flip` annotation on an interface or its methods makes Spring wrap the bean in a proxy, and at call time the advisor checks the feature and either proceeds, returns `null`, or routes to an alternate bean or class.

## Files

- `Flip.java`: Runtime annotation (`@Target` METHOD, TYPE; `@Inherited`). Attributes:
  - `name()`: required feature id.
  - `toggledoctrine()`: `ToggleDoctrine` class to use instead of the default check (default `NullType.class`).
  - `flippingInitParams()`: JSON string converted to a map for the doctrine (default `""`).
  - `contextLocation()`: a `ContextLocation` (default `NONE`).
  - `alterClazz()`: replacement implementation class (default `NullType.class`).
  - `alterBean()`: replacement bean name (default `""`).
- `ContextLocation.java`: Enum for where the `ToggleContext` comes from:
  - `NONE`: no context.
  - `PARAMETER`: first method parameter that is a `ToggleContext`.
  - `DRAGONRIDER`: taken from the `DragonRider` instance.
- `FeatureAutoProxy.java`: `@Component("ff.autoproxy")`, extends `AbstractAutoProxyCreator`. The constructor sets the interceptor to the `@Component` value of `FeatureAdvisor` (`"ff.advisor"`). `getAdvicesAndAdvisorsForBean` scans only the bean class's interfaces (unwrapping CGLIB superclasses). Interfaces with `@Flip` on the type or any declared method get the advisor; others are not proxied.
- `FeatureAdvisor.java`: `@Component("ff.advisor")`, implements `MethodInterceptor`. Autowires `ApplicationContext` and `DragonRider`.
  - `invoke(MethodInvocation)`: finds the `@Flip` (method, then declaring interface, then executed class). If none, or the feature is off with no alternate, it proceeds or returns `null`. If the feature is on, it uses `alterBean` when the bean exists and differs from the executed bean, else `alterClazz` when valid and different.
  - `check(Flip, MethodInvocation)`: uses `checkOveridingStrategy` with a `ToggleDoctrine` built from `toggledoctrine` when set, otherwise `DragonRider.check(name, context)`.
  - `getDragonRiderAnnotation`, `getFlippingContext`: protected helpers.
- `package-info.java`: Package Javadoc only.

## Gotchas

- Proxying is interface-based. Beans with no `@Flip`-annotated interface or interface method are not advised, even if the class itself has `@Flip`. `FeatureAutoProxy` only inspects interfaces, so a `@Flip` on a concrete class is ignored by the proxy creator.
- `FeatureAutoProxy` caches results in a plain `HashMap` (`processedInterface`). It is not thread-safe.
- When the feature is off and no `alterBean` or `alterClazz` is set, `invoke` returns `null` without calling the target. This applies regardless of the method's return type.
- When the feature is off but `alterBean` or `alterClazz` is set, the original method runs.
- `invoke` uses `&` instead of `&&` in its alternate-selection conditions, so both operands are always evaluated.
- `DragonRider` and `ApplicationContext` must be available as Spring beans, since `FeatureAdvisor` autowires them.
- `flippingInitParams` must be valid JSON when `toggledoctrine` is used.
- With `ContextLocation.PARAMETER`, the context comes from the first `ToggleContext` parameter. Check the truncated `getFlippingContext` body before relying on details beyond this.
