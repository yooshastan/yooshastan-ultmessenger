#!/usr/bin/env python3
"""Explicit owner research staging; changes copied source only, never repository default."""
import argparse
from pathlib import Path
p=argparse.ArgumentParser(description=__doc__)
p.add_argument("source_root", type=Path)
a=p.parse_args()
f=a.source_root/"TMessagesProj/src/main/java/com/yooshastan/ultmessenger/video/UltResearchBuild.java"
s=f.read_text(encoding="utf-8")
old="static final boolean ENABLED = false;"
if s.count(old)!=1:
    raise SystemExit("Research compile gate missing or already enabled")
f.write_text(s.replace(old,"static final boolean ENABLED = true;"),encoding="utf-8")
