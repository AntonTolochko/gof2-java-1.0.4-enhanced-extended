package Main;

import AE.AEFile;
import AE.GlobalStatus;
import AE.Time;
import AE.PaintCanvas.Font;
import AE.PaintCanvas.ImageFactory;
import GoF2.Achievements;
import GoF2.Globals;
import GoF2.Layout;
import GoF2.MedalIds;
import GoF2.Ship;
import GoF2.Standing;
import GoF2.Status;
import GoF2.TextBox;
import javax.microedition.lcdui.Image;
import javax.microedition.lcdui.game.Sprite;

public final class StatusPanel {
   private TextBox infoMedal;
   private int infoScrollMs;
   private StatusWindow statusWindows = new StatusWindow(
      new String[]{GlobalStatus.gameText.getText(64), GlobalStatus.gameText.getText(63), GlobalStatus.gameText.getText(299)}, GlobalStatus.gameText.getText(64)
   );
   private static final int PLAYING_TIME_ROW = 1;
   private String[] statsLeftColumn;
   private String[] statsRightColumn;
   private Sprite standingBarOutter;
   private Sprite standingBarInner;
   private Sprite standingCursor;
   private Sprite standingLogos;
   private Image blackSunglasses;
   private Image goldSunglasses;
   private int posY;
   private int scrollRows;
   private int posX;
   private int width;
   private int height;
   private int scrollThumbSize;
   private int scrollPos;
   private Image[] face;

   public StatusPanel() {
      this.init();
      this.posY = 35;
      this.posX = 9;
      this.scrollRows = GlobalStatus.screenHeight - this.posY - 16 - 5;
      resetPageScroll();

      String var1 = "/data/interface/logos_small.png";
      Image var2 = AEFile.loadImage("/data/interface/logos_small.png", true);
      this.standingLogos = new Sprite(var2, var2.getHeight(), var2.getHeight());
      var1 = null;
      Image var5;
      if (GlobalStatus.screenWidth < 240) {
         var1 = "/data/interface/standing_small_0.png";
         var5 = AEFile.loadImage("/data/interface/standing_small_0.png", true);
      } else {
         var1 = "/data/interface/standing_0.png";
         var5 = AEFile.loadImage("/data/interface/standing_0.png", true);
      }

      this.standingBarOutter = new Sprite(var5, var5.getWidth() / 3, var5.getHeight());
      this.standingBarOutter.defineReferencePixel(0, this.standingBarOutter.getHeight());
      Image var8;
      if (GlobalStatus.screenWidth < 240) {
         var1 = "/data/interface/standing_small_1.png";
         var8 = AEFile.loadImage("/data/interface/standing_small_1.png", true);
      } else {
         var1 = "/data/interface/standing_1.png";
         var8 = AEFile.loadImage("/data/interface/standing_1.png", true);
      }

      this.standingBarInner = new Sprite(var8);
      this.standingBarInner.defineReferencePixel(0, this.standingBarInner.getHeight());
      Image var11;
      if (GlobalStatus.screenWidth < 240) {
         var1 = "/data/interface/standing_small_2.png";
         var11 = AEFile.loadImage("/data/interface/standing_small_2.png", true);
      } else {
         var1 = "/data/interface/standing_2.png";
         var11 = AEFile.loadImage("/data/interface/standing_2.png", true);
      }

      this.standingCursor = new Sprite(var11);
      this.standingCursor.defineReferencePixel(this.standingCursor.getWidth() >> 1, 0);
   }

   public final void OnRelease() {
      if (this.statusWindows != null) {
         this.statusWindows.OnRelease();
      }

      this.statusWindows = null;
      this.infoMedal = null;
      this.statsLeftColumn = null;
      this.statsRightColumn = null;
      this.standingBarOutter = null;
      this.standingBarInner = null;
      this.standingCursor = null;
      this.standingLogos = null;
      this.blackSunglasses = null;
      this.goldSunglasses = null;
   }

