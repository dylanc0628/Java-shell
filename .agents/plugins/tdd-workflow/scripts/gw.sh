#!/usr/bin/env bash
# Sandbox-aware Gradle wrapper runner for Java-shell.
# - When ~/.gradle is writable, delegates directly to ./gradlew.
# - When ~/.gradle is read-only (e.g., inside the terminal sandbox), reuses the
#   already-extracted Gradle 9.8.0 wrapper distribution and read-only dependency
#   cache against a shared writable /tmp/java-shell-gradle user home so agents
#   never waste a failing turn or require sandbox bypass just to build/test.

set -euo pipefail

if [ -w "${HOME}/.gradle" ]; then
    exec ./gradlew --configuration-cache --console=plain "$@"
fi

export GRADLE_USER_HOME="/tmp/java-shell-gradle"
export GRADLE_RO_DEP_CACHE="${HOME}/.gradle/caches"
mkdir -p "${GRADLE_USER_HOME}"

shopt -s nullglob
dists=( "${HOME}"/.gradle/wrapper/dists/gradle-9.8.0-bin/*/gradle-9.8.0/bin/gradle )
if [ ${#dists[@]} -eq 0 ]; then
    dists=( "${HOME}"/.gradle/wrapper/dists/gradle-*-bin/*/gradle-*/bin/gradle )
fi
shopt -u nullglob

if [ ${#dists[@]} -gt 0 ]; then
    exec "${dists[0]}" --no-daemon --offline --configuration-cache --console=plain "$@"
fi

exec ./gradlew --no-daemon --offline --configuration-cache --console=plain "$@"
