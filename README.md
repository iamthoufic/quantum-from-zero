# Quantum, from zero

A free, self-paced route into quantum computing on one page: a working qubit lab, a Bell-pair demo, a six-stage route, videos, books, SDK tutorials and communities.

## Run it locally

Open `index.html` in a browser, or double-click `serve.cmd` (needs Python) to serve the single-file build at http://localhost:8765. YouTube videos only play inline when the page is served over http.

Maths is typeset with KaTeX and the fonts come from Google Fonts, both loaded from public CDNs; without a connection the page falls back to plain text and system fonts.

## Single-file build

```
python build.py
```

writes `dist/quantum-from-zero.html` with every image embedded, so it works as one file you can send to someone.

## Deploy on Vercel

Import this repository in Vercel with the framework preset **Other**, no build command and the root directory as output. Vercel serves `index.html` and `assets/` as static files; `vercel.json` sets caching and security headers, and `.vercelignore` keeps the build tooling out of the deployment.

## Credits

Designed and built by Mohamed Thoufic ([GitHub](https://github.com/iamthoufic) · [X](https://x.com/iamthoufic) · [LinkedIn](https://www.linkedin.com/in/mohamedthoufic/)), with Claude Code as a pair programmer. Product names, logos and book covers belong to their owners and are shown only to identify each resource.
