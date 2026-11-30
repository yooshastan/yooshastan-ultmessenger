#!/usr/bin/env python3
"""Research-only disposable upstream configuration. Never modifies production builds."""
import sys
from pathlib import Path

def configure(root):
    root=Path(root)
    p=root/"TMessagesProj_App/build.gradle"
    s=p.read_text(encoding="utf-8")
    props=(root/"gradle.properties").read_text(encoding="utf-8")
    if props.splitlines().count("APP_PACKAGE=com.yooshastan.ultmessenger.foss")!=1:
        raise ValueError("Unexpected base package")
    start=s.index("    buildTypes {")
    end=s.index("        standalone {",start)
    block=s[start:end]
    anchor='            applicationIdSuffix ".beta"\n'
    if block.count(anchor)!=1 or "debuggable true" not in block or s.count(anchor)!=1:
        raise ValueError("Unexpected pinned debug identity")
    # Keep research-only debug behavior, but target the installed production ID.
    p.write_text(s[:start]+block.replace(anchor,"",1)+s[end:],encoding="utf-8")
    print("Research-only update package configured; debuggable, not production release")

if __name__=="__main__":
    if len(sys.argv)!=2:
        raise SystemExit("Usage: configure-research-upgrade.py SOURCE_DIRECTORY")
    configure(sys.argv[1])