   public final void init() {
      this.infoMedal = null;
      this.statusWindows.refreshMedalCount();
      this.statsLeftColumn = new String[9];
      this.statsRightColumn = new String[this.statsLeftColumn.length];
      this.statsLeftColumn[0] = GlobalStatus.gameText.getText(158);
      this.statsRightColumn[0] = "" + Status.getLevel();
      this.statsLeftColumn[PLAYING_TIME_ROW] = GlobalStatus.gameText.getText(70);
      this.statsLeftColumn[2] = GlobalStatus.gameText.getText(33);
      this.statsRightColumn[2] = "" + Status.getMissionCount();
      this.statsLeftColumn[3] = GlobalStatus.gameText.getText(71);
      this.statsRightColumn[3] = "" + Status.getKills();
      this.statsLeftColumn[4] = GlobalStatus.gameText.getText(282);
      this.statsRightColumn[4] = "" + Status.getCargoSalvaged();
      this.statsLeftColumn[5] = GlobalStatus.gameText.getText(287);
      this.statsRightColumn[5] = "" + Status.getJumpgateUsed();
      this.statsLeftColumn[6] = GlobalStatus.gameText.getText(281);
      this.statsRightColumn[6] = "" + Status.getGoodsProduced();
      this.statsLeftColumn[7] = GlobalStatus.gameText.getText(283);
      this.statsRightColumn[7] = "" + Status.minedOre;
      this.statsLeftColumn[8] = GlobalStatus.gameText.getText(284);
      this.statsRightColumn[8] = "" + Status.minedCores;
   }

   private void resetPageScroll() {
      this.scrollPos = this.posY;
      this.width = GlobalStatus.screenWidth - 2 * this.posX;
      int spacing = Font.getFontSpacingY();
      if (this.statusWindows.getCurrentTab() == StatusWindow.STATISTICS) {
         this.height = 2 + this.statsLeftColumn.length * (spacing + 2);
      } else {
         // Portrait block followed by the reputation header and two rows.
         this.height = 22 + ImageFactory.faceHeight + 4 + 26 + 2 * (3 * spacing + 4);
      }
      this.scrollThumbSize = 0;
      if (this.height > this.scrollRows) {
         this.scrollThumbSize = (int)((float)this.scrollRows / this.height * this.scrollRows);
         this.width -= 5;
      }
   }

   public final boolean handleKeyPress(int key) {
      if (this.infoMedal != null) {
         if (key == 256 || key == 16384 || key == 8192) {
            this.infoMedal = null;
         } else if (key == 2 || key == 64) {
            this.scrollInfo(key, 10 * Font.getFontSpacingY());
         }
         return true;
      }

      int previous = this.statusWindows.getCurrentTab();
      if (key == 4) this.statusWindows.leftAction();
      if (key == 32) this.statusWindows.rightAction();
      if (this.statusWindows.getCurrentTab() != previous) resetPageScroll();
      if (this.statusWindows.getCurrentTab() == StatusWindow.MEDALS) {
         if (key == 2) this.statusWindows.scrollUp();
         if (key == 64) this.statusWindows.scrollDown();
         if (key == 256 || key == 16384) {
            int id = this.statusWindows.selectedEntry;
            this.infoScrollMs = 0;
            this.infoMedal = new TextBox(10, 22, GlobalStatus.screenWidth - 20, GlobalStatus.screenHeight - 48, Achievements.details(id));
         }
      }

      return key != 8192;
   }

   private void scrollInfo(int keys, int elapsedMs) {
      // TextBox moves the text by one pixel per 10 ms. Keep partial ticks on fast frames.
      this.infoScrollMs += elapsedMs;
      if ((keys & 64) != 0) this.infoMedal.scrollUp(this.infoScrollMs);
      if ((keys & 2) != 0) this.infoMedal.scrollDown(this.infoScrollMs);
      this.infoScrollMs %= 10;
   }

   private void drawSubHeader(int var1, String var2) {
      int var3 = this.width;
      GlobalStatus.graphics.setColor(Layout.uiOuterDownLeftOutlineInnerLabalBgColor);
      GlobalStatus.graphics.fillRect(this.posX, var1, var3, 17);
      GlobalStatus.graphics.setColor(0);
      GlobalStatus.graphics.drawRect(this.posX + 1, var1 + 1, var3 - 3, 16);
      GlobalStatus.graphics.setColor(Layout.uiInnerOutlineColor);
      GlobalStatus.graphics.drawRect(this.posX, var1, var3 - 1, 18);
      Layout.drawMenuPanelCorner(this.posX, var1, false);
      Font.drawString(var2, this.posX + 6, var1 + 4, 0);
   }

