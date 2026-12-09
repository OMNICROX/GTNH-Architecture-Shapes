package gtnharch.client;

import com.mojang.blaze3d.platform.NativeImage;
import gtnharch.ArchConfig;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.registries.BuiltInRegistries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * LabPBR emission maps for light blocks whose mod ships none. A shader pack only knows the lights on its own block
 * list; a LabPBR map (<texture>_s.png, alpha = emission) works by texture instead, so a modded lamp glows in its own
 * colour wherever its texture is drawn: the full block, a shape cut from it, a strip on a detail block.
 *
 * This is a hidden resource pack at the bottom of the stack that answers requests for <texture>_s.png (Oculus asks
 * for one per block texture when a shader pack wants PBR textures). A texture gets a map when a light-giving state of
 * a block shows it and no unlit state of the same block does (so a lit lamp's "on" texture counts, its frame shared
 * with the "off" state does not). A map from any other pack wins.
 */
public final class EmissionMaps implements PackResources {
   private static final Logger LOG = LoggerFactory.getLogger("gtnh_arch");
   private static final String SUFFIX = "_s.png";
   private static final String META = "_s.png.mcmeta";
   /** block textures (sprite names, "mod:block/lamp") that get a map; null = not worked out since the last model bake */
   private static volatile Map<ResourceLocation, Integer> lit;
   private static final Map<ResourceLocation, Optional<byte[]>> CACHE = new ConcurrentHashMap<>();
   private static final ThreadLocal<Boolean> BUSY = ThreadLocal.withInitial(() -> false);

   public static final String PACK_ID = "gtnh_arch_emission";

   /** the hidden pack's contents; the loader makes the Pack around it (pack info differs) and puts it at the bottom */
   public static EmissionMaps resources() {
      return new EmissionMaps();
   }

   /** call after every model bake */
   public static void onModelsBaked() {
      lit = null;
      CACHE.clear();
      if (System.getenv("GTNH_ARCH_PBRTEST") != null) {
         Minecraft.getInstance().tell(EmissionMaps::selfTest);
      }
   }

   private static boolean enabled() {
      try {
         return ArchConfig.EMISSION_MAPS.get();
      } catch (RuntimeException e) {
         return false;
      }
   }

   private static boolean skipped(String namespace) {
      try {
         return ArchConfig.EMISSION_SKIP.get().contains(namespace);
      } catch (RuntimeException e) {
         return "minecraft".equals(namespace);
      }
   }

   private static void sprites(BlockModelShaper shaper, BlockState state, RandomSource rand, Set<ResourceLocation> out) {
      try {
         BakedModel model = shaper.getBlockModel(state);
         for (int i = 0; i <= 6; i++) {
            Direction side = i == 6 ? null : Direction.values()[i];
            for (BakedQuad quad : model.getQuads(state, side, rand)) {
               out.add(quad.getSprite().contents().name());
            }
         }
      } catch (Throwable ignored) {
         // a model that needs a world to make its quads: no map for it
      }
   }

