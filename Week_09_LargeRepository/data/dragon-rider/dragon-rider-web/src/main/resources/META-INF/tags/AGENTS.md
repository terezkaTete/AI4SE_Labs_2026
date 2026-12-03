# tags

This folder holds the JSP tag library descriptor `dragon-rider.tld` for the `dragon-rider-web` module. Look here when you need to change, register, or debug the custom JSP tags exposed to views.

## Files

- `dragon-rider.tld`: JSP tag library descriptor (XML, ~2.8 KB). Declares the tag library's metadata (short name, URI, and tag entries) for the `dragon-rider-web` web layer. Pages would reference it through a `<%@ taglib %>` directive. The contents were not available when this file was written, so the tag names, URI, and attributes are not listed here. Read the file directly before relying on them.

## Gotchas

- The `.tld` file is binary-encoded in this snapshot and was not inspected. Check that it is valid XML and matches the tag implementations before editing.
- Changing the `uri` or `short-name` breaks every JSP that imports the library through its taglib directive.
- Tag implementations and tag files referenced by this descriptor live outside this folder. Find them by searching the `dragon-rider-web` module for the class names declared in the `.tld`.
- Tag handler classes are instantiated by the servlet container per tag use, so keep them free of shared mutable state.

## Subfolders

None.
