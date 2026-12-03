# exception

This folder holds a test-only exception type in the `dragon-rider-rune-ward` module's test sources (`org.dragonrider.runeward.test.exception`). Tests in this module can throw or catch it to exercise error paths.

## Files

- `ApplicationException.java`: an unchecked exception that extends `RuntimeException`.
  - Public no-arg constructor `ApplicationException()` sets the message to `"Application Exception!"`.
  - Has `serialVersionUID = 1L`.
  - No constructors accept a message, cause, or other arguments.

## Gotchas

- It is unchecked, so callers do not need `throws` clauses or `try`/`catch` blocks to compile.
- It is in `src/test/java`, so it is not on the main runtime classpath. Production code in other modules cannot reference it.
- The message is fixed. To distinguish failures, assert on the exception type rather than the message text, or add a constructor first.
- Only the no-arg constructor exists. Calls like `new ApplicationException("...")` or `new ApplicationException(cause)` will not compile.
