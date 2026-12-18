# Quantum from Zero

A free, self-paced route into quantum computing on one page. You start by flipping a real qubit, then follow a six-stage route from the maths to your first projects, with videos, books, SDK tutorials, communities and careers along the way.

**Live site:** [quantum-from-zero.vercel.app](https://quantum-from-zero.vercel.app) · **Android app:** [download the APK](https://github.com/iamthoufic/quantum-from-zero/releases/tag/android-debug-1)

![The qubit lab: a Bloch sphere you drive with gates, next to the state vector and measurement probabilities](docs/screenshots/web-qubit-lab.png)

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

| | |
|---|---|
| ![The six-stage route drawn as a circuit, with the first stage open](docs/screenshots/web-route.png) | ![The entanglement demo in the dark Royal theme, with a macOS-style code window](docs/screenshots/web-entanglement-dark.png) |
| **The route, as a circuit.** Open a stage for what to learn and when you're done. | **Entanglement in two clicks**, shown here in the dark Royal theme. |
| ![The Languages section with Qiskit selected and its Bell-pair code](docs/screenshots/web-languages.png) | ![The Careers section with a table of roles and who hires](docs/screenshots/web-careers.png) |
| **One Bell pair in seven languages**, with install steps and video courses. | **Careers:** which roles open early and who hires, worldwide and in India. |

## Android app

The whole site as an offline app for phones and tablets running Android 8.0 or newer. The lessons, the qubit lab, the maths and the fonts are all stored in the app, so everything works without a connection except playing the optional YouTube videos.

<p>
  <img src="docs/screenshots/android-qubit-lab.png" width="270" alt="The app on a phone, offline, showing the qubit lab">
  &nbsp;
  <img src="docs/screenshots/android-entanglement.png" width="270" alt="The app on a phone, offline, showing the entanglement steps with typeset maths">
</p>

- **Permissions:** internet access only, which Android grants at install without asking. No storage, location, camera or other permissions.
- **Install:** download `quantum-from-zero-debug.apk` from the [release page](https://github.com/iamthoufic/quantum-from-zero/releases/tag/android-debug-1), open it and allow installs from your browser or file manager when Android asks. It is a debug-signed test build, not a Play Store release.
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
