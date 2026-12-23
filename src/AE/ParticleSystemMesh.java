package AE;

import AE.Math.AEMath;
import AE.PaintCanvas.AEGraphics3D;
import com.mascotcapsule.micro3d.v3.AffineTrans;
import com.mascotcapsule.micro3d.v3.Effect3D;
import com.mascotcapsule.micro3d.v3.FigureLayout;
import com.mascotcapsule.micro3d.v3.Texture;

public final class ParticleSystemMesh extends AbstractMesh {
   private FigureLayout v3layout;
   private static Effect3D effect3D = new Effect3D(null, 0, true, null);
   private static AffineTrans affineTrans = new AffineTrans();
   private static int[] tempMatrixValues = new int[12];
   private Texture texture;
   private int[] vertices;
   private int[] uvs;
   private static int[] normals = new int[1];
   private int quadCount;
   private int blending;

   public ParticleSystemMesh(int var1, int var2, byte var3) {
      this.resourceId = var1;
      this.quadCount = var2;
      this.vertices = new int[var2 * 12];
      this.uvs = new int[var2 * 8];
      switch (var3) {
         case 0:
            this.blending = 0;
            return;
         case 1:
            this.blending = 0;
            return;
         case 2:
            this.blending = 64;
            return;
         case 3:
            this.blending = 96;
      }
   }

   private ParticleSystemMesh(ParticleSystemMesh var1) {
      this.resourceId = var1.resourceId;
      this.quadCount = var1.quadCount;
      this.vertices = new int[12 * this.quadCount];
      this.uvs = new int[8 * this.quadCount];
      System.arraycopy(var1.vertices, 0, this.vertices, 0, var1.vertices.length);
      System.arraycopy(var1.uvs, 0, this.uvs, 0, var1.uvs.length);
      this.texture = var1.texture;
      this.renderLayer = var1.renderLayer;
      this.radius = var1.radius;
      this.draw = var1.draw;
      this.tempTransform.set(var1.tempTransform);
   }

   public final GraphNode clone() {
      return new ParticleSystemMesh(this);
   }

   public final void OnRelease() {
   }

   public final void appendToRender(Camera var1, Renderer var2) {
      if (this.draw) {
         this.matrix = var1.tempTransform.getInverse(this.matrix);
         this.matrix.multiply(this.tempTransform);
         var2.drawNode(this.renderLayer, this);
         this.v3layout = ((V3Camera)var1).getFigureLayout();
      }
   }

   public final void forceAppendToRender(Camera var1, Renderer var2) {
      this.appendToRender(var1, var2);
   }

   public final void render() {
      this.matrix.toQArray(tempMatrixValues);
      affineTrans.set(tempMatrixValues);
      this.v3layout.setAffineTrans(affineTrans);
      AEGraphics3D.graphics3D
         .renderPrimitives(this.texture, 0, 0, this.v3layout, effect3D, 67121152 | this.blending, this.quadCount, this.vertices, normals, this.uvs, normals);
   }

   public final void setTexture(ITexture var1) {
      V3Texture var2;
      this.texture = (var2 = (V3Texture)var1).textures[0];
   }

   public final void setMeshData_(int[] var1, int[] var2) {
      this.vertices = var1;
      this.uvs = var2;
      this.radius = 0;

      for (int var3 = 0; var3 < this.vertices.length; var3 += 3) {
         int var4 = this.vertices[var3] * this.vertices[var3]
            + this.vertices[var3 + 1] * this.vertices[var3 + 1]
            + this.vertices[var3 + 2] * this.vertices[var3 + 2];
         if (this.radius < var4) {
            this.radius = var4;
         }
      }

      this.radius = AEMath.sqrt(this.radius);
   }
}
