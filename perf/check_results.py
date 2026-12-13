"""Summarises a JMeter results file (CSV .jtl) and checks it against the service levels.

    python perf/check_results.py reports/perf/results.jtl [--p95-ms 2000] [--journey-p95-ms 5000] [--max-error-pct 1]

Prints a Markdown table per request (count, errors, median, p95, max) and exits 1 if any request
type breaks the p95 target or the error budget. The whole journey (the JMeter transaction, five
requests in a row) has its own p95 target, since it is five requests, not one.
"""
import argparse
import csv
import statistics
import sys
from collections import defaultdict

JOURNEY = "Shopper journey"  # the Transaction Controller's name in storefront-journey.jmx


def percentile(values, p):
    ordered = sorted(values)
    rank = max(0, min(len(ordered) - 1, round(p / 100 * len(ordered) + 0.5) - 1))
    return ordered[rank]


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("jtl")
    ap.add_argument("--p95-ms", type=int, default=2000)
    ap.add_argument("--journey-p95-ms", type=int, default=5000)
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
        limit = args.journey_p95_ms if label == JOURNEY else args.p95_ms
        if p95 > limit:
            failures.append(f"{label}: p95 {p95} ms is over {limit} ms")
        if err_pct > args.max_error_pct:
            failures.append(f"{label}: {err_pct:.1f}% errors ({'; '.join(sorted(messages[label]))})")
    print()
    if failures:
        print("**Service levels not met:**")
        for f in failures:
            print(f"- {f}")
        return 1
    print(f"Every request met p95 <= {args.p95_ms} ms, the journey met p95 <= {args.journey_p95_ms} ms, "
          f"and errors stayed <= {args.max_error_pct}%.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
