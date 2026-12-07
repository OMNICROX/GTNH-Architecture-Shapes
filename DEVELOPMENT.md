# GTNH ArchitectureCraft Shapes (gtnh_arch) - buildable source

Minecraft 1.20.1, Forge 47. MIT (ArchitectureCraft by gcewing, maintained by TridentMC; GTNH shapes by the GTNH
contributors; 1.20.1 port by V).

There is no original Gradle project: this source is a Vineflower decompile of 1.5.6, fixed so that it compiles again
(raw generics, one lambda), plus the 1.6.0 changes. Names are SRG (`m_61143_` ...) because it compiles straight against
the SRG game jars, the way 1.5.6 was built.

- `src/` Java sources, `res/` assets, data, mods.toml, mixin config, manifest.
- `build.sh` compiles with javac against the jars in `classpath.txt` and writes `build/gtnh_arch-1.20.1-<version>.jar`.
  `classpath.txt` lists jars on the build machine (Forge/Minecraft SRG jars, Forge libraries, Embeddium, Oculus, Jade);
  `at.jar` is a compile-only copy of BlockEntityType with Forge's access change (BlockEntitySupplier public).
- Version: `res/META-INF/mods.toml` and `res/META-INF/MANIFEST.MF`.

## 1.6.0
Design rule (V): only the light pieces of a shape glow; the shape as a whole must not look bright. Block light is
decided by the GLOW state (set automatically when a light material is used, toggled with the Glow Brush), as in 1.5.6.
- With Embeddium + Oculus and the shape's glow on (GLOW state, Glow Brush), `client/EmbeddiumHook` draws a shape in two parts and tells Oculus what each is
  (`client/OculusCompat`, `mixin/EmbeddiumBlockRendererMixin`): plain faces as their material with light 0, glowing
  faces as the light block. A light block the loaded shader pack has no entry for is passed as minecraft:sea_lantern.
- Glowing faces use full block light plus the sky light around the block (was sky 0, which shader packs draw dim).
- With glow off the whole shape is passed as its plain material (light 0): no bloom, no shader light, and the same
  surface look as full blocks of that material. Shader packs with voxel
  lighting (Solas, Complementary) make a glowing shape cast light on its surroundings: that is the pack's light.
- Slopes and roofs collide along their real surface in steps of 1/16 (`Geometry.slopeBoxes`, `Geometry.STEPS`; were
  half-block cubes), carpenter slopes too (`CarpGen.collision`, were steps of 1/4): running up them is smooth.
- Generated LabPBR emission maps (`client/EmissionMaps`, config `gtnh_arch-client.toml` > shaders): a hidden resource
  pack answers `<texture>_s.png` for the textures of light blocks from any mod that ships no map of its own (a texture
  counts when a light-giving state of a block shows it and no unlit state of that block does; vanilla is skipped;
  emission scales with the light level). Shader packs that read LabPBR then light those textures in their own colour,
  on full blocks and on shapes. Test: `GTNH_ARCH_PBRTEST=<dir>` writes every map there after a model bake.
- Placement ghost (`client/PlacementPreview`): drawn as a translucent entity sheet with world light and alpha 128
  (was translucent terrain at full brightness, which shader packs drew as a solid glowing block). Get the render type
  inside the method: `Sheets` in a static field crashes class loading ("Sheets loaded too early").
- Outline and collision of every sawbench shape follow the drawn mesh in cells of 1/16 block (`geom/Voxels`:
  rays along the three axes, signed crossings, a cell is solid from 30% fill; `Geometry.cells`). Before, only slopes
  were fine; models used a few hand-made boxes or half-block cubes. `ShapeBlock.fromCells` builds the VoxelShape
  straight from the cells (reflection on CubeVoxelShape's constructor, ~100x faster than joining the boxes, which
  stays as the fallback). Shapes without a mesh (window frames) keep their old boxes.
- One block has one entry in a pack's voxel light map, written by all of the block's faces in no fixed order. Next
  to a light piece the plain faces are therefore passed as an unknown block (`OculusCompat.tagUnknown`, our own
  block state, id -1: Complementary skips ids below 10000), so only the light faces write. Before, plain faces said
  "solid block" and the entry flipped per frame (flicker next to the shape). An earlier "marker quad" attempt did
  not work: writes from one draw have no order.
- Face Panels (`Panels`, `CladdingItem`; the item keeps its id `gtnh_arch:cladding`, now named "Face Panel"): each
  of a flat-faced shape's six own sides can carry a panel that shows its material on the faces looking that way
  (`Panels.sideOf`: the face normal turned back into the shape's own space, largest axis, Y wins ties, so a 45 degree
  roof face is "up" in every rotation). Stored as `Panels:{"0".."5": blockstate}` in the block entity and the item.
  Rendering: `ShapeBakedModel.materials` (0 base, 1 secondary, 2..7 panels) + `matOf`. Use the item on a face to set
  or swap, sneak + chisel (or chisel off a connection zone) to take it off. Not on round shapes (more than two
  smooth-shaded faces), window frames, detail or carpenter's blocks (`Panels.allowed`). A light panel turns the
  shape's GLOW on; the old secondary material ("cladding") of existing shapes still renders.
- `shaders.lightPiecesAreShaderLights` (default true): false passes the light faces as unknown too, so voxel-light
  packs cast no coloured light from shapes. Screen-space coloured light (Complementary/Euphoria MCBL) takes its
  colour from the emitters on screen and cannot be steered from a mod.
- Unlisted lamps (`client/UnlistedLights`, `mixin/OculusBlockIdsMixin`, config `shaders.matchUnlistedLights` =
  off / same_mod (default) / any): when Oculus puts a pack's block list in place, full-block lamps the pack does not
  list (lit in their default state, light >= 8) get the id of the listed lamp with the closest texture colour, by
  default only one of the same mod. Example: Euphoria Patches lists BetterBlockz cyberlights by colour but not the
  18 "secret" ones or the rainbow cycle one; those now cast their twin's colour (rainbow: white, a pack has one
  colour per block). Test: `GTNH_ARCH_LIGHTTEST=1` logs every match (needs a shader pack switched on).

## Rebuilding from this source: check the bridges
This source uses SRG names. A vanilla method that keeps its readable name in the decompile no longer overrides
anything: `ShapeBE.getUpdatePacket` had to become `m_58483_`, otherwise shapes placed in a running world show as stone
(the server never sends their data). After any re-decompile, compare `javap -p` of every class with the released jar.
In a Forge dev run the SRG name is remapped back, so never keep both spellings in one class.