   private void drawProfileRow(int y, int labelId, String value) {
      Font.drawString(GlobalStatus.gameText.getText(labelId), this.posX + ImageFactory.faceWidth + 4, y, 1, 17);
      Font.drawString(value, this.posX + this.width, y, 1, 18);
   }

   private Image sunglasses() {
      if (!Achievements.getMedals()[MedalIds.VOID_TERROR]) return null;
      if (Achievements.gotAllMedals()) {
         if (this.goldSunglasses == null) {
            this.goldSunglasses = AEFile.loadImage("/data/interface/faces/Brille_golden.png", true);
         }
         return this.goldSunglasses;
      }

      if (this.blackSunglasses == null) {
         this.blackSunglasses = AEFile.loadImage("/data/interface/faces/Brille_schwarz.png", true);
      }
      return this.blackSunglasses;
   }

   public final void draw(int var1, int var2) {
      Layout.drawBG();
      if (this.infoMedal != null) {
         Layout.drawWindowFrame(MedalIds.names[this.statusWindows.selectedEntry]);
         this.scrollInfo(var1, var2);
         this.infoMedal.draw();
         Layout.drawFooter("OK", GlobalStatus.gameText.getText(65));
         return;
      }

      this.statusWindows.draw();
      int tab = this.statusWindows.getCurrentTab();
      if (tab != StatusWindow.MEDALS) {
         if (this.scrollThumbSize > 0) {
            if ((var1 & 2) != 0) {
               this.scrollPos += var2 / 8;
               if (this.scrollPos > this.posY) {
                  this.scrollPos = this.posY;
               }
            }

            if ((var1 & 64) != 0) {
               this.scrollPos -= var2 / 8;
               if (this.scrollPos + this.height < this.posY + this.scrollRows) {
                  this.scrollPos = this.posY + this.scrollRows - this.height;
               }
            }
         }

         GlobalStatus.graphics.setClip(0, this.posY, GlobalStatus.screenWidth, this.scrollRows);
         if (tab == StatusWindow.PROFILE) {
            drawProfile();
         } else {
            drawStatistics();
         }
         GlobalStatus.graphics.setClip(0, 0, GlobalStatus.screenWidth, GlobalStatus.screenHeight);
         if (this.scrollThumbSize > 0) drawPageScroll();
      }
      Layout.drawFooter(tab == StatusWindow.MEDALS ? GlobalStatus.gameText.getText(212) : "", GlobalStatus.gameText.getText(65));
   }

