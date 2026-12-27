#!/bin/sh
set -e
rm -rf out
javac -d out $(find src test -name "*.java")
if [ "$1" = test ]; then java -cp "out:lib/*" BankServiceTest; else java -cp "out:lib/*" bank.Main; fi
