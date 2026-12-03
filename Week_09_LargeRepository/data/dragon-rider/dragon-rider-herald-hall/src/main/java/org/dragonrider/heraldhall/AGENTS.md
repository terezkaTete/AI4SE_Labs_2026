# heraldhall

Interactive command-line console (the `dragonrider` prompt) for operating DRAGONRIDER environments. It reads user commands, connects to a target `DragonRider` instance, and displays its features and properties. The classes here handle input dispatch, option definitions, and terminal output.

## Files

- `MainHeraldHall.java`: `main(String[])` prints the banner, creates `DragonRiderHeraldHallProcessor("dragonrider-heraldhall-config.xml")`, then loops on `System.in`, calling `displayPrompt(main.getCurrentEnv())` and `main.evaluate(line)`.
- `DragonRiderHeraldHallProcessor.java`: command dispatcher. Constructor `(String springConfFile)` calls `parseSpringContext`. `evaluate(String)` routes to `dispatchCommandNotConnected` (help, `?`, `ls`/`list`, `exit`/`quit`, `connect`) or `dispatchCommandConnected` (help, `features`, `properties`, `conf`, `list`/`ls`, `enable`, `disable`, `quit` to disconnect, `exit`). Keeps `envs`, `users`, `currentEnv` and `currentDRAGONRIDER`. Parses arguments with commons-heraldhall `DefaultParser`.
- `DragonRiderHeraldHallOptions.java`: private constructor; static factories returning commons-heraldhall `Options`:
  - `connectOptions()`: `-u/--user`, `-p/--passwd` (optional).
  - `enableFeatureOptions()`: `-f/--feature` (required).
  - `enableGroupOptions()`: `-g/--group` (required).
  - `grantOptions()`: `-f/--feature`, `-r/--role` (required).
  - `addGroupOptions()`: `-f/--feature`, `-g/--group` (required).
  - `propertyOptions()`: `-p/--property`, `-v/--value` (required).
- `DragonRiderHeraldHallDisplay.java`: private constructor; static rendering. Public: `displayBanner()`, `displayPrompt(String)`, `displayHelpNotConnected()`, `displayHelpConnected()`. The processor also calls `displayEnvironments`, `displayFeatures`, `displayProperties` and `displayConf`. Private static map `uxTypes` maps simple type names (`Integer`, `Boolean`, `LogLevel`, ...) to `org.dragonrider.property.Property*` class names; `String` maps to `EstateScroll`.
- `package-info.java`: package declaration and Javadoc only.

## Collaborators

- `org.dragonrider.DragonRider` (`getRelicVault()`, `getPropertiesStore()`), `RelicVault`, `PropertyStore`.
- `org.dragonrider.heraldhall.ansi.AnsiTerminal` for all colored and log output.
- Spring `ClassPathXmlApplicationContext`; commons-heraldhall `CommandLine`, `DefaultParser`, `Options`, `ParseException`; commons-lang `StringUtils`.

## Gotchas

- Nothing here is injected. `MainHeraldHall` constructs the processor directly. The Spring file name is passed to the constructor and loaded through `ClassPathXmlApplicationContext`, so it must be on the classpath.
- `DragonRiderHeraldHallProcessor` is not thread-safe. Its state (`currentEnv`, `currentDRAGONRIDER`, the maps) is mutated without synchronization. The main loop is single-threaded.
- `console.readLine()` returns `null` at end of input. `evaluate(null)` then throws a `NullPointerException` in `dispatchCommandNotConnected`.
- Connected commands are matched on the first token of `commandLine.split(" ")`. Leading spaces produce an empty token.
- `quit` while connected only disconnects. `exit` terminates the program.
- The `-p` option in `connectOptions()` is documented as "username to connect to env", a copy of the `-u` text. The password is taken as a plain command-line argument.
- Output uses ANSI escapes and leaves the terminal color state set. See `ansi/AGENTS.md` before changing colors.

## Subfolders

- `ansi/`: ANSI color and text-attribute enums, plus `AnsiTerminal`, the static console and log-line helper. Look here when changing colors, log formatting, or Windows output.
- `util/`: `OSUtil` and `OSSupported`, which detect the operating system for `AnsiTerminal`. Look here when OS-specific output behaves wrongly.
