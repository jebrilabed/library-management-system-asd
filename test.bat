@echo off
setlocal enabledelayedexpansion
cd /d "%~dp0"

rem Option 1: Maven (recommended)
where mvn >nul 2>nul
if %ERRORLEVEL%==0 (
    echo Running tests with Maven...
    call mvn test
    set RESULT=!ERRORLEVEL!
    goto :done
)

rem Option 2: JUnit console launcher jar placed in the project folder
set JUNIT=
for %%j in (junit-platform-console-standalone*.jar) do set JUNIT=%%j
if defined JUNIT (
    echo Maven not found. Running tests with !JUNIT!...
    if exist out-test rmdir /s /q out-test
    mkdir out-test
    if exist sources.txt del sources.txt
    for /r src %%f in (*.java) do (
        set "p=%%f"
        set "p=!p:\=/!"
        echo "!p!">>sources.txt
    )
    javac -d out-test -cp "!JUNIT!" @sources.txt
    set RESULT=!ERRORLEVEL!
    del sources.txt
    if !RESULT! neq 0 goto :done
    java -jar "!JUNIT!" execute -cp out-test --scan-classpath
    set RESULT=!ERRORLEVEL!
    goto :done
)

echo.
echo Cannot run the tests: neither Maven (mvn) nor a junit-platform-console-standalone jar was found.
echo Install Maven, or download the JUnit console launcher jar into this folder.
set RESULT=1

:done
if not defined NOPAUSE pause
exit /b !RESULT!
