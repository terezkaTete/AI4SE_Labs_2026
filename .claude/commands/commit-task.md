---
description: Commit and push a task folder
argument-hint: <week number> <task number>   e.g. 08 2
allowed-tools: Bash(git status:*), Bash(git add:*), Bash(git diff:*), Bash(git log:*), Bash(git commit:*), Bash(git push:*)
---

Commit and push the files for Week $1, Task $2 of this repository.

1. Find the task's folder: `Week_$1_*/Task_$2` (or `Task_$2_Bonus`).
2. Run `git status` and show me which files in that folder will be committed.
   Do NOT stage files outside the folder, except config files the task created
   (e.g. `.claude/`, `.mcp.json`, `AGENTS.md`) — list those separately and ask first.
3. Read the task's files and write a one-line summary of what was done.
4. Commit with the message format used in this repo:
   `Add Week $1 Task $2: <short summary>`
   (use `Update Week $1 Task $2: ...` if the task was already committed before).
5. Push to `origin main`.
6. Show me the resulting `git log -1 --stat` and the push result.
