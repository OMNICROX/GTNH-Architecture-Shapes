package gtnharch.geom;

import java.util.ArrayList;
import java.util.List;

public final class Mesh {
   public final List<Mesh.Face> faces = new ArrayList<>();
   private int curMat;
   private boolean curProjected;
   private V3 curNormal = new V3(0.0, 1.0, 0.0);
   private final List<double[]> verts = new ArrayList<>();
   private int expected;

   public void texture(int var1) {
      this.curMat = var1 >= 2 ? 1 : 0;
      this.curProjected = (var1 & 1) == 1;
   }

   public void normal(V3 var1) {
      this.curNormal = var1;
   }

   public void begin(int var1) {
      if (!this.verts.isEmpty()) {
         throw new IllegalStateException("face in progress");
      } else {
         this.expected = var1;
      }
   }

   public void vertex(V3 var1, double var2, double var4) {
      this.verts.add(new double[]{var1.x, var1.y, var1.z, var2, var4, this.curNormal.x, this.curNormal.y, this.curNormal.z});
   }

   public void end() {
      if (this.verts.size() != this.expected) {
         throw new IllegalStateException("wrong vertex count " + this.verts.size() + " != " + this.expected);
      } else {
         int var1 = this.verts.size();
         double[] var2 = new double[var1 * 3];
         double[] var3 = new double[var1 * 2];
         double[] var4 = new double[var1 * 3];

         for (int var5 = 0; var5 < var1; var5++) {
            double[] var6 = this.verts.get(var5);
            var2[var5 * 3] = clean(var6[0]);
            var2[var5 * 3 + 1] = clean(var6[1]);
            var2[var5 * 3 + 2] = clean(var6[2]);
            var4[var5 * 3] = var6[5];
            var4[var5 * 3 + 1] = var6[6];
            var4[var5 * 3 + 2] = var6[7];
            double var7 = var6[3];
            double var9 = var6[4];
            if (this.curProjected) {
               double var11 = var2[var5 * 3];
               double var13 = var2[var5 * 3 + 1];
               double var15 = var2[var5 * 3 + 2];
               switch (new V3(var6[5], var6[6], var6[7]).facing()) {
                  case 0:
                     var7 = var11;
                     var9 = 1.0 - var15;
                     break;
                  case 1:
                     var7 = var11;
                     var9 = var15;
                     break;
                  case 2:
                     var7 = 1.0 - var11;
                     var9 = 1.0 - var13;
                     break;
                  case 3:
                     var7 = var11;
                     var9 = 1.0 - var13;
                     break;
                  case 4:
                     var7 = var15;
                     var9 = 1.0 - var13;
                     break;
                  default:
                     var7 = 1.0 - var15;
                     var9 = 1.0 - var13;
               }
            }

            var3[var5 * 2] = Math.max(0.0, Math.min(1.0, var7));
            var3[var5 * 2 + 1] = Math.max(0.0, Math.min(1.0, var9));
         }

         this.verts.clear();
         Mesh.Face var17 = new Mesh.Face(this.curMat, var2, var3, var4);
         var17.boundary = boundaryOf(var17);
         this.faces.add(var17);
      }
   }

   private static double clean(double var0) {
      double var2 = Math.rint(var0 * 1000000.0) / 1000000.0;
      return var2 == -0.0 ? 0.0 : var2;
   }

   private static int boundaryOf(Mesh.Face var0) {
      int var1 = var0.count();
      V3 var2 = new V3(var0.pos[0], var0.pos[1], var0.pos[2]);
      V3 var3 = null;

      for (int var4 = 1; var4 + 1 < var1 && var3 == null; var4++) {
         V3 var5 = new V3(var0.pos[var4 * 3], var0.pos[var4 * 3 + 1], var0.pos[var4 * 3 + 2]);
         V3 var6 = new V3(var0.pos[var4 * 3 + 3], var0.pos[var4 * 3 + 4], var0.pos[var4 * 3 + 5]);
         V3 var7 = var5.sub(var2).cross(var6.sub(var2));
         if (var7.len() > 1.0E-9) {
            var3 = var7.unit();
         }
      }

      if (var3 == null) {
         return -1;
      } else {
         var0.geo = var3;

         for (int var10 = 0; var10 < 3; var10++) {
            double var11 = var0.pos[var10];
            if (var11 == 0.0 || var11 == 1.0) {
               boolean var12 = true;

               for (int var8 = 0; var8 < var1; var8++) {
                  if (var0.pos[var8 * 3 + var10] != var11) {
                     var12 = false;
                     break;
                  }
               }

               if (var12) {
                  double var13 = var10 == 0 ? var0.normal.x : (var10 == 1 ? var0.normal.y : var0.normal.z);
                  if (var11 == 1.0 && var13 > 0.5) {
                     return var10 == 0 ? 5 : (var10 == 1 ? 1 : 3);
                  }

                  if (var11 == 0.0 && var13 < -0.5) {
                     return var10 == 0 ? 4 : (var10 == 1 ? 0 : 2);
                  }
               }
            }
         }

         return -1;
      }
   }

   public static double[] planeUV(Mesh.Face var0, int var1, int var2) {
      double var3 = var0.pos[var1 * 3];
      double var5 = var0.pos[var1 * 3 + 1];
      double var7 = var0.pos[var1 * 3 + 2];

      return switch (var2) {
         case 0, 1 -> new double[]{var3, var7};
         case 2, 3 -> new double[]{var3, var5};
         default -> new double[]{var7, var5};
      };
   }

   public static final class Face {
      public final int mat;
      public final double[] pos;
      public final double[] uv;
      public final double[] nrm;
      public final V3 normal;
      public int boundary = -1;
      public V3 geo = null;

      Face(int var1, double[] var2, double[] var3, double[] var4) {
         this.mat = var1;
         this.pos = var2;
         this.uv = var3;
         this.nrm = var4;
         this.normal = new V3(var4[0], var4[1], var4[2]);
      }

      public int count() {
         return this.pos.length / 3;
      }
   }
}
