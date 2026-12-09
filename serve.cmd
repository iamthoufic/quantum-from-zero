@echo off
rem Serves the built page on http://localhost:8765 so embedded YouTube videos play.
cd /d "%~dp0dist"
start "" "http://localhost:8765/quantum-from-zero.html"
python -m http.server 8765
