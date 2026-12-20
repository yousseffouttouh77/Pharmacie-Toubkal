@echo off
cd /d "%~dp0"
if not exist lib mkdir lib
for %%F in (flatlaf-3.5.4.jar mysql-connector-j-8.4.0.jar) do (
  if not exist "lib\%%F" if exist "%USERPROFILE%\Desktop\GestionPharmacie\lib\%%F" copy /-Y "%USERPROFILE%\Desktop\GestionPharmacie\lib\%%F" "lib\%%F"
  if not exist "lib\%%F" (
    echo Copiez le dossier lib de GestionPharmacie a cote de ce fichier.
    pause
    exit /b 1
  )
)
java -jar PharmacieToubkal.jar
if errorlevel 1 pause
