#!/bin/bash
# Compile if needed, then run the console program.
# Usage:
#   ./run.sh                 keyboard input
#   ./run.sh test-cases/test1_normal.txt

cd "$(dirname "$0")"

if [ -x "/opt/homebrew/opt/openjdk/libexec/openjdk.jdk/Contents/Home/bin/javac" ]; then
    export JAVA_HOME="/opt/homebrew/opt/openjdk/libexec/openjdk.jdk/Contents/Home"
    export PATH="$JAVA_HOME/bin:$PATH"
fi

mkdir -p out
javac -d out src/CampusWalkingDistance.java

if [ $# -ge 1 ]; then
    java -cp out CampusWalkingDistance < "$1"
else
    java -cp out CampusWalkingDistance
fi
