package GoF2;

import AE.AbstractMesh;
import AE.ITexture;
import AE.ParticlesMesh;
import java.util.Random;

public final class Impact {
   public AbstractMesh mesh;
   private int[] particlesLifeTime;
   private int baseLifeTime;
   private int spread;
   private int lifeTimeRange;

   public Impact(int var1, ITexture var2, int var3, int var4, int var5, int var6, int var7, int var8, int var9, int var10, byte var11) {
      this.spread = var8;
      this.baseLifeTime = var9;
      this.lifeTimeRange = var10;
      this.particlesLifeTime = new int[var1];
      this.mesh = AbstractMesh.newParticlesMesh(var4, var5, var6, var7, var8, var1, var11);
      this.mesh.setTexture(var2);
      ParticlesMesh var12;
      int[] var14 = (var12 = (ParticlesMesh)this.mesh).getPositions();
      int[] var13 = var12.getScales();
      Random var15 = new Random();

      for (int var16 = 0; var16 < var1; var16++) {
         var14[var16 * 3] = var15.nextInt(var8 >> 1) - (var8 >> 2);
         var14[var16 * 3 + 1] = var15.nextInt(var8 >> 1) - (var8 >> 2);
         var14[var16 * 3 + 2] = var15.nextInt(var8 >> 1) - (var8 >> 2);
         var13[var16] = 0;
         this.particlesLifeTime[var16] = var15.nextInt(var10) - (var10 >> 1) + this.baseLifeTime;
      }
   }

   public final void explode() {
      ParticlesMesh var1;
      int[] var2 = (var1 = (ParticlesMesh)this.mesh).getPositions();
      int[] var5 = var1.getScales();
      Random var3 = new Random();

      for (int var4 = 0; var4 < var5.length; var4++) {
         var2[var4 * 3] = var3.nextInt(this.spread >> 1) - (this.spread >> 2);
         var2[var4 * 3 + 1] = var3.nextInt(this.spread >> 1) - (this.spread >> 2);
         var2[var4 * 3 + 2] = var3.nextInt(this.spread >> 1) - (this.spread >> 2);
         var5[var4] = 0;
         this.particlesLifeTime[var4] = var3.nextInt(this.lifeTimeRange) - (this.lifeTimeRange >> 1) + this.baseLifeTime;
      }
   }

   public final void update(int var1) {
      int[] var2 = ((ParticlesMesh)this.mesh).getScales();
      int var3 = var1 * this.spread / this.baseLifeTime;

      for (int var4 = 0; var4 < var2.length; var4++) {
         if (this.particlesLifeTime[var4] > 0 && this.particlesLifeTime[var4] < this.baseLifeTime) {
            var2[var4] += var3;
         } else {
            var2[var4] = 0;
         }

         this.particlesLifeTime[var4] = this.particlesLifeTime[var4] - var1;
      }
   }
}
