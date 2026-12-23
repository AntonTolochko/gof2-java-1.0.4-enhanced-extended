package AE.PaintCanvas;

import javax.microedition.lcdui.Graphics;

public abstract class IGraphics3D {
   public abstract void bindTarget(Graphics var1);

   public abstract void releaseTarget(Graphics var1);

   public abstract void clear();
}
