@echo off
rem Lancement de l application graphique "Analyse des algorithmes de tri"
rem (double-cliquez sur ce fichier)
cd /d "%~dp0"
where javaw >nul 2>nul
if errorlevel 1 (
  echo Java est introuvable.
  echo Installez Java 8 ou plus recent, par exemple depuis https://adoptium.net, puis relancez.
  pause
  exit /b 1
)
if not exist "%~dp0AnalyseDesTris.jar" (
  echo Le fichier AnalyseDesTris.jar est introuvable dans ce dossier.
  pause
  exit /b 1
)
start "" javaw -jar "%~dp0AnalyseDesTris.jar"
