package GoF2;

import AE.AEResourceManager;
import AE.AbstractMesh;
import AE.GlobalStatus;
import AE.ParticleSystemMesh;
import AE.Math.AEVector3D;

public final class Trail {
   private static int[] UV = new int[]{80, 255, 95, 254, 32, 240, 63, 239};
   private int width = 60;
   private int[] vertices;
   private int[] tempVerts;
   private int[] uvs;
   private AbstractMesh mesh;
   private AEVector3D sourcePos = new AEVector3D();
   private boolean stop = false;

   public Trail(int var1) {
      int var2 = var1 == 0 ? 16 : 13;
      this.mesh = AbstractMesh.newPlaneStrip(0, var2, (byte)2);
      this.mesh.setTexture(AEResourceManager.getTextureResource(0));
      this.mesh.setRenderLayer(2);
      this.tempVerts = new int[var2 * 12];
      this.vertices = new int[var2 * 12];
      int var3 = var1 << 2;
      int var4 = UV[var3 + 1];
      int var5 = UV[var3 + 3];
      this.uvs = new int[var2 * 8];

      for (int var6 = 0; var6 < this.uvs.length; var6 += 8) {
         this.uvs[var6] = UV[var3];
         this.uvs[var6 + 1] = var4;
         this.uvs[var6 + 2] = UV[var3 + 2];
         this.uvs[var6 + 3] = var4;
         this.uvs[var6 + 4] = UV[var3 + 2];
         this.uvs[var6 + 5] = var5;
         this.uvs[var6 + 6] = UV[var3];
         this.uvs[var6 + 7] = var5;
         if (var1 == 1) {
            var4--;
            var5--;
         } else {
            var4 -= 2;
            var5 -= 2;
         }
      }
   }

   public final void OnRelease() {
      this.mesh.OnRelease();
      this.mesh = null;
   }

   public final void setWidth(int var1) {
      this.width = var1;
   }

   public final void update(AEVector3D var1) {
      if (this.stop) {
         this.sourcePos.set(var1);
         this.stop = false;
      }

      int var2 = this.sourcePos.z;
      int var3 = this.sourcePos.y;
      int var4 = this.sourcePos.x;
      int var5 = var1.z;
      int var6 = var1.y;
      int var7 = var1.x;
      Trail var8 = this;
      this.tempVerts[0] = var7 - this.width;
      this.tempVerts[1] = var6;
      this.tempVerts[2] = var5;
      this.tempVerts[3] = var7 + this.width;
      this.tempVerts[4] = var6;
      this.tempVerts[5] = var5;
      this.tempVerts[6] = var4 + this.width;
      this.tempVerts[7] = var3;
      this.tempVerts[8] = var2;
      this.tempVerts[9] = var4 - this.width;
      this.tempVerts[10] = var3;
      this.tempVerts[11] = var2;

      for (int var9 = this.tempVerts.length - 1; var9 >= 23; var9 -= 12) {
         var8.tempVerts[var9] = var8.tempVerts[var9 - 12];
         var8.tempVerts[var9 - 1] = var8.tempVerts[var9 - 13];
         var8.tempVerts[var9 - 2] = var8.tempVerts[var9 - 14];
         var8.tempVerts[var9 - 3] = var8.tempVerts[var9 - 15];
         var8.tempVerts[var9 - 4] = var8.tempVerts[var9 - 16];
         var8.tempVerts[var9 - 5] = var8.tempVerts[var9 - 17];
         var8.tempVerts[var9 - 6] = var8.tempVerts[var9 - 18];
         var8.tempVerts[var9 - 7] = var8.tempVerts[var9 - 19];
         var8.tempVerts[var9 - 8] = var8.tempVerts[var9 - 20];
         var8.tempVerts[var9 - 9] = var8.tempVerts[var9 - 21];
         var8.tempVerts[var9 - 10] = var8.tempVerts[var9 - 22];
         var8.tempVerts[var9 - 11] = var8.tempVerts[var9 - 23];
      }

      for (int var10 = 0; var10 < var8.tempVerts.length; var10 += 3) {
         var8.vertices[var10] = var8.tempVerts[var10] - var7;
         var8.vertices[var10 + 1] = var8.tempVerts[var10 + 1] - var6;
         var8.vertices[var10 + 2] = var8.tempVerts[var10 + 2] - var5;
      }

      var8.mesh.moveTo(var7, var6, var5);
      ((ParticleSystemMesh)var8.mesh).setMeshData_(var8.vertices, var8.uvs);
      this.sourcePos.set(var1);
   }

   public final void reset(AEVector3D var1) {
      for (int var2 = 0; var2 < this.tempVerts.length; var2 += 3) {
         this.tempVerts[var2] = var1.x;
         this.tempVerts[var2 + 1] = var1.y;
         this.tempVerts[var2 + 2] = var1.z;
      }

      this.sourcePos.set(var1);
      this.stop = true;
   }

   public final void render() {
      GlobalStatus.renderer.drawNodeInVF(this.mesh);
   }
}
