# xdoc

This folder holds the Maven XDoc source for the project site of `dragon-rider-store-titan-hold-phoenix-vault`, a component that stores features and properties in a DynamoDB store. The only file is `index.xml`, which the Maven site plugin renders into the project's HTML site.

## Important files

- `index.xml`: The site landing page (XDoc 2.0 namespace `http://maven.apache.org/XDOC/2.0`). Sets the `<title>` property, has an "Introduction" subsection describing the component, and a "Quality Reports" subsection with a table of links to generated reports: Cobertura coverage (`cobertura/index.html`), Surefire test results (`surefire-report.html`), JavaDocs (`apidocs/index.html`), source xref (`xref/index.html`), PMD (`pmd.html`), CPD (`cpd.html`), FindBugs (`findbugs.html`), Tag List (`taglist.html`), and Dependencies (`dependencies.html`).

## Gotchas

- This folder has no Java classes, config keys, or annotations. Behavior of the DynamoDB store lives in the module source code, not here.
- The report links are relative and only resolve in the generated site output. Opening `index.xml` directly, or browsing the source tree, will show broken links until the site is built.
- Report pages are produced by Maven report plugins (Cobertura, Surefire, PMD, CPD, FindBugs, Taglist, JavaDoc, xref, dependency). Their pages appear only if those reports are configured and run in the build.
- Edit the page text and links in `index.xml`. Do not edit generated HTML, which is overwritten on each site build.
- XDoc is XML, so keep the file well-formed. Tags must be closed, and the `<document>` root and `<body>` structure must stay intact.
