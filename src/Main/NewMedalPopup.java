package Main;

import AE.AEFile;
import AE.GlobalStatus;
import AE.PaintCanvas.Font;
import GoF2.Layout;
import GoF2.MedalIds;
import javax.microedition.lcdui.game.Sprite;

public final class NewMedalPopup {
   private static final int MARGIN = 10;
   private final int width = GlobalStatus.screenWidth - 2 * MARGIN;
   private final Sprite medalImg = new Sprite(AEFile.loadImage("/data/interface/medals.png", true), 31, 15);
   private int posY;
   private int height;
   private String[] name;
   private String[] description;
   private int descriptionY;
   private int okPosY;

   public NewMedalPopup() {
      this.medalImg.setFrame(1);
   }

   public final void set(int id) {
      this.name = Font.splitToLines(MedalIds.names[id], this.width - 14 - this.medalImg.getWidth() - 4);
      this.description = Font.splitToLines(MedalIds.descriptions[id], this.width - 14);
      int nameHeight = Math.max(this.medalImg.getHeight(), Font.getTotalSpacingY(this.name));
      int textHeight = Font.getTotalSpacingY(this.description);
      this.height = 16 + nameHeight + textHeight + 4 + Font.getFontSpacingY() + 7;
      this.posY = (GlobalStatus.screenHeight - this.height) / 2;
      this.descriptionY = this.posY + 16 + nameHeight;
      this.okPosY = this.descriptionY + textHeight + 4;
      this.medalImg.setPosition(MARGIN + 7, this.posY + 16);
   }

   public final void draw() {
      Layout.fillClip();
      Layout.drawTitleBarWindow(GlobalStatus.gameText.getText(178), MARGIN, this.posY, this.width, this.height, true);
      this.medalImg.paint(GlobalStatus.graphics);
      Font.drawLines(this.name, MARGIN + 7 + this.medalImg.getWidth() + 4, this.posY + 16, 1);
      Font.drawLines(this.description, MARGIN + 7, this.descriptionY, 0);
      Font.drawString("OK", GlobalStatus.screenWidth / 2, this.okPosY, 2, 24);
   }
}
