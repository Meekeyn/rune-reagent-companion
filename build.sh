#!/bin/sh
# Builds the mod jar against a local NeoForge 1.21.1 install (Git Bash on Windows).
# MC   = launcher folder with libraries/
# MODS = mods folder holding jei and runeandreagent jars
# JDK  = bin folder of a JDK 21 or newer
set -e
cd "$(dirname "$0")"
: "${MC:?set MC}" "${MODS:?set MODS}" "${JDK:?set JDK}"
L="$MC/libraries"
CP="$(ls $L/net/neoforged/neoforge/21.1.*/neoforge-*-client.jar | tail -1);$(ls $L/net/neoforged/neoforge/21.1.*/neoforge-*-universal.jar | tail -1)"
CP="$CP;$(ls $L/net/minecraft/client/1.21.1-*/*srg.jar);$(ls $MODS/jei-1.21.1-neoforge-*.jar);$(ls $MODS/runeandreagent-1.10.*.jar)"
for j in $(find "$L/net/neoforged/fancymodloader" "$L/net/neoforged/bus" "$L/com/mojang" "$L/it" "$L/com/google" "$L/net/fabricmc" "$L/net/neoforged/mergetool" -name '*.jar'); do CP="$CP;$j"; done
VERSION=$(sed -n 's/^version="\([0-9.]*\)".*/\1/p' res/META-INF/neoforge.mods.toml | head -1)
rm -rf build; mkdir -p build/classes
cp -r res build/res
# the guide lives in docs/; the game reads it from the book folder, with its own sinytra-wiki.json
cp -r docs/assets docs/docs docs/content docs/translated build/res/assets/oracle_index/books/runeandreagent/
"$JDK/javac" --release 21 -proc:none -encoding UTF-8 -cp "$CP" -d build/classes src/com/rrwheel/*.java src/com/rrwheel/mixin/*.java src/com/rrjeiscrolls/*.java
"$JDK/jar" --create --file "RuneAndReagent-Companion-$VERSION.jar" -C build/classes . -C build/res .
