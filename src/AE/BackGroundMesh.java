package AE;

import AE.PaintCanvas.AEGraphics3D;
import com.mascotcapsule.micro3d.v3.AffineTrans;
import com.mascotcapsule.micro3d.v3.Effect3D;
import com.mascotcapsule.micro3d.v3.Figure;
import com.mascotcapsule.micro3d.v3.FigureLayout;

public final class BackGroundMesh extends AbstractMesh {
   private static Effect3D effect3D = new Effect3D(null, 0, true, null);
   private static AffineTrans affineTrans = new AffineTrans();
   private static int[] tempMatrixCoeffs = new int[12];
   private Figure figure;
   private FigureLayout figureLayout;

   public BackGroundMesh(int var1, String var2) {
      this.resourceId = var1;
      this.radius = 0;

      try {
         this.figure = new Figure(var2 + ".mbac");
      } catch (Exception var3) {
         this.figure = null;
      }

      this.figureLayout = null;
   }

   private BackGroundMesh(BackGroundMesh var1) {
      this.radius = 0;
      this.figure = var1.figure;
      this.renderLayer = var1.renderLayer;
      this.resourceId = var1.resourceId;
      this.figureLayout = null;
      this.draw = var1.draw;
   }

   public final GraphNode clone() {
      return new BackGroundMesh(this);
   }

   public final void appendToRender(Camera var1, Renderer var2) {
      if (this.draw) {
         this.matrix = var1.tempTransform.getInverse(this.matrix);
         var2.drawNode(this.renderLayer, this);
         this.figureLayout = ((V3Camera)var1).getFigureLayout();
      }
   }

   public final void forceAppendToRender(Camera var1, Renderer var2) {
      this.appendToRender(var1, var2);
   }

   public final void render() {
      this.matrix.toQArray(tempMatrixCoeffs);
      affineTrans.set(tempMatrixCoeffs);
      affineTrans.m03 = affineTrans.m13 = affineTrans.m23 = 0;
      this.figureLayout.setAffineTrans(affineTrans);
      AEGraphics3D.graphics3D.renderFigure(this.figure, 0, 0, this.figureLayout, effect3D);
   }

   public final void setTexture(ITexture var1) {
      V3Texture var2;
      this.figure.setTexture((var2 = (V3Texture)var1).textures);
   }

   public final void OnRelease() {
      if (this.figure != null) {
         this.figure.dispose();
      }

      this.figure = null;
   }
}
