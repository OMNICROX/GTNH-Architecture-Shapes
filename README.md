# GTNH ArchitectureCraft Shapes

Brings the ArchitectureCraft shapes from GT: New Horizons to modern Minecraft: roof tiles, slopes, curves, windows, pillars and more, rendered just like they look in 1.7.10.

## Features
- **The full GTNH shape set:** roofs, slope tiles, double roofs, curves, spheres, arches, windows, pillars, cornices, railings
- **Sawbench** with the original shape menu, plus Hammer, Chisel and Glow Brush
- **Any block as material:** shapes take the look of the block you cut them from, can be waterlogged, and can glow
- **Face Panels** (new in 1.6.0): thin covers that give one side of a shape a different material. Up to six per shape, one for each side, so you can re-skin a whole block. Panels made from light blocks glow
- **Outlines and collision that match the shape** (new in 1.6.0): every shape is selected and collided with as you see it, in 1/16-block steps, and slopes are smooth to walk up
- **Connected glass and borderless glass** in all 16 colours
- **Fast:** shapes are baked into chunks, so big builds stay smooth

## Shader packs
Works with and without shaders. With Embeddium + Oculus, 1.6.0 adds proper shader support:
- Light pieces of a shape glow, the rest of the shape does not, and the Glow Brush turns a shape's light on and off
- Light blocks from other mods get emission maps generated for them, so shader packs that read LabPBR light them in their own colour, as full blocks and as shapes
- Lamps a shader pack does not know are matched to the closest-coloured lamp it does know, so they cast coloured light too
- See-through placement preview

Tested with Complementary Unbound + Euphoria Patches, Solas, AstraLex and Sildur's Vibrant. Other packs should work but are untested. Everything shader-related can be tuned or switched off in `config/gtnh_arch-client.toml`.

## Requirements
Minecraft 1.20.1, Forge 47 or newer. Install on both client and server. Embeddium and Oculus are optional.

## Credits
Based on ArchitectureCraft by gcewing (MIT), maintained by TridentMC, with shapes from the GTNH contributors.

## Original project
This is an unofficial port of ArchitectureCraft, originally created by gcewing and released under the MIT License.

- Original mod (CurseForge): https://www.curseforge.com/minecraft/mc-mods/architecturecraft-tridev
- Original source code: https://github.com/TridentMC/ArchitectureCraft
- Modrinth: https://modrinth.com/mod/architecture-craft

The shape set is based on the version shipped in GregTech: New Horizons. Not affiliated with or endorsed by the original authors or the GTNH team.

## Building
There is no Gradle project: the source compiles straight against the SRG-named game jars with `build.sh` (javac).
See [DEVELOPMENT.md](DEVELOPMENT.md) for how, and for notes on how the mod works inside.

## Versions
`main.update.bugfix`: 1.6.0 is an update with new features, 1.6.1 would be bug fixes only. Every version from 1.6.0
on is a [release](../../releases) with its jar and its changes; all changes are also in [CHANGELOG.md](CHANGELOG.md).

## License
MIT, see [LICENSE](LICENSE).

## The Apex mods

| Mod | Job |
| --- | --- |
| [Apex Lib](https://github.com/OMNICROX/ApexLib) | Shared code for the mods below. Does nothing on its own. |
| [GregTech Apex Additions](https://github.com/OMNICROX/GregTech-Apex-Additions) | GregTech content: machines, materials, GTNH-style multiblocks. |
| [Apex Core](https://github.com/OMNICROX/ApexCore) | The pack's own recipe changes and integrations, moved out of KubeJS. |
| [Apex Guide](https://github.com/OMNICROX/ApexGuide) | The in-game guidebook. |
| [GTNH ArchitectureCraft Shapes](https://github.com/OMNICROX/GTNH-Architecture-Shapes) | Sawbench shapes for building. |
