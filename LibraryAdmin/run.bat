@echo off
echo ========================================
echo   LibraryAdmin - Compile and Run
echo ========================================

REM Compile
echo [1/2] Compiling...
javac -encoding UTF-8 -cp ".;lib/*" ^
    model\Book.java ^
    model\User.java ^
    model\BookLoan.java ^
    service\BookService.java ^
    service\UserService.java ^
    service\LoanService.java ^
    util\SSLUtil.java ^
    LibraryAdminApp.java

if %ERRORLEVEL% EQU 0 (
    echo [SUCCESS] Compilation successful!
    echo [2/2] Running application...
    echo.
    
    REM Run
    java -cp ".;lib/*" LibraryAdminApp
) else (
    echo [ERROR] Compilation failed!
    pause
    exit /b 1
)
