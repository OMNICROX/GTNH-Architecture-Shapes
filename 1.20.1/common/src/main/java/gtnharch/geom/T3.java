package gtnharch.geom;

public final class T3 {
   public final V3 offset;
   public final M3 rot;

   public T3(V3 var1, M3 var2) {
      this.offset = var1;
      this.rot = var2;
   }

   public static T3 of(int var0, int var1, double var2) {
      M3 var4 = M3.SIDE_TURN[Math.floorMod(var0, 6)][Math.floorMod(var1, 4)];
      V3 var5 = new V3(0.5, 0.5, 0.5).add(var4.mul(var2, 0.0, 0.0));
      return new T3(var5, var4);
   }

   public V3 p(double var1, double var3, double var5) {
      return this.offset.add(this.rot.mul(var1, var3, var5));
   }

   public V3 v(double var1, double var3, double var5) {
      return this.rot.mul(var1, var3, var5);
   }

   public V3 iv(double var1, double var3, double var5) {
      return this.rot.imul(var1, var3, var5);
   }
}
