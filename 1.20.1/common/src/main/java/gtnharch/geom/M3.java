package gtnharch.geom;

public final class M3 {
   public final double[][] m = new double[][]{{1.0, 0.0, 0.0}, {0.0, 1.0, 0.0}, {0.0, 0.0, 1.0}};
   public static final M3 IDENT = new M3();
   public static final M3[] TURN = new M3[]{rotY(0.0), rotY(90.0), rotY(180.0), rotY(270.0)};
   public static final M3[] SIDE = new M3[]{
      IDENT, rotX(180.0), rotX(90.0), rotX(-90.0).mul(rotY(180.0)), rotZ(-90.0).mul(rotY(90.0)), rotZ(90.0).mul(rotY(-90.0))
   };
   public static final M3[][] SIDE_TURN = new M3[6][4];

   public static M3 rotX(double var0) {
      return rot(var0, 1, 2);
   }

   public static M3 rotY(double var0) {
      return rot(var0, 2, 0);
   }

   public static M3 rotZ(double var0) {
      return rot(var0, 0, 1);
   }

   static M3 rot(double var0, int var2, int var3) {
      double var4 = Math.toRadians(var0);
      double var6 = Math.sin(var4);
      double var8 = Math.cos(var4);
      var6 = Math.rint(var6 * 1.0E9) / 1.0E9;
      var8 = Math.rint(var8 * 1.0E9) / 1.0E9;
      M3 var10 = new M3();
      var10.m[var2][var2] = var8;
      var10.m[var2][var3] = -var6;
      var10.m[var3][var2] = var6;
      var10.m[var3][var3] = var8;
      return var10;
   }

   public M3 mul(M3 var1) {
      M3 var2 = new M3();

      for (int var3 = 0; var3 < 3; var3++) {
         for (int var4 = 0; var4 < 3; var4++) {
            var2.m[var3][var4] = this.m[var3][0] * var1.m[0][var4] + this.m[var3][1] * var1.m[1][var4] + this.m[var3][2] * var1.m[2][var4];
         }
      }

      return var2;
   }

   public V3 mul(double var1, double var3, double var5) {
      return new V3(
         var1 * this.m[0][0] + var3 * this.m[0][1] + var5 * this.m[0][2],
         var1 * this.m[1][0] + var3 * this.m[1][1] + var5 * this.m[1][2],
         var1 * this.m[2][0] + var3 * this.m[2][1] + var5 * this.m[2][2]
      );
   }

   public V3 imul(double var1, double var3, double var5) {
      return new V3(
         var1 * this.m[0][0] + var3 * this.m[1][0] + var5 * this.m[2][0],
         var1 * this.m[0][1] + var3 * this.m[1][1] + var5 * this.m[2][1],
         var1 * this.m[0][2] + var3 * this.m[1][2] + var5 * this.m[2][2]
      );
   }

   static {
      for (int var0 = 0; var0 < 6; var0++) {
         for (int var1 = 0; var1 < 4; var1++) {
            SIDE_TURN[var0][var1] = SIDE[var0].mul(TURN[var1]);
         }
      }
   }
}
