# resources

This folder holds static resources for the site documentation under `src/site`. It contains no files of its own, only the `images/` subfolder, and no Java source, Maven configuration, or code.

## Important files

- None directly in this folder. Look in `images/` for the current assets.

## Subfolders

- `images/`: Image assets for the site documentation, currently `right-arrow.png`. Look here when you need to add, rename, or reference an image in the site docs. See `images/AGENTS.md`.

## Gotchas

- This folder has no source, build, or configuration files. Do not look here for Java classes or Maven settings.
- Files here are copied into the generated site as static resources, so changes only affect the rendered documentation, not the Maven modules' build or runtime behavior.
- Before renaming or moving any asset, search the Markdown and site files for references to it. This folder does not list its consumers.
