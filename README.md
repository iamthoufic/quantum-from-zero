<p align="center">
  <img src="assets/brand/icon-ember.png" width="104" height="104" alt="Quantum from Zero app icon">
</p>

<h1 align="center">Quantum from Zero</h1>

<p align="center">
  A free, self-paced route into quantum computing.<br>
  Flip a real qubit, then follow six stages from the maths to your first projects.
</p>

<p align="center">
  <a href="https://quantum-from-zero.vercel.app"><img src="https://img.shields.io/badge/Open_the_website-E2552C?style=for-the-badge&logo=googlechrome&logoColor=white" alt="Open the website"></a>
  &nbsp;
  <a href="https://github.com/iamthoufic/quantum-from-zero/releases/download/android-debug-1/quantum-from-zero-debug.apk"><img src="https://img.shields.io/badge/Download_for_Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Download the Android APK"></a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8.0 and newer">
  <img src="https://img.shields.io/badge/works-offline-555" alt="Works offline">
  <img src="https://img.shields.io/badge/tracking-none-555" alt="No tracking">
  <img src="https://img.shields.io/badge/price-free-555" alt="Free">
  <img src="https://img.shields.io/github/last-commit/iamthoufic/quantum-from-zero?color=555" alt="Last commit">
</p>

<p align="center">
  <a href="https://quantum-from-zero.vercel.app"><b>Website</b></a> ·
  <a href="#android-app"><b>Android app</b></a> ·
  <a href="#screenshots"><b>Screenshots</b></a> ·
  <a href="#run-it-locally"><b>Run locally</b></a> ·
  <a href="https://github.com/iamthoufic/quantum-from-zero/issues"><b>Report a problem</b></a>
</p>

<p align="center">
  <img src="docs/screenshots/web-qubit-lab.png" width="100%" alt="The qubit lab: a Bloch sphere you drive with gates, next to the state vector and measurement probabilities">
</p>

## What's inside

- **Qubit lab:** apply H, X, Y, Z, S and T gates to a Bloch sphere, prepare states, read the state vector and measure once or 1024 times.
- **Entanglement in two clicks:** a Bell-pair circuit you can measure, with each step of the state written out and the same circuit in Qiskit.
- **Start here:** four questions set your starting stage, a week-by-week plan at your pace and the first three things to open.
- **The route:** six stages from Maths & Python to Opportunities, each with what to learn, where to learn it and a test that tells you you're done. Your progress is saved in the browser.
- **Watch, Books and Resources:** nine videos in order from the maths to Grover's algorithm, twenty books on four shelves by level, and free courses, tools and references you can filter by type and level.
- **Hardware:** an illustrated dilution refrigerator showing where your Qiskit job actually runs, stage by stage.
- **Languages:** the same Bell pair in Qiskit, PennyLane, Cirq, Q#, CUDA-Q, Amazon Braket and OpenQASM, each with install steps and video courses.
- **Community and Careers:** where to ask questions, which roles open early, who hires, and current openings checked on each employer's own site.

Four colour themes, a choice of fonts and text sizes, and progress you can export to a file and import on another device.

## Screenshots

<p align="center">
  <img src="docs/screenshots/web-route.png" width="49%" alt="The six-stage route drawn as a circuit, with the first stage open">
  <img src="docs/screenshots/web-entanglement-dark.png" width="49%" alt="The entanglement demo in the dark Royal theme, with a macOS-style code window">
</p>
<p align="center"><b>The route, as a circuit</b> &nbsp;·&nbsp; <b>Entanglement in two clicks</b>, in the dark Royal theme</p>

<p align="center">
  <img src="docs/screenshots/web-languages.png" width="49%" alt="The Languages section with Qiskit selected and its Bell-pair code">
  <img src="docs/screenshots/web-careers.png" width="49%" alt="The Careers section with a table of roles and who hires">
</p>
<p align="center"><b>One Bell pair in seven languages</b> &nbsp;·&nbsp; <b>Careers</b>: which roles open early and who hires</p>

## Android app

The whole site as an offline app for phones and tablets running Android 8.0 or newer. The lessons, the qubit lab, the maths and the fonts are all stored in the app, so everything works without a connection except playing the optional YouTube videos.

<p align="center">
  <img src="docs/screenshots/android-qubit-lab.png" width="260" alt="The app on a phone, offline, showing the qubit lab">
  &nbsp;&nbsp;
  <img src="docs/screenshots/android-entanglement.png" width="260" alt="The app on a phone, offline, showing the entanglement steps with typeset maths">
</p>
<p align="center"><sub>Both taken with Wi-Fi and mobile data turned off.</sub></p>

- **Permissions:** internet access only, which Android grants at install without asking. No storage, location, camera or other permissions.
- **Install:** [download the APK](https://github.com/iamthoufic/quantum-from-zero/releases/download/android-debug-1/quantum-from-zero-debug.apk) (5 MB), open it and allow installs from your browser or file manager when Android asks. It is a debug-signed test build from the [release page](https://github.com/iamthoufic/quantum-from-zero/releases/tag/android-debug-1), not a Play Store release.
- **Build it yourself:** see [`android/README.md`](android/README.md) for build steps, release signing and how to update the bundled page.

## Privacy

There are no accounts, analytics, ads or cookies. Your route progress, quiz answers and settings stay in your own browser's local storage, and you can export, import or clear them from the settings panel. Videos are embedded from `youtube-nocookie.com` and only load when you press play.

## Run it locally

Open `index.html` in a browser, or double-click `serve.cmd` (needs Python) to serve the single-file build at http://localhost:8765. YouTube videos only play inline when the page is served over http.

KaTeX and the fonts load from public CDNs. Without a connection the page falls back to plain text and system fonts.

## Single-file build

```
python build.py
```

writes `dist/quantum-from-zero.html` with every image embedded, so it works as one file you can send to someone. The Android app bundles this file.

## Deploy on Vercel

Import this repository in Vercel with the framework preset **Other**, no build command and the root directory as output. Vercel serves `index.html` and `assets/` as static files. `vercel.json` sets caching and security headers, including a strict content security policy, and `.vercelignore` keeps the build tooling and the Android project out of the deployment.

## Project layout

```
index.html            the whole site: markup, styles and scripts
assets/               logos, book covers, video thumbnails and brand marks
build.py              builds dist/quantum-from-zero.html with images embedded
dist/                 the single-file build
android/              the offline Android app
docs/screenshots/     the images in this README
vercel.json           headers and routing for Vercel
```

## Reporting a problem

Found a broken link, an outdated job or a mistake in the content? [Open an issue](https://github.com/iamthoufic/quantum-from-zero/issues). For a security problem, please use [private vulnerability reporting](https://github.com/iamthoufic/quantum-from-zero/security/advisories/new) instead of a public issue.

## Credits

Designed and built by Mohamed Thoufic ([GitHub](https://github.com/iamthoufic) · [X](https://x.com/iamthoufic) · [LinkedIn](https://www.linkedin.com/in/mohamedthoufic/)), with Claude Code as a pair programmer. Product names, logos and book covers belong to their owners and are shown only to identify each resource.
