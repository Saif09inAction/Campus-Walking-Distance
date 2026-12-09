#!/bin/bash
# Compile Campus Walking Distance with the system JDK, or Homebrew OpenJDK
# when the default java command is only the macOS stub.

cd "$(dirname "$0")"

if [ -x "/opt/homebrew/opt/openjdk/libexec/openjdk.jdk/Contents/Home/bin/javac" ]; then
    export JAVA_HOME="/opt/homebrew/opt/openjdk/libexec/openjdk.jdk/Contents/Home"
    export PATH="$JAVA_HOME/bin:$PATH"
fi

mkdir -p out
javac -d out src/CampusWalkingDistance.java
echo "Compiled: out/CampusWalkingDistance.class"
echo "Run with: java -cp out CampusWalkingDistance"
