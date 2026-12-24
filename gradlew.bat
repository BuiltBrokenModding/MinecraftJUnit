@if "%DEBUG%" == "" @echo off
@rem ##########################################################################
@rem
@rem  Gradle startup script for Windows
@rem
@rem ##########################################################################

@rem Set local scope for the variables with windows NT shell
if "%OS%"=="Windows_NT" setlocal

set DIRNAME=%~dp0
if "%DIRNAME%" == "" set DIRNAME=.
set APP_BASE_NAME=%~n0
set APP_HOME=%DIRNAME%

@rem Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass JVM options to this script.
set DEFAULT_JVM_OPTS=

@rem ForgeGradle 3 requires Java 8; prefer explicit Java 8 settings, then common install locations.
set "JAVA_EXE="
if defined JAVA8_HOME call :validateJava8 "%JAVA8_HOME%"
if not defined JAVA_EXE if defined JAVA_HOME call :validateJava8 "%JAVA_HOME%"
for /d %%D in ("%ProgramFiles%\Eclipse Adoptium\jdk-8*" "%ProgramFiles%\Java\jdk1.8*" "%ProgramFiles%\Java\jdk-8*" "%ProgramFiles%\Amazon Corretto\jdk8*") do if not defined JAVA_EXE call :validateJava8 "%%~D"

if not defined JAVA_EXE (
    echo.
    echo ERROR: This project requires a Java 8 JDK to run ForgeGradle.
    echo Set JAVA8_HOME to its installation directory or install Java 8 in a standard location.
    echo.
    goto fail
)

goto init

:validateJava8
if not exist "%~1\bin\javac.exe" exit /b 0
"%~1\bin\javac.exe" -version 2>&1 | findstr /C:"1.8." >NUL
if errorlevel 1 exit /b 0
set "JAVA_HOME=%~1"
set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
exit /b 0

:init
@rem Get command-line arguments, handling Windows variants

if not "%OS%" == "Windows_NT" goto win9xME_args

:win9xME_args
@rem Slurp the command line arguments.
set CMD_LINE_ARGS=
set _SKIP=2

:win9xME_args_slurp
if "x%~1" == "x" goto execute

set CMD_LINE_ARGS=%*

:execute
@rem Setup the command line

set CLASSPATH=%APP_HOME%\gradle\wrapper\gradle-wrapper.jar

@rem Execute Gradle
"%JAVA_EXE%" %DEFAULT_JVM_OPTS% %JAVA_OPTS% %GRADLE_OPTS% "-Dorg.gradle.appname=%APP_BASE_NAME%" -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %CMD_LINE_ARGS%

:end
@rem End local scope for the variables with windows NT shell
if "%ERRORLEVEL%"=="0" goto mainEnd

:fail
rem Set variable GRADLE_EXIT_CONSOLE if you need the _script_ return code instead of
rem the _cmd.exe /c_ return code!
if  not "" == "%GRADLE_EXIT_CONSOLE%" exit 1
exit /b 1

:mainEnd
if "%OS%"=="Windows_NT" endlocal

:omega
