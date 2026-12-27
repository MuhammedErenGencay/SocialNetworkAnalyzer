#!/bin/sh
cd "$(dirname "$0")" || exit 1
mkdir -p out
javac -encoding UTF-8 -cp lib/algs4.jar -d out $(find src/main -name "*.java") || exit 1
java -cp "out:lib/algs4.jar" "${@:-socialnetwork.ui.Main}"
