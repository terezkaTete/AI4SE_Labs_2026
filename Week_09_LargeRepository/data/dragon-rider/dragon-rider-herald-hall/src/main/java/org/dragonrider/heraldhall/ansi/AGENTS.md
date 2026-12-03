# ansi

Small ANSI terminal helper package for the herald hall module. It defines ANSI escape-code enums for colors and text attributes, the escape-sequence constants, and `AnsiTerminal`, a static utility that prints colored text and simple timestamped log lines to the console.

## Files

- `AnsiTerminal.java`: static utility class (private constructor, implements `AnsiConstants`). Key methods:
  - `setup(AnsiForegroundColor, AnsiBackGroundColor, AnsiTextAttribute)`: builds and prints an escape sequence `PREFIX + attr + SEPARATOR + fg + SEPARATOR + bg + POSTFIX`. Null arguments emit an empty slot.
  - `foreGroundColor(color)`, `textAttribute(attr)`: wrappers around `setup`.
  - `print(String)`, `print(String, OSSupported)`, `print(String, AnsiForegroundColor)`: print text, optionally colored.
  - `white`, `yellow`, `red`, `cyan`, `green(String)`: colored print shortcuts.
  - `logInfo`, `logWarn`, `logError(String)`: print `yyyy-MM-dd HH:mm:ss` timestamp plus a colored `[INFO ]`, `[WARN ]` or `[ERROR]` tag, then the text and a newline.
- `AnsiConstants.java`: interface with `PREFIX = "\033["`, `SEPARATOR = ";"`, `POSTFIX = "m"`.
- `AnsiForegroundColor.java`: enum BLACK..WHITE with codes 30–37; `getCode()`.
- `AnsiBackGroundColor.java`: enum BLACK..WHITE with codes 40–47; `getCode()`.
- `AnsiTextAttribute.java`: enum `CLEAR(0)`, `BOLD(1)`, `LIGHT(1)`, `DARK(2)`, `UNDERLINE(4)`, `REVERSE(7)`, `HIDDEN(8)`; `getCode()`.
- `package-info.java`: package declaration only, with license header.

## Collaborators

- Depends on `org.dragonrider.heraldhall.util.OSUtil` (`getCurrentOS()`) and `OSSupported` (enum with `WINDOWS`, `UNIX`, `OS_X`, `SOLARIS`).
- Depends on Jansi (`org.fusesource.jansi.AnsiConsole`) for Windows output.

## Gotchas

- No configuration keys, init-params or annotations. Everything is static; nothing is instantiated.
- `print(text)` picks the stream from `OSUtil.getCurrentOS()`. On `WINDOWS` it writes through `AnsiConsole.out`, which is needed for ANSI rendering there. On other OSes it writes to `System.out`. Passing `null` as the OS falls back to plain `System.out`.
- `print(String, OSSupported)` has no branch for a `null` OS in the switch beyond the explicit null check. Any other unlisted OS value would print nothing.
- `AnsiTerminal` changes the terminal's color state and does not reset it. Callers should emit `textAttribute(AnsiTextAttribute.CLEAR)` or `setup(null, null, CLEAR)` when finished, or the color carries over into later output. Note that `setup` with null arguments emits empty fields such as `ESC[;;m`, which is not a clean reset.
- `LIGHT` and `BOLD` both use code 1.
- `SDF` is a `SimpleDateFormat`, which is not thread-safe. Concurrent calls to `logInfo`, `logWarn`, or `logError` can race on it.
- `logX` methods use three separate `print` calls, so output from concurrent threads can interleave.

## Subfolders

(none)
