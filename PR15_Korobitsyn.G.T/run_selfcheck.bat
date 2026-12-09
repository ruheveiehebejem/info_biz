@echo off
cd /d %~dp0
if exist out rmdir /s /q out
mkdir out
for /r src %%f in (*.java) do echo %%f>>sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 exit /b 1
java -cp out ru.edu.pr12.SelfCheck
del sources.txt
