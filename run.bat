@echo off
rem Build and run the project. Compiles every .java under src into out, then starts the app.
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 goto end
java -cp out library.Main
:end
del sources.txt 2>nul
pause
