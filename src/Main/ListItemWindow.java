package Main;

import AE.Camera;
import AE.GlobalStatus;
import AE.Group;
import AE.PaintCanvas.Font;
import AE.PaintCanvas.ImageFactory;
import GoF2.FileRead;
import GoF2.GameText;
import GoF2.Globals;
import GoF2.Item;
import GoF2.Layout;
import GoF2.ListItem;
import GoF2.Ship;
import GoF2.SolarSystem;
import GoF2.Status;
import GoF2.TextBox;
import javax.microedition.lcdui.Image;

public final class ListItemWindow {
   private final short[] descriptions = new short[]{
      327,
      327,
      327,
      327,
      327,
      327,
      327,
      327,
      328,
      329,
      329,
      330,
      331,
      331,
      331,
      331,
      331,
      331,
      331,
      331,
      331,
      331,
      332,
      332,
      333,
      334,
      335,
      336,
      337,
      337,
      337,
      338,
      338,
      339,
      340,
      340,
      341,
      342,
      341,
      343,
      343,
      344,
      344,
      344,
      345,
      346,
      347,
      348,
      348,
      348,
      349,
      349,
      349,
      349,
      350,
      351,
      351,
      351,
      352,
      353,
      0,
      0,
      0,
      354,
      354,
      354,
      354,
      355,
      356,
      356,
      356,
      357,
      357,
      357,
      358,
      359,
      360,
      360,
      360,
      360,
      361,
      362,
      362,
      362,
      362,
      363,
      364,
      364,
      364,
      364,
      365,
      366,
      366,
      366,
      367,
      367,
      368,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      369,
      370,
      370,
      370,
      370,
      370,
      370,
      370,
      370,
      370,
      370,
      370,
      370,
      370,
      370,
      370,
      370,
      370,
      370,
      370,
      370,
      370,
      370,
      371,
      371,
      371,
      371,
      371,
      371,
      371,
      371,
      371,
      371,
      371,
      372,
      372,
      372,
      372,
      372,
      372,
      372,
      372,
      372,
      372,
      372
   };
   private final short[] LISTITEMWINDOW_HIDDEN_ATTRIBUTES = new short[]{0, 1, 4, 5, 6, 7, 8, 35, 36};
   private final String[] _LISTITEMWINDOW_UNITS = new String[]{
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      null,
      "ms",
      "m",
      "km/h",
      "m",
      null,
      null,
      "ms",
      null,
      "%",
      "%",
      null,
      "ms",
      "%",
      "ms",
      "ms",
      "%",
      "ms",
      null,
      null,
      "%",
      "%",
      null,
      "ms",
      "ms",
      null,
      null
   };
   private ListItem contextItem;
   private Image items;
   private Image itemTypes;
   private Image ships;
   private Image shipsColor;
   private TextBox textBox = new TextBox(10, 40, GlobalStatus.screenWidth - 20, GlobalStatus.screenHeight - 40 - 16 - 20, "");
   private TextBox highlightedText;
   private boolean show3DShip;
   private Camera shipPreviewCam;
   private Camera lastCam;
   private Group ship;
   private float yaw;
   private float pitch;
   private float speedPitchDown;
   private float speedPitchUp;
   private float speedYawCCW;
   private float speedYawCW;
   private String lowPriceSysRow;
   private String highPriceSysRow;

   public ListItemWindow() {
      this.textBox.setFont(1);
      this.highlightedText = new TextBox(10, 40, GlobalStatus.screenWidth - 20, GlobalStatus.screenHeight - 40 - 16 - 20, "");
      this.highlightedText.setHide(true);
      this.highlightedText.setFont(0);
   }

