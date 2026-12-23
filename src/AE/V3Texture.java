package AE;

import com.mascotcapsule.micro3d.v3.Texture;

public final class V3Texture extends ITexture {
   public Texture[] textures;

   public V3Texture(String[] var1) {
      if (var1 != null) {
         try {
            this.textures = new Texture[var1.length];

            for (int var2 = 0; var2 < var1.length; var2++) {
               System.out.println(var1[var2]);
               boolean var3 = var1[var2].indexOf("spec") == -1;
               this.textures[var2] = new Texture(var1[var2] + ".bmp", var3);
            }

            return;
         } catch (Exception var4) {
            this.textures = null;
         }
      }
   }

   public final void OnRelease() {
      if (this.textures != null) {
         for (int var1 = 0; var1 < this.textures.length; var1++) {
            this.textures[var1].dispose();
            this.textures[var1] = null;
         }

         this.textures = null;
      }
   }
}
