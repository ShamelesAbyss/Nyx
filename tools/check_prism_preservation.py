#!/usr/bin/env python3
"""Auditable source preservation gate. Complements UI tests; does not claim device acceptance."""
from pathlib import Path
from collections import Counter
import hashlib, json, re, subprocess
ROOT = Path(__file__).resolve().parents[1]
inv = json.loads((ROOT / "docs/prism/control-inventory.json").read_text())
files = [ROOT / "app/src/main/java/com/nyx/ai/MainActivity.kt", *(ROOT / "app/src/main/java/com/nyx/ai/ui").rglob("*.kt")]
current = Counter(m.group(1) for p in files for m in re.finditer(r"\bvm(?:::|\.)(\w+)", p.read_text()))
baseline = Counter(row["handler"] for row in inv["bindings"])
# Console Resume now opens the already-existing explicit recovery review, which still owns resumeObjective.
allowed_relocations = Counter({"resumeObjective": 1})
missing = baseline - current
assert not (missing - allowed_relocations), f"Lost ViewModel bindings: {missing}"
assert current["resumeObjective"] >= 1, "Reviewed resume must remain"
for row in inv["controls"]:
    assert hashlib.sha256(row["baselineCall"].encode()).hexdigest() == row["baselineSha256"], row["id"]
    assert row["newLocation"] and row["verification"], row["id"]
# Keep the presentation inventory immutable while explicitly reviewing the scope
# of Nocturne engine changes. New non-UI paths (including new files) are rejected
# unless an exact source digest and milestone/test reference are recorded.
source_root = "app/src/main"
changed = set(subprocess.check_output(
    ["git", "diff", "--name-only", inv["baseline"], "--", source_root],
    cwd=ROOT, text=True,
).splitlines())
changed.update(subprocess.check_output(
    ["git", "ls-files", "--others", "--exclude-standard", "--", source_root],
    cwd=ROOT, text=True,
).splitlines())
def original_prism_exception(name):
    return name in ("app/src/main/java/com/nyx/ai/MainActivity.kt",
                    "app/src/main/java/com/nyx/ai/NyxViewModel.kt") or name.startswith("app/src/main/java/com/nyx/ai/ui/")

reviewed = json.loads((ROOT / "docs/nocturne/source-change-inventory.json").read_text())
actual = {name for name in changed if not original_prism_exception(name)}
assert actual == set(reviewed), f"Unreviewed or stale production paths: {sorted(actual ^ set(reviewed))}"
for name, row in reviewed.items():
    assert re.fullmatch(r"M[2-4]", row["milestone"]), name
    assert row["scope"] and row["tests"], name
    assert all((ROOT / path).is_file() for path in row["tests"]), f"Missing focused test reference for {name}"
    assert hashlib.sha256((ROOT / name).read_bytes()).hexdigest() == row["sha256"], f"Unreviewed source edit: {name}"
# The ViewModel exception is limited to the read-only selection adapter, never an execution method.
before = subprocess.check_output(["git", "show", inv["baseline"] + ":app/src/main/java/com/nyx/ai/NyxViewModel.kt"], cwd=ROOT, text=True)
after = (ROOT / "app/src/main/java/com/nyx/ai/NyxViewModel.kt").read_text()
def without_selection(text):
    start = text.index("    fun selectObjective(")
    end = text.index("\n    fun ", start + 5)
    return text[:start] + text[end:]
assert without_selection(before) == without_selection(after), "ViewModel edits outside selection adapter"
print(f"PASS {len(inv['controls'])} archived primitive control sites; {len(inv['bindings'])} original VM bindings retained or explicitly reviewed; protected production changes match exact Nocturne source review")
