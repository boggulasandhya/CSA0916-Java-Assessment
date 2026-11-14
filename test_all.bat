@echo off
setlocal
if not exist bin\assignment2\core\Main.class (
    echo Binaries not found. Building project first...
    call build.bat
)
java -cp bin assignment2.core.Main --all
endlocal
