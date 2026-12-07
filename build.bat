@echo off
rem 
cd /d %~dp0
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
del sources.txt
echo Main-Class: com.app.Main> out\manifest.txt
jar cfm FileEncryptionTool.jar out\manifest.txt -C out com
echo Xong. Chay: java -jar FileEncryptionTool.jar
