@echo off
setlocal
if not exist out mkdir out
"C:\Program Files\Java\jdk-22\bin\javac.exe" -d out src\dsaplayground\dsa\*.java src\dsaplayground\ui\*.java src\dsaplayground\panels\*.java src\dsaplayground\*.java
if errorlevel 1 (
    echo Compilation failed!
    pause
    exit /b 1
)
"C:\Program Files\Java\jdk-22\bin\java.exe" -cp out dsaplayground.Main
