package gtnharch.client;

import gtnharch.GtnhArch;
import gtnharch.ShapeBE;
import gtnharch.ShapeData;
import gtnharch.geom.Geometry;
import gtnharch.geom.Mesh;
import gtnharch.geom.RoofGen;
import gtnharch.geom.V3;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The loader-free part of a shape's block model: the per-position render key (neighbour culling, connected textures),
 * the material lookups and the baked quads per render type. Each loader wraps it in its own model class.
 */
public final class ShapeModels {
   private static final Map<RenderKey, Baked> QUADS = new ConcurrentHashMap<>();
   private static final Map<BlockState, MatInfo> MATS = new ConcurrentHashMap<>();

   /**
    * Makes a quad. Vanilla's quads have no per-quad ambient-occlusion flag or vertex normals; NeoForge's do, so it
    * swaps in its own factory. Elsewhere the {@link Baked#flat} set says which quads skip ambient occlusion.
    */
   public static volatile QuadFactory QUAD = (pos, uv, side, info, normals, ao) -> new BakedQuad(pos[0], pos[1], pos[2], pos[3], uv[0], uv[1], uv[2], uv[3], side, info);

   @FunctionalInterface
   public interface QuadFactory {
      /** normals: one packed (x, y, z bytes) normal per vertex */
      BakedQuad make(Vector3fc[] pos, long[] uv, Direction side, BakedQuad.MaterialInfo info, int[] normals, boolean ao);
   }

   private ShapeModels() {
   }

   public static void clearCaches() {
      QUADS.clear();
      MATS.clear();
      COVERS.clear();
      SIDES.clear();
   }

   public static MatInfo mat(BlockState var0) {
      return MATS.computeIfAbsent(var0, var0x -> {
         BlockStateModel var1 = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(var0x);
         List<BlockStateModelPart> parts = new ArrayList<>();
         var1.collectParts(RandomSource.create(42L), parts);
         BakedQuad.MaterialInfo info = null;
         for (BlockStateModelPart part : parts) {
            List<BakedQuad> q = part.getQuads(Direction.NORTH);
            if (!q.isEmpty()) {
               info = q.get(0).materialInfo();
               break;
            }
         }
         if (info == null) {
            for (BlockStateModelPart part : parts) {
               for (BakedQuad q : part.getQuads(null)) {
                  if (q.direction() == Direction.NORTH) {
                     info = q.materialInfo();
                     break;
                  }
               }
               if (info != null) {
                  break;
               }
            }
         }
         if (info == null) {
            net.minecraft.client.resources.model.sprite.Material.Baked particle = var1.particleMaterial();
            info = BakedQuad.MaterialInfo.of(particle, particle.sprite().transparency(), -1, null, 0);
         }

         ChunkSectionLayer layer = info.layer();
         boolean translucent = layer == ChunkSectionLayer.TRANSLUCENT;
         boolean opaque = var0x.canOcclude() && layer == ChunkSectionLayer.SOLID;
         boolean emissive = var0x.getLightEmission() > 0;
         return new MatInfo(info.sprite(), info, info.isTinted(), emissive, opaque, translucent);
      });
   }

   /** a shape's materials: 0 base, 1 secondary (cladding of old), 2..7 the face panels by the shape's own side, null where there is none */
   public static BlockState[] materials(BlockState base, BlockState sec, gtnharch.Panels panels) {
      BlockState[] m = new BlockState[8];
      m[0] = base;
      m[1] = effectiveSecondary(base, sec);
      if (panels != null) {
         for (int i = 0; i < 6; i++) {
            m[2 + i] = panels.get(i);
         }
      }
      return m;
   }

   /** which of {@link #materials} a face shows */
   public static int matOf(Mesh.Face face, Geometry.Key key, BlockState[] mats, gtnharch.Panels panels) {
      if (panels != null && !panels.isEmpty()) {
         int i = 2 + gtnharch.Panels.sideOf(face, key.side(), key.turn());
         if (mats[i] != null) {
            return i;
         }
      }
      return face.mat;
   }

   public static BlockState effectiveSecondary(BlockState var0, BlockState var1) {
      if (var1 == null) {
         return var0;
      } else {
         return mat(var1).translucent() ? var0 : var1;
      }
   }