   public final void setup(ListItem var1, Image var2, Image var3, Image var4, Image var5, boolean var6) {
      this.contextItem = var1;
      this.items = var2;
      this.itemTypes = var3;
      this.ships = var4;
      this.shipsColor = var5;
      String var9 = "";
      String var18 = "";
      if (!var1.isItem() && !var1.isBluePrint() && !var1.isPendingProduct()) {
         if (var1.isShip()) {
            String var10 = var9 + GlobalStatus.gameText.getText(60);
            String var19 = var18 + var1.ship.getBaseHP();
            String var11 = var10 + "\n" + GlobalStatus.gameText.getText(61);
            String var20 = var19 + "\n" + var1.ship.getBaseLoad();
            String var12 = var11 + "\n" + GlobalStatus.gameText.getText(123);
            String var21 = var20 + "\n" + var1.ship.getSlots(0);
            String var13 = var12 + "\n" + GlobalStatus.gameText.getText(124);
            String var22 = var21 + "\n" + var1.ship.getSlots(1);
            String var14 = var13 + "\n" + GlobalStatus.gameText.getText(125);
            String var23 = var22 + "\n" + var1.ship.getSlots(2);
            String var15 = var14 + "\n" + GlobalStatus.gameText.getText(127);
            String var24 = var23 + "\n" + var1.ship.getSlots(3);
            String var16 = var15 + "\n" + GlobalStatus.gameText.getText(59);
            String var25 = var24 + "\n" + (int)(var1.ship.getHandling() * 100.0F);
            String var17 = var16 + "\n" + GlobalStatus.gameText.getText(36);
            String var26 = var25 + "\n" + Layout.formatCredits(var1.getPrice());
            this.textBox.setText(var17);
            this.highlightedText.setText(var26);
            this.yaw = 1900.0F;
            this.pitch = 0.0F;
            this.speedPitchDown = 0.0F;
            this.speedPitchUp = 0.0F;
            this.speedYawCCW = 0.0F;
            this.speedYawCW = 0.0F;
         }
      } else {
         Item var27 = var1.isItem()
            ? var1.item
            : (var1.isBluePrint() ? Globals.getItems()[var1.bluePrint.getIndex()] : Globals.getItems()[var1.producedGood.index]);

         for (int var28 = 0; var28 < 37; var28++) {
            boolean hidden = false;

            for (int var8 = 0; var8 < this.LISTITEMWINDOW_HIDDEN_ATTRIBUTES.length; var8++) {
               if (this.LISTITEMWINDOW_HIDDEN_ATTRIBUTES[var8] == var28) {
                  hidden = true;
                  break;
               }
            }

            int var35;
            if (!hidden && (var35 = var27.getAttribute(var28)) != -979797979) {
               if (!var9.equals("")) {
                  var9 = var9 + "\n";
                  var18 = var18 + "\n";
               }

               var9 = var9 + GlobalStatus.gameText.getText(GameText.LISTITEMWINDOW_KEY_TEXT_IDS[var28]);
               if (var28 == 29 || var28 == 28) {
                  var18 = var18 + GlobalStatus.gameText.getText(var35 == 0 ? 39 : 38);
               } else if (var28 == 21) {
                  var18 = var18 + GlobalStatus.gameText.getText(var35 == 0 ? 39 : 38);
               } else if (var28 == 2) {
                  var18 = var18 + GlobalStatus.gameText.getText(var35 + 98);
               } else {
                  label135: {
                     int var10000;
                     if (var28 == 13) {
                        var10000 = var35 * 250;
                     } else {
                        if (var28 != 12) {
                           break label135;
                        }

                        int var36 = (int)(var35 / 3600.0F * (var27.getAttribute(13) * 250));
                        int remainder = var36 % 100;
                        var10000 = (var36 + remainder) % 100 == 0 ? var36 + remainder : var36 - remainder;
                     }

                     var35 = var10000;
                  }

                  var18 = var18 + var35;
                  if (this._LISTITEMWINDOW_UNITS[var28] != null) {
                     var18 = var18 + this._LISTITEMWINDOW_UNITS[var28];
                  }
               }
            }
         }

         if (!var1.isBluePrint() && !var1.isPendingProduct() && var6) {
            var9 = var9 + "\n" + GlobalStatus.gameText.getText(36);
            var18 = var18 + "\n" + Layout.formatCredits(var27.getSinglePrice());
         }

         if (var1.isItem()) {
            new FileRead();
            Object var29 = null;
            SolarSystem[] var33 = FileRead.loadSystemsBinary();
            if (Status.lowestItemPrices[var1.getIndex()] > 0) {
               if (Status.lowestItemPriceSystems[var1.getIndex()] == Status.getSystem().getId()) {
                  this.lowPriceSysRow = GlobalStatus.gameText.getText(95);
               } else {
                  this.lowPriceSysRow = GlobalStatus.gameText.getText(93);
               }

               this.lowPriceSysRow = Status.replaceTokens(this.lowPriceSysRow, Status.lowestItemPrices[var1.getIndex()] + "", "#C");
               this.lowPriceSysRow = Status.replaceTokens(this.lowPriceSysRow, var33[Status.lowestItemPriceSystems[var1.getIndex()]].getName(), "#S");
            } else {
               this.lowPriceSysRow = null;
            }

            if (Status.highestItemPrices[var1.getIndex()] > 0) {
               if (Status.highestItemPriceSystems[var1.getIndex()] == Status.getSystem().getId()) {
                  this.highPriceSysRow = GlobalStatus.gameText.getText(96);
               } else {
                  this.highPriceSysRow = GlobalStatus.gameText.getText(94);
               }

               this.highPriceSysRow = Status.replaceTokens(this.highPriceSysRow, Status.highestItemPrices[var1.getIndex()] + "", "#C");
               this.highPriceSysRow = Status.replaceTokens(this.highPriceSysRow, var33[Status.highestItemPriceSystems[var1.getIndex()]].getName(), "#S");
            } else {
               this.highPriceSysRow = null;
            }

            String var37 = GlobalStatus.gameText.getText(this.descriptions[var1.getIndex()]);
            var9 = var9 + "\n\n" + var37;
            if (this.lowPriceSysRow != null) {
               var9 = var9 + "\n\n" + this.lowPriceSysRow;
            }

            if (this.highPriceSysRow != null) {
               var9 = var9 + "\n\n" + this.highPriceSysRow;
            }
         } else if (var1.isBluePrint() || var1.isPendingProduct()) {
            String var30 = GlobalStatus.gameText.getText(this.descriptions[var1.getIndex()]);
            var9 = var9 + "\n\n" + var30;
         }

         this.textBox.setText(var9);
         this.highlightedText.setText(var18);
         int var31 = this.textBox.getTextHeight_() - this.highlightedText.getTextHeight_();

         for (int var34 = 0; var34 < var31; var34++) {
            var18 = var18 + "\n";
         }

         this.highlightedText.setText(var18);
      }
   }

