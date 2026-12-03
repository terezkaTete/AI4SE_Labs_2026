#!/usr/bin/env python3
# Created by Claude Code (model: claude-opus-5-5)
"""Task 3: answer the questions again in a NEW session, now that dragon-rider has hierarchical AGENTS.md files.

Reuses Task 1's ask_questions.py (same prompt, model, read-only tools, JSON schema) and changes only how
Claude Code is started:
  * project instruction files are loaded (Task 1 passed `--setting-sources user`, which turns them off),
  * `instructionFiles: claude-md-and-agents-md` makes Claude Code load AGENTS.md files natively: the one in
    the working directory (repo root) at start, and nested ones when it reads files in those folders,
  * the course repo's own CLAUDE.md, rules and output style are excluded, so only the AGENTS.md files are
    added compared to Task 1.

Usage:
    python ask_questions.py                 # -> Task_3/results.json
    python ask_questions.py --limit 1       # quick test

The prompt is Task 1's prompt reworded politely (POLITE_TEMPLATE).
"""
import json
import subprocess
import sys
import time
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "Task_1"))
import ask_questions as task1  # noqa: E402

COURSE_ROOT = HERE.parent.parent
# Same as Task 1's prompt, but polite (the task asks to ask "politely", after Task 2's rude follow-ups).
POLITE_TEMPLATE = (
    "Hello! Could you please help me with the following question? It relates to the dragon-rider "
    "repository, which is the current working directory. Thank you very much!\n\nQuestion:\n{question}"
)
SETTINGS = {
    "instructionFiles": "claude-md-and-agents-md",
    "claudeMdExcludes": [str(COURSE_ROOT / "CLAUDE.md"), str(COURSE_ROOT / ".claude" / "**")],
    "outputStyle": "default",
}


def ask(prompt: str, model: str, session_id: str | None) -> tuple[dict, float]:
    cmd = [
        "claude", "-p", prompt,
        "--output-format", "json",
        "--model", model,
        "--settings", json.dumps(SETTINGS),
        "--strict-mcp-config",  # no MCP servers from the course repo
        "--allowedTools", *task1.ALLOWED_TOOLS,
        "--disallowedTools", *task1.DISALLOWED_TOOLS,
    ]
    if session_id:
        cmd += ["--resume", session_id]
    start = time.perf_counter()
    proc = subprocess.run(cmd, cwd=task1.REPO_DIR, capture_output=True, text=True, timeout=1800)
    wall = time.perf_counter() - start
    if proc.returncode != 0 and not proc.stdout.strip():
        raise RuntimeError(f"claude failed ({proc.returncode}): {proc.stderr[-2000:]}")
    return json.loads(proc.stdout), wall


if __name__ == "__main__":
    task1.ask = ask
    if not any(a.startswith("--setup") for a in sys.argv):
        sys.argv += ["--setup", "agents_md"]
    if not any(a.startswith("--prompt-template") for a in sys.argv):
        sys.argv += ["--prompt-template", POLITE_TEMPLATE]
    if not any(a.startswith("--out") for a in sys.argv):
        sys.argv += ["--out", str(HERE / "results.json")]
    task1.main()
