"""Download the page's CDN dependencies so the Android app works with no network.

Run once (and again only when index.html changes the KaTeX version or the
Google Fonts families):

    python android/tools/vendor_web_deps.py

Writes android/app/src/main/assets/web/vendor/:
    katex/katex.min.css, katex/katex.min.js, katex/fonts/*.woff2
    fonts/fonts.css, fonts/*.woff2
The versions and the font URL are read from index.html, so they stay in step
with the website. KaTeX files are checked against the page's SRI hashes.
"""
import base64
import hashlib
import re
import sys
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "android" / "app" / "src" / "main" / "assets" / "web" / "vendor"
# Google Fonts only serves woff2 to browsers it recognises.
UA = "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0 Mobile Safari/537.36"


def get(url: str) -> bytes:
    req = urllib.request.Request(url, headers={"User-Agent": UA})
    with urllib.request.urlopen(req, timeout=60) as r:
        return r.read()


def sri_ok(data: bytes, integrity: str) -> bool:
    algo, _, b64 = integrity.partition("-")
    return base64.b64encode(hashlib.new(algo, data).digest()).decode() == b64


html = (ROOT / "index.html").read_text(encoding="utf-8")

# ---- KaTeX --------------------------------------------------------------
katex = OUT / "katex"
(katex / "fonts").mkdir(parents=True, exist_ok=True)
sources = []
for ext in ("css", "js"):
    m = re.search(r'(?:href|src)="(https://cdn\.jsdelivr\.net/npm/katex@[^"]+/katex\.min\.' + ext + r')"\s+integrity="([^"]+)"', html)
    if not m:
        sys.exit(f"KaTeX {ext} tag not found in index.html")
    url, integrity = m.groups()
    sources.append(url)
    data = get(url)
    if not sri_ok(data, integrity):
        sys.exit(f"SRI mismatch for {url}")
    (katex / f"katex.min.{ext}").write_bytes(data)
    print("ok", url, len(data))
    if ext == "css":
        base = url.rsplit("/", 1)[0] + "/"
        for name in sorted(set(re.findall(r"url\((fonts/[^)]+\.woff2)\)", data.decode()))):
            (katex / name).write_bytes(get(base + name))
            print("  ", name)

# ---- Google Fonts -------------------------------------------------------
m = re.search(r'href="(https://fonts\.googleapis\.com/css2\?[^"]+)"', html)
if not m:
    sys.exit("Google Fonts link not found in index.html")
css_url = m.group(1).replace("&amp;", "&")
css = get(css_url).decode()
fonts = OUT / "fonts"
fonts.mkdir(parents=True, exist_ok=True)
for old in fonts.glob("*.woff2"):
    old.unlink()


def local(mo: re.Match) -> str:
    url = mo.group(1)
    name = hashlib.sha1(url.encode()).hexdigest()[:16] + ".woff2"
    target = fonts / name
    if not target.exists():
        target.write_bytes(get(url))
    return f"url({name})"


css = re.sub(r"url\((https://fonts\.gstatic\.com/[^)]+\.woff2)\)", local, css)
if "https://" in css:
    sys.exit("fonts.css still has remote URLs")
(fonts / "fonts.css").write_text("/* Vendored from " + css_url + " */\n" + css, encoding="utf-8")
# The Gradle build compares these with the page it bundles, so a KaTeX or font
# change on the website fails the build instead of shipping broken maths.
(OUT / "SOURCES.txt").write_text("\n".join(sources + [m.group(1)]) + "\n", encoding="utf-8")
total = sum(f.stat().st_size for f in OUT.rglob("*") if f.is_file())
print(f"vendor ready: {OUT}  {total / 1024:.0f} KB")
