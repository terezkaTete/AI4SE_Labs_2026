# site

This folder holds the Maven site skin for the `dragon-rider-store-titan-hold-phoenix-vault` project. Its Velocity template defines the macros that render links, images, banners, navigation, breadcrumbs, and menu trees for the generated site.

## Important files

- `dragon-rider-site.vm`: Velocity (`.vm`) template with the page-level macros below. The file is truncated in the source provided, so the `menuItem` macro's tail and any main page template are not described here.
- `#link($href $name $target $img $position $alt $border $width $height)`: Renders an `<a>` tag. Hrefs starting with `http:/`, `https:/`, `ftp:/`, `mailto:/`, `file:/`, or containing `://` get `class="external"` and `target="_blank"` by default.
- `#image($img $alt $border $width $height)`: Renders an `<img class="imageLink">`. Relative paths are resolved with `$PathTool.calculateLink` and have backslashes replaced with `/`. Missing `alt` becomes `alt=""`.
- `#banner($banner $id)`: Renders a header or footer banner from `banner.href`, `banner.src`, `banner.alt`, and `banner.name`. It emits an `<a>` when `href` is set, otherwise a `<div>`.
- `#links($links)`: Renders a `<ul class="nav">` from items with `href`, `name`, and link fields. It marks the item whose resolved href equals `$alignedFileName` with `class="active"`.
- `#breadcrumbs($breadcrumbs)`: Renders each ancestor as a link followed by a `>` divider, then prints `$title`.
- `#displayTree($display $item)`: Recursively walks `$item.items` and sets `$display` to true when a descendant matches `$alignedFileName`.
- `#menuItem($item $isComponentDocumentation)`: Renders one menu entry. It uses `item.collapse` (`false` means expanded, otherwise collapsed) and marks the entry expanded when the current page is inside it. It references `${project.artifactId}` to compute `thisProjectDir`.

## Subfolders

- `resources/`: Static assets copied into the generated site. Look here for images or other files the site pages reference. See `resources/AGENTS.md`.
- `xdoc/`: XDoc source for the project landing page (`index.xml`), including the quality-report links. Look here to change page text or report links. See `xdoc/AGENTS.md`.

## Gotchas

- The template relies on variables supplied by the Maven site renderer, including `$PathTool`, `$relativePath`, `$alignedFileName`, `$title`, and `${project.artifactId}`. It cannot be rendered on its own.
- Velocity `#macro` definitions take effect only when the template is processed. Their behavior is visible only in the generated site, not in Java code.
- Several macros call each other (`#link` from `#links`, `#breadcrumbs`, and `#image` from `#link`; `#displayTree` calls itself). Keep argument order aligned with the signatures above when editing.
- Relative paths are resolved from `$relativePath`. Pages nested in subfolders get different relative links, so test links at the depth where they appear.
- The file was truncated in the source provided. Read the full `dragon-rider-site.vm` before editing `menuItem` or the main template.
