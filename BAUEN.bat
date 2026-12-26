@echo off
cd /d "%~dp0"
call gradlew.bat build
if errorlevel 1 (
  echo.
  echo FEHLER - bitte die Meldungen oben kopieren.
) else (
  echo.
  echo FERTIG - die Mod liegt in build\libs
  explorer build\libs
)
pause
