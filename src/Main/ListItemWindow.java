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
      String var19 = "";
      if (!var1.isItem() && !var1.isBluePrint() && !var1.isPendingProduct()) {
         if (var1.isShip()) {
            String var11 = var9 + GlobalStatus.gameText.getText(60);
            String var21 = var19 + var1.ship.getBaseHP();
            String var12 = var11 + "\n" + GlobalStatus.gameText.getText(61);
            String var22 = var21 + "\n" + var1.ship.getBaseLoad();
            String var13 = var12 + "\n" + GlobalStatus.gameText.getText(123);
            String var23 = var22 + "\n" + var1.ship.getSlots(0);
            String var14 = var13 + "\n" + GlobalStatus.gameText.getText(124);
            String var24 = var23 + "\n" + var1.ship.getSlots(1);
            String var15 = var14 + "\n" + GlobalStatus.gameText.getText(125);
            String var25 = var24 + "\n" + var1.ship.getSlots(2);
            String var16 = var15 + "\n" + GlobalStatus.gameText.getText(127);
            String var26 = var25 + "\n" + var1.ship.getSlots(3);
            String var17 = var16 + "\n" + GlobalStatus.gameText.getText(59);
            String var27 = var26 + "\n" + (int)(var1.ship.getHandling() * 100.0F);
            String var18 = var17 + "\n" + GlobalStatus.gameText.getText(36);
            String var28 = var27 + "\n" + Layout.formatCredits(var1.getPrice());
            this.textBox.setText(var18);
            this.highlightedText.setText(var28);
            this.yaw = 1900.0F;
            this.pitch = 0.0F;
            this.speedPitchDown = 0.0F;
            this.speedPitchUp = 0.0F;
            this.speedYawCCW = 0.0F;
            this.speedYawCW = 0.0F;
         }
      } else {
         Item var29 = var1.isItem()
            ? var1.item
            : (var1.isBluePrint() ? Globals.getItems()[var1.bluePrint.getIndex()] : Globals.getItems()[var1.producedGood.index]);

         for (int var30 = 0; var30 < 37; var30++) {
            boolean hidden = false;

            for (int var8 = 0; var8 < this.LISTITEMWINDOW_HIDDEN_ATTRIBUTES.length; var8++) {
               if (this.LISTITEMWINDOW_HIDDEN_ATTRIBUTES[var8] == var30) {
                  hidden = true;
                  break;
               }
            }

            int var37;
            if (!hidden && (var37 = var29.getAttribute(var30)) != -979797979 && (var30 != 17 || var29.getSort() != Item.SORT_SHIELD)) {
               if (!var9.equals("")) {
                  var9 = var9 + "\n";
                  var19 = var19 + "\n";
               }

               var9 = var9 + equipmentStatLabel(GlobalStatus.gameText, GameText.LISTITEMWINDOW_KEY_TEXT_IDS[var30], var29, var30);
               if (var30 == 29 || var30 == 28) {
                  var19 = var19 + GlobalStatus.gameText.getText(var37 == 0 ? 39 : 38);
               } else if (var30 == 21) {
                  var19 = var19 + GlobalStatus.gameText.getText(var37 == 0 ? 39 : 38);
               } else if (var30 == 2) {
                  var19 = var19 + GlobalStatus.gameText.getText(var37 + 98);
               } else {
                  label137: {
                     int var10000;
                     if (var30 == 13) {
                        var10000 = var37 * 250;
                     } else {
                        if (var30 != 12) {
                           break label137;
                        }

                        int var38 = (int)(var37 / 3600.0F * (var29.getAttribute(13) * 250));
                        int remainder = var38 % 100;
                        var10000 = (var38 + remainder) % 100 == 0 ? var38 + remainder : var38 - remainder;
                     }

                     var37 = var10000;
                  }

                  var19 = appendEquipmentValue(new StringBuffer().append(var19), var37, var30).toString();
                  if (this._LISTITEMWINDOW_UNITS[var30] != null) {
                     var19 = var19 + this._LISTITEMWINDOW_UNITS[var30];
                  }
               }
            }
         }

         String var10 = recoveryRows(var29, false, var9);
         String var20 = recoveryRows(var29, true, var19);
         if (!var1.isBluePrint() && !var1.isPendingProduct() && var6) {
            var10 = var10 + "\n" + GlobalStatus.gameText.getText(36);
            var20 = var20 + "\n" + Layout.formatCredits(var29.getSinglePrice());
         }

         if (var1.isItem()) {
            Object var31 = null;
            SolarSystem[] var35 = FileRead.loadSystemsBinary();
            if (Status.lowestItemPrices[var1.getIndex()] > 0) {
               if (Status.lowestItemPriceSystems[var1.getIndex()] == Status.getSystem().getId()) {
                  this.lowPriceSysRow = GlobalStatus.gameText.getText(95);
               } else {
                  this.lowPriceSysRow = GlobalStatus.gameText.getText(93);
               }

               this.lowPriceSysRow = Status.replaceTokens(this.lowPriceSysRow, Status.lowestItemPrices[var1.getIndex()] + "", "#C");
               this.lowPriceSysRow = Status.replaceTokens(this.lowPriceSysRow, var35[Status.lowestItemPriceSystems[var1.getIndex()]].getName(), "#S");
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
               this.highPriceSysRow = Status.replaceTokens(this.highPriceSysRow, var35[Status.highestItemPriceSystems[var1.getIndex()]].getName(), "#S");
            } else {
               this.highPriceSysRow = null;
            }

            String var39 = itemDescription(GlobalStatus.gameText, this.descriptions, var1.getIndex());
            var10 = var10 + "\n\n" + var39;
            if (this.lowPriceSysRow != null) {
               var10 = var10 + "\n\n" + this.lowPriceSysRow;
            }

            if (this.highPriceSysRow != null) {
               var10 = var10 + "\n\n" + this.highPriceSysRow;
            }
         } else if (var1.isBluePrint() || var1.isPendingProduct()) {
            String var32 = itemDescription(GlobalStatus.gameText, this.descriptions, var1.getIndex());
            var10 = var10 + "\n\n" + var32;
         }

         this.textBox.setText(var10);
         this.highlightedText.setText(var20);
         int var33 = this.textBox.getTextHeight_() - this.highlightedText.getTextHeight_();

         for (int var36 = 0; var36 < var33; var36++) {
            var20 = var20 + "\n";
         }

         this.highlightedText.setText(var20);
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
         ImageFactory.drawWideItem(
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
         Font.drawString(GlobalStatus.gameText.particleItemName(569 + var1.getIndex()), 5 + GoF2.ModConfig.CELL_WIDTH + 5, 18, 1);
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

   private static String itemDescription(GameText var0, short[] var1, int var2) {
      if (var2 == GoF2.ModConfig.SHIELD_ID) {
         return GoF2.ModConfig.SHIELD_DESCRIPTION;
      } else {
         return var2 >= 165 && var2 <= 174
            ? "A pure crafting material mined from class A asteroid cores. One ton can also be refined from 30 tons of matching ore at a station."
            : var0.getText(var1[var2]);
      }
   }

   private static String recoveryRows(Item var0, boolean var1, String var2) {
      int var3 = var0.getSort();
      int var4;
      int var5;
      if (var3 == 9) {
         var4 = var0.getAttribute(Item.ATTR_SHIELD_RECHARGE_MS);
         if (var4 <= 0) {
            return var2;
         }

         var5 = var0.getAttribute(Item.ATTR_SHIELD_CAPACITY);
         if (var5 <= 0) {
            return var2;
         }
      } else if (var3 == 15) {
         var4 = 0;
         var5 = 0;
      } else {
         if (var3 != 19) {
            return var2;
         }

         var4 = Item.coreYield(var0);
         var5 = 0;
      }

      StringBuffer var10000 = new StringBuffer().append(var2);
      if (var2.length() != 0) {
         var10000 = var10000.append("\n");
      }

      if (var3 == 9) {
         if (!var1) {
            return var10000.append("Recharge time\nLoading speed").toString();
         } else {
            var10000 = var10000.append(var4).append(" ms\n");
            int var6 = (var5 * 100000 + var4 / 2) / var4;
            StringBuffer var9 = var10000.append(var6 / 100).append(".");
            int var7 = var6 % 100;
            if (var7 < 10) {
               var9 = var9.append("0");
            }

            return var9.append(var7).append(" /s").toString();
         }
      } else if (var3 == 19) {
         return !var1 ? var10000.append("Core Yield").toString() : var10000.append(var4).toString();
      } else {
         return !var1 ? var10000.append("Hull repair\nArmor repair").toString() : var10000.append("1.67 /s\n1.00 /s").toString();
      }
   }

   private static String equipmentStatLabel(GameText var0, int var1, Item var2, int var3) {
      return var3 != 11 && var3 != 24 && (var3 != 34 || var2.getSort() != Item.SORT_CLOAK) ? var0.getText(var1) : "Recharge time";
   }

   private static StringBuffer appendEquipmentValue(StringBuffer var0, int var1, int var2) {
      if (var1 > 0 && (var2 == 20 || var2 == 23 || var2 == 26)) {
         var0.append("+");
      }

      return var0.append(var1);
   }
}
