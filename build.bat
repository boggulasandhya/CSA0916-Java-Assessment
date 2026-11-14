@echo off
setlocal
echo ========================================================
echo Compiling Assignment 2 Java Suite (src and tasks)
echo ========================================================

if not exist bin mkdir bin

javac -encoding UTF-8 -d bin src\assignment2\core\*.java src\assignment2\tickets\*.java src\assignment2\playlist\*.java src\assignment2\dedup\*.java src\assignment2\pharmacy\*.java src\assignment2\leaderboard\*.java src\assignment2\triage\*.java src\assignment2\redesign\*.java tasks\Task01_Tickets\*.java tasks\Task02_Playlist\*.java tasks\Task03_Dedup\*.java tasks\Task04_Pharmacy\*.java tasks\Task05_Leaderboard\*.java tasks\Task06_Triage\*.java tasks\Task07_Redesign\*.java

if %ERRORLEVEL% equ 0 (
    echo [SUCCESS] Compilation completed with 0 errors.
) else (
    echo [ERROR] Compilation failed!
)
endlocal
