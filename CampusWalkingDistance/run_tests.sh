#!/bin/bash
# Compile the program and run every file in test-cases/.
# Writes stdout to reports/outputs/<name>.out and the exit code beside it.
# A non-zero exit from a test is recorded; it does not stop the suite.
# Tests that feed a rejected tree are expected to exit with status 1.

cd "$(dirname "$0")"

if [ -x "/opt/homebrew/opt/openjdk/libexec/openjdk.jdk/Contents/Home/bin/javac" ]; then
    export JAVA_HOME="/opt/homebrew/opt/openjdk/libexec/openjdk.jdk/Contents/Home"
    export PATH="$JAVA_HOME/bin:$PATH"
fi

mkdir -p out reports/outputs
javac -d out src/CampusWalkingDistance.java

for input in test-cases/*.txt; do
    name=$(basename "$input" .txt)
    java -cp out CampusWalkingDistance < "$input" > "reports/outputs/${name}.out"
    status=$?
    echo "$status" > "reports/outputs/${name}.exit"
    echo "ran ${name}  exit ${status}"
done
