@echo off
cd /d "%~dp0"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0tools\coach-narration.ps1"
if errorlevel 1 echo Generation or build failed. Please send the error message, NOT the API key.
pause
