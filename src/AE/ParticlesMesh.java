package AE;

import AE.PaintCanvas.AEGraphics3D;
import com.mascotcapsule.micro3d.v3.AffineTrans;
import com.mascotcapsule.micro3d.v3.Effect3D;
import com.mascotcapsule.micro3d.v3.FigureLayout;
import com.mascotcapsule.micro3d.v3.Texture;

public final class ParticlesMesh extends AbstractMesh {
   private FigureLayout v3layout;
   private static Effect3D effect3D = new Effect3D(null, 0, true, null);
   private static AffineTrans tempLayoutTranform = new AffineTrans();
   private static int[] tempMatrixFlat = new int[12];
   private Texture texture;
   private int[] positions;
   private int[] uvs;
   private static int[] dummyArray;
   private int count;
   private int[] scales;
   private int blending;

   public ParticlesMesh(int var1, int var2, int var3, int var4, int var5, int var6, byte var7) {
      this.uvs = new int[8];
      this.uvs[0] = this.uvs[1] = var5;
      this.uvs[2] = 0;
      this.uvs[3] = var1;
      this.uvs[4] = var2;
      this.uvs[5] = var3;
      this.uvs[6] = var4;
      this.uvs[7] = 0;
      this.count = var6;
      this.positions = new int[var6 * 3];
      if (dummyArray == null) {
         dummyArray = new int[1];
      }

      this.v3layout = null;
      this.radius = var5 << 1;
      this.scales = null;
      switch (var7) {
         case 0:
            this.blending = 0;
            return;
         case 1:
            this.blending = 16;
            return;
         case 2:
            this.blending = 64;
            return;
         case 3:
            this.blending = 96;
      }
   }

   private ParticlesMesh(ParticlesMesh var1) {
      this.uvs = var1.uvs;
      this.count = var1.count;
      this.positions = new int[3 * this.count];
      System.arraycopy(var1.positions, 0, this.positions, 0, this.positions.length);
      this.v3layout = null;
      this.radius = var1.radius;
      this.draw = var1.draw;
      if (var1.scales != null) {
         this.scales = new int[this.count];
         System.arraycopy(var1.scales, 0, this.scales, 0, this.scales.length);
      }
   }

   public final GraphNode clone() {
      return new ParticlesMesh(this);
   }

   public final void OnRelease() {
      this.positions = null;
      this.uvs = null;
      this.texture = null;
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
      this.matrix.toQArray(tempMatrixFlat);
      tempLayoutTranform.set(tempMatrixFlat);
      this.v3layout.setAffineTrans(tempLayoutTranform);
      if (this.scales == null) {
         AEGraphics3D.graphics3D
            .renderPrimitives(
               this.texture, 0, 0, this.v3layout, effect3D, 83886080 | this.blending | 4096, this.count, this.positions, dummyArray, this.uvs, dummyArray
            );
      } else {
         int var1 = 0;

         for (int var2 = 0; var2 < this.count; var1 += 8) {
            this.uvs[var1] = this.uvs[var1 + 1] = this.scales[var2];
            var2++;
         }

         AEGraphics3D.graphics3D
            .renderPrimitives(
               this.texture, 0, 0, this.v3layout, effect3D, 83886080 | this.blending | 8192, this.count, this.positions, dummyArray, this.uvs, dummyArray
            );
      }
   }

   public final void setTexture(ITexture var1) {
      V3Texture var2;
      this.texture = (var2 = (V3Texture)var1).textures[0];
   }

   public final int[] getPositions() {
      return this.positions;
   }

   public final int[] getScales() {
      if (this.scales == null) {
         this.scales = new int[this.count];

         for (int var1 = 0; var1 < this.scales.length; var1++) {
            this.scales[var1] = this.uvs[0];
         }

         int[] var3 = new int[8 * this.count];

         for (int var2 = 0; var2 < var3.length; var2 += 8) {
            var3[var2] = var3[var2 + 1] = this.uvs[0];
            var3[var2 + 2] = 0;
            var3[var2 + 3] = this.uvs[3];
            var3[var2 + 4] = this.uvs[4];
            var3[var2 + 5] = this.uvs[5];
            var3[var2 + 6] = this.uvs[6];
            var3[var2 + 7] = 0;
         }

         this.uvs = var3;
      }

      return this.scales;
   }
}
