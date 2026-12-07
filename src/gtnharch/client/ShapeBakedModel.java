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
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.ChunkRenderTypeSet;
import net.minecraftforge.client.model.IDynamicBakedModel;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;

public class ShapeBakedModel implements IDynamicBakedModel {
   public static final ModelProperty<ShapeBakedModel.RenderKey> KEY = new ModelProperty<>();
   private static final Map<ShapeBakedModel.RenderKey, Map<RenderType, List<BakedQuad>>> QUADS = new ConcurrentHashMap<>();
   private static final Map<BlockState, ShapeBakedModel.MatInfo> MATS = new ConcurrentHashMap<>();
   private final BakedModel fallback;

   public ShapeBakedModel(BakedModel var1) {
      this.fallback = var1;
   }

   public static void clearCaches() {
      QUADS.clear();
      MATS.clear();
   }

   public static ShapeBakedModel.MatInfo mat(BlockState var0) {
      return MATS.computeIfAbsent(var0, var0x -> {
         BakedModel var1 = Minecraft.m_91087_().m_91289_().m_110910_(var0x);
         RandomSource var2 = RandomSource.m_216335_(42L);
         TextureAtlasSprite var3 = null;
         boolean var4 = false;
         List var5 = var1.getQuads(var0x, Direction.NORTH, var2, ModelData.EMPTY, null);
         if (!var5.isEmpty()) {
            var3 = ((BakedQuad)var5.get(0)).m_173410_();
            var4 = ((BakedQuad)var5.get(0)).m_111304_();
         } else {
            for (BakedQuad var7 : var1.getQuads(var0x, null, var2, ModelData.EMPTY, null)) {
               if (var7.m_111306_() == Direction.NORTH) {
                  var3 = var7.m_173410_();
                  var4 = var7.m_111304_();
                  break;
               }
            }
         }

         if (var3 == null) {
            var3 = var1.getParticleIcon(ModelData.EMPTY);
         }

         ChunkRenderTypeSet var11 = var1.getRenderTypes(var0x, var2, ModelData.EMPTY);
         RenderType var12 = RenderType.m_110451_();
         Iterator var8 = var11.iterator();
         if (var8.hasNext()) {
            RenderType var9 = (RenderType)var8.next();
            var12 = var9;
         }

         boolean var13 = var12 == RenderType.m_110466_();
         boolean var14 = var0x.m_60815_() && var12 == RenderType.m_110451_();
         boolean var10 = var0x.m_60791_() > 0;
         return new ShapeBakedModel.MatInfo(var3, var12, ChunkRenderTypeSet.of(var12), var4, var10, var14, var13);
      });
   }

