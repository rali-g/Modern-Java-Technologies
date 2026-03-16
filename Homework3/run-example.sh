#!/bin/bash

cd "$(dirname "$0")"

echo "Compiling example..."
javac -d out -cp "lib/*:out" src/bg/sofia/uni/fmi/mjt/news/NewsFeedExample.java

echo "Running example (Note: This will make actual API calls)..."
java -cp "out:lib/*" bg.sofia.uni.fmi.mjt.news.NewsFeedExample

