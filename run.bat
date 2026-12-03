@echo off
cd /d "%~dp0"
if not exist out mkdir out
echo Compiling Hospital DSA Project...
javac -encoding UTF-8 -d out src\Main.java
if errorlevel 1 (echo Compilation failed. Install JDK and ensure javac is in PATH.&pause&exit /b 1)
java -cp out Main
pause
