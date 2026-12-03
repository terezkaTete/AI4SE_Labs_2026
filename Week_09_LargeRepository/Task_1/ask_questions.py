#!/usr/bin/env python3
# Created by Claude Code (model: claude-opus-5-5)
"""Ask Claude Code the questions from data/questions.csv about the dragon-rider repo.

Each question is sent with `claude -p --output-format json`, run inside data/dragon-rider.
The first question starts a new session and the following ones resume it, so all
questions share one conversation (Task 2 continues that same session). For every
question we persist the answer, the token usage reported by Claude Code, and the
inference time (wall clock measured here + duration reported by Claude Code).

The script is reusable for Tasks 2-4 via --prompt-template / --resume / --setup.

Usage:
    python ask_questions.py                       # Task 1 -> Task_1/results.json
    python ask_questions.py --limit 1             # quick test
"""
import argparse
import csv
import html
import json
import re
import subprocess
import time
from datetime import datetime, timezone
from pathlib import Path

WEEK_DIR = Path(__file__).resolve().parent.parent
REPO_DIR = WEEK_DIR / "data" / "dragon-rider"
QUESTIONS_CSV = WEEK_DIR / "data" / "questions.csv"

# Read-only tools only: the assistant may explore the repository but not change it.
ALLOWED_TOOLS = [
    "Read", "Grep", "Glob",
    "Bash(ls:*)", "Bash(find:*)", "Bash(grep:*)", "Bash(cat:*)", "Bash(head:*)",
    "Bash(tail:*)", "Bash(wc:*)", "Bash(tree:*)",
]
DISALLOWED_TOOLS = ["Edit", "Write", "NotebookEdit", "WebFetch", "WebSearch", "Agent"]

DEFAULT_TEMPLATE = (
    "Answer the following question. It relates to the dragon-rider repository, "
    "which is the current working directory.\n\nQuestion:\n{question}"
)


def html_to_text(raw: str) -> str:
    """Turn the StackOverflow-style HTML question into readable plain text."""
    text = re.sub(r"<pre[^>]*>\s*<code>", "\n```\n", raw)
    text = re.sub(r"</code>\s*</pre>", "\n```\n", text)
    text = re.sub(r"<a [^>]*href=\"([^\"]+)\"[^>]*>(.*?)</a>", r"\2 (\1)", text)
    text = re.sub(r"<img [^>]*src=\"([^\"]+)\"[^>]*/?>", r"[image: \1]", text)
    text = re.sub(r"</?code>", "`", text)
    text = re.sub(r"<[^>]+>", "", text)
    text = html.unescape(text)
    return re.sub(r"\n{3,}", "\n\n", text).strip()


def load_questions() -> list[str]:
    with open(QUESTIONS_CSV, newline="", encoding="utf-8") as f:
        rows = list(csv.reader(f))
    return [html_to_text(r[0]) for r in rows[1:] if r and r[0].strip()]


def ask(prompt: str, model: str, session_id: str | None) -> tuple[dict, float]:
    cmd = [
        "claude", "-p", prompt,
        "--output-format", "json",
        "--model", model,
        # Ignore this course repo's project settings/CLAUDE.md so they don't leak into answers.
        "--setting-sources", "user",
        "--allowedTools", *ALLOWED_TOOLS,
        "--disallowedTools", *DISALLOWED_TOOLS,
    ]
    if session_id:
        cmd += ["--resume", session_id]
    start = time.perf_counter()
    proc = subprocess.run(cmd, cwd=REPO_DIR, capture_output=True, text=True, timeout=1800)
    wall = time.perf_counter() - start
    if proc.returncode != 0 and not proc.stdout.strip():
        raise RuntimeError(f"claude failed ({proc.returncode}): {proc.stderr[-2000:]}")
    return json.loads(proc.stdout), wall


def summarize_usage(data: dict) -> dict:
    u = data.get("usage", {})
    tokens = {
        "input_tokens": u.get("input_tokens", 0),
        "cache_creation_input_tokens": u.get("cache_creation_input_tokens", 0),
        "cache_read_input_tokens": u.get("cache_read_input_tokens", 0),
        "output_tokens": u.get("output_tokens", 0),
    }
    tokens["total_input_tokens"] = (tokens["input_tokens"] + tokens["cache_creation_input_tokens"]
                                    + tokens["cache_read_input_tokens"])
    tokens["total_tokens"] = tokens["total_input_tokens"] + tokens["output_tokens"]
    return tokens


def main() -> None:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--setup", default="basic", help="name of the setup (basic, rude, agents_md, grep)")
    ap.add_argument("--model", default="sonnet")
    ap.add_argument("--out", type=Path, default=Path(__file__).resolve().parent / "results.json")
    ap.add_argument("--prompt-template", default=DEFAULT_TEMPLATE, help="must contain {question}")
    ap.add_argument("--resume", default=None, help="session id to continue (default: new session)")
    ap.add_argument("--limit", type=int, default=None)
    args = ap.parse_args()

    questions = load_questions()[: args.limit]
    result = {
        "setup": args.setup,
        "tool": "Claude Code (claude -p) " + subprocess.run(["claude", "--version"], capture_output=True,
                                                             text=True).stdout.strip(),
        "model_alias": args.model,
        "prompt_template": args.prompt_template,
        "started_at": datetime.now(timezone.utc).isoformat(timespec="seconds"),
        "session_id": args.resume,
        "questions": [],
    }

    session_id = args.resume
    for i, q in enumerate(questions, 1):
        print(f"[{args.setup}] question {i}/{len(questions)} ...", flush=True)
        data, wall = ask(args.prompt_template.format(question=q), args.model, session_id)
        session_id = data.get("session_id", session_id)
        result["session_id"] = result["session_id"] or session_id
        tokens = summarize_usage(data)
        result["questions"].append({
            "id": i,
            "question": q,
            "answer": data.get("result", ""),
            "is_error": data.get("is_error", False),
            "models_used": list(data.get("modelUsage", {}).keys()),
            "tokens": tokens,
            "inference_time_s": round(wall, 2),
            "claude_duration_ms": data.get("duration_ms"),
            "claude_api_duration_ms": data.get("duration_api_ms"),
            "num_turns": data.get("num_turns"),
            "cost_usd": data.get("total_cost_usd"),
        })
        print(f"    {tokens['total_tokens']} tokens, {wall:.1f}s", flush=True)
        # Persist after every question so a crash does not lose finished answers.
        qs = result["questions"]
        result["totals"] = {
            "total_tokens": sum(x["tokens"]["total_tokens"] for x in qs),
            "output_tokens": sum(x["tokens"]["output_tokens"] for x in qs),
            "inference_time_s": round(sum(x["inference_time_s"] for x in qs), 2),
            "cost_usd": round(sum(x["cost_usd"] or 0 for x in qs), 4),
        }
        args.out.parent.mkdir(parents=True, exist_ok=True)
        args.out.write_text(json.dumps(result, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")

    print(f"Saved {args.out} (session {session_id})")


if __name__ == "__main__":
    main()
