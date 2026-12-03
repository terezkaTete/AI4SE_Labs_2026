#!/usr/bin/env python3
# Created by Claude Code (model: claude-opus-5-5)
"""Generate hierarchical AGENTS.md files for every folder of the dragon-rider repository.

Each folder's AGENTS.md is written by a fresh headless Claude Code session (`claude -p`, no tools).
Folders are processed bottom-up (deepest first, in parallel within one depth level), so the prompt
for a folder holds:
  * the list of its files plus their (truncated) contents, and
  * the AGENTS.md files already generated for its direct subfolders.
That way, the higher a folder, the more of a summary/map its AGENTS.md becomes, and the root
AGENTS.md describes the whole multi-module project.

Token usage and time of every call are logged to Task_3/agents_md_generation.json.

Usage:
    python generate_agents_md.py                 # all folders (skips ones already done)
    python generate_agents_md.py --limit 5       # quick test on the 5 deepest folders
    python generate_agents_md.py --force         # regenerate everything
"""
import argparse
import json
import subprocess
import tempfile
import time
from concurrent.futures import ThreadPoolExecutor, as_completed
from datetime import datetime, timezone
from pathlib import Path

HERE = Path(__file__).resolve().parent
REPO_DIR = HERE.parent / "data" / "dragon-rider"
LOG_FILE = HERE / "agents_md_generation.json"
NAME = "AGENTS.md"

TEXT_SUFFIXES = {".java", ".xml", ".js", ".html", ".properties", ".sql", ".css", ".xsd", ".txt",
                 ".md", ".json", ".jsp", ".gitignore", ".yml", ".yaml", ".sh", ".vm", ".ftl"}
PER_FILE_CHARS = 6000      # each file is cut after this many characters
PER_DIR_CHARS = 60000      # total budget for file contents in one prompt

SYSTEM_PROMPT = (
    "You write AGENTS.md files: concise Markdown guides that tell AI coding agents what a folder of a "
    "code repository contains and how to work with it. Output only the Markdown file content, with no "
    "preamble and no code fence around the whole file."
)

PROMPT = """Write the AGENTS.md file for the folder `{rel}` of the dragon-rider repository (a multi-module
Maven Java project). Agents read these files hierarchically: every folder has its own AGENTS.md, and an
agent reads the one in the folder it works in plus those of the parent folders.

Requirements:
- Start with `# {title}` and a 1-3 sentence purpose of the folder.
- List the important files and classes with one line each: what they do, key public methods,
  config keys/init-params, annotations, and which other classes/modules they work with.
- If the folder has subfolders, add a "Subfolders" section with one line per subfolder saying what it
  contains and when to look there (use the subfolder AGENTS.md files given below).
- Mention gotchas that a developer debugging or configuring this code would need (e.g. how objects get
  instantiated, required configuration, lifecycle, thread-safety, known pitfalls) - only if the code shows them.
- Be factual: describe only what is in the given files. Use exact class, method and property names.
- Keep it short: at most ~{max_lines} lines.

## Files directly in this folder
{files}

## AGENTS.md of the direct subfolders
{children}
"""


def is_text(p: Path) -> bool:
    return p.suffix.lower() in TEXT_SUFFIXES or p.name.startswith(".")


def file_section(d: Path) -> str:
    files = sorted(f for f in d.iterdir() if f.is_file() and f.name != NAME)
    if not files:
        return "(none)"
    parts, budget = [], PER_DIR_CHARS
    for f in files:
        if not is_text(f):
            parts.append(f"### {f.name}\n(binary file, {f.stat().st_size} bytes)")
            continue
        text = f.read_text(encoding="utf-8", errors="replace")
        shown = text[: min(PER_FILE_CHARS, max(budget, 0))]
        budget -= len(shown)
        note = "" if len(shown) == len(text) else f"\n... [truncated, {len(text)} chars total]"
        if not shown:
            parts.append(f"### {f.name}\n(content omitted, {len(text)} chars - prompt budget used up)")
        else:
            parts.append(f"### {f.name}\n```\n{shown}{note}\n```")
    return "\n\n".join(parts)


def children_section(d: Path) -> str:
    subs = sorted(s for s in d.iterdir() if s.is_dir())
    if not subs:
        return "(no subfolders)"
    out = []
    for s in subs:
        a = s / NAME
        body = a.read_text(encoding="utf-8") if a.exists() else "(missing)"
        out.append(f"### {s.name}/AGENTS.md\n{body}")
    return "\n\n".join(out)


