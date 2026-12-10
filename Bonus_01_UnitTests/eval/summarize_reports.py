#!/usr/bin/env python3
# Created by Claude Code (model: claude-opus-5-5)
"""Summarise the reports written by generate_reports.py and save them for one skill version.

Reads commons-csv/target/site/jacoco/jacoco.csv (branch + line coverage), the PIT HTML package report
(mutation score, per class) and the surefire XML reports (test counts). Writes
results/<label>/metrics.json plus a copy of jacoco.csv, and prints a Markdown row for skill_versions.md.

Usage:
    python3 eval/summarize_reports.py v0_baseline
    python3 eval/summarize_reports.py v1 /path/to/other/commons-csv   # reports from another copy
"""

import csv
import json
import re
import shutil
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RESULTS = ROOT / "results"


def pct(a, b):
    return round(100 * a / b, 2) if b else 0.0


def jacoco():
    classes, bm, bc, lm, lc = {}, 0, 0, 0, 0
    for row in csv.DictReader(JACOCO_CSV.open()):
        m, c = int(row["BRANCH_MISSED"]), int(row["BRANCH_COVERED"])
        classes[row["CLASS"]] = {"branches_covered": c, "branches_total": m + c}
        bm, bc = bm + m, bc + c
        lm, lc = lm + int(row["LINE_MISSED"]), lc + int(row["LINE_COVERED"])
    return {
        "branches_covered": bc, "branches_total": bm + bc, "branch_coverage": pct(bc, bm + bc),
        "line_coverage": pct(lc, lm + lc), "classes": classes,
    }


def pit():
    # Prefer mutations.xml if present, else the HTML package page (generate_reports.py writes only HTML).
    xml_files = sorted(PIT_DIR.rglob("mutations.xml"))
    if xml_files:
        killed = total = 0
        for m in ET.parse(xml_files[-1]).getroot().iter("mutation"):
            total += 1
            killed += m.get("detected") == "true"
        return {"mutations_killed": killed, "mutations_total": total, "mutation_score": pct(killed, total)}
    pages = sorted(p for p in PIT_DIR.rglob("index.html") if p.parent != PIT_DIR)
    text = re.sub(r"\s+", " ", re.sub(r"<[^>]+>", " ", pages[-1].read_text()))
    head = re.search(r"Test Strength \d+ \d+% (\d+)/(\d+) \d+% (\d+)/(\d+)", text)
    killed, total = int(head.group(3)), int(head.group(4))
    per_class = {
        name: {"mutations_killed": int(k), "mutations_total": int(t)}
        for name, k, t in re.findall(r"(\w+)\.java \d+% \d+/\d+ \d+% (\d+)/(\d+)", text)
    }
    return {"mutations_killed": killed, "mutations_total": total,
            "mutation_score": pct(killed, total), "classes": per_class}


def surefire():
    counts = {"tests": 0, "failures": 0, "errors": 0, "skipped": 0}
    for f in SUREFIRE_DIR.glob("TEST-*.xml"):
        root = ET.parse(f).getroot()
        for key in counts:
            counts[key] += int(root.get(key, 0))
    return counts


def main():
    global JACOCO_CSV, PIT_DIR, SUREFIRE_DIR
    if len(sys.argv) not in (2, 3):
        print(__doc__)
        sys.exit(2)
    label = sys.argv[1]
    project = Path(sys.argv[2]).resolve() if len(sys.argv) == 3 else ROOT / "commons-csv"
    target = project / "target"
    JACOCO_CSV = target / "site" / "jacoco" / "jacoco.csv"
    PIT_DIR = target / "pit-reports"
    SUREFIRE_DIR = target / "surefire-reports"
    out = RESULTS / label
    out.mkdir(parents=True, exist_ok=True)
    metrics = {"version": label, "jacoco": jacoco(), "pit": pit(), "tests": surefire()}
    metrics["combined"] = round(metrics["jacoco"]["branch_coverage"] + metrics["pit"]["mutation_score"], 2)
    (out / "metrics.json").write_text(json.dumps(metrics, indent=2) + "\n")
    shutil.copy(JACOCO_CSV, out / "jacoco.csv")
    j, p, t = metrics["jacoco"], metrics["pit"], metrics["tests"]
    print(f"| {label} | {t['tests']} ({t['failures'] + t['errors']} failing) "
          f"| {j['branch_coverage']}% ({j['branches_covered']}/{j['branches_total']}) "
          f"| {p['mutation_score']}% ({p['mutations_killed']}/{p['mutations_total']}) "
          f"| {metrics['combined']} |")
    print(f"Saved {out / 'metrics.json'}")


if __name__ == "__main__":
    main()
