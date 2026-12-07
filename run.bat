@echo off
setlocal
if not exist build\classes mkdir build\classes
for /r src %%f in (*.java) do echo %%f>>sources.txt
javac -encoding UTF-8 -source 8 -target 8 -d build\classes @sources.txt
if errorlevel 1 (
  del sources.txt
  echo.
  echo Compilation failed. Check the Java installation and source files.
  pause
  exit /b 1
)
del sources.txt
java -cp build\classes movieticketbooking.Main
pause
