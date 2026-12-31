"""Summarize completed, independent bench runs. Never combine partial samples."""
import argparse
import csv
from collections import defaultdict
import math
from pathlib import Path
import statistics
import sys


def summarize(folder):
    mode, ticks = (folder / "complete.txt").read_text().split()
    ticks = int(ticks)
    if mode not in {"control", "mod", "control-im", "mod-im"} or ticks < 40:
        raise ValueError(f"Invalid run {folder}")
    log = (folder / "logs/latest.log").read_text(encoding="utf-8")
    errors = [line for line in log.splitlines() if "/ERROR]" in line or "/FATAL]" in line]
    if errors:
        raise ValueError(errors[:3])
    groups = defaultdict(list)
    with (folder / "samples.csv").open(newline="") as samples:
        for row in csv.DictReader(samples):
            if row["mode"] != mode:
                raise ValueError("Mixed modes")
            groups[row["scenario"], int(row["count"])].append(row)
    expected = {(s, n) for s in ("NORMAL", "MIXED", "CHASE", "BLAST", "GAS")
                for n in (0, 10, 25, 50, 100, 200)}
    if set(groups) != expected:
        raise ValueError(f"Unexpected cases {set(groups) ^ expected}")
    for (scenario, count), rows in groups.items():
        if [int(r["tick"]) for r in rows] != list(range(1, ticks + 1)):
            raise ValueError(f"Incomplete samples {scenario} {count}")
        last = rows[-1]
        elapsed = int(last["elapsed_ns"])
        cpu = int(last["cpu_ns"])
        times = sorted(int(r["ns"]) / 1e6 for r in rows)
        if times[0] <= 0 or elapsed <= 0 or cpu < 0:
            raise ValueError(f"Invalid timers {scenario} {count}")
        blasts = [int(r["explosions"]) for r in rows]
        if scenario == "BLAST" and (blasts[-1] != count or set(blasts) - {0, count}):
            raise ValueError(f"Explosions were not simultaneous at {count}")
        pursuit = [int(r["pursuing"]) for r in rows]
        if scenario == "CHASE" and count and max(pursuit) == 0:
            raise ValueError(f"No active chase at {count}")
        heap = max(int(r["heap_bytes"]) for r in rows)
        yield (mode, scenario, count, ticks, round(1e9 * ticks / elapsed, 2),
               round(statistics.mean(times), 3), round(times[math.ceil(.95 * ticks) - 1], 3),
               round(times[-1], 3), round(100 * cpu / elapsed, 2), round(heap / 2**20, 1),
               blasts[-1], max(pursuit))


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("folders", nargs="+", type=Path)
    args = parser.parse_args()
    results = [row for folder in args.folders for row in summarize(folder)]
    if len({row[3] for row in results}) != 1 or len({row[0] for row in results}) != len(args.folders):
        parser.error("Use one run per mode with matching sample durations")
    writer = csv.writer(sys.stdout, lineterminator="\n")
    writer.writerow(("mode", "scenario", "count", "ticks", "tps", "mean_mspt", "p95_mspt", "max_mspt",
                     "cpu_pct_one_core", "peak_heap_mib", "explosions", "peak_pursuit"))
    writer.writerows(results)
