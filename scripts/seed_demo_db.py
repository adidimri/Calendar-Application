#!/usr/bin/env python3
"""Builds a Room-compatible momentum.db with a month of demo history ending on TODAY.

Usage: seed_demo_db.py OUT.db en|he YYYY-MM-DD WITH_TODAY(0|1)
Used by scripts/capture_screenshots.sh; the schema matches app/schemas/.../1.json.
"""
import datetime
import os
import sqlite3
import sys

out, lang, today_s, with_today = sys.argv[1], sys.argv[2], sys.argv[3], sys.argv[4] == "1"
today = datetime.date.fromisoformat(today_s)
names = {
    "en": ["Morning run", "Read for 30 minutes", "Late-night scrolling", "Junk food", "Skipped workout", "Meditation"],
    "he": ["ריצת בוקר", "קריאה 30 דקות", "גלילה עד מאוחר בלילה", "ג׳אנק פוד", "דילגתי על אימון", "מדיטציה"],
}[lang]
# (days before today, score, task) — a strong start, a rough patch, and a recovery.
plan = [(29,2,0),(28,3,1),(27,2,5),(25,3,0),(24,2,1),
        (21,3,0),(20,3,1),(19,2,5),(18,3,0),(17,2,1),(15,3,0),(14,2,5),
        (12,-4,2),(11,-3,4),(10,-4,3),(9,-3,2),(8,-2,4),
        (6,2,0),(5,3,1),(4,3,5),(3,2,0),(2,3,1),(1,3,5)]
if os.path.exists(out):
    os.remove(out)
db = sqlite3.connect(out)
db.execute("CREATE TABLE IF NOT EXISTS `tasks` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `date` TEXT NOT NULL, `name` TEXT NOT NULL, `score` INTEGER NOT NULL)")
db.execute("CREATE INDEX IF NOT EXISTS `index_tasks_date` ON `tasks` (`date`)")
db.execute("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
db.execute("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '1045769e026cb58cc6c03ec00b522c80')")
rows = [((today - datetime.timedelta(days=d)).isoformat(), names[t], s) for d, s, t in plan]
if with_today:
    rows += [(today.isoformat(), names[0], 4), (today.isoformat(), names[1], 2),
             (today.isoformat(), names[5], 1), (today.isoformat(), names[2], -2)]
db.executemany("INSERT INTO tasks (date, name, score) VALUES (?,?,?)", rows)
db.execute("PRAGMA user_version = 1")
db.commit(); db.close()
print("wrote", out, len(rows), "rows")
