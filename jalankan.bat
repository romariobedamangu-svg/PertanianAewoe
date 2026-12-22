@echo off
cd /d "%~dp0"
echo === Kompilasi Pertanian Aewoe ===
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -cp "lib/*" -d out @sources.txt
if errorlevel 1 (
  echo Kompilasi GAGAL. Pastikan JDK sudah terpasang ^(perintah javac harus dikenali^).
  pause
  exit /b 1
)
del sources.txt
echo === Menjalankan Pertanian Aewoe ===
java -cp "out;lib/*" ui.MainFrame
pause
