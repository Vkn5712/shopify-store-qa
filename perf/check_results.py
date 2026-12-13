"""Summarises a JMeter results file (CSV .jtl) and checks it against the service levels.

    python perf/check_results.py reports/perf/results.jtl [--p95-ms 2000] [--max-error-pct 1]

Prints a Markdown table per request (count, errors, median, p95, max) and exits 1 if any request
type breaks the p95 target or the error budget.
"""
import argparse
import csv
import statistics
import sys
from collections import defaultdict


def percentile(values, p):
    ordered = sorted(values)
    rank = max(0, min(len(ordered) - 1, round(p / 100 * len(ordered) + 0.5) - 1))
    return ordered[rank]


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("jtl")
    ap.add_argument("--p95-ms", type=int, default=2000)
    ap.add_argument("--max-error-pct", type=float, default=1.0)
    args = ap.parse_args()

    samples = defaultdict(list)
    errors = defaultdict(int)
    messages = defaultdict(set)
    with open(args.jtl, newline="", encoding="utf-8") as f:
        for row in csv.DictReader(f):
            label = row["label"]
            if label.startswith("02 Search:"):
                label = "02 Search"
            samples[label].append(int(row["elapsed"]))
            if row["success"] != "true":
                errors[label] += 1
                messages[label].add((row.get("failureMessage") or row.get("responseMessage") or "")[:120])

    failures = []
    print(f"| Request | Count | Errors | Median ms | p95 ms | Max ms |\n|---|---|---|---|---|---|")
    for label in sorted(samples):
        values = samples[label]
        p95 = percentile(values, 95)
        err_pct = 100 * errors[label] / len(values)
        print(f"| {label} | {len(values)} | {errors[label]} ({err_pct:.0f}%) | {statistics.median(values):.0f} | {p95} | {max(values)} |")
        if p95 > args.p95_ms:
            failures.append(f"{label}: p95 {p95} ms is over {args.p95_ms} ms")
        if err_pct > args.max_error_pct:
            failures.append(f"{label}: {err_pct:.1f}% errors ({'; '.join(sorted(messages[label]))})")
    print()
    if failures:
        print("**Service levels not met:**")
        for f in failures:
            print(f"- {f}")
        return 1
    print(f"Every request type met p95 <= {args.p95_ms} ms and errors <= {args.max_error_pct}%.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
