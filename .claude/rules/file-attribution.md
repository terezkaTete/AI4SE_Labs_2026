# Rule: mark files you create

Whenever you create a new file in this repository, put a one-line note at the very top saying which agent and
model created it, written as a comment in that file's syntax. For example:

- Python, shell, YAML: `# Created by Claude Code (model: <model ID>)`
- Markdown, HTML: `<!-- Created by Claude Code (model: <model ID>) -->`
- JS, TS, Java, C: `// Created by Claude Code (model: <model ID>)`

Use your real model ID. A shebang line, if any, stays on line 1 and the note goes right after it.
For files that cannot hold comments (JSON, images), skip the note and tell the user that you skipped it.
This rule applies only to new files, not to edits of existing ones.