   public static int cats(BlockAndTintGetter var0, BlockPos var1, ShapeData var2) {
      if (!Geometry.usesNeighbours(var2.shape())) {
         return 0;
      } else {
         int[] var3 = new int[6];

         for (int var4 = 0; var4 < 6; var4++) {
            if (var2.connectionEnabled(var4)) {
               Direction var5 = Direction.from3DDataValue(var4);
               BlockEntity var6 = var0.getBlockEntity(var1.relative(var5));
               if (var6 instanceof ShapeBE) {
                  ShapeBE var7 = (ShapeBE)var6;
                  ShapeData var8 = var7.data();
                  if (var8.connectionEnabled(var5.getOpposite().get3DDataValue())) {
                     var3[var4] = RoofGen.category(var8.shape());
                  }
               }
            }
         }

         return Geometry.packCats(var3);
      }
   }

   public static Geometry.Key geomKey(BlockAndTintGetter var0, BlockPos var1, ShapeData var2) {
      return new Geometry.Key(var2.shape(), var2.side(), var2.turn(), var2.offX(), cats(var0, var1, var2), var2.extra());
   }

   /** the render key of the shape at a position, or null when there is no shape data */
   public static RenderKey key(BlockAndTintGetter var1, BlockPos var2, ShapeData var5) {
      if (var5 == null) {
         if (!(var1.getBlockEntity(var2) instanceof ShapeBE var7)) {
            return null;
         }

         var5 = var7.data();
      }

      try {
         Geometry.Key var23 = geomKey(var1, var2, var5);
         Mesh var24 = Geometry.mesh(var23);
         BitSet var8 = new BitSet();
         CoverKey[] var9 = new CoverKey[6];
         boolean[] var10 = new boolean[6];
         boolean[] var11 = new boolean[6];
         Block[] var12 = new Block[6];
         BitSet[] sides = new BitSet[6];
         BlockState[] var13 = materials(var5.base(), var5.sec(), var5.panels());

         for (int var14 = 0; var14 < var24.faces.size(); var14++) {
            Mesh.Face var15 = var24.faces.get(var14);
            int var16 = var15.boundary;
            if (var16 >= 0) {
               if (!var11[var16]) {
                  var11[var16] = true;
                  Direction var17 = Direction.from3DDataValue(var16);
                  BlockPos var18 = var2.relative(var17);
                  BlockState var19 = var1.getBlockState(var18);
                  if (var19.isSolidRender()) {
                     var10[var16] = true;
                  } else if (!var19.is(GtnhArch.SHAPE.get()) && Block.isShapeFullBlock(var19.getShape(var1, var18))) {
                     var12[var16] = var19.getBlock();
                  } else if (var19.is(GtnhArch.SHAPE.get()) && var1.getBlockEntity(var18) instanceof ShapeBE var20) {
                     var9[var16] = coverKey(var1, var18, var20.data(), var17.getOpposite().get3DDataValue());
                  }
               }

               if (var10[var16]) {
                  var8.set(var14);
               } else if (var9[var16] != null) {
                  BitSet sc = sides[var16];
                  if (sc == null) {
                     sc = sides[var16] = sideCovered(var23, var24, var16, var9[var16], var5);
                  }
                  if (sc.get(var14)) {
                     var8.set(var14);
                  }
               } else if (var12[var16] != null && var12[var16] == var13[matOf(var15, var23, var13, var5.panels())].getBlock()) {
                  var8.set(var14);
               }
            }
         }

         StringBuilder var25 = new StringBuilder();
         String[] var26 = new String[8];
         boolean anyCtm = false;
         for (int ci = 0; ci < 8; ci++) {
            var26[ci] = var13[ci] == null ? null : Ctm.set(var13[ci].getBlock());
            anyCtm |= var26[ci] != null;
         }
         if (anyCtm) {
            for (int var27 = 0; var27 < var24.faces.size(); var27++) {
               if (!var8.get(var27)) {
                  Mesh.Face var29 = var24.faces.get(var27);
                  int fm = matOf(var29, var23, var13, var5.panels());
                  if (var26[fm] != null) {
                     Direction var30 = Direction.from3DDataValue((var29.geo != null ? var29.geo : var29.normal).facing());
                     Block var31 = var13[fm].getBlock();
                     int var32 = Ctm.tile(var2, var30, var3x -> Ctm.shows(var1, var3x, var30, var31));
                     var25.append(var27).append(':').append(var32).append(',');
                  }
               }
            }
         }

         return new RenderKey(var23, var5.base(), var5.sec(), var8, var25.toString(), var5.panels());
      } catch (RuntimeException var22) {
         return null;
      }
   }