   private static Map<ResourceLocation, Integer> lit() {
      Map<ResourceLocation, Integer> known = lit;
      if (known != null) {
         return known;
      }
      synchronized (EmissionMaps.class) {
         if (lit != null) {
            return lit;
         }
         Map<ResourceLocation, Integer> found = new java.util.HashMap<>();
         int blocks = 0;
         try {
            BlockModelShaper shaper = Minecraft.getInstance().getModelManager().getBlockModelShaper();
            RandomSource rand = RandomSource.create(42L);
            for (Map.Entry<net.minecraft.resources.ResourceKey<Block>, Block> entry : BuiltInRegistries.BLOCK.entrySet()) {
               String namespace = entry.getKey().location().getNamespace();
               if (skipped(namespace) || "gtnh_arch".equals(namespace)) {
                  continue;
               }
               List<BlockState> states = entry.getValue().getStateDefinition().getPossibleStates();
               if (states.size() > 4096) {
                  continue;
               }
               List<BlockState> on = new ArrayList<>();
               int light = 0;
               for (BlockState state : states) {
                  if (state.getLightEmission() > 0) {
                     on.add(state);
                     light = Math.max(light, state.getLightEmission());
                  }
               }
               if (on.isEmpty()) {
                  continue;
               }
               Set<ResourceLocation> glowing = new HashSet<>();
               for (BlockState state : on) {
                  sprites(shaper, state, rand, glowing);
               }
               if (on.size() < states.size()) {
                  Set<ResourceLocation> dark = new HashSet<>();
                  for (BlockState state : states) {
                     if (state.getLightEmission() == 0) {
                        sprites(shaper, state, rand, dark);
                     }
                  }
                  glowing.removeAll(dark);
               }
               glowing.removeIf(name -> skipped(name.getNamespace()) || name.getPath().equals("missingno"));
               if (!glowing.isEmpty()) {
                  blocks++;
                  for (ResourceLocation name : glowing) {
                     found.merge(name, light, Math::max);
                  }
               }
            }
         } catch (Throwable t) {
            LOG.warn("Emission maps: could not read the block models", t);
         }
         if (blocks > 0) {
            LOG.info("Emission maps: {} textures of {} light blocks can get a generated LabPBR map", found.size(), blocks);
         }
         lit = found;
         return found;
      }
   }

   /** the texture a "<texture>_s.png[.mcmeta]" request is about, or null if it gets no generated map */
   private static ResourceLocation base(ResourceLocation loc, String suffix) {
      String path = loc.getPath();
      if (!path.startsWith("textures/") || !path.endsWith(suffix) || !enabled()) {
         return null;
      }
      String name = path.substring("textures/".length(), path.length() - suffix.length());
      return lit().containsKey(new ResourceLocation(loc.getNamespace(), name)) ? new ResourceLocation(loc.getNamespace(), "textures/" + name + ".png") : null;
   }

   private boolean elsewhere(ResourceLocation loc) {
      return Minecraft.getInstance().getResourceManager().listPacks().anyMatch(p -> p != this && p.getResource(PackType.CLIENT_RESOURCES, loc) != null);
   }

   private static byte[] generate(ResourceLocation texture, int light) {
      try {
         Optional<Resource> res = Minecraft.getInstance().getResourceManager().getResource(texture);
         if (res.isEmpty()) {
            return null;
         }
         int strength = 200;
         try {
            strength = ArchConfig.EMISSION_STRENGTH.get();
         } catch (RuntimeException ignored) {
         }
         // a dim light (a crystal at light 3) glows less than a lamp at 15
         strength = Math.max(1, Math.round(strength * Math.min(15, light) / 15.0F));
         try (InputStream in = res.get().open(); NativeImage img = NativeImage.read(in)) {
            int w = img.getWidth(), h = img.getHeight();
            boolean bright = false;
            for (int y = 0; y < h && !bright; y++) {
               for (int x = 0; x < w; x++) {
                  int c = img.getPixelRGBA(x, y);
                  if ((c >>> 24) != 0 && Math.max(c & 255, Math.max(c >> 8 & 255, c >> 16 & 255)) >= 70) {
                     bright = true;
                     break;
                  }
               }
            }
            try (NativeImage out = new NativeImage(w, h, false)) {
               for (int y = 0; y < h; y++) {
                  for (int x = 0; x < w; x++) {
                     int c = img.getPixelRGBA(x, y);
                     int value = Math.max(c & 255, Math.max(c >> 8 & 255, c >> 16 & 255));
                     // the dark frame of a bar or panel lamp does not glow; a lamp that is dark all over glows as a whole
                     boolean off = (c >>> 24) == 0 || bright && value < 70;
                     // LabPBR: R smoothness 0, G F0 10, B 0, A emission (255 = none)
                     out.setPixelRGBA(x, y, (off ? 255 : strength) << 24 | 10 << 8);
                  }
               }
               return out.asByteArray();
            }
         }
      } catch (Throwable t) {
         LOG.debug("Emission maps: no map for {}", texture, t);
         return null;
      }
   }

