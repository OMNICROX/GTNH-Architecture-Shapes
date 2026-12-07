#!/bin/sh
# GTNH ArchitectureCraft Shapes: compiles src/ against the SRG-named game jars (classpath.txt) and packs build/<jar>.
# Run from this folder. Version comes from res/META-INF/mods.toml.
set -e
cd "$(dirname "$0")"
V=$(sed -n 's/^version="\(.*\)"/\1/p' res/META-INF/mods.toml)
rm -rf out && mkdir out build 2>/dev/null || mkdir -p out build
javac -nowarn -proc:none --release 17 -encoding UTF-8 -cp "$(cat classpath.txt)" -d out $(find src -name '*.java')
cp -r res/. out/
rm -f out/META-INF/MANIFEST.MF build/gtnh_arch-1.20.1-$V.jar
jar --create --file build/gtnh_arch-1.20.1-$V.jar --manifest res/META-INF/MANIFEST.MF -C out .
echo "built build/gtnh_arch-1.20.1-$V.jar"
