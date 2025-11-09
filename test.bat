@echo off
chcp 65001 > nul
echo === Running Tests with UTF-8 Encoding ===
mvn clean test -Dfile.encoding=UTF-8
pause