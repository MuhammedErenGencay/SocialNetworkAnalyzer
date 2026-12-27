@echo off
cd /d "%~dp0"
if not exist out mkdir out
set S=src\main\java\socialnetwork
javac -encoding UTF-8 -cp lib\algs4.jar -d out %S%\ui\*.java %S%\model\*.java %S%\algorithms\*.java %S%\tools\*.java
if errorlevel 1 (pause & exit /b 1)
set M=%1
if "%M%"=="" set M=socialnetwork.ui.Main
java -cp "out;lib\algs4.jar" %M%
pause
