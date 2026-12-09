"""Bundle index.html and everything in assets/ into one self-contained page.

Usage:  python build.py
Output: dist/quantum-from-zero.html  (open it straight from disk)
"""
import base64
import json
import mimetypes
from pathlib import Path

ROOT = Path(__file__).parent
html = (ROOT / "index.html").read_text(encoding="utf-8").replace("\r\n", "\n")

assets = {}
for f in sorted((ROOT / "assets").rglob("*")):
    if f.is_file():
        rel = f.relative_to(ROOT).as_posix()
        mime = mimetypes.guess_type(f.name)[0] or "application/octet-stream"
        assets[rel] = f"data:{mime};base64," + base64.b64encode(f.read_bytes()).decode("ascii")

marker = "<script>\n{"
assert html.count(marker) == 1, "main script marker not found"
inject = "<script>window.ASSETS=" + json.dumps(assets, separators=(",", ":")) + "</script>\n"
html = html.replace(marker, inject + marker)

out = ROOT / "dist" / "quantum-from-zero.html"
out.parent.mkdir(exist_ok=True)
out.write_text(html, encoding="utf-8")
print(f"{out}  {out.stat().st_size / 1024:.0f} KB, {len(assets)} images embedded")
