package gtnharch.client;

import gtnharch.geom.ObjModel;
import gtnharch.geom.T3;
import gtnharch.geom.V3;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/** The sawbench's block model, built from its OBJ mesh: one per facing (turn 0..3). */
public class SawbenchModel implements BlockStateModel, BlockStateModelPart {
   volatile List<BakedQuad> quads;
   final int turn;

   public SawbenchModel(int turn) {
      this.turn = turn;
   }

   static TextureAtlasSprite sprite(String name) {
      return Minecraft.getInstance()
         .getAtlasManager()
         .getAtlasOrThrow(net.minecraft.data.AtlasIds.BLOCKS)
         .getSprite(Identifier.fromNamespaceAndPath("gtnh_arch", "block/" + name));
   }

   static BakedQuad.MaterialInfo info(TextureAtlasSprite sprite) {
      return BakedQuad.MaterialInfo.of(new Material.Baked(sprite, false), sprite.transparency(), -1, true, 0);
   }

   public synchronized List<BakedQuad> quads() {
      if (this.quads != null) {
         return this.quads;
      }
      List<BakedQuad> out = new ArrayList<>();
      BakedQuad.MaterialInfo metal = info(sprite("sawbench_metal"));
      BakedQuad.MaterialInfo wood = info(sprite("sawbench_wood"));
      T3 t = T3.of(0, this.turn, 0.0);
      ObjModel obj = ObjModel.get("sawbench");
      if (obj.faces != null) {
         for (ObjModel.FaceData face : obj.faces) {
            BakedQuad.MaterialInfo mat = face.texture == 1 ? metal : wood;
            TextureAtlasSprite sp = mat.sprite();
            for (int[] tri : face.triangles) {
               Vector3fc[] pos = new Vector3fc[4];
               long[] uv = new long[4];
               int[] normals = new int[4];
               V3 first = null;
               for (int k = 0; k < 4; k++) {
                  double[] v = face.vertices[tri[Math.min(k, 2)]];
                  V3 p = t.p(v[0], v[1], v[2]);
                  V3 n = t.v(v[3], v[4], v[5]);
                  if (first == null) {
                     first = n;
                  }
                  pos[k] = new Vector3f((float)p.x, (float)p.y, (float)p.z);
                  uv[k] = UVPair.pack(sp.getU((float)v[6]), sp.getV((float)v[7]));
                  normals[k] = (int)Math.round(n.x * 127.0) & 0xFF | ((int)Math.round(n.y * 127.0) & 0xFF) << 8 | ((int)Math.round(n.z * 127.0) & 0xFF) << 16;
               }
               out.add(ShapeModels.QUAD.make(pos, uv, Direction.from3DDataValue(first.facing()), mat, normals, true));
            }
         }
      }
      this.quads = List.copyOf(out);
      return this.quads;
   }

   @Override
   public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
      output.add(this);
   }

   @Override
   public List<BakedQuad> getQuads(@Nullable Direction direction) {
      return direction == null ? this.quads() : List.of();
   }

   @Override
   public boolean useAmbientOcclusion() {
      return true;
   }

   @Override
   public Material.Baked particleMaterial() {
      return new Material.Baked(sprite("sawbench_wood"), false);
   }

   @Override
   public int materialFlags() {
      return 0;
   }
}
