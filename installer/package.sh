# Builds dist/FrameTune-<version>.apk and dist/FrameTune-<version>-installer.zip from the signed release.
set -e
cd "$(dirname "$0")/.."
V=$(grep -o 'versionName = "[^"]*"' app/build.gradle.kts | cut -d'"' -f2)
rm -rf dist && mkdir -p dist/FrameTune-$V
cp app/build/outputs/apk/release/app-release.apk dist/FrameTune-$V.apk
cp dist/FrameTune-$V.apk installer/install-frametune.bat installer/install-frametune.ps1 installer/README.txt dist/FrameTune-$V/
(cd dist && powershell -NoProfile -Command "Compress-Archive -Path 'FrameTune-$V' -DestinationPath 'FrameTune-$V-installer.zip' -Force")
rm -rf dist/FrameTune-$V
ls -la dist
