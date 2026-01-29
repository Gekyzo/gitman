#!/bin/bash
set -e

echo "Building gitman..."
mvn clean package -q

echo "Build complete: target/gitman-0.1.0.jar"
