#!/usr/bin/env bash
# تشغيل المشروع: يكومبايل كل الملفات في فولدر out ثم يفتح البرنامج.
set -e
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out library.Main
