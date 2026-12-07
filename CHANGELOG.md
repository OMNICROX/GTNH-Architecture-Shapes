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