   /** a neighbour's polygons on one side depend only on its geometry and materials, so they are worked out once */
   private static final Map<CoverKey, List<Object[]>> COVERS = new ConcurrentHashMap<>();
   /** which faces of a shape a neighbour shape hides on one side: worked out once per pair of shapes and side */
   private static final Map<SideKey, BitSet> SIDES = new ConcurrentHashMap<>();

   record CoverKey(Geometry.Key geom, int side, BlockState base, BlockState sec, gtnharch.Panels panels) {
   }

   record SideKey(Geometry.Key geom, int side, CoverKey cover, BlockState base, BlockState sec, gtnharch.Panels panels) {
   }

   private static CoverKey coverKey(BlockAndTintGetter var0, BlockPos var1, ShapeData var2, int var3) {
      return new CoverKey(geomKey(var0, var1, var2), var3, var2.base(), var2.sec(), var2.panels());
   }

   private static List<Object[]> coverPolys(CoverKey key) {
      Geometry.Key ck = key.geom();
      int var3 = key.side();
      Mesh var4 = Geometry.mesh(ck);
      BlockState[] var5 = materials(key.base(), key.sec(), key.panels());
      ArrayList<Object[]> var6 = new ArrayList<>();

      for (Mesh.Face var8 : var4.faces) {
         if (var8.boundary == var3) {
            double[][] var9 = new double[var8.count()][];

            for (int var10 = 0; var10 < var8.count(); var10++) {
               var9[var10] = Mesh.planeUV(var8, var10, var3);
            }

            BlockState cm = var5[matOf(var8, ck, var5, key.panels())];
            var6.add(new Object[]{var9, cm.getBlock(), mat(cm).opaque()});
         }
      }

      return var6;
   }

   private static BitSet sideCovered(Geometry.Key self, Mesh mesh, int side, CoverKey cover, ShapeData d) {
      if (SIDES.size() > 60000) {
         SIDES.clear();
      }
      if (COVERS.size() > 20000) {
         COVERS.clear();
      }
      return SIDES.computeIfAbsent(new SideKey(self, side, cover, d.base(), d.sec(), d.panels()), k -> {
         List<Object[]> polys = COVERS.computeIfAbsent(cover, ShapeModels::coverPolys);
         BlockState[] mats = materials(d.base(), d.sec(), d.panels());
         BitSet out = new BitSet();
         for (int i = 0; i < mesh.faces.size(); i++) {
            Mesh.Face face = mesh.faces.get(i);
            if (face.boundary == side && covered(face, side, polys, mats[matOf(face, self, mats, d.panels())].getBlock())) {
               out.set(i);
            }
         }
         return out;
      });
   }

   private static boolean covered(Mesh.Face var0, int var1, List<Object[]> var2, Block var3) {
      ArrayList var4 = new ArrayList();

      for (Object[] var6 : var2) {
         if ((Boolean)var6[2] || var6[1] == var3) {
            var4.add((double[][])var6[0]);
         }
      }

      if (var4.isEmpty()) {
         return false;
      } else {
         int var17 = var0.count();
         double[][] var18 = new double[var17][];
         double var7 = 0.0;
         double var9 = 0.0;

         for (int var11 = 0; var11 < var17; var11++) {
            var18[var11] = Mesh.planeUV(var0, var11, var1);
            var7 += var18[var11][0];
            var9 += var18[var11][1];
         }

         if (!inAny(var7 / (double)var17, var9 / (double)var17, var4)) {
            return false;
         } else {
            for (int var19 = 0; var19 < 12; var19++) {
               for (int var12 = 0; var12 < 12; var12++) {
                  double var13 = ((double)var19 + 0.5) / 12.0;
                  double var15 = ((double)var12 + 0.5) / 12.0;
                  if (inside(var13, var15, var18, 0.0) && !inAny(var13, var15, var4)) {
                     return false;
                  }
               }
            }

            return true;
         }
      }
   }

   private static boolean inAny(double var0, double var2, List<double[][]> var4) {
      for (double[][] var6 : var4) {
         if (inside(var0, var2, var6, 1.0E-7)) {
            return true;
         }
      }

      return false;
   }