   @Override
   public IoSupplier<InputStream> getResource(PackType type, ResourceLocation loc) {
      if (type != PackType.CLIENT_RESOURCES || BUSY.get()) {
         return null;
      }
      String path = loc.getPath();
      boolean meta = path.endsWith(META);
      if (!meta && !path.endsWith(SUFFIX)) {
         return null;
      }
      BUSY.set(true);
      try {
         Optional<byte[]> bytes = CACHE.get(loc);
         if (bytes == null) {
            byte[] made = null;
            ResourceLocation texture = base(loc, meta ? META : SUFFIX);
            ResourceLocation map = meta ? new ResourceLocation(loc.getNamespace(), path.substring(0, path.length() - ".mcmeta".length())) : loc;
            if (texture != null && !this.elsewhere(map)) {
               if (meta) {
                  // an animated texture: its map has the same frames
                  Optional<Resource> res = Minecraft.getInstance().getResourceManager().getResource(new ResourceLocation(texture.getNamespace(), texture.getPath() + ".mcmeta"));
                  if (res.isPresent()) {
                     try (InputStream in = res.get().open()) {
                        made = in.readAllBytes();
                     }
                  }
               } else {
                  String name = texture.getPath();
                  Integer light = lit().get(new ResourceLocation(texture.getNamespace(), name.substring("textures/".length(), name.length() - ".png".length())));
                  made = generate(texture, light == null ? 15 : light);
               }
            }
            bytes = Optional.ofNullable(made);
            CACHE.put(loc, bytes);
         }
         if (bytes.isEmpty()) {
            return null;
         }
         byte[] data = bytes.get();
         return () -> new ByteArrayInputStream(data);
      } catch (Throwable t) {
         return null;
      } finally {
         BUSY.set(false);
      }
   }

   @Override
   public IoSupplier<InputStream> getRootResource(String... path) {
      return null;
   }

   @Override
   public void listResources(PackType type, String namespace, String path, PackResources.ResourceOutput out) {
      // nothing is listed: the maps must not end up on the block atlas as sprites of their own
   }

   @Override
   public Set<String> getNamespaces(PackType type) {
      Set<String> all = new HashSet<>();
      if (type == PackType.CLIENT_RESOURCES) {
         for (ResourceLocation id : BuiltInRegistries.BLOCK.keySet()) {
            all.add(id.getNamespace());
         }
      }
      return all;
   }

   @Override
   public <T> T getMetadataSection(MetadataSectionSerializer<T> serializer) {
      return null;
   }

   @Override
   public String packId() {
      return "gtnh_arch_emission";
   }

   /** Forge: not listed among the resource packs */
   public boolean isHidden() {
      return true;
   }

   @Override
   public void close() {
   }

   /** GTNH_ARCH_PBRTEST=<dir>: writes every generated map there after a model bake */
   private static void selfTest() {
      try {
         java.nio.file.Path dir = java.nio.file.Path.of(System.getenv("GTNH_ARCH_PBRTEST"));
         java.nio.file.Files.createDirectories(dir);
         int n = 0, animated = 0;
         for (ResourceLocation name : lit().keySet()) {
            ResourceLocation loc = new ResourceLocation(name.getNamespace(), "textures/" + name.getPath() + SUFFIX);
            Optional<Resource> res = Minecraft.getInstance().getResourceManager().getResource(loc);
            if (res.isEmpty()) {
               continue;
            }
            n++;
            if (Minecraft.getInstance().getResourceManager().getResource(new ResourceLocation(loc.getNamespace(), loc.getPath() + ".mcmeta")).isPresent()) {
               animated++;
            }
            try (InputStream in = res.get().open()) {
               java.nio.file.Files.write(dir.resolve(name.getNamespace() + "__" + name.getPath().replace('/', '_') + SUFFIX), in.readAllBytes());
            }
            LOG.info("[pbrtest] {} from {}", loc, res.get().sourcePackId());
         }
         LOG.info("[pbrtest] {} maps served, {} animated", n, animated);
      } catch (Throwable t) {
         LOG.error("[pbrtest] failed", t);
      }
   }
}
