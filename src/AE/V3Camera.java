package AE;

import AE.Math.AEMath;
import com.mascotcapsule.micro3d.v3.FigureLayout;

public final class V3Camera extends Camera {
   private FigureLayout v3layout;

   public V3Camera(int var1, int var2, int var3, int var4, int var5) {
      super(var1, var2, var3, var4, var5);
   }

   public final void setPerspective(int var1, int var2, int var3) {
      super.setPerspective(var1, var2, var3);
      if (this.v3layout == null) {
         this.v3layout = new FigureLayout();
      }

      int var5;
      int var4 = (int)((long)(var5 = (int)(8192L * var2 * AEMath.sin(var1 >> 1) / AEMath.cos(var1 >> 1))) * this.screenWidth / this.screenHeight);
      this.v3layout.setPerspective(var2, var3, var4, var5);
      this.v3layout.setCenter(this.screenWidth >> 1, this.screenHeight >> 1);
   }

   public final FigureLayout getFigureLayout() {
      return this.v3layout;
   }
}