   private void drawProfile() {
      int headerY = this.scrollPos;
      this.drawSubHeader(headerY, GlobalStatus.gameText.getText(819));
      int portraitY = headerY + 22;
      if (this.face == null) {
         this.face = ImageFactory.faceFromByteArray(Globals.CHAR_KEITH);
      }

      ImageFactory.drawChar(this.face, this.posX, portraitY, 20);
      Image glasses = this.sunglasses();
      if (glasses != null) {
         GlobalStatus.graphics.drawImage(glasses, this.posX + 1, portraitY + 1, 20);
      }

      Ship ship = Status.getShip();
      int rowHeight = Font.getFontSpacingY() + 2;
      drawProfileRow(portraitY, 80, Layout.formatCredits(Status.getCredits()));
      drawProfileRow(portraitY + rowHeight, 77, GlobalStatus.gameText.shipName(ship.getIndex()));
      drawProfileRow(portraitY + 2 * rowHeight, 290, String.valueOf(ship.getFirePower()));
      drawProfileRow(portraitY + 3 * rowHeight, 291, String.valueOf(ship.getCombinedHP()));
      headerY = portraitY + ImageFactory.faceHeight + 4;
      this.drawSubHeader(headerY, GlobalStatus.gameText.getText(298));
      int standingY = headerY + 26;
      Standing standing = Status.getStanding();

      for (int row = 0; row < 2; row++) {
         int x = this.posX + 6;
         this.standingLogos.setFrame(row == 0 ? 0 : 2);
         this.standingLogos.setPosition(x, standingY);
         this.standingLogos.paint(GlobalStatus.graphics);
         x += this.standingLogos.getHeight() + 4;
         Font.drawString(GlobalStatus.gameText.getText(row == 0 ? 229 : 231), x, standingY + Font.getFontSpacingY() + this.standingCursor.getHeight(), 1);
         this.standingBarOutter.setTransform(0);
         this.standingBarOutter.setFrame(standing.isEnemy(row == 0 ? 0 : 2) ? 0 : (standing.isFriend(row == 0 ? 0 : 2) ? 1 : 2));
         this.standingBarOutter.setRefPixelPosition(x, standingY + this.standingBarOutter.getHeight());
         this.standingBarOutter.paint(GlobalStatus.graphics);
         x += this.standingBarOutter.getWidth() + 1;
         this.standingBarInner.setTransform(0);
         this.standingBarInner.setRefPixelPosition(x, standingY + this.standingBarOutter.getHeight());
         this.standingBarInner.paint(GlobalStatus.graphics);
         x = this.posX + this.width - 2;
         this.standingLogos.setFrame(row == 0 ? 1 : 3);
         this.standingLogos.setPosition(x - this.standingLogos.getHeight(), standingY);
         this.standingLogos.paint(GlobalStatus.graphics);
         x -= 4 + this.standingLogos.getHeight();
         Font.drawString(GlobalStatus.gameText.getText(row == 0 ? 230 : 232), x, standingY + Font.getFontSpacingY() + this.standingCursor.getHeight(), 1, 18);
         this.standingBarOutter.setTransform(2);
         this.standingBarOutter.setFrame(standing.isEnemy(row == 0 ? 1 : 3) ? 0 : (standing.isFriend(row == 0 ? 1 : 3) ? 1 : 2));
         this.standingBarOutter.setRefPixelPosition(x, standingY + this.standingBarOutter.getHeight());
         this.standingBarOutter.paint(GlobalStatus.graphics);
         x -= this.standingBarOutter.getWidth() + 1;
         this.standingBarInner.setTransform(2);
         this.standingBarInner.setRefPixelPosition(x, standingY + this.standingBarOutter.getHeight());
         this.standingBarInner.paint(GlobalStatus.graphics);
         x = (GlobalStatus.screenWidth >> 1)
            - (int)(standing.getStanding(row == 0 ? 0 : 1) / 100.0F * (this.standingBarOutter.getWidth() + 1 + this.standingBarInner.getWidth()));
         this.standingCursor.setRefPixelPosition(x, standingY + this.standingBarOutter.getHeight());
         this.standingCursor.paint(GlobalStatus.graphics);
         standingY += 3 * Font.getFontSpacingY() + 4;
      }
   }

   private void drawStatistics() {
      this.statsRightColumn[PLAYING_TIME_ROW] = Time.timeToHMS(Status.getPlayingTime());
      int y = this.scrollPos + 2;
      for (int row = 0; row < this.statsLeftColumn.length; row++) {
         Font.drawString(this.statsLeftColumn[row], this.posX + 2, y, 1, 17);
         Font.drawString(this.statsRightColumn[row], this.posX + this.width, y, 0, 18);
         y += Font.getFontSpacingY() + 2;
      }
   }

   private void drawPageScroll() {
      int x = this.posX + this.width + 2;
      int offset = (int)((float)(this.posY - this.scrollPos) / (this.height - this.scrollRows) * (this.scrollRows - this.scrollThumbSize));
      int y = this.posY + offset;
      int bottom = y + this.scrollThumbSize - 1;
      GlobalStatus.graphics.setColor(Layout.uiInnerOutlineColor);
      GlobalStatus.graphics.drawLine(x + 1, this.posY, x + 1, this.posY + this.scrollRows - 1);
      GlobalStatus.graphics.setColor(-35072);
      GlobalStatus.graphics.fillRect(x, y, 3, this.scrollThumbSize);
      GlobalStatus.graphics.setColor(-4827904);
      GlobalStatus.graphics.drawLine(x, y + 1, x, bottom - 1);
      GlobalStatus.graphics.drawLine(x, bottom, x + 1, bottom);
      GlobalStatus.graphics.setColor(-11520);
      GlobalStatus.graphics.drawLine(x + 1, y + 1, x + 1, bottom - 1);
      GlobalStatus.graphics.setColor(Layout.uiInnerOutlineColor);
   }
}
