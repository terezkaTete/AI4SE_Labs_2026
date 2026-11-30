# /// script
# requires-python = ">=3.10"
# dependencies = ["mcp>=2.3,<3"]
# ///
"""Minimal local MCP server (stdio) with one tool: week_progress.

Run by Claude Code via the project's .mcp.json:  uv run --script Week_08_Dissecting/Task_7/server.py
"""
import re
from pathlib import Path

from mcp.server.mcpserver import MCPServer

REPO = Path(__file__).resolve().parents[2]

mcp = MCPServer("ai4se-labs")


@mcp.tool()
def week_progress(week: int) -> str:
    """List the assignment tasks of a lab week and whether a solution folder exists for each.

    Args:
        week: the week number, e.g. 8 for Week_08_Dissecting.
    """
    folders = list(REPO.glob(f"Week_{week:02d}_*"))
    if not folders:
        return f"No folder for week {week}."
    week_dir = folders[0]
    spec_root = next((week_dir / d for d in ("Assignments", "Tasks") if (week_dir / d).is_dir()), None)
    if spec_root is None:
        return f"{week_dir.name}: no Assignments/ or Tasks/ folder."

    lines = [f"{week_dir.name}:"]
    specs = sorted(spec_root.rglob("*Task_*.md"), key=lambda p: int(re.search(r"Task_(\d+)", p.name).group(1)))
    for spec in specs:
        n = re.search(r"Task_(\d+)", spec.name).group(1)
        bonus = "Bonus" in spec.name
        solution = week_dir / (f"Task_{n}_Bonus" if bonus else f"Task_{n}")
        done = solution.is_dir() and any(solution.iterdir())
        points = re.search(r"POINTS AWARDED[^:]*:\s*([\d.,]+)", spec.read_text(encoding="utf-8"))
        pts = f" ({points.group(1)}b)" if points else ""
        lines.append(f"  Task {n}{' (bonus)' if bonus else ''}{pts}: {'done' if done else 'TODO'}")
    return "\n".join(lines)


if __name__ == "__main__":
    mcp.run()
