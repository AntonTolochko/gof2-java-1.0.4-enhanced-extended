package AE;

import AE.Math.AEMath;
import AE.Math.AEVector3D;
import javax.microedition.lcdui.Image;

public final class LensFlareFX {
   private Image[] flares = new Image[4];
   private Image mainFlare;

   public LensFlareFX() {
      for (int var1 = 0; var1 < this.flares.length; var1++) {
         this.flares[var1] = AEFile.loadImage("/data/interface/lens" + var1 + ".png", true);
      }

      String var2 = "/data/interface/lens1.png";
      Image var5 = AEFile.loadImage("/data/interface/lens1.png", true);
      int var3 = var5.getHeight() / 4;
      int var4 = var5.getWidth() / 4;
      String var6 = "/data/interface/lens1.png";
      var2 = "/data/interface/lens1.png";
      this.mainFlare = AEFile.resizeImage(AEFile.loadImage("/data/interface/lens1.png", true), var4, var3);
   }

   public final void render2D(AEVector3D var1) {
      int var2 = var1.x;
      int var3 = var1.y;
      int var7;
      if ((var7 = var1.z) < 0
         && var2 > -GlobalStatus.screenWidth
         && var2 < GlobalStatus.screenWidth << 1
         && var3 > -GlobalStatus.screenHeight
         && var3 < GlobalStatus.screenHeight << 1) {
         int var8 = GlobalStatus.screenWidth >> 1;
         int var4 = GlobalStatus.screenHeight >> 1;
         var2 = var8 - var2;
         var3 = var4 - var3;
         int var5 = AEMath.sqrt(var2 * var2 + var3 * var3);
         int var10 = -(var2 << 12);
         int var12 = -(var3 << 12);
         if (var5 > 0) {
            var10 /= var5;
            var12 /= var5;
         }

         if (this.flares != null) {
            for (int var6 = 0; var6 < this.flares.length; var6++) {
               switch (var6) {
                  case 0:
                     if (var5 > 2000) {
                        GlobalStatus.graphics.drawImage(this.flares[var6], var8 + (var10 * var5 / 2 >> 12), var4 + (var12 * var5 / 2 >> 12), 3);
                        if (this.mainFlare != null) {
                           GlobalStatus.graphics.drawImage(this.mainFlare, var8 + (var10 * var5 / 3 >> 12), var4 + (var12 * var5 / 3 >> 12), 3);
                        }
                     }
                     break;
                  case 1:
                     if (var5 > 3000) {
                        GlobalStatus.graphics.drawImage(this.flares[var6], var8 + (var10 * var5 / 8 >> 12), var4 + (var12 * var5 / 8 >> 12), 3);
                        if (this.mainFlare != null) {
                           GlobalStatus.graphics.drawImage(this.mainFlare, var8 - (var10 * var5 / 2 >> 12), var4 - (var12 * var5 / 2 >> 12), 3);
                        }
                     }
                     break;
                  case 2:
                     if (var5 > 4000) {
                        GlobalStatus.graphics.drawImage(this.flares[var6], var8 - (var10 * var5 / 4 >> 12), var4 - (var12 * var5 / 4 >> 12), 3);
                        if (this.mainFlare != null) {
                           GlobalStatus.graphics.drawImage(this.mainFlare, var8 - (var10 * var5 / 6 >> 12), var4 - (var12 * var5 / 6 >> 12), 3);
                        }
                     }
                     break;
                  case 3:
                     if (var5 > 5000) {
                        GlobalStatus.graphics.drawImage(this.flares[var6], var8 - (var10 * var5 / 7 >> 12), var4 - (var12 * var5 / 7 >> 12), 3);
                        if (this.mainFlare != null) {
                           GlobalStatus.graphics.drawImage(this.mainFlare, var8 - (var10 * var5 / 10 >> 12), var4 - (var12 * var5 / 10 >> 12), 3);
                        }
                     }
               }
            }
         }
      }
   }
}
