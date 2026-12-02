@echo off
setlocal
cd /d "%~dp0"
if not exist target\offline-classes mkdir target\offline-classes
(for /r src\main\java %%f in (*.java) do @echo "%%f") > target\offline-sources.txt
if defined JAVA_HOME (
  "%JAVA_HOME%\bin\javac" --release 17 -encoding UTF-8 -parameters -d target\offline-classes @target\offline-sources.txt
) else (
  javac --release 17 -encoding UTF-8 -parameters -d target\offline-classes @target\offline-sources.txt
)
if errorlevel 1 exit /b 1
if defined JAVA_HOME (
  "%JAVA_HOME%\bin\java" -Dfile.encoding=UTF-8 -cp target\offline-classes ir.ac.store.Main
) else (
  java -Dfile.encoding=UTF-8 -cp target\offline-classes ir.ac.store.Main
)
