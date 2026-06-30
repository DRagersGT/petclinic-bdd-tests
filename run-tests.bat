@echo off
cd /d "%~dp0"
echo Running tests...
mvn clean test
echo.
echo Press any key to exit...
pause > nul