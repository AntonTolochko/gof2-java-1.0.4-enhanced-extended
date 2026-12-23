package AE.PaintCanvas;

import com.mascotcapsule.micro3d.v3.Graphics3D;
import javax.microedition.lcdui.Graphics;

public final class AEGraphics3D extends IGraphics3D {
   public static Graphics3D graphics3D;

   public AEGraphics3D() {
      graphics3D = new Graphics3D();
   }

   public final void bindTarget(Graphics var1) {
      try {
         graphics3D.bind(var1);
      } catch (Exception var2) {
         graphics3D.release(var1);
      }
   }

   public final void clear() {
      try {
         graphics3D.flush();
      } catch (Exception var1) {
      }
   }

   public final void releaseTarget(Graphics var1) {
      try {
         graphics3D.release(var1);
      } catch (Exception var2) {
      }
   }
}
