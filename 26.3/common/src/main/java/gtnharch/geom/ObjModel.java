package gtnharch.geom;

import com.google.gson.Gson;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ObjModel {
   public double[] bounds;
   public ObjModel.FaceData[] faces;
   public double[][] boxes;
   private static final Gson GSON = new Gson();
   private static final Map<String, ObjModel> CACHE = new ConcurrentHashMap<>();
   private static final ObjModel CUBE = cube();

   public static ObjModel get(String var0) {
      return CACHE.computeIfAbsent(var0, var0x -> {
         String var1 = "/assets/gtnh_arch/shapes/" + var0x + ".objson";

         try {
            ObjModel var3;
            try (InputStream var2 = ObjModel.class.getResourceAsStream(var1)) {
               if (var2 == null) {
                  return CUBE;
               }

               var3 = GSON.fromJson(new InputStreamReader(var2, StandardCharsets.UTF_8), ObjModel.class);
            }

            return var3;
         } catch (Exception var7) {
            return CUBE;
         }
      });
   }

   public void render(T3 var1, Mesh var2) {
      if (this.faces != null) {
         for (ObjModel.FaceData var6 : this.faces) {
            int var7 = Math.min(var6.texture, 3);
            var2.texture(var7);

            for (int[] var11 : var6.triangles) {
               var2.begin(3);

               for (int var12 = 0; var12 < 3; var12++) {
                  double[] var13 = var6.vertices[var11[var12]];
                  var2.normal(var1.v(var13[3], var13[4], var13[5]));
                  var2.vertex(var1.p(var13[0], var13[1], var13[2]), var13[6], var13[7]);
               }

               var2.end();
            }
         }
      }
   }

   public double[][] boxesOrBounds() {
      return this.boxes != null && this.boxes.length > 0 ? this.boxes : new double[][]{this.bounds};
   }

   private static ObjModel cube() {
      ObjModel var0 = new ObjModel();
      var0.bounds = new double[]{-0.5, -0.5, -0.5, 0.5, 0.5, 0.5};
      var0.faces = new ObjModel.FaceData[0];
      return var0;
   }

   public static final class FaceData {
      public int texture;
      public double[][] vertices;
      public int[][] triangles;
   }
}
