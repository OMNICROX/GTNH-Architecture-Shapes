# RE:Architecture Craft 1.7.0 (Minecraft 26.4)

First version for Minecraft 26.4, on NeoForge and Fabric (needs Java 25). Everything in the 1.20.1 release below
applies, with these differences for now:
- No shader extras yet (generated emission maps, light pieces for shader packs, unlisted lamps): those were written
  for Embeddium + Oculus on 1.20.1.
- No client config file (it only held the shader options).
- With Sodium, no extra mod is needed on either loader.

## Far-distance renderers
- **Distant Horizons:** shapes show their material in LODs (as a full block of that material) instead of grey stone.
- **Voxy:** the same for Voxy's LODs (Voxy is Fabric only). There is no Voxy for 26.4 yet; the support is in place
  and switches on when Voxy is installed, but it has not been tested on 26.4.

## Fabric fixes
- Shapes now sound like their material (walking, placing, mining and breaking) instead of always stone.
- Breaking and mining particles of shapes show their material.

## Performance
- Chunks with many shapes build several times faster: which faces two touching shapes hide from each other is now
  worked out once per pair of shapes and kept, instead of again for every block on every chunk update (about 4x less
  work per shape in our test wall).

## 1.20.1 notes

GTNH ArchitectureCraft Shapes is now **RE:Architecture Craft**: ArchitectureCraft, rebuilt for modern Minecraft.
Same mod, same blocks and items: existing worlds and builds load as before.

## New
- **Fabric.** The mod now runs on Fabric 1.20.1 (needs Fabric API). Shapes, the Sawbench, Face Panels, tools and
  connected glass all work as on Forge. With Sodium, also install **Indium** so shapes are drawn.
- **NeoForge.** The Forge file also runs on NeoForge 1.20.1.

## Fixes
- The game no longer crashes on first start on NeoForge and older Forge 47 versions while making the config file.

## Fabric for now
The shader extras (generated emission maps, light pieces tagged for shader packs, unlisted lamps) and Embeddium's
lighting are Forge-only so far.

# GTNH ArchitectureCraft Shapes 1.6.0

## New
- **Face Panels.** Make them at the Sawbench ("Other" page, 16 per block)
  and use one on a face of a shape to cover that side with the panel's material. Each of the six sides can carry its
  own panel, so six cover a shape completely. Use a different panel on a covered side to swap it; sneak + Chisel
  takes a panel off. Panels turn with the shape and stay on when it is broken and placed again. They go on shapes
  with flat faces (roofs, slopes, slabs, stairs, cornices, plain balustrades...), not on round shapes, window frames,
  detail blocks or carpenter's blocks. A panel made from a light block glows and switches the shape's light on.
- **Outlines and collision follow the real shape.** Every Sawbench shape (spheres, cylinders, pillars, capitals,
  arches, cornices, banisters...) now has a selection outline and collider that match what you see, in 1/16-block
  steps, instead of a few coarse boxes. Slopes and roofs are smooth to walk up.

## Shader packs (Embeddium + Oculus)
- Light pieces of a shape glow under shader packs while the shape's glow is on (Glow Brush); the rest of the shape
  stays unlit, and with glow off the whole shape is an ordinary block to the shader.
- No more flickering or view-dependent light next to shapes that mix light and plain materials.
- The placement preview is see-through under shader packs (it was a solid glowing block).
- Light blocks of other mods that ship no LabPBR emission map get one generated, so packs that read LabPBR light
  their textures in their own colour, on full blocks and on shapes.
- Full-block lamps that a shader pack does not list are passed to it as the closest-coloured listed lamp of the same
  mod, so they cast coloured light too.
- These can be tuned or switched off in `config/gtnh_arch-client.toml`.

## Fixes
- A shape's light goes out when its last light material is removed or swapped.
