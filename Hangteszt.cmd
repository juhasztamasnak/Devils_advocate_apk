@echo off
cd /d "%~dp0"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0tools\generate-narration.ps1" -VoiceId M336tBVZHWWiWb4R54ui -Sample -SampleCount 1
if errorlevel 1 (
  echo Voice test failed. Please send the error message, NOT the API key.
) else (
  echo Sample ready. Full generation has NOT started.
  explorer.exe "%~dp0dist\narrator-samples\M336tBVZHWWiWb4R54ui-eleven_flash_v2_5-dramatic-v1"
)
pause
