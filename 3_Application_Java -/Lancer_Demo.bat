@echo off
setlocal
cd /d "%~dp0"
set "PHARMACIE_URL=jdbc:mysql://127.0.0.1:3306/pharmacie_toubkal_soutenance?serverTimezone=UTC"
call Lancer_Pharmacie.bat
