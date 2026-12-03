# heraldhall

Test sources for the `org.dragonrider.heraldhall` package: JUnit tests that drive the Herald Hall command-line interface (`DragonRiderHeraldHallProcessor`) and check its helper classes. No subfolders.

## Files

- `AbstractCommandLineTest.java`: abstract base class for CLI tests. `@Before init()` creates `processor = new DragonRiderHeraldHallProcessor("dragonrider-heraldhall-config.xml")` and redirects `System.out`/`System.err` into `outContent`/`errContent` (`ByteArrayOutputStream`). `assertOutputContains(String...)` checks that captured stdout contains each string. `@AfterClass cleanUpStreams()` sets `System.out`/`System.err` to `null`.
- `AnsiTerminalTest.java`: unit tests for `ansi.AnsiTerminal`, `ansi.AnsiBackGroundColor`, `ansi.AnsiForegroundColor`, `ansi.AnsiTextAttribute`, `util.OSSupported` and `util.OSUtil`. Uses reflection to call private constructors of `AnsiTerminal` and `OSUtil`. `simuMain()` starts `MainHeraldHall.main` on a thread for 1 second, then interrupts it.
- `ParserTest.java`: exercises the commons `CommandLineParser`/`DefaultParser` with `DragonRiderHeraldHallOptions.connectOptions()` and parses `connect dev -u admin -p password`. Has no assertions; it prints results.
- `TestConnected.java`: extends `AbstractCommandLineTest`. Logs in with `connect dev -u admin -p admin`, then runs many commands via `processor.evaluate(...)` (for example `enableAudit`, `enable -f first`, `grant`, `revoke`, `addToGroup`, `update -p g -v DEBUG`). It asserts `getCurrentEnv()` and `getCurrentDRAGONRIDER().isEnableAudit()`. It swaps in an `AuthorizationsManager` stub, clears the relic vault and properties store, then runs `quit`. Reflection tests cover private constructors of `DragonRiderHeraldHallDisplay` and `DragonRiderHeraldHallOptions`.
- `TestNotConnected.java`: extends `AbstractCommandLineTest`. Covers commands run before login: `help`/`?` (expects output "you are not connected"), `list`, `ls`, invalid commands, and bad `connect` attempts (asserts `getCurrentEnv()` is null). Also calls `DragonRiderHeraldHallDisplay.displayBanner()` and `displayPrompt(null)`.

## Gotchas

- `AbstractCommandLineTest` depends on the classpath resource `dragonrider-heraldhall-config.xml`. Tests fail if it is missing.
- `init()` replaces `System.out`/`System.err` on every test but never restores them. `cleanUpStreams()` sets them to `null` rather than the originals, so later tests in the same JVM that print may fail or lose output.
- `TestConnected` and `TestNotConnected` depend on the `dev` environment, the `admin`/`admin` credentials, and the `first`/`GRP1` feature and group names in the config. Changing those config values breaks the tests.
- Many `processor.evaluate(...)` calls in `TestConnected` have no assertions; they only check that nothing throws.
- `AnsiTerminalTest.simuMain()` starts a real thread running `MainHeraldHall.main` and does not join it. Exceptions inside the thread are swallowed.
- Several tests use reflection (`setAccessible(true)`) to call private constructors, so they only check that utility classes can be instantiated.
