#!/usr/bin/env python3
"""Require the three Nocturne host tests to actually execute and pass."""
import pathlib
import sys
import xml.etree.ElementTree as ET

REQUIRED = {
    ("com.nyx.ai.terminal.BedrockFixedDevelopmentTest", "realKotlinCompilationBehavioralRepairAndApprovedSnapshotUseProductionTools"),
    ("com.nyx.ai.workbench.ResearchRealNetworkTest", "three public HTTPS URLs production guarded host acceptance"),
    ("com.nyx.ai.workbench.WorkbenchAcceptanceTest", "publicSourcesToCitedReportAndValidatedFormats"),
}

if len(sys.argv) != 2:
    raise SystemExit("Usage: check_host_acceptance.py TEST_RESULTS_DIR")
observed = {}
for report in sorted(pathlib.Path(sys.argv[1]).glob("TEST-*.xml")):
    for test in ET.parse(report).iter("testcase"):
        key = (test.get("classname"), test.get("name"))
        if key in REQUIRED:
            if key in observed:
                raise SystemExit(f"Duplicate result: {key[0]}.{key[1]}")
            observed[key] = next((status for status in ("skipped", "failure", "error") if test.find(status) is not None), "pass")
problems = [f"{c}.{n}: {observed.get((c, n), 'missing')}" for c, n in sorted(REQUIRED) if observed.get((c, n)) != "pass"]
if problems:
    raise SystemExit("\n".join(problems))
print("PASS: fixed Kotlin development, guarded HTTPS research, and retained Workbench formats; no skips.")
