# Week 08 – Task 1: System prompt

I use **Claude Code** (v2.1.332) in the VS Code terminal, with Claude Opus 5.5.

## Can I edit the system prompt?

Not really. Claude Code doesn't have a settings page or config file where the system prompt is stored.
It builds the prompt itself every time a session starts: fixed instructions plus things like the
working directory, git status, and which tools and skills are available.

I can see how big it is with `/context`, but I can't see or change the text:

| Category | Tokens |
|---|---|
| System prompt | 2.8k |
| System tools (tool definitions) | 20k |
| Skills | 6.2k |
| MCP server instructions | 0.7k |

## What I can do instead

Claude Code doesn't let me edit the prompt directly, but there are a few ways to add to it or swap parts of it:

- **Output styles**: a Markdown file in `.claude/output-styles/` that you pick with `/output-style`.
  The text gets added to the system prompt, or replaces the default coding instructions if you set
  `keep-coding-instructions: false`. It's saved in settings, so it's the closest thing to editing the system prompt.
- **`--append-system-prompt "..."`**: a flag you add when starting `claude`. It adds text to the end of the
  default prompt, but only for that one session.
- **`--system-prompt "..."`**: also a flag, but it replaces the whole default prompt, including the
  instructions on how to use tools. Only for one session, and easy to break things with.
- **CLAUDE.md**: a file in the repo (or `~/.claude/CLAUDE.md` for all projects) that gets loaded at the start
  of every session. Technically it's not the system prompt, but in practice it does the same job.
- **Custom subagents**: files in `.claude/agents/`, and each one has its own system prompt.

## What I did

I went with an **output style**, since it's the closest thing to editing the system prompt.
My change is small: I want every answer to end with a one-line summary.

[`tldr.md`](tldr.md):

```markdown
---
name: TLDR
description: Default behaviour plus a one-line summary at the end
keep-coding-instructions: true
---

End every answer with a one-line "TL;DR:" summary.
```

`keep-coding-instructions: true` keeps the default coding instructions. My line only gets added on top.

I wanted the file to live in this task folder, but Claude Code only looks for output styles in
`.claude/output-styles/`. So the same file also sits at `.claude/output-styles/tldr.md`:

- First I tried a **symlink**. `/output-style tldr` said `Unknown output style "tldr"` and only listed the
  built-in styles (default, Proactive, Concise, Explanatory, Learning).
- I replaced the symlink with a **hard link** (same file on disk, two paths). The already-running session
  still said `Unknown output style`, because Claude Code scans for output styles once, at the start of a session.
- In a **new** Claude Code process, `/output-style TLDR` answered `Output style set to TLDR` and saved
  the choice to `.claude/settings.local.json`:

  ```json
  { "outputStyle": "TLDR" }
  ```

Two notes: the style name comes from `name:` in the frontmatter (`TLDR`), not the filename. And I changed
from a symlink to a hard link before restarting, so I can't say for sure whether the symlink would have worked too.

## Summary

The built-in system prompt can't be edited in Claude Code. I used an **output style** to add one instruction
to it. It's saved in the project settings, so every new session ends its answers with a TL;DR line. For a quick one-off test,
`--append-system-prompt` would also work, but it only lasts for one session.
