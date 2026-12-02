#!/usr/bin/env bash
# Build Goon Client (launcher) for macOS on a Mac: produces an unsigned .app and .dmg.
#
#   cd GoonLauncher && bash scripts/build-macos.sh
#
# Output: target/release/.cargo-packager/ (or target/<triple>/release/ with --target)
# Optional: --target x86_64-apple-darwin   (Intel build from an Apple Silicon Mac)
set -euo pipefail
cd "$(dirname "$0")/.."

TARGET=""
if [ "${1:-}" = "--target" ] && [ -n "${2:-}" ]; then TARGET="$2"; fi

[ "$(uname)" = "Darwin" ] || { echo "Run this on macOS."; exit 1; }

# 1. Toolchain
if ! command -v cargo >/dev/null 2>&1; then
  echo "Installing Rust (rustup)..."
  curl --proto '=https' --tlsv1.2 -sSf https://sh.rustup.rs | sh -s -- -y
  . "$HOME/.cargo/env"
fi
xcode-select -p >/dev/null 2>&1 || { echo "Install the Xcode command line tools first: xcode-select --install"; exit 1; }
command -v cargo-packager >/dev/null 2>&1 || cargo install cargo-packager --version 0.11.8 --locked
if [ -n "$TARGET" ]; then rustup target add "$TARGET"; fi
if [ "$TARGET" = "x86_64-apple-darwin" ]; then export MACOSX_DEPLOYMENT_TARGET=10.14; fi

# 2. App icon catalog (Assets.car). Needs full Xcode for actool; otherwise fall back
#    to an empty catalog and the app uses icons/icon.icns.
out="packages/goonclient_app/icons/generated"
mkdir -p "$out"
if xcrun --find actool >/dev/null 2>&1; then
  xcrun actool packages/goonclient_app/icons/GoonClient.icon \
    --compile "$out" --app-icon GoonClient \
    --output-partial-info-plist "$out/partial.plist" \
    --platform macosx --minimum-deployment-target 26.0 --errors --warnings
  rm -f "$out/GoonClient.icns"
else
  echo "actool not found (full Xcode not installed): using icon.icns only."
  : > "$out/Assets.car"
fi

# 3. Build + package
if [ -n "$TARGET" ]; then
  cargo build --release --bin goonclient --target "$TARGET"
  cargo packager --release --formats app,dmg --target "$TARGET"
  dir="target/$TARGET/release"
else
  cargo build --release --bin goonclient
  cargo packager --release --formats app,dmg
  dir="target/release"
fi

# 4. Ad-hoc sign so Apple Silicon will launch it, and drop the quarantine flag.
app=$(find "$dir" -maxdepth 3 -name '*.app' -type d | head -1)
if [ -n "$app" ]; then
  codesign --force --deep --sign - "$app"
  xattr -dr com.apple.quarantine "$app" 2>/dev/null || true
  echo
  echo "Built: $app"
  find "$dir" -maxdepth 3 -name '*.dmg' -print
  echo "Run it:  open \"$app\""
else
  echo "Packaging finished but no .app was found under $dir"; exit 1
fi