   /** a shape's materials: 0 base, 1 secondary (cladding of old), 2..7 the face panels by the shape's own side, null where there is none */
   static BlockState[] materials(BlockState base, BlockState sec, gtnharch.Panels panels) {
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
   static int matOf(Mesh.Face face, Geometry.Key key, BlockState[] mats, gtnharch.Panels panels) {
      if (panels != null && !panels.isEmpty()) {
         int i = 2 + gtnharch.Panels.sideOf(face, key.side(), key.turn());
         if (mats[i] != null) {
            return i;
         }
      }
      return face.mat;
   }

   static BlockState effectiveSecondary(BlockState var0, BlockState var1) {
      if (var1 == null) {
         return var0;
      } else {
         return mat(var1).translucent() ? var0 : var1;
      }
   }

   static int cats(BlockAndTintGetter var0, BlockPos var1, ShapeData var2) {
      if (!Geometry.usesNeighbours(var2.shape())) {
         return 0;
      } else {
         int[] var3 = new int[6];

         for (int var4 = 0; var4 < 6; var4++) {
            if (var2.connectionEnabled(var4)) {
               Direction var5 = Direction.m_122376_(var4);
               BlockEntity var6 = var0.m_7702_(var1.m_121945_(var5));
               if (var6 instanceof ShapeBE) {
                  ShapeBE var7 = (ShapeBE)var6;
                  ShapeData var8 = var7.data();
                  if (var8.connectionEnabled(var5.m_122424_().m_122411_())) {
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

   @Override
   public ModelData getModelData(BlockAndTintGetter var1, BlockPos var2, BlockState var3, ModelData var4) {
      ShapeData var5 = var4.get(ShapeData.PROP);
      if (var5 == null) {
         if (!(var1.m_7702_(var2) instanceof ShapeBE var7)) {
            return var4;
         }

         var5 = var7.data();
      }

      try {
         Geometry.Key var23 = geomKey(var1, var2, var5);
         Mesh var24 = Geometry.mesh(var23);
         BitSet var8 = new BitSet();
         List[] var9 = new List[6];
         boolean[] var10 = new boolean[6];
         boolean[] var11 = new boolean[6];
         Block[] var12 = new Block[6];
         BlockState[] var13 = materials(var5.base(), var5.sec(), var5.panels());

         for (int var14 = 0; var14 < var24.faces.size(); var14++) {
            Mesh.Face var15 = var24.faces.get(var14);
            int var16 = var15.boundary;
            if (var16 >= 0) {
               if (!var11[var16]) {
                  var11[var16] = true;
                  Direction var17 = Direction.m_122376_(var16);
                  BlockPos var18 = var2.m_121945_(var17);
                  BlockState var19 = var1.m_8055_(var18);
                  if (var19.m_60804_(var1, var18)) {
                     var10[var16] = true;
                  } else if (!var19.m_60713_(GtnhArch.SHAPE.get()) && Block.m_49916_(var19.m_60808_(var1, var18))) {
                     var12[var16] = var19.m_60734_();
                  } else if (var19.m_60713_(GtnhArch.SHAPE.get()) && var1.m_7702_(var18) instanceof ShapeBE var20) {
                     var9[var16] = coverPolys(var1, var18, var20.data(), var17.m_122424_().m_122411_());
                  }
               }

               Block var28 = var13[matOf(var15, var23, var13, var5.panels())].m_60734_();
               if (var10[var16] || var12[var16] == var28 || var9[var16] != null && covered(var15, var16, var9[var16], var28)) {
                  var8.set(var14);
               }
            }
         }

         StringBuilder var25 = new StringBuilder();
         String[] var26 = new String[8];
         boolean anyCtm = false;
         for (int ci = 0; ci < 8; ci++) {
            var26[ci] = var13[ci] == null ? null : Ctm.set(var13[ci].m_60734_());
            anyCtm |= var26[ci] != null;
         }
         if (anyCtm) {
            for (int var27 = 0; var27 < var24.faces.size(); var27++) {
               if (!var8.get(var27)) {
                  Mesh.Face var29 = var24.faces.get(var27);
                  int fm = matOf(var29, var23, var13, var5.panels());
                  if (var26[fm] != null) {
                     Direction var30 = Direction.m_122376_((var29.geo != null ? var29.geo : var29.normal).facing());
                     Block var31 = var13[fm].m_60734_();
                     int var32 = Ctm.tile(var2, var30, var3x -> Ctm.shows(var1, var3x, var30, var31));
                     var25.append(var27).append(':').append(var32).append(',');
                  }
               }
            }
         }

         return var4.derive().with(KEY, new ShapeBakedModel.RenderKey(var23, var5.base(), var5.sec(), var8, var25.toString(), var5.panels())).build();
      } catch (RuntimeException var22) {
         return var4;
      }
   }

   private static List<Object[]> coverPolys(BlockAndTintGetter var0, BlockPos var1, ShapeData var2, int var3) {
      Geometry.Key ck = geomKey(var0, var1, var2);
      Mesh var4 = Geometry.mesh(ck);
      BlockState[] var5 = materials(var2.base(), var2.sec(), var2.panels());
      ArrayList var6 = new ArrayList();

      for (Mesh.Face var8 : var4.faces) {
         if (var8.boundary == var3) {
            double[][] var9 = new double[var8.count()][];

            for (int var10 = 0; var10 < var8.count(); var10++) {
               var9[var10] = Mesh.planeUV(var8, var10, var3);
            }

            BlockState cm = var5[matOf(var8, ck, var5, var2.panels())];
            var6.add(new Object[]{var9, cm.m_60734_(), mat(cm).opaque()});
         }
      }

      return var6;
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
         double var14 = Math.hypot(var11[0] - var10[0], var11[1] - var10[1]);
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

   @Override
   public List<BakedQuad> getQuads(BlockState var1, Direction var2, RandomSource var3, ModelData var4, RenderType var5) {
      if (var2 != null) {
         return List.of();
      } else {
         ShapeBakedModel.RenderKey var6 = var4.get(KEY);
         if (var6 == null) {
            return List.of();
         } else {
            if (QUADS.size() > 40000) {
               QUADS.clear();
            }

            Map var7 = QUADS.computeIfAbsent(var6, ShapeBakedModel::bake);
            if (var5 != null) {
               List var11 = (List)var7.get(var5);
               return var11 == null ? List.of() : var11;
            } else {
               ArrayList var8 = new ArrayList();

               for (List var10 : (Iterable<List>) (Iterable) var7.values()) {
                  var8.addAll(var10);
               }

               return var8;
            }
         }
      }
   }

   public static List<BakedQuad> quadsFor(ShapeBakedModel.RenderKey var0, RenderType var1) {
      if (QUADS.size() > 40000) {
         QUADS.clear();
      }

      List var2 = QUADS.computeIfAbsent(var0, ShapeBakedModel::bake).get(var1);
      return var2 == null ? List.of() : var2;
   }

   private static Map<RenderType, List<BakedQuad>> bake(ShapeBakedModel.RenderKey var0) {
      Mesh var1 = Geometry.mesh(var0.geom());
      BlockState[] var2 = materials(var0.base(), var0.sec(), var0.panels());
      ShapeBakedModel.MatInfo[] var3 = new ShapeBakedModel.MatInfo[8];
      for (int mi = 0; mi < 8; mi++) {
         var3[mi] = var2[mi] == null ? null : mat(var2[mi]);
      }
      HashMap<RenderType, List<BakedQuad>> var4 = new HashMap<>();
      HashMap var5 = new HashMap();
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
         var14[mi] = var2[mi] == null ? null : Ctm.set(var2[mi].m_60734_());
      }

      for (int var15 = 0; var15 < var1.faces.size(); var15++) {
         if (!var0.culled().get(var15)) {
            Mesh.Face var16 = var1.faces.get(var15);
            int fm = matOf(var16, var0.geom(), var2, var0.panels());
            ShapeBakedModel.MatInfo var17 = var3[fm];
            Integer var18 = (Integer)var5.get(var15);
            if (var18 != null && var14[fm] != null) {
               var17 = new ShapeBakedModel.MatInfo(
                  Ctm.sprite(var14[fm], var18), var17.type(), var17.types(), var17.tinted(), var17.emissive(), var17.opaque(), var17.translucent()
               );
            }

            int var11 = var16.count();
            List<BakedQuad> var12 = var4.computeIfAbsent(var17.type(), var0x -> new ArrayList<BakedQuad>());
            if (var11 != 3 && var11 != 4) {
               for (int var13 = 1; var13 + 1 < var11; var13++) {
                  var12.add(quad(var16, new int[]{0, var13, var13 + 1, var13 + 1}, var17, fm));
               }
            } else {
               var12.add(quad(var16, new int[]{0, 1, 2, var11 == 4 ? 3 : 2}, var17, fm));
            }
         }
      }

      return var4;
   }

   static BakedQuad quad(Mesh.Face var0, int[] var1, ShapeBakedModel.MatInfo var2, int var3) {
      int[] var4 = new int[32];
      TextureAtlasSprite var5 = var2.sprite();

      for (int var6 = 0; var6 < 4; var6++) {
         int var7 = var1[var6];
         int var8 = var6 * 8;
         double var9 = var0.nrm[var7 * 3];
         double var11 = var0.nrm[var7 * 3 + 1];
         double var13 = var0.nrm[var7 * 3 + 2];
         double var15 = Math.sqrt(var9 * var9 + var11 * var11 + var13 * var13);
         if (var15 > 1.0E-9) {
            var9 /= var15;
            var11 /= var15;
            var13 /= var15;
         }

         short var17 = 255;
         var4[var8] = Float.floatToRawIntBits((float)var0.pos[var7 * 3]);
         var4[var8 + 1] = Float.floatToRawIntBits((float)var0.pos[var7 * 3 + 1]);
         var4[var8 + 2] = Float.floatToRawIntBits((float)var0.pos[var7 * 3 + 2]);
         var4[var8 + 3] = 0xFF000000 | var17 << 16 | var17 << 8 | var17;
         var4[var8 + 4] = Float.floatToRawIntBits(var5.m_118367_(var0.uv[var7 * 2] * 16.0));
         var4[var8 + 5] = Float.floatToRawIntBits(var5.m_118393_(var0.uv[var7 * 2 + 1] * 16.0));
         var4[var8 + 6] = var2.emissive() ? 15728880 : 0;
         var4[var8 + 7] = (int)Math.round(var9 * 127.0) & 0xFF | ((int)Math.round(var11 * 127.0) & 0xFF) << 8 | ((int)Math.round(var13 * 127.0) & 0xFF) << 16;
      }

      V3 var18 = var0.geo != null ? var0.geo : var0.normal;
      Direction var19 = Direction.m_122376_(var18.facing());
      boolean var20 = Math.max(Math.abs(var18.x), Math.max(Math.abs(var18.y), Math.abs(var18.z))) > 0.999;
      return new BakedQuad(var4, var2.tinted() ? var3 : -1, var19, var5, !var2.emissive(), !var2.emissive() && var20);
   }

   @Override
   public ChunkRenderTypeSet getRenderTypes(BlockState var1, RandomSource var2, ModelData var3) {
      ShapeBakedModel.RenderKey var4 = var3.get(KEY);
      if (var4 == null) {
         return ChunkRenderTypeSet.of(RenderType.m_110451_());
      } else {
         ShapeBakedModel.MatInfo var5 = mat(var4.base());
         ShapeBakedModel.MatInfo var6 = mat(effectiveSecondary(var4.base(), var4.sec()));
         ChunkRenderTypeSet set = var5.type() == var6.type() ? var5.types() : ChunkRenderTypeSet.union(var5.types(), var6.types());
         if (var4.panels() != null && !var4.panels().isEmpty()) {
            for (int pi = 0; pi < 6; pi++) {
               if (var4.panels().get(pi) != null) {
                  set = ChunkRenderTypeSet.union(set, mat(var4.panels().get(pi)).types());
               }
            }
         }
         return set;
      }
   }

   @Override
   public boolean m_7541_() {
      return true;
   }

   @Override
   public boolean m_7539_() {
      return false;
   }

   @Override
   public boolean m_7547_() {
      return true;
   }

   @Override
   public boolean m_7521_() {
      return false;
   }

   @Override
   public TextureAtlasSprite m_6160_() {
      return this.fallback.m_6160_();
   }

   @Override
   public TextureAtlasSprite getParticleIcon(ModelData var1) {
      ShapeBakedModel.RenderKey var2 = var1.get(KEY);
      if (var2 != null) {
         return mat(var2.base()).sprite();
      } else {
         ShapeData var3 = var1.get(ShapeData.PROP);
         return var3 != null ? mat(var3.base()).sprite() : this.fallback.m_6160_();
      }
   }

   @Override
   public ItemOverrides m_7343_() {
      return ItemOverrides.f_111734_;
   }

   @Override
   public ItemTransforms m_7442_() {
      return this.fallback.m_7442_();
   }

   static V3 unused() {
      return V3.ZERO;
   }

   public static record MatInfo(
      TextureAtlasSprite sprite, RenderType type, ChunkRenderTypeSet types, boolean tinted, boolean emissive, boolean opaque, boolean translucent
   ) {
   }

   public static record RenderKey(Geometry.Key geom, BlockState base, BlockState sec, BitSet culled, String ctm, gtnharch.Panels panels) {
   }
}