   private static boolean inside(double var0, double var2, double[][] var4, double var5) {
      int var7 = var4.length;
      int var8 = 0;

      for (int var9 = 0; var9 < var7; var9++) {
         double[] var10 = var4[var9];
         double[] var11 = var4[(var9 + 1) % var7];
         double var12 = (var11[0] - var10[0]) * (var2 - var10[1]) - (var11[1] - var10[1]) * (var0 - var10[0]);
         double var14 = Math.sqrt((var11[0] - var10[0]) * (var11[0] - var10[0]) + (var11[1] - var10[1]) * (var11[1] - var10[1]));
         if (!(var14 < 1.0E-12)) {
            var12 /= var14;
            if (!(Math.abs(var12) <= var5)) {
               int var16 = var12 > 0.0 ? 1 : -1;
               if (var8 == 0) {
                  var8 = var16;
               } else if (var16 != var8) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   /** every quad of the key */
   public static Baked quads(RenderKey var0) {
      if (QUADS.size() > 40000) {
         QUADS.clear();
      }

      return QUADS.computeIfAbsent(var0, ShapeModels::bake);
   }

   private static Baked bake(RenderKey var0) {
      Mesh var1 = Geometry.mesh(var0.geom());
      BlockState[] var2 = materials(var0.base(), var0.sec(), var0.panels());
      MatInfo[] var3 = new MatInfo[8];
      for (int mi = 0; mi < 8; mi++) {
         var3[mi] = var2[mi] == null ? null : mat(var2[mi]);
      }
      List<BakedQuad> out = new ArrayList<>();
      BitSet flat = new BitSet();
      HashMap<Integer, Integer> var5 = new HashMap<>();
      if (!var0.ctm().isEmpty()) {
         for (String var9 : var0.ctm().split(",")) {
            if (!var9.isEmpty()) {
               String[] var10 = var9.split(":");
               var5.put(Integer.parseInt(var10[0]), Integer.parseInt(var10[1]));
            }
         }
      }

      String[] var14 = new String[8];
      for (int mi = 0; mi < 8; mi++) {
         var14[mi] = var2[mi] == null ? null : Ctm.set(var2[mi].getBlock());
      }

      for (int var15 = 0; var15 < var1.faces.size(); var15++) {
         if (!var0.culled().get(var15)) {
            Mesh.Face var16 = var1.faces.get(var15);
            int fm = matOf(var16, var0.geom(), var2, var0.panels());
            MatInfo var17 = var3[fm];
            Integer var18 = var5.get(var15);
            if (var18 != null && var14[fm] != null) {
               var17 = var17.withSprite(Ctm.sprite(var14[fm], var18));
            }

            int var11 = var16.count();
            if (var11 != 3 && var11 != 4) {
               for (int var13 = 1; var13 + 1 < var11; var13++) {
                  add(out, flat, var16, new int[]{0, var13, var13 + 1, var13 + 1}, var17, fm);
               }
            } else {
               add(out, flat, var16, new int[]{0, 1, 2, var11 == 4 ? 3 : 2}, var17, fm);
            }
         }
      }

      int flags = 0;
      for (BakedQuad q : out) {
         flags |= q.materialInfo().flags();
      }
      return new Baked(List.copyOf(out), flat, flags);
   }

   private static void add(List<BakedQuad> out, BitSet flat, Mesh.Face face, int[] idx, MatInfo mat, int tint) {
      if (!aoFor(face, mat)) {
         flat.set(out.size());
      }
      out.add(quad(face, idx, mat, tint));
   }

   /** sloped faces and glowing materials skip ambient occlusion */
   static boolean aoFor(Mesh.Face face, MatInfo mat) {
      V3 n = face.geo != null ? face.geo : face.normal;
      boolean axis = Math.max(Math.abs(n.x), Math.max(Math.abs(n.y), Math.abs(n.z))) > 0.999;
      return !mat.emissive() && axis;
   }

   public static BakedQuad quad(Mesh.Face var0, int[] var1, MatInfo var2, int var3) {
      TextureAtlasSprite var5 = var2.sprite();
      Vector3fc[] pos = new Vector3fc[4];
      long[] uv = new long[4];
      int[] normals = new int[4];

      for (int var6 = 0; var6 < 4; var6++) {
         int var7 = var1[var6];
         double var9 = var0.nrm[var7 * 3];
         double var11 = var0.nrm[var7 * 3 + 1];
         double var13 = var0.nrm[var7 * 3 + 2];
         double var15 = Math.sqrt(var9 * var9 + var11 * var11 + var13 * var13);
         if (var15 > 1.0E-9) {
            var9 /= var15;
            var11 /= var15;
            var13 /= var15;
         }

         pos[var6] = new Vector3f((float)var0.pos[var7 * 3], (float)var0.pos[var7 * 3 + 1], (float)var0.pos[var7 * 3 + 2]);
         uv[var6] = net.minecraft.client.model.geom.builders.UVPair.pack(var5.getU((float)var0.uv[var7 * 2]), var5.getV((float)var0.uv[var7 * 2 + 1]));
         normals[var6] = (int)Math.round(var9 * 127.0) & 0xFF | ((int)Math.round(var11 * 127.0) & 0xFF) << 8 | ((int)Math.round(var13 * 127.0) & 0xFF) << 16;
      }

      V3 var18 = var0.geo != null ? var0.geo : var0.normal;
      Direction var19 = Direction.from3DDataValue(var18.facing());
      BakedQuad.MaterialInfo src = var2.info();
      BakedQuad.MaterialInfo info = new BakedQuad.MaterialInfo(
         var5,
         src.layer(),
         src.itemRenderType(),
         src.itemGlintRenderType(),
         src.itemGlintSpecialRenderType(),
         var2.tinted() ? var3 : -1,
         var2.emissive() ? Direction.UP : null,
         var2.emissive() ? 15 : 0
      );
      return QUAD.make(pos, uv, var19, info, normals, aoFor(var0, var2));
   }

   /** colour of a shape's tinted faces: the tint of the material the face shows (tint index = material slot) */
   public static int blockColor(BlockState var0x, BlockAndTintGetter var1, BlockPos var2, int var3) {
      if (var1 != null && var2 != null && var3 >= 0) {
         if (var1.getBlockEntity(var2) instanceof ShapeBE var4) {
            ShapeData var7 = var4.data();
            BlockState var6 = var3 == 1 ? effectiveSecondary(var7.base(), var7.sec()) : var7.base();
            if (var3 >= 2 && var3 < 8 && var7.panels().get(var3 - 2) != null) {
               var6 = var7.panels().get(var3 - 2);
            }
            net.minecraft.client.color.block.BlockTintSource src = Minecraft.getInstance().getBlockColors().getTintSource(var6, 0);
            return src == null ? -1 : src.colorInWorld(var6, var1, var2);
         }
      }
      return -1;
   }

   /** material flags (translucent, animated) of the shape at a position, from its materials alone (no render key) */
   public static int flagsAt(BlockAndTintGetter level, BlockPos pos) {
      if (!(level.getBlockEntity(pos) instanceof ShapeBE be) || be.data() == null || be.data().base() == null) {
         return -1;
      }
      ShapeData d = be.data();
      int flags = 0;
      for (BlockState m : materials(d.base(), d.sec(), d.panels())) {
         if (m != null) {
            flags |= mat(m).info().flags();
         }
      }
      return flags;
   }

   /** the shape block's tints: tint index n is material slot n */
   public static List<net.minecraft.client.color.block.BlockTintSource> tintSources() {
      List<net.minecraft.client.color.block.BlockTintSource> out = new ArrayList<>();
      for (int i = 0; i < 8; i++) {
         final int slot = i;
         out.add(new net.minecraft.client.color.block.BlockTintSource() {
            @Override
            public int color(BlockState state) {
               return -1;
            }

            @Override
            public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
               return blockColor(state, level, pos, slot);
            }
         });
      }
      return out;
   }

   static V3 unused() {
      return V3.ZERO;
   }

   public static record MatInfo(TextureAtlasSprite sprite, BakedQuad.MaterialInfo info, boolean tinted, boolean emissive, boolean opaque, boolean translucent) {
      MatInfo withSprite(TextureAtlasSprite s) {
         return new MatInfo(s, this.info, this.tinted, this.emissive, this.opaque, this.translucent);
      }
   }

   /** a shape's quads; the indices in flat are drawn without ambient occlusion */
   public static record Baked(List<BakedQuad> quads, BitSet flat, int flags) {
      public static final Baked EMPTY = new Baked(List.of(), new BitSet(), 0);
   }

   public static record RenderKey(Geometry.Key geom, BlockState base, BlockState sec, BitSet culled, String ctm, gtnharch.Panels panels) {
   }
}
