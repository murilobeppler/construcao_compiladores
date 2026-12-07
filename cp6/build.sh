#!/usr/bin/env bash
set -e

mkdir -p out
javac -encoding UTF-8 -d out \
  src/*.java src/ast/*.java src/visitor/*.java src/symbols/*.java \
  src/tipos/*.java src/codegen/*.java test/*.java

java -cp out CompiladorMain "$@"
