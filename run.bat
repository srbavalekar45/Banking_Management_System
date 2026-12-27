@echo off
if exist out rmdir /s /q out
javac -d out src\bank\model\*.java src\bank\util\*.java src\bank\dao\*.java src\bank\service\*.java src\bank\ui\*.java src\bank\Main.java test\BankServiceTest.java || pause && exit /b
if "%1"=="test" (java -cp "out;lib/*" BankServiceTest) else (java -cp "out;lib/*" bank.Main)
pause
