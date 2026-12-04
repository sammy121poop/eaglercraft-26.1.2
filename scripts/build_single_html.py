#!/usr/bin/env python3

import base64
import datetime
import hashlib
import pathlib
import sys


ROOT = pathlib.Path(__file__).resolve().parents[1]
PUBLIC = ROOT / "public"
OUTPUT = ROOT / "dist" / "EaglerCraft_26.1.2_Custom_ModPack.html"


def fail(message):
    print("[OFFLINE] " + message, file=sys.stderr)
    raise SystemExit(1)


classes = PUBLIC / "classes.js"
assets = PUBLIC / "assets.epk"
template = ROOT / "sources" / "setup" / "workspace_template" / "javascript" / "OfflineDownloadTemplate.txt"

for path in (classes, assets, template):
    if not path.is_file():
        fail("Missing required build input: " + str(path.relative_to(ROOT)))

js = classes.read_bytes()
epk = assets.read_bytes()
html = template.read_text(encoding="utf-8")

build_hash = hashlib.sha256(js + epk).hexdigest()[:12]
integrity = hashlib.sha256(js + epk).hexdigest()
build_date = datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")

html = html.replace("{{EAGLERCRAFT_VERSION}}", "26.1.2")
html = html.replace("{{EAGLERCRAFT_BUNDLE_JS}}", js.decode("utf-8"))
html = html.replace("{{EAGLERCRAFT_ASSETS}}", base64.b64encode(epk).decode("ascii"))
html = html.replace("{{EAGLERCRAFT_BUILD_DATE}}", build_date)
html = html.replace("{{EAGLERCRAFT_BUILD_HASH}}", build_hash)
html = html.replace("{{EAGLERCRAFT_INTEGRITY}}", integrity)
html = "\n".join(line.rstrip() for line in html.splitlines()) + "\n"

OUTPUT.parent.mkdir(parents=True, exist_ok=True)
OUTPUT.write_text(html, encoding="utf-8")
print("[OFFLINE] Created " + str(OUTPUT.relative_to(ROOT)))
print("[OFFLINE] Size: %.2f MiB" % (OUTPUT.stat().st_size / 1048576))
print("[OFFLINE] Build: " + build_hash)
