@echo off
chcp 65001 >nul
if exist out rmdir /s /q out
mkdir out
if exist sources.txt del sources.txt
for /r src %%f in (*.java) do echo %%f>>sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
  del sources.txt
  echo Compilation failed.
  exit /b 1
)
del sources.txt
java -cp out ru.edu.pr09.SelfCheck
