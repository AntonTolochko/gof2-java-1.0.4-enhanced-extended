package GoF2;

import AE.GlobalStatus;
import AE.Math.AEMath;
import AE.PaintCanvas.Font;
import AE.PaintCanvas.ImageFactory;
import javax.microedition.lcdui.Image;

public final class Radio {
   private RadioMessage[] messages;
   private RadioMessage currentMessage;
   private String[] rows;
   private byte[] face;
   private long msgStartTime;
   private int msgTime;
   private String title;
   private long msgCheckTick;
   private Image[] faceImages;
   private int font;

   public final void OnRelease() {
      this.messages = null;
      this.currentMessage = null;
   }

   public final void setMessages(RadioMessage[] var1) {
      this.messages = var1;
      if (var1 != null) {
         for (int var2 = 0; var2 < var1.length; var2++) {
            var1[var2].setRadio(this);
         }
      }
   }

   public final void setCurrentMessage(RadioMessage var1) {
      this.currentMessage = var1;
   }

   public final RadioMessage getMessageFromQueue(int var1) {
      return this.messages[var1];
   }

   public final void showMessage() {
      this.msgCheckTick = 501L;
   }

   public final void draw(long var1, long var3, PlayerEgo var5) {
      if (this.currentMessage == null) {
         this.msgCheckTick += var3;
         if (this.msgCheckTick > 500L) {
            this.msgCheckTick = 0L;
            PlayerEgo var2 = var5;
            long var6 = var1;
            Radio var9 = this;
            if (this.messages == null) {
               return;
            }

            int var11 = 0;

            while (true) {
               if (var11 >= var9.messages.length) {
                  return;
               }

               if (var9.messages[var11].triggered(var6, var2)) {
                  int var10;
                  if ((var10 = var9.messages[var11].getImageID()) >= 21) {
                     int var4 = var10 == 24 ? 2 : (var10 == 23 ? 0 : (var10 == 21 ? 3 : 1));
                     var9.face = ImageFactory.createChar(true, var4);
                  } else {
                     var9.face = Globals.CHAR_IMAGES[var10];
                  }

                  var9.faceImages = ImageFactory.faceFromByteArray(var9.face);
                  var9.font = var10 == 19 ? 3 : 1;
                  var9.rows = Font.splitToLines(
                     GlobalStatus.gameText.getText(var9.messages[var11].getTextID()),
                     GlobalStatus.screenWidth - 10,
                     var9.font,
                     ImageFactory.faceWidth + 3,
                     ImageFactory.faceHeight + 3
                  );
                  var9.msgStartTime = var6;
                  var9.msgTime = var9.rows.length * (int)(2000.0F * GlobalStatus.screenWidth / 240.0F) + 1500;
                  break;
               }

               var11++;
            }
         }
      } else if (var1 > this.msgStartTime + 2000L) {
         try {
            int var12 = this.currentMessage.getImageID();
            this.title = GlobalStatus.gameText.getText(var12 + 819);
            Layout.drawTitleBarWindow(
               this.title, 0, 0, GlobalStatus.screenWidth - 1, AEMath.max(ImageFactory.faceHeight + 21, (this.rows.length + 2) * Font.getFontSpacingY()), true
            );
         } catch (Exception var8) {
            var8.printStackTrace();
         }

         ImageFactory.drawChar(this.faceImages, 5, 17, 0);
         Font.drawLinesWithIndent(this.rows, 7, 17, this.font, ImageFactory.faceWidth + 3, ImageFactory.faceHeight + 3);
         if (var1 > this.msgStartTime + 2000L + this.msgTime) {
            this.msgStartTime = 0L;
            this.currentMessage.finish();
            this.currentMessage = null;
         }
      }
   }
}