def generate(d: Path, model: str) -> dict:
    rel = d.relative_to(REPO_DIR).as_posix() or "."
    is_root = rel == "."
    prompt = PROMPT.format(
        rel=rel,
        title="dragon-rider (repository root)" if is_root else rel.split("/")[-1],
        max_lines=120 if is_root else 60,
        files=file_section(d),
        children=children_section(d),
    )
    cmd = ["claude", "-p", prompt, "--model", model, "--output-format", "json",
           "--tools", "", "--strict-mcp-config", "--system-prompt", SYSTEM_PROMPT,
           "--no-session-persistence"]
    start = time.perf_counter()
    # Run outside the course repo so its CLAUDE.md does not load; with no tools it cannot touch files.
    proc = subprocess.run(cmd, capture_output=True, text=True, timeout=900, cwd=tempfile.gettempdir())
    wall = time.perf_counter() - start
    data = json.loads(proc.stdout)
    text = data.get("result", "").strip()
    if data.get("is_error") or not text:
        raise RuntimeError(f"{rel}: {text[:300] or proc.stderr[-300:]}")
    if text.startswith("```"):  # strip an accidental fence around the whole file
        text = text.split("\n", 1)[1].rsplit("```", 1)[0].strip()
    (d / NAME).write_text(text + "\n", encoding="utf-8")
    u = data.get("usage", {})
    inp = u.get("input_tokens", 0) + u.get("cache_creation_input_tokens", 0) + u.get("cache_read_input_tokens", 0)
    return {"folder": rel, "input_tokens": inp, "output_tokens": u.get("output_tokens", 0),
            "total_tokens": inp + u.get("output_tokens", 0), "time_s": round(wall, 2),
            "cost_usd": data.get("total_cost_usd")}


def main() -> None:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--model", default="haiku")
    ap.add_argument("--workers", type=int, default=8)
    ap.add_argument("--limit", type=int, default=None)
    ap.add_argument("--force", action="store_true", help="regenerate existing AGENTS.md files")
    args = ap.parse_args()

    dirs = [REPO_DIR, *[p for p in REPO_DIR.rglob("*") if p.is_dir()]]
    by_depth: dict[int, list[Path]] = {}
    for d in dirs:
        by_depth.setdefault(len(d.relative_to(REPO_DIR).parts), []).append(d)

    log = json.loads(LOG_FILE.read_text()) if LOG_FILE.exists() else {"folders": {}}
    log.update({"model_alias": args.model, "repo": str(REPO_DIR.relative_to(HERE.parent)),
                "updated_at": datetime.now(timezone.utc).isoformat(timespec="seconds")})
    todo_total = 0
    for depth in sorted(by_depth, reverse=True):
        todo = [d for d in sorted(by_depth[depth]) if args.force or not (d / NAME).exists()]
        if args.limit is not None:
            todo = todo[: max(args.limit - todo_total, 0)]
        if not todo:
            continue
        todo_total += len(todo)
        print(f"depth {depth}: {len(todo)} folders", flush=True)
        with ThreadPoolExecutor(args.workers) as pool:
            futures = {pool.submit(generate, d, args.model): d for d in todo}
            for fut in as_completed(futures):
                try:
                    r = fut.result()
                except Exception as e:  # keep going, report at the end
                    print(f"  FAILED {futures[fut]}: {e}", flush=True)
                    continue
                log["folders"][r["folder"]] = r
                print(f"  {r['folder']}: {r['total_tokens']} tok, {r['time_s']}s", flush=True)
        f = log["folders"].values()
        log["totals"] = {"folders": len(log["folders"]),
                         "total_tokens": sum(x["total_tokens"] for x in f),
                         "time_s_sum": round(sum(x["time_s"] for x in f), 1),
                         "cost_usd": round(sum(x["cost_usd"] or 0 for x in f), 4)}
        LOG_FILE.write_text(json.dumps(log, indent=2) + "\n", encoding="utf-8")
        if args.limit is not None and todo_total >= args.limit:
            break
    print(f"done; {len(list(REPO_DIR.rglob(NAME)))} of {len(dirs)} folders have {NAME}")


if __name__ == "__main__":
    main()
