#!/usr/bin/env python3
# Created by Claude Code (model: claude-opus-5-5)
"""Task 4: answer the questions in a NEW session, telling Claude Code to use grep instead of browsing.

Reuses Task 1's ask_questions.py (questions, model, JSON output, token/time logging) and Task 3's settings
(the hierarchical AGENTS.md files created in Task 3 are loaded; the course repo's own CLAUDE.md, rules and
output style are not). What changes:
  * the prompt explicitly tells the assistant to form grep commands over the AGENTS.md files and the source
    code to get the information, instead of browsing the repository (GREP_TEMPLATE),
  * the tools enforce it: only grep-like searches are allowed (the Grep tool, `grep`, `rg`); browsing tools
    (Read, Glob, ls, find, cat, head, tail, tree) are disallowed.

Usage:
    python ask_questions.py                 # -> Task_4/results.json
    python ask_questions.py --limit 1       # quick test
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
SETTINGS = {
    "instructionFiles": "claude-md-and-agents-md",
    "claudeMdExcludes": [str(COURSE_ROOT / "CLAUDE.md"), str(COURSE_ROOT / ".claude" / "**")],
    "outputStyle": "default",
}
ALLOWED_TOOLS = ["Grep", "Bash(grep:*)", "Bash(rg:*)"]
DISALLOWED_TOOLS = [
    "Read", "Glob", "Edit", "Write", "NotebookEdit", "WebFetch", "WebSearch", "Agent",
    "Bash(ls:*)", "Bash(find:*)", "Bash(cat:*)", "Bash(head:*)", "Bash(tail:*)", "Bash(tree:*)",
    "Bash(less:*)", "Bash(more:*)", "Bash(sed:*)", "Bash(awk:*)",
]
GREP_TEMPLATE = (
    "Answer the following question. It relates to the dragon-rider repository, which is the current "
    "working directory.\n\n"
    "IMPORTANT: Do NOT browse the repository (no listing folders, no opening or reading whole files). "
    "Instead, form targeted grep commands (the Grep tool, `grep -rn` or `rg`) to obtain exactly the "
    "information you need. Every folder of the repository has an AGENTS.md file that describes that "
    "folder, so start by grepping the AGENTS.md files (e.g. `grep -rn --include=AGENTS.md <keyword> .`) "
    "to find the relevant module, class or setting, then grep the source code (`*.java`, `*.xml`, "
    "`*.properties`, ...) with context flags such as -n, -A, -B or -C to see the lines that matter. "
    "Use as few, as precise grep commands as possible.\n\nQuestion:\n{question}"
)


def ask(prompt: str, model: str, session_id: str | None) -> tuple[dict, float]:
    cmd = [
        "claude", "-p", prompt,
        "--output-format", "json",
        "--model", model,
        "--settings", json.dumps(SETTINGS),
        "--strict-mcp-config",  # no MCP servers from the course repo
        "--allowedTools", *ALLOWED_TOOLS,
        "--disallowedTools", *DISALLOWED_TOOLS,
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
        sys.argv += ["--setup", "grep"]
    if not any(a.startswith("--prompt-template") for a in sys.argv):
        sys.argv += ["--prompt-template", GREP_TEMPLATE]
    if not any(a.startswith("--out") for a in sys.argv):
        sys.argv += ["--out", str(HERE / "results.json")]
    task1.main()
