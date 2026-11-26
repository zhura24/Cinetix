@echo off
cd /d "%~dp0"
if not exist bin mkdir bin
javac -encoding UTF-8 -cp "lib/*" -d bin src/*.java || (pause & exit /b 1)
java -cp "bin;lib/*" Main
pause
