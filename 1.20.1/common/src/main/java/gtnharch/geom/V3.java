package gtnharch.geom;

public final class V3 {
   public final double x;
   public final double y;
   public final double z;
   public static final V3 ZERO = new V3(0.0, 0.0, 0.0);

   public V3(double var1, double var3, double var5) {
      this.x = var1;
      this.y = var3;
      this.z = var5;
   }

   public V3 add(V3 var1) {
      return new V3(this.x + var1.x, this.y + var1.y, this.z + var1.z);
   }

   public V3 sub(V3 var1) {
      return new V3(this.x - var1.x, this.y - var1.y, this.z - var1.z);
   }

   public V3 mul(double var1) {
      return new V3(this.x * var1, this.y * var1, this.z * var1);
   }

   public V3 cross(V3 var1) {
      return new V3(this.y * var1.z - this.z * var1.y, this.z * var1.x - this.x * var1.z, this.x * var1.y - this.y * var1.x);
   }

   public double len() {
      return Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z);
   }

   public V3 unit() {
      double var1 = this.len();
      return var1 > 1.0E-12 ? this.mul(1.0 / var1) : this;
   }

   public int facing() {
      double var1 = Math.abs(this.x);
      double var3 = Math.abs(this.y);
      double var5 = Math.abs(this.z);
      if (var3 >= var1 && var3 >= var5) {
         return this.y < 0.0 ? 0 : 1;
      } else if (var1 >= var5) {
         return this.x > 0.0 ? 5 : 4;
      } else {
         return this.z < 0.0 ? 2 : 3;
      }
   }
}
