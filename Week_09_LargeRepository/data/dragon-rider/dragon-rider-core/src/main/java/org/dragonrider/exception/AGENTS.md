# exception

Custom unchecked (RuntimeException) exceptions raised by the dragonrider-core framework when features, groups, properties, or audit tables are missing, duplicated, mistyped, or inaccessible. Package-level Javadoc is in `package-info.java`.

## Files

- `FeatureNotFoundException.java`: thrown when a feature is not in the store. Constructors: `(String featureName)`, `(String featureName, Throwable parentException)`. Message: `"<name> does not exist in store"`.
- `FeatureAlreadyExistException.java`: thrown on a duplicate feature uid. Constructor: `(String featureName)`. Message: `"<name> already exist in store, duplicate uid"`.
- `FeatureAccessException.java`: generic feature store access failure. Constructors: `(String msg)`, `(String msg, Throwable parent)`.
- `PropertyNotFoundException.java`: thrown when a property does not exist. Constructor: `(String propertyName)`. Message: `"<name> does not exist"`.
- `PropertyAlreadyExistException.java`: thrown on a duplicate property name. Constructor: `(String propertyName)`. Message: `"<name> already exist in store, duplicate 'name'"`.
- `PropertyAccessException.java`: generic property access failure. Constructors: `(String msg)`, `(String msg, Throwable parent)`.
- `InvalidPropertyTypeException.java`: property value has the wrong type. Constructors: `(String msg)`, `(String msg, Throwable parent)`.
- `GroupNotFoundException.java`: group operation attempted on a missing group. Constructor: `(String groupName)`. Message: `"<name> group does not exist in store"`.
- `AuditAccessException.java`: error while accessing AUDIT tables. Constructors: `(String msg)`, `(String msg, Throwable parent)`.
- `package-info.java`: package Javadoc only, no code.

## Gotchas

- All classes extend `RuntimeException`, so callers are not forced to catch them; errors surface at runtime.
- Only `FeatureNotFoundException` has a constructor that wraps a parent cause with a generated message. The other "NotFound"/"AlreadyExist" classes accept only a name and cannot carry a cause.
- Messages are built by string concatenation of the name, so a null name yields `"null does not exist..."`.
- Several Javadoc comments are copy-pasted (e.g. `PropertyAccessException` says "Store could be parameterized to through exception when Feature not found"); rely on the class name and code, not the comments.
- Each class has a `serialVersionUID`. Some share the same value (`5153793944219676093L`, `-232699648959802172L`) across unrelated classes.
- Mentioned in the package docs as raised by the framework, but the code here does not show where they are thrown. Check the callers in the other dragonrider-core packages.

## Subfolders

None.
