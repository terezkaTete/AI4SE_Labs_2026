# security

Defines the permission contract used by Feature Toggle (package `org.dragonrider.security`). It contains an interface for checking the current user's permissions and an abstract base class that serializes them to JSON. Concrete implementations live elsewhere and are supplied by the application.

## Files

- `AuthorizationsManager.java`: interface for authorization checks. Methods:
  - `String getCurrentUserName()`: logged-in user name, used for audit.
  - `Set<String> getCurrentUserPermissions()`: permissions of the current user.
  - `Set<String> listAllPermissions()`: all available permissions. The Javadoc notes that Spring Security does not provide this out of the box and it must be overridden, for example with a dedicated SQL query.
  - `String toJson()`: JSON serialization.
- `AbstractAuthorizationManager.java`: abstract base implementing `AuthorizationsManager`. It implements `toJson()` and `toString()` (which delegates to `toJson()`). The JSON has the form `{"type":"<fully qualified class name>", "permissions":["..."] }`, built from `listAllPermissions()`. Subclasses must implement the remaining interface methods.
- `package-info.java`: package Javadoc describing security (permissions) for Feature Toggle.

## Gotchas

- `toJson()` and `toString()` call `listAllPermissions()`, so any subclass override of that method runs on every serialization. Return an empty set rather than null when nothing is available; a null is tolerated but produces an empty array.
- `toJson()` does not escape permission strings. Permission names containing `"` or `\` produce invalid JSON.
- `listAllPermissions()` is the only method that enumerates permissions. Implementations backed by Spring Security need to override it explicitly.
- The `type` field is `getClass().getName()`, so it reflects the runtime implementation class.
- No thread-safety guarantees are documented in these files.
