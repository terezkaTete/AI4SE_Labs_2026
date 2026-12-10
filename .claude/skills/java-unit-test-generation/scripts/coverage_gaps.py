#!/usr/bin/env python3
# Created by Claude Code (model: claude-opus-5-5)
"""List what the tests miss, from a JaCoCo XML report or a PIT mutations.xml report.

Usage:
    python3 coverage_gaps.py jacoco target/site/jacoco/jacoco.xml
    python3 coverage_gaps.py pit target/pit-reports/mutations.xml

Only the Python standard library is used; nothing is downloaded.
"""

import sys
import xml.etree.ElementTree as ET
from collections import defaultdict


def ranges(numbers):
    """Turn [3, 4, 5, 9] into '3-5, 9'."""
    out, start, prev = [], None, None
    for n in sorted(numbers):
        if start is None:
            start = prev = n
        elif n == prev + 1:
            prev = n
        else:
            out.append(f"{start}-{prev}" if start != prev else str(start))
            start = prev = n
    if start is not None:
        out.append(f"{start}-{prev}" if start != prev else str(start))
    return ", ".join(out)


def jacoco(path):
    root = ET.parse(path).getroot()
    total_missed = total_branches = 0
    for package in root.iter("package"):
        pkg = package.get("name", "").replace("/", ".")
        for src in package.iter("sourcefile"):
            partial, uncovered = [], []
            for line in src.iter("line"):
                nr = int(line.get("nr"))
                mb, cb = int(line.get("mb", 0)), int(line.get("cb", 0))
                mi, ci = int(line.get("mi", 0)), int(line.get("ci", 0))
                total_missed += mb
                total_branches += mb + cb
                if mi > 0 and ci == 0:
                    uncovered.append(nr)
                elif mb > 0:
                    partial.append((nr, mb, mb + cb))
            if not partial and not uncovered:
                continue
            print(f"== {pkg}.{src.get('name')}")
            for nr, mb, tb in partial:
                print(f"  line {nr}: {mb} of {tb} branches missed")
            if uncovered:
                print(f"  never run: lines {ranges(uncovered)}")
    if total_branches:
        covered = total_branches - total_missed
        print(f"\nBranch coverage: {covered}/{total_branches} ({100 * covered / total_branches:.1f}%)")


def pit(path):
    root = ET.parse(path).getroot()
    by_file = defaultdict(list)
    counts = defaultdict(int)
    for m in root.iter("mutation"):
        status = m.get("status")
        counts[status] += 1
        if status not in ("SURVIVED", "NO_COVERAGE"):
            continue
        mutator = (m.findtext("mutator") or "").rsplit(".", 1)[-1]
        by_file[m.findtext("sourceFile")].append(
            (int(m.findtext("lineNumber") or 0), status, mutator,
             m.findtext("mutatedMethod"), m.findtext("description"))
        )
    for source in sorted(by_file):
        print(f"== {source}")
        for line, status, mutator, method, description in sorted(by_file[source]):
            print(f"  line {line} [{status}] {method}(): {description} ({mutator})")
    total = sum(counts.values())
    killed = counts["KILLED"] + counts["TIMED_OUT"] + counts["MEMORY_ERROR"] + counts["RUN_ERROR"]
    if total:
        print(f"\nMutation score: {killed}/{total} ({100 * killed / total:.1f}%) "
              f"| survived {counts['SURVIVED']}, no coverage {counts['NO_COVERAGE']}")


def main():
    if len(sys.argv) != 3 or sys.argv[1] not in ("jacoco", "pit"):
        print(__doc__)
        sys.exit(2)
    (jacoco if sys.argv[1] == "jacoco" else pit)(sys.argv[2])


if __name__ == "__main__":
    main()
