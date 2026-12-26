#!/usr/bin/env bash
set -euo pipefail

sbt -error coreNative/nativeLink
exec ./target/out/native0.5/scala-3.9.0/toy-sqlite/toy-sqlite "$@"