   public final void scrollDown(int var1) {
      this.textBox.scrollDown(var1);
      this.highlightedText.scrollDown(var1);
   }

   public final void scrollUp(int var1) {
      this.textBox.scrollUp(var1);
      this.highlightedText.scrollUp(var1);
   }

   public final boolean shows3DShip() {
      return this.show3DShip;
   }

   public final void draw() {
      if (!this.show3DShip) {
         Layout.drawBG();
         Layout.drawWindowFrame(GlobalStatus.gameText.getText(212));
      }

      if (!this.contextItem.isItem() && !this.contextItem.isBluePrint() && !this.contextItem.isPendingProduct()) {
         if (this.contextItem.isShip()) {
            ImageFactory.drawShip(this.contextItem.ship.getIndex(), this.contextItem.ship.getRace(), this.ships, this.shipsColor, 5, 27, 6);
            Font.drawString(GlobalStatus.gameText.getText(532 + this.contextItem.ship.getIndex()), 5 + ImageFactory.faceWidth + 5, 21, 1);
         }
      } else {
         Item var1;
         ImageFactory.drawItem(
            (var1 = this.contextItem.isItem()
                  ? this.contextItem.item
                  : (
                     this.contextItem.isBluePrint()
                        ? Globals.getItems()[this.contextItem.bluePrint.getIndex()]
                        : Globals.getItems()[this.contextItem.producedGood.index]
                  ))
               .getIndex(),
            var1.getType(),
            this.items,
            this.itemTypes,
            5,
            27,
            6
         );
         Font.drawString(GlobalStatus.gameText.getText(569 + var1.getIndex()), 5 + ImageFactory.itemFrameWidth + 5, 18, 1);
      }

      this.textBox.draw();
      this.highlightedText.draw();
   }

   public final void updateRotation(int var1, int var2) {
      if (this.show3DShip) {
         if ((var1 & 4) != 0) {
            this.speedYawCCW = var2;
         } else {
            this.speedYawCCW *= 0.9F;
         }

         if ((var1 & 32) != 0) {
            this.speedYawCW = var2;
         } else {
            this.speedYawCW *= 0.9F;
         }

         if ((var1 & 64) != 0) {
            this.speedPitchDown = var2;
         } else {
            this.speedPitchDown *= 0.9F;
         }

         if ((var1 & 2) != 0) {
            this.speedPitchUp = var2;
         } else {
            this.speedPitchUp *= 0.9F;
         }

         this.pitch = this.pitch + (this.speedPitchDown - this.speedPitchUp);
         if (this.pitch > 768.0F) {
            this.pitch = 768.0F;
         } else if (this.pitch < -256.0F) {
            this.pitch = -256.0F;
         }

         this.yaw = this.yaw + (this.speedYawCCW - this.speedYawCW);
      }
   }

   public final void updateCamera_(boolean var1) {
      this.show3DShip = var1;
      if (var1) {
         this.lastCam = GlobalStatus.renderer.getCamera();
         this.shipPreviewCam = Camera.create(GlobalStatus.screenWidth, GlobalStatus.screenHeight, 1000, 10, 31768);
         this.shipPreviewCam.translate(0, 400, -Ship.SHIP_PREVIEW_SCALING[this.contextItem.getIndex()]);
         this.shipPreviewCam.rotateEuler(256, 2048, 0);
         new Group();
         Object var2 = null;
         Group var3;
         (var3 = Globals.getShipGroup(this.contextItem.getIndex(), this.contextItem.ship.getRace()))
            .translate(0, 0, Ship.SHIP_HANGAR_OFFSETS[this.contextItem.getIndex()]);
         this.ship = new Group();
         this.ship.uniqueAppend_(var3);
      } else {
         if (this.lastCam != null) {
            GlobalStatus.renderer.setActiveCamera(this.lastCam);
         }
      }
   }

   public final void render() {
      this.ship.setRotation((int)this.pitch, (int)this.yaw, 0);
      Layout.drawBG();

      try {
         GlobalStatus.renderer.setActiveCamera(this.shipPreviewCam);
         GlobalStatus.graphics3D.bindTarget(GlobalStatus.graphics);
         GlobalStatus.renderer.drawNodeInVF(this.ship);
         GlobalStatus.renderer.renderFrame(System.currentTimeMillis());
         GlobalStatus.graphics3D.clear();
         GlobalStatus.graphics3D.releaseTarget(GlobalStatus.graphics);
      } catch (Exception var2) {
         GlobalStatus.graphics3D.releaseTarget(GlobalStatus.graphics);
         var2.printStackTrace();
      }

      Layout.drawNonFullScreenWindow(GlobalStatus.gameText.getText(212), false);
   }
}
