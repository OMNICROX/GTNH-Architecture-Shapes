package gtnharch.client;

import gtnharch.ArchConfig;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.registries.BuiltInRegistries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Shader packs give coloured light only to the blocks on their own list; a lamp from a mod that is not on it lights
 * up in the pack's plain default colour. When a pack's list is put in place, every full-block lamp that is missing
 * from it (a full block that gives light as it comes) is added with the id of a listed lamp of the same kind whose
 * texture colour is closest to its own (by default only a lamp of the same mod), so it casts about its own colour. A lamp whose texture runs through many colours comes out
 * near white, since a pack knows one fixed colour per block.
 */
public final class UnlistedLights {
   private static final Logger LOG = LoggerFactory.getLogger("gtnh_arch");

   private UnlistedLights() {
   }

   private record Known(int id, float[] colour, String namespace, String name) {
   }

   public static void fill(Object2IntMap<BlockState> ids) {
      try {
         String mode = ids == null || ids.isEmpty() ? "off" : ArchConfig.MATCH_LIGHTS.get();
         if (!"same_mod".equals(mode) && !"any".equals(mode)) {
            return;
         }
         boolean any = "any".equals(mode);
         Map<Block, Known> known = new HashMap<>();
         for (Object2IntMap.Entry<BlockState> e : ids.object2IntEntrySet()) {
            BlockState state = e.getKey();
            if (state.getLightEmission() >= 8 && !known.containsKey(state.getBlock()) && lamp(state.getBlock(), null)) {
               float[] c = colour(state);
               if (c != null) {
                  known.put(state.getBlock(), new Known(e.getIntValue(), c, BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace(), BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString()));
               }
            }
         }
         boolean test = System.getenv("GTNH_ARCH_LIGHTTEST") != null;
         if (test) {
            LOG.info("[lighttest] mode {}, {} ids, {} listed lamps", mode, ids.size(), known.size());
            for (Block b : BuiltInRegistries.BLOCK) {
               String n = BuiltInRegistries.BLOCK.getKey(b).toString();
               if (n.contains("cyberlight_cycle") || n.equals("betterblockz:cyberlight_secret_blockz_3") || n.equals("betterblockz:cyberlight_blockz_4")) {
                  BlockState d = b.defaultBlockState();
                  LOG.info("[lighttest] {}: states {}, light {}, listed {}, full {}, lamp {}, colour {}", n, b.getStateDefinition().getPossibleStates().size(), d.getLightEmission(),
                     ids.containsKey(d), Block.isShapeFullBlock(d.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)), lamp(b, null), java.util.Arrays.toString(colour(d)));
               }
            }
         }
         if (known.isEmpty()) {
            return;
         }
         List<? extends String> skip = ArchConfig.EMISSION_SKIP.get();
         Map<BlockState, Integer> add = new HashMap<>();
         int blocks = 0;
         for (Map.Entry<ResourceKey<Block>, Block> entry : BuiltInRegistries.BLOCK.entrySet()) {
            String namespace = entry.getKey().location().getNamespace();
            if (skip.contains(namespace) || "gtnh_arch".equals(namespace)) {
               continue;
            }
            List<BlockState> states = entry.getValue().getStateDefinition().getPossibleStates();
            BlockState first = entry.getValue().defaultBlockState();
            if (!lamp(entry.getValue(), ids)) {
               continue;
            }
            float[] c = colour(first);
            if (c == null) {
               continue;
            }
            Known best = null;
            double bestD = Double.MAX_VALUE;
            for (Known k : known.values()) {
               double d = Math.sqrt(sq(c[0] - k.colour[0]) + sq(c[1] - k.colour[1]) + sq(c[2] - k.colour[2]));
               // a light of the same mod is the likelier twin (the listed cyberlights for an unlisted one)
               if (!k.namespace.equals(namespace)) {
                  if (!any) {
                     continue;
                  }
                  d += 0.12;
               }
               if (d < bestD) {
                  bestD = d;
                  best = k;
               }
            }
            if (best != null) {
               blocks++;
               if (System.getenv("GTNH_ARCH_LIGHTTEST") != null) {
                  LOG.info("[lighttest] {} ({},{},{}) -> {} id {}", entry.getKey().location(), c[0], c[1], c[2], best.name, best.id);
               }
               for (BlockState state : states) {
                  if (state.getLightEmission() >= 8) {
                     add.put(state, best.id);
                  }
               }
            }
         }
         for (Map.Entry<BlockState, Integer> e : add.entrySet()) {
            ids.put(e.getKey(), e.getValue().intValue());
         }
         if (blocks > 0) {
            LOG.info("Shader pack lists {} lights; {} lamps it does not list now cast the colour of their closest listed twin", known.size(), blocks);
         }
      } catch (Throwable t) {
         LOG.warn("Unlisted lights: left as they are ({})", t.toString());
      }
   }

   /** a full block that gives light of 8 or more as it comes; with ids: and none of whose states the pack lists */
   private static boolean lamp(Block block, Object2IntMap<BlockState> ids) {
      List<BlockState> states = block.getStateDefinition().getPossibleStates();
      if (states.isEmpty() || states.size() > 256) {
         return false;
      }
      // a lamp is lit as it comes (its default state); a block that only lights up when working is not one
      if (block.defaultBlockState().getLightEmission() < 8) {
         return false;
      }
      if (ids != null) {
         for (BlockState state : states) {
            if (ids.containsKey(state)) {
               return false;
            }
         }
      }
      return Block.isShapeFullBlock(block.defaultBlockState().getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
   }

   private static double sq(double v) {
      return v * v;
   }

   /** the colour of a block's texture, brightness taken out (largest channel = 1): mean of its lit pixels over all frames */
   private static float[] colour(BlockState state) {
      try {
         TextureAtlasSprite sprite = ShapeModels.mat(state).sprite();
         SpriteContents contents = sprite.contents();
         int w = contents.width(), h = contents.height();
         int[] frames = contents.getUniqueFrames().limit(32).toArray();
         if (frames.length == 0) {
            frames = new int[]{0};
         }
         double r = 0.0, g = 0.0, b = 0.0;
         int used = 0;
         for (int frame : frames) {
            double fr = 0.0, fg = 0.0, fb = 0.0;
            int n = 0, all = 0;
            double ar = 0.0, ag = 0.0, ab = 0.0;
            for (int y = 0; y < h; y++) {
               for (int x = 0; x < w; x++) {
                  int c = ShapeModels.PIXEL.get(sprite, frame, x, y);
                  if ((c >>> 24) == 0) {
                     continue;
                  }
                  int pr = c & 255, pg = c >> 8 & 255, pb = c >> 16 & 255;
                  ar += pr; ag += pg; ab += pb;
                  all++;
                  if (Math.max(pr, Math.max(pg, pb)) >= 70) {
                     fr += pr; fg += pg; fb += pb;
                     n++;
                  }
               }
            }
            if (n == 0) {
               fr = ar; fg = ag; fb = ab;
               n = all;
            }
            if (n > 0) {
               r += fr / n; g += fg / n; b += fb / n;
               used++;
            }
         }
         if (used == 0) {
            return null;
         }
         double max = Math.max(r, Math.max(g, b));
         return max <= 0.0 ? null : new float[]{(float)(r / max), (float)(g / max), (float)(b / max)};
      } catch (Throwable t) {
         return null;
      }
   }
}
