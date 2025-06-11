#!/bin/bash
set -eu
ANDROID_BUILD_TOOLS_VERSION=34.0.0

cur_dir=$(cd "$(dirname "$0")"; pwd)
DEFAULT_CMDLINE_VERSION="11076708_latest"
OS_TYPE=$(uname -s)


if [[ "$OS_TYPE" == "Darwin" ]]; then
  echo "Running on macOS"
  export ANDROID_SDK_ROOT="$HOME/Library/Android/sdk"
  CMDLINE_TOOLS_URL="https://dl.google.com/android/repository/commandlinetools-mac-${DEFAULT_CMDLINE_VERSION}.zip"
else
  echo "Running on Linux"
  export ANDROID_SDK_ROOT="$GITHUB_WORKSPACE/android-sdk"
  CMDLINE_TOOLS_URL="https://dl.google.com/android/repository/commandlinetools-linux-${DEFAULT_CMDLINE_VERSION}.zip"
fi

echo "ANDROID_SDK_ROOT=$ANDROID_SDK_ROOT" >> $GITHUB_ENV

export PATH="$ANDROID_SDK_ROOT/cmdline-tools/tools/bin:$ANDROID_SDK_ROOT/platform-tools:$PATH"
echo "$ANDROID_SDK_ROOT/cmdline-tools/tools/bin" >> $GITHUB_PATH
echo "$ANDROID_SDK_ROOT/emulator" >> $GITHUB_PATH
echo "$ANDROID_SDK_ROOT/platform-tools" >> $GITHUB_PATH

sudo rm -rf ~/.android

if [ ! -d "$ANDROID_SDK_ROOT/cmdline-tools/tools/bin" ]; then
  echo "cmdline-tools not found. Downloading..."
  wget "$CMDLINE_TOOLS_URL" -O cmdline-tools.zip
  unzip cmdline-tools.zip -d "${ANDROID_SDK_ROOT}"
  echo "After unzipping inside sdk root"
  ls -l $ANDROID_SDK_ROOT
  rm cmdline-tools.zip
  echo "Moving unzipped inside sdk root"
  mv "${ANDROID_SDK_ROOT}/cmdline-tools" "${ANDROID_SDK_ROOT}/tools"
  mkdir -p "${ANDROID_SDK_ROOT}/cmdline-tools"
  mv "${ANDROID_SDK_ROOT}/tools" "${ANDROID_SDK_ROOT}/cmdline-tools"
else
  echo "cmdline-tools found (restored from cache). Skipping download."
fi



# Accept licenses (workaround for checksum issue)
yes | sdkmanager --licenses > /dev/null 2>&1  # Redirect stderr to suppress the 304 error


# Install other packages
echo "Downloading packages described by ${cur_dir}/package_file.txt"
while read -r package; do
    echo "Installing $package"
    sdkmanager --install "$package" || { echo "Failed to install $package"; exit 1; }
done < "${cur_dir}/package_file.txt"


# Install the system image (Corrected and Robust)
echo "-----------------------------------------"
echo "STARTED:: SYSTEM IMAGE installation "
echo "-----------------------------------------"


sdkmanager --install "system-images;android-34;aosp_atd;x86_64"

echo "-----------------------------------------"
echo "COMPLETED:: SYSTEM IMAGE installation"
echo "-----------------------------------------"

echo "sdk.dir=$ANDROID_SDK_ROOT" > ~/.gradle/gradle.properties


if [ -z "$ANDROID_SDK_ROOT" ]; then
  echo "Error: ANDROID_SDK_ROOT is not set."
  exit 1
fi

# VERIFY AVD MANAGER
echo "-----------------------------------------"
echo "STARTED::VERIFY AVD MANAGER and MAKE AVD_MANAGER EXECUTABLE"
echo "-----------------------------------------"
if [ ! -d "${ANDROID_SDK_ROOT}/cmdline-tools/tools/bin" ]; then # Or tools/bin
  chmod +x "$ANDROID_SDK_ROOT/cmdline-tools/tools/bin/avdmanager" # Ensure execute permission
fi

ls -l "$ANDROID_SDK_ROOT/cmdline-tools/tools/bin/avdmanager"
echo "-----------------------------------------"
echo "COMPLETED:: VERIFY AVD MANAGER"
echo "-----------------------------------------"

echo "-----------------------------------------"
echo "STARTED::SYSTEM IMAGE VERIFICATION"
echo "-----------------------------------------"

echo "SYSTEM IMAGE"
ls -l $ANDROID_SDK_ROOT/system-images

echo "ANDROID_SDK_ROOT inside"
ls -l $ANDROID_SDK_ROOT


echo "which sdkmanager"
which sdkmanager

echo "-----------------------------------------"
echo "COMPLETED::SYSTEM IMAGE VERIFICATION"
echo "-----------------------------------------"

echo "-----------------------------------------"
echo "Android SDK installation complete"
echo "-----------------------------------------"
