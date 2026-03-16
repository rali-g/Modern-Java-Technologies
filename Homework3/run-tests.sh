#!/bin/bash

echo "Compiling source files..."
javac -d out -cp "lib/*" \
    src/bg/sofia/uni/fmi/mjt/news/model/*.java \
    src/bg/sofia/uni/fmi/mjt/news/exception/*.java \
    src/bg/sofia/uni/fmi/mjt/news/query/*.java \
    src/bg/sofia/uni/fmi/mjt/news/client/*.java

echo "Compiling test files..."
javac -d out -cp "lib/*:out" \
    test/bg/sofia/uni/fmi/mjt/news/model/*.java \
    test/bg/sofia/uni/fmi/mjt/news/exception/*.java \
    test/bg/sofia/uni/fmi/mjt/news/query/*.java \
    test/bg/sofia/uni/fmi/mjt/news/client/*.java

echo "Running tests..."
java -cp "out:lib/*" org.junit.platform.console.ConsoleLauncher \
    --scan-class-path \
    --class-path out \
    --reports-dir test-results

