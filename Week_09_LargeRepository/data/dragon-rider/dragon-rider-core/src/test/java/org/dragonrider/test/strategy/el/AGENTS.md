# el

Unit tests for the EL (expression-based) toggle strategy in `dragonrider-core`. They cover `ExpressionFlipStrategy` (feature evaluation through a DragonRider instance and directly) and `ExpressionParser` (parsing, operator precedence, and evaluation of boolean expressions).

## Files

- `ExpressionFlipStategyTest.java`: JUnit 4 integration tests for `ExpressionFlipStrategy`. The class name keeps the upstream typo "Stategy".
  - Builds `new DragonRider("test-expressionFlipStategy-ok.xml")` and wraps it in `AssertDragonRider`.
  - `testExpression`: checks feature `D` has a toggle doctrine with init params and that `check("D")` is true.
  - `testEnableC` / `testEnableB`: after `enable("C")`, `D` is not flipped; after `enable("B")`, `D` is flipped.
  - `testExplicitevaluate`: calls `evaluate(name, relicVault, ToggleContext)` directly. A context entry under `ExpressionFlipStrategy.PARAM_EXPRESSION` overrides the feature name as the expression to evaluate.
- `ExpressionParserTest.java`: tests `ExpressionParser` and `ExpressionNode`.
  - `parseExpression(String)` returns an `ExpressionNode`. Tests check its `toString()` output (e.g. `"A|B&C"` becomes `"A OR (B AND C)"`) and its `evalue(Map<String,Boolean>)` result.
  - Syntax covered: `|` and `&` as binary operators, `!` as negation, and parentheses. `&` binds tighter than `|`.
  - `testDeepTree` checks `getSubNodes()` and `getOperator()` (`ExpressionOperator.OR`) on a nested expression.
  - `testConstructor` uses reflection to call the private no-arg constructor of `ExpressionParser`, so it is not meant to be instantiated.
  - `testInit` covers `ExpressionNode(String)`, `setOperator`, and `setValue`.
  - `testValuesOf` checks `ExpressionOperator.valueOf("OR")` and `values()`.

## Dependencies

- Main classes under test: `org.dragonrider.strategy.el.ExpressionFlipStrategy`, `ExpressionParser`, `ExpressionNode`, `ExpressionOperator`.
- `org.dragonrider.DragonRider`, `org.dragonrider.core.ToggleContext`, and `org.dragonrider.test.AssertDragonRider`.
- JUnit 4 (`org.junit.Test`, `org.junit.Assert`) and `junit.framework.TestCase`.

## Gotchas

- The integration test depends on the XML config `test-expressionFlipStategy-ok.xml` being loaded by `DragonRider`. Feature `D` must be defined there with an expression that relies on `B` and `C`.
- `ExpressionParserTest` extends `junit.framework.TestCase` but also uses JUnit 4 `@Test` annotations. Both sets of runner behavior apply.
- With a `null` `ToggleContext`, `evaluate` returned `true` for both `"D"` and `"TOTO"` in the tests. An expression set in the context changes the result.
- An empty or blank expression (`"|"`) evaluates to `false` in the parser tests.
