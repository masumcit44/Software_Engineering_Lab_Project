"""Laptop check of the app's SQLite database (app/.../data/AgroDatabase.kt).

Runs the same CREATE TABLE statements as the app, fills them from
app/src/main/assets/diseases.json the same way, and checks the result.
Run:  python model_tools/db_check.py
"""
import json
import os
import re
import sqlite3
import sys

sys.stdout.reconfigure(encoding="utf-8")
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main")
SCAN_KT = os.path.join(ROOT, "java", "com", "eu", "agroleaf", "data", "ScanRepository.kt")
KT = os.path.join(ROOT, "java", "com", "eu", "agroleaf", "data", "AgroDatabase.kt")
JSON_FILE = os.path.join(ROOT, "assets", "diseases.json")
NOT_DISEASES = {"not_rice", "not_sure"}

db = sqlite3.connect(":memory:")
db.execute("PRAGMA foreign_keys = ON")
for sql in re.findall(r'execSQL\("""(.*?)"""\)', open(KT, encoding="utf-8").read(), re.S):
    db.execute(sql)

for item in json.load(open(JSON_FILE, encoding="utf-8")):
    if item["id"] in NOT_DISEASES:
        continue
    summary = item.get("summary") or {}
    expert = item.get("whenToCallExpert") or {}
    db.execute("INSERT INTO disease VALUES (?,?,?,?,?,?,?)",
               (item["id"], item["name"]["en"], item["name"]["bn"], summary.get("en", ""),
                summary.get("bn", ""), item.get("severity", ""), expert.get("bn", "")))
    for s in item.get("symptoms", []):
        db.execute("INSERT INTO symptom (disease_id, symptom_en, symptom_bn) VALUES (?,?,?)",
                   (item["id"], s["en"], s["bn"]))
    for kind, key in (("cause", "causes"), ("prevention", "prevention")):
        for s in item.get(key, []):
            db.execute("INSERT INTO solution (disease_id, solution_type, solution_en, solution_bn) VALUES (?,?,?,?)",
                       (item["id"], kind, s["en"], s["bn"]))

SYMPTOMS = "SELECT COUNT(*) FROM symptom WHERE disease_id=?"
CAUSES = "SELECT COUNT(*) FROM solution WHERE disease_id=? AND solution_type='cause'"
PREVENTION = "SELECT COUNT(*) FROM solution WHERE disease_id=? AND solution_type='prevention'"

def count(sql, did):
    return db.execute(sql, (did,)).fetchone()[0]

print(f"{'disease':15} {'symptoms':>8} {'causes':>7} {'prevention':>10}")
for (did,) in db.execute("SELECT disease_id FROM disease").fetchall():
    print(f"{did:15} {count(SYMPTOMS, did):>8} {count(CAUSES, did):>7} {count(PREVENTION, did):>10}")

ok = True
classes = ["healthy", "blast", "brown_spot", "leaf_smut", "tungro", "sheath_blight"]
missing = [c for c in classes if not db.execute("SELECT 1 FROM disease WHERE disease_id=?", (c,)).fetchone()]
if missing:
    ok = False
    print("MISSING disease rows for model classes:", missing)
try:
    db.execute("INSERT INTO scan_result (disease_id, image_path, confidence_score, scan_date, scan_time) "
               "VALUES ('not_rice', '/x.jpg', 0.99, '2026-12-20', '10:00')")
    ok = False
    print("PROBLEM: a scan with an unknown disease was accepted")
except sqlite3.IntegrityError:
    print("Foreign key OK: a scan with an unknown disease is refused")
# Scan history (F11): run the app's own SELECT and check that the newest scan comes first
select = re.search(r'SELECT = """(.*?)"""', open(SCAN_KT, encoding="utf-8").read(), re.S).group(1)
for did, day in (("blast", "2026-12-22"), ("tungro", "2026-12-23"), ("healthy", "2026-12-24")):
    db.execute("INSERT INTO scan_result (disease_id, image_path, confidence_score, scan_date, scan_time) "
               "VALUES (?, '/x.jpg', 0.9, ?, '10:00')", (did, day))
order = [row[1] for row in db.execute(select + " ORDER BY s.scan_id DESC")]
if order == ["healthy", "tungro", "blast"]:
    print("History OK: newest scan first")
else:
    ok = False
    print("PROBLEM: wrong history order", order)
print("Database check passed." if ok else "Database check FAILED.")
