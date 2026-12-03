# utils

Static helper classes for the `org.dragonrider.web` web layer: `FileUtils` loads classpath resources as strings, streams, or resized Base64 images, and `WebUtils` reads and writes cookies and session attributes on `HttpServletRequest`.

## Files

- **FileUtils.java**: `public class` with a private constructor and only static methods. `BUFFER_SIZE` is 4096.
  - `loadFileAsString(String fileName)`: reads a classpath resource line by line (UTF-8 via `WebConstants.UTF8_ENCODING`) and appends `WebConstants.NEW_LINE` after every line. Throws `FileNotFoundException`.
  - `loadFileAsStringWithBuffer(String fileName)`: reads the resource with a 4096-byte buffer and returns it as a String. Throws `IOException`.
  - `loadFileAsOutputStream(String fileName)`: returns a `ByteArrayOutputStream` with the file's bytes. Throws `FileNotFoundException`.
  - `loadAndResizeImage(String fileName)`: reads an image, redraws it at a fixed 130x180 pixels, and writes it to a `ByteArrayOutputStream` in the format given by the file extension. Wraps `IOException` in `IllegalArgumentException`.
  - `loadAndResizeImageAsByteArray(String)` and `loadAndResizeImageAsBase64(String)`: the same resized image as a `byte[]` or Base64 string (`DatatypeConverter.printBase64Binary`).
  - Resource lookup (private `getResourceAsStream`): tries `FileUtils.class.getResourceAsStream`, then the class loader, then the thread context class loader. Throws `FileNotFoundException` if all three return null.
- **WebUtils.java**: `public class` with no explicit constructor and only static methods. Uses `org.dragonrider.utils.Util.assertNotNull` on the request.
  - `getCookie(HttpServletRequest, String name)`: returns the first cookie with that name, or null.
  - `getSessionId(HttpServletRequest)`: returns the current session ID, or null. Does not create a session.
  - `getSessionAttribute(HttpServletRequest, String name)`: returns the attribute, or null. Does not create a session.
  - `setSessionAttribute(HttpServletRequest, String name, Object value)`: sets the attribute, creating the session if needed. A null value removes the attribute and does not create a session.

## Gotchas

- `FileUtils` resources are resolved from the classpath only. Paths are relative to the class loader, not the filesystem.
- `loadAndResizeImage` forces 130x180 pixels and does not preserve the aspect ratio.
- `loadAndResizeImage` depends on `ImageIO.read`. For an unsupported format, `read` returns null and the next call, `image.getType()`, throws a `NullPointerException`.
- `loadAndResizeImage` depends on `javax.xml.bind.DatatypeConverter` and `javax.imageio`. The JAXB API is not part of the JDK from Java 11 onward, so it must be on the classpath.
- `loadFileAsStringWithBuffer` decodes each buffer chunk separately with `new String(b, 0, n)`, which uses the platform default charset. A multi-byte character split across a buffer boundary can be corrupted.
- The input streams in `loadFileAsStringWithBuffer`, `loadAndResizeImage` and `loadFileAsOutputStream` are not closed in the code shown. The `bos.close()` in `loadAndResizeImage` is a no-op for `ByteArrayOutputStream`.
- `loadFileAsString` always appends a trailing newline, even if the file has none.
- `WebUtils` requires a non-null request. Session-reading methods are safe when no session exists; use the `setSessionAttribute` path if you need a session to be created.
- The source of `FileUtils` was truncated in the input, so `loadFileAsOutputStream` is described only from its visible part.
