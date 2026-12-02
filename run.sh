#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
if [ -n "${JAVA_HOME:-}" ]; then
    JAVAC="$JAVA_HOME/bin/javac"
    JAVA="$JAVA_HOME/bin/java"
else
    JAVAC=javac
    JAVA=java
fi
mkdir -p target/offline-classes
find src/main/java -name '*.java' | sort > target/offline-sources.txt
"$JAVAC" --release 17 -encoding UTF-8 -parameters -d target/offline-classes @target/offline-sources.txt
exec "$JAVA" -Dfile.encoding=UTF-8 -cp target/offline-classes ir.ac.store.Main
