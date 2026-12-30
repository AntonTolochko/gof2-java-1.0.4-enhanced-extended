@echo off
setlocal EnableExtensions DisableDelayedExpansion
if "%~1"=="" goto usage
if not "%~2"=="" goto usage
if not defined GOF2_KEMULATOR set "GOF2_KEMULATOR=%~dp0.."
if not exist "%GOF2_KEMULATOR%\KEmulator.jar" (
    echo Put the converter folder inside your KEmulator folder or set GOF2_KEMULATOR.
    goto failed
)
set "JVM=java.exe"
if exist "%ProgramFiles%\Java\latest\jre-1.8\bin\java.exe" set "JVM=%ProgramFiles%\Java\latest\jre-1.8\bin\java.exe"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JVM=%JAVA_HOME%\bin\java.exe"
set "CP=%~dp0SaveConverter.jar;%~dp0GOF2-1.0.4-enhanced.jar;%GOF2_KEMULATOR%\KEmulator.jar;%GOF2_KEMULATOR%\micro3d_sw.jar;%GOF2_KEMULATOR%\swt-win32-x86_64.jar"
"%JVM%" -Djava.awt.headless=true -cp "%CP%" GoF2.ImportSaves --file "%~f1" "%~dp0%~nx1.v3.sav"
if not "%errorlevel%"=="0" goto failed
echo Saved "%~nx1.v3.sav" next to Convert.cmd. Copy it to a free slot after closing the game.
pause
exit /b 0

:usage
echo Drop a Stock or Particle Shield 1.rms record on Convert.cmd.
:failed
echo No save was replaced. Check the input, Java installation and output name.
pause
exit /b 1
