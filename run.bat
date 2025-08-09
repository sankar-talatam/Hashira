@echo off
echo Compiling and running PolynomialSolver...
javac -cp "lib\*" PolynomialSolver.java
if %ERRORLEVEL% EQU 0 (
    echo Compilation successful!
    echo Running polynomial solver...
    echo.
    java -cp ".;lib\*" PolynomialSolver
) else (
    echo Compilation failed!
)
pause
