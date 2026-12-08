#!/usr/bin/env bash
set -euo pipefail

if [[ "${EUID}" -eq 0 ]]; then
  apt_cmd=()
else
  command -v sudo >/dev/null 2>&1 || {
    echo "This setup needs root or sudo to install Android build tools." >&2
    exit 1
  }
  apt_cmd=(sudo)
fi

"${apt_cmd[@]}" apt-get update
"${apt_cmd[@]}" apt-get install -y --no-install-recommends ca-certificates curl unzip cmake ninja-build clang pkg-config

sdk_root="${ANDROID_SDK_ROOT:-$HOME/android-sdk}"
cmdline_tools="$sdk_root/cmdline-tools/latest"
mkdir -p "$sdk_root/cmdline-tools"

if [[ ! -x "$cmdline_tools/bin/sdkmanager" ]]; then
  temp_dir="$(mktemp -d)"
  trap 'rm -rf "$temp_dir"' EXIT
  curl --fail --location --retry 3 \
    https://dl.google.com/android/repository/commandlinetools-linux-13114758_latest.zip \
    --output "$temp_dir/android-tools.zip"
  unzip -q "$temp_dir/android-tools.zip" -d "$temp_dir"
  mv "$temp_dir/cmdline-tools" "$cmdline_tools"
fi

sdkmanager="$cmdline_tools/bin/sdkmanager"
yes | "$sdkmanager" --licenses >/dev/null || true
"$sdkmanager" \
  "platform-tools" \
  "platforms;android-37.0" \
  "build-tools;36.0.0" \
  "ndk;28.2.13676358" \
  "cmake;3.22.1"

rustup toolchain install stable --profile minimal \
  --target aarch64-linux-android --target armv7-linux-androideabi
rustup default stable
command -v cargo-ndk >/dev/null 2>&1 || cargo install cargo-ndk --version 4.1.2 --locked
