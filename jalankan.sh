#!/bin/bash
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 -cp "lib/*" -d out $(find src -name "*.java") || { echo "Kompilasi GAGAL. Pastikan JDK terpasang."; exit 1; }
java -cp "out:lib/*" ui.MainFrame
