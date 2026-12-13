#!/usr/bin/env bash
# Runs everything CI runs, tests first, then the builds. Works on its own, no need for the rest of the repo.
#   ./scripts/check.sh            tests, then library and demo builds for iOS
#   ./scripts/check.sh --fast     unit tests only
# The Metal shader is compiled by Xcode, so everything goes through xcodebuild (plain `swift test` cannot build it).
set -euo pipefail
cd "$(dirname "$0")/.."

SIM="${PIXEL_GLOW_SIMULATOR:-iPhone 16}"
xcodebuild test -scheme PixelGlow-Package -destination "platform=iOS Simulator,name=$SIM" -skipPackagePluginValidation
[[ "${1:-}" == "--fast" ]] && exit 0

xcodebuild -scheme PixelGlowDemo -destination 'generic/platform=iOS' build
echo "OK: tests pass, build succeeds."
