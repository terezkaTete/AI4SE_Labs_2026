# el

Boolean expression strategy for DragonRider feature flipping. It parses expressions such as `(A|B) & !C` into an `ExpressionNode` tree and evaluates them against the status of other features.

## Files

- `ExpressionFlipStrategy.java`: `RevolvingDoctrine` subclass that evaluates a feature's `expression` init param. Constructors: no-arg (for introspection) and `(String featureName, String expression)`. Key methods: `init(String, Map<String,String>)`, `evaluate(String, RelicVault, ToggleContext)`. Constant `PARAM_EXPRESSION = "expression"`.
- `ExpressionParser.java`: final utility class with a private constructor. `public static ExpressionNode parseExpression(String)` removes spaces, then builds the tree. Operators are `|`, `&`, `!`, and parentheses group sub-expressions.
- `ExpressionNode.java`: tree node, either a leaf (`value` = feature uid) or an operator node (`operator` + `subNodes`). Key methods: `boolean evalue(Map<String,Boolean>)`, `toString()`, plus getters and setters for `operator`, `value`, and `getSubNodes()`.
- `ExpressionOperator.java`: enum `OR('|')`, `AND('&')`, `NOT('!')`. `getChar()` returns the symbol.
- `package-info.java`: package Javadoc only.

## Dependencies

- `org.dragonrider.strategy.RevolvingDoctrine`: supplies `getInitParams()`, `init()`, and `assertRequiredParameter()`.
- `org.dragonrider.core`: `Feature` (`getUid()`, `isEnable()`, `getToggleDoctrine()`), `RelicVault` (`readAll()`), `ToggleContext` (`containsKey()`, `getString()`).

## Gotchas

- Instantiation: the no-arg constructor is used by introspection. `init()` must find `expression` or it fails via `assertRequiredParameter`.
- Evaluation order: a non-null `ToggleContext` containing `expression` overrides the stored expression. Otherwise the expression stored for `featureName` is used. If neither exists, `evaluate` returns `true`.
- Shared static state: `mapOfValue` and `cachedExpression` are `static` `HashMap`s shared by all instances. They are not thread-safe and are never evicted. Parsed trees are cached by expression string.
- Nested strategies: a referenced feature whose toggle doctrine is also `ExpressionFlipStrategy` contributes only its `isEnable()` flag. It is not evaluated recursively.
- Unknown names: a feature name in an expression that is absent from the store evaluates to `false` (`ExpressionNode.evalue` returns false for missing keys).
- Empty or null operator: `ExpressionNode.evalue` treats any non-leaf node whose operator is neither `NOT` nor `AND` as `OR`. A node with no operator and no value therefore evaluates to `false`.
- Parentheses: `extractExprWithinParenthesis` scans forward without bounds checks. An unclosed `(` causes an `ArrayIndexOutOfBoundsException`.
- Whitespace: `parseExpression` strips all spaces before parsing.
- Serialization: `ExpressionFlipStrategy` implements `Serializable` with a fixed `serialVersionUID`. Keep it stable when changing fields.
