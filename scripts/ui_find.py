#!/usr/bin/env python3
"""Prints the center 'x y' of the first node in a uiautomator dump matching a resource-id, text or content description.

Usage: ui_find.py DUMP.xml id|text|desc VALUE   (used by scripts/capture_screenshots.sh)
"""
import re
import sys
import xml.etree.ElementTree as ET
path, kind, value = sys.argv[1], sys.argv[2], sys.argv[3]
for node in ET.parse(path).iter("node"):
    attr = node.get("resource-id" if kind == "id" else ("content-desc" if kind == "desc" else "text"), "")
    if (kind == "id" and attr.endswith(":id/" + value)) or (kind != "id" and attr == value):
        x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.get("bounds")))
        print((x1 + x2) // 2, (y1 + y2) // 2)
        sys.exit(0)
sys.exit("not found: %s=%s" % (kind, value))
