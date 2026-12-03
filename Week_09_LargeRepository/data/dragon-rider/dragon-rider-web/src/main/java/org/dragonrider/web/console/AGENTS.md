# console

Web-layer helpers for the Thymeleaf console UI of `dragonrider-web`: a custom message resolver backed by embedded properties files, and a cached, singleton image loader that exposes flag images as base64 data URIs.

## Files

- `CustomMessageResolver.java`: Thymeleaf `IMessageResolver` (name `customMessageResolver`, order `0`) that reads messages from `dragonrider-messages.properties` and locale variants `dragonrider-messages_<lang>.properties` on the classpath.
  - `initialize()`: loads the default `dragonrider-messages.properties`; must be called before use, since the default `Properties` is otherwise empty.
  - `resolveMessage(ITemplateContext, Class<?>, String, Object[])`: looks up the key; applies `MessageFormat` when args are given; returns a red `"<key> not found"` span for unknown keys.
  - `createAbsentMessageRepresentation(...)`: returns `"{}: NOT STRING FOUND"` (note: it uses `String.format`, so the `{}` placeholder is not substituted).
  - `getName()`: returns `customMessageResolver`.
  - Locale files are cached per language in `messages`; a missing locale file falls back to the defaults.
- `ImageProvider.java`: singleton (`getInstance()`) that loads `static/img/<name>.<type>` from the classpath, resizes it to 130x180, and caches the base64 result.
  - `addImageToContext(WebContext ctx, String imageName, ImageType type)`: sets the Thymeleaf variable `flagFrance` to `data:image/jpg;base64,...`.
  - `ImageType` enum: `png`, `jpg`, `jpeg`.

## Gotchas

- `CustomMessageResolver` is not a Spring bean in this folder; the caller must instantiate it and call `initialize()`. Its classpath resource loading uses `CustomMessageResolver.class.getClassLoader()`.
- `ImageProvider` has a private constructor; obtain it only via `getInstance()`. The cache is unbounded and never evicted.
- `ImageProvider` writes the resized image using `type.toString()` as the format name, but always labels the data URI as `image/jpg`, so `png` content is mislabeled.
- The variable name `flagFrance` is hard-coded in `addImageToContext`, regardless of `imageName`.
- `getImage` caches nothing when the file is missing, so each call logs a warning and retries the lookup.
- `fromFileToBase64` throws `IllegalArgumentException` on I/O failure; a null `ImageIO.read` result (unsupported format) causes a `NullPointerException` instead.
- The `loadedImages` map and `CustomMessageResolver.messages` are plain `HashMap`s with no synchronization, so concurrent first-time lookups are not thread-safe.

## Subfolders

None.
