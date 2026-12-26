package Main;

import AE.AEFile;
import AE.GlobalStatus;
import AE.PaintCanvas.Font;
import AE.PaintCanvas.ImageFactory;
import GoF2.BluePrint;
import GoF2.Globals;
import GoF2.Item;
import GoF2.Layout;
import GoF2.ListItem;
import GoF2.Popup;
import GoF2.ProducedGood;
import GoF2.Ship;
import GoF2.Status;
import javax.microedition.lcdui.Image;

public class HangarList extends TabbedWindow_ {
   public Image itemTypes;
   public Image items;
   public Image ships;
   public Image shipsColor;
   protected String unused_2_;
   private Image raceLogo;
   private Image itemTypesSel;
   private boolean trading_ = false;
   public boolean popupOpen;
   private Popup popup = new Popup();
   private int[] stationItemTypeCounts;
   private int shipLoad;
   private Item[] stationItems;
   private BluePrint bluePrint;
   private int mountingSlot;
   private int preMountingScrollPos;
   private boolean isIngredientShippingPopup;
   private boolean isShipBuyPopup;
   private int amountToPutInBluePrint;
   private int lastStationAmount;
   private int lastOnShipAmount;
   private int lastBluePrintAmount;
   private int credits;
   private int lastShipLoad;

   public HangarList(String[] var1, String var2) {
      this(0, 0, GlobalStatus.screenWidth, GlobalStatus.screenHeight, var1, var2);
   }

   private HangarList(int var1, int var2, int var3, int var4, String[] var5, String var6) {
      super(0, 0, var3, var4, var5, var6);
      if (this.raceLogo == null) {
         this.raceLogo = AEFile.loadImage("/data/interface/logo_" + Status.getSystem().getRace() + "_relief.png", true);
      }
   }

   public final void OnRelease() {
      this.items = null;
      this.itemTypes = null;
      this.ships = null;
      this.stationItems = null;
   }

   public final void initShipTab(Ship var1) {
      Object var2 = null;
      if (this.items == null) {
         try {
            var2 = "/data/interface/items.png";
            this.items = AEFile.loadImage("/data/interface/items.png", true);
            var2 = "/data/interface/item_types.png";
            this.itemTypes = AEFile.loadImage("/data/interface/item_types.png", true);
            var2 = "/data/interface/item_types_sel.png";
            this.itemTypesSel = AEFile.loadImage("/data/interface/item_types_sel.png", true);
            var2 = "/data/interface/ships.png";
            this.ships = AEFile.loadImage("/data/interface/ships.png", true);
            var2 = "/data/interface/ships_color.png";
            this.shipsColor = AEFile.loadImage("/data/interface/ships_color.png", true);
         } catch (Exception var7) {
            var7.printStackTrace();
         }
      }

      var2 = new ListItem[var1.getEquipment().length + 2 + var1.getSlotTypes()];
      int var3 = 0;
      var3++;
      ((Object[])var2)[0] = new ListItem(GlobalStatus.gameText.getText(77));
      var3++;
      ((Object[])var2)[1] = new ListItem(var1);

      for (int var4 = 0; var4 < 4; var4++) {
         if (var1.getSlots(var4) > 0) {
            ((Object[])var2)[var3++] = new ListItem(GlobalStatus.gameText.getText(var4 == 0 ? 123 : (var4 == 1 ? 124 : (var4 == 2 ? 125 : 127))), var4);
            Item[] var5 = var1.getEquipment(var4);

            for (int var6 = 0; var6 < var5.length; ((ListItem)((Object[])var2)[var3 - 1]).inTabIndex = var6++) {
               if (var5[var6] != null) {
                  ((Object[])var2)[var3++] = new ListItem(var5[var6]);
               } else {
                  ((Object[])var2)[var3++] = new ListItem(var4);
               }
            }
         }
      }

      this.perTabEntries[0] = (Object[])var2;
      if (this.perTabEntries[0] == null) {
         this.listsLengths[0] = 0;
      } else if (this.perTabEntries[0].length == 0) {
         this.perTabEntries[0] = null;
         this.listsLengths[0] = 0;
      } else {
         this.listsLengths[0] = this.perTabEntries[0].length;
      }

      this.displayedEntriesCount = this.perTabEntries[0].length;
      this.listsLengths[0] = this.displayedEntriesCount;
      this.updateScroll();
   }

   public final void initBlueprintTab(BluePrint[] var1) {
      if (var1 != null) {
         int var2 = 1;

         for (int var3 = 0; var3 < var1.length; var3++) {
            BluePrint var4;
            if ((var4 = var1[var3]).unlocked) {
               var2++;
            }
         }

         int var10 = var2;
         boolean var5 = true;
         ProducedGood[] var6;
         if ((var6 = Status.getWaitingGoods()) != null) {
            for (int var7 = 0; var7 < var6.length; var7++) {
               if (var6[var7] != null) {
                  var2++;
               }
            }

            if (var2 > var10) {
               var2++;
               var5 = false;
            }
         }

         ListItem[] var14;
         (var14 = new ListItem[var2])[0] = new ListItem(GlobalStatus.gameText.getText(131));
         int var8 = 1;

         for (int var11 = 0; var11 < var1.length; var11++) {
            BluePrint var13;
            if ((var13 = var1[var11]).unlocked) {
               var14[var8++] = new ListItem(var1[var11]);
            }
         }

         if (!var5) {
            var14[var8++] = new ListItem(GlobalStatus.gameText.getText(132));

            for (int var12 = 0; var12 < var6.length; var12++) {
               if (var6[var12] != null) {
                  var14[var8++] = new ListItem(var6[var12]);
               }
            }
         }

         super.setEntries(2, var14);
         this.displayedEntriesCount = this.perTabEntries[2].length;
         this.listsLengths[2] = this.displayedEntriesCount;
         this.updateScroll();
      }
   }

   public final void initShopTab(Item[] var1) {
      Item[] var6 = displayOrder(var1);
      this.stationItems = var6;
      if (var6 != null) {
         this.stationItemTypeCounts = new int[5];

         for (int var2 = 0; var2 < var6.length; var2++) {
            this.stationItemTypeCounts[var6[var2].getType()]++;
         }

         int var7 = 0;

         for (int var3 = 0; var3 < this.stationItemTypeCounts.length; var3++) {
            if (this.stationItemTypeCounts[var3] > 0) {
               var7++;
            }
         }

         Ship[] var9;
         if ((var9 = Status.getStation().getShopShips()) != null) {
            var7 += 1 + var9.length;
         }

         ListItem[] var8 = new ListItem[var6.length + var7];
         int var4 = 0;
         if (var9 != null) {
            var4++;
            var8[0] = new ListItem(GlobalStatus.gameText.getText(68), -1);

            for (int var5 = 0; var5 < var9.length; var5++) {
               var8[var4++] = new ListItem(var9[var5]);
            }
         }

         for (int var12 = 0; var12 < 5; var12++) {
            int var10;
            if ((var10 = this.stationItemTypeCounts[var12]) > 0) {
               var8[var4++] = new ListItem(
                  GlobalStatus.gameText.getText(var12 == 0 ? 123 : (var12 == 1 ? 124 : (var12 == 2 ? 125 : (var12 == 3 ? 127 : 128)))), var12
               );

               for (int var11 = 0; var11 < var6.length; var11++) {
                  if (var6[var11].getType() == var12) {
                     var8[var4++] = new ListItem(var6[var11]);
                  }
               }
            }
         }

         super.setEntries(1, var8);
         this.shipLoad = Status.getShip().getCurrentLoad();
         this.displayedEntriesCount = this.perTabEntries[1].length;
         this.listsLengths[1] = this.displayedEntriesCount;
         this.updateScroll();
      }
   }

   private void initMountingWindow(ListItem var1) {
      this.perTabEntries[3] = null;
      this.listsLengths[3] = 0;
      boolean var2 = var1.isShip();
      int var3 = var1.medalTier;
      if (!var2 && !var1.isMedal__()) {
         var3 = var1.item.getType();
      }

      int var4 = 0;
      if (var2) {
         Ship[] var5;
         if ((var5 = Status.getStation().getShopShips()) != null) {
            var4 = var5.length;
         }
      } else {
         Item[] var11;
         if ((var11 = Status.getShip().getCargo()) != null) {
            for (int var6 = 0; var6 < var11.length; var6++) {
               if (var11[var6].getType() == var3) {
                  var4++;
               }
            }
         }
      }

      int var12 = !var2 && !var1.isMedal__() ? 2 : 0;
      int var14 = 2 + (var4 == 0 ? 2 : 1) + (var12 == 0 ? 0 : 1);
      ListItem[] var13;
      (var13 = new ListItem[var4 + var14 + var12])[0] = new ListItem(GlobalStatus.gameText.getText(135));
      var13[1] = new ListItem(var1);
      int var15 = 2;
      if (!var2 && !var1.isMedal__()) {
         var15++;
         var13[2] = new ListItem(GlobalStatus.gameText.getText(136));
         var15++;
         var13[3] = new ListItem(GlobalStatus.gameText.getText(137), true, 0);
         var15++;
         var13[4] = new ListItem(GlobalStatus.gameText.getText(138), true, 1);
      }

      var13[var15++] = new ListItem(var2 ? GlobalStatus.gameText.getText(140) : GlobalStatus.gameText.getText(139));
      if (var4 > 0) {
         if (var2) {
            Ship[] var7 = Status.getStation().getShopShips();

            for (int var9 = 0; var9 < var7.length; var9++) {
               var13[var15++] = new ListItem(var7[var9]);
            }
         } else {
            Item[] var8 = displayOrder(Status.getShip().getCargo());

            for (int var10 = 0; var10 < var8.length; var10++) {
               if (var8[var10].getType() == var3) {
                  var13[var15++] = new ListItem(var8[var10]);
               }
            }
         }
      } else {
         var13[var15] = new ListItem(GlobalStatus.gameText.getText(141), false, -1);
      }

      super.setEntries(3, var13);
      this.displayedEntriesCount = this.perTabEntries[3].length;
      this.listsLengths[3] = this.displayedEntriesCount;
      this.updateScroll();
   }

   private void fillIngredientsList(BluePrint var1) {
      this.bluePrint = var1;
      this.perTabEntries[4] = null;
      this.listsLengths[4] = 0;
      boolean var2 = false;
      Item[] var3 = Status.getShip().getCargo();
      Item[] var4 = Globals.getItems();
      int[] var9;
      ListItem[] var10 = new ListItem[(var9 = var1.getIngredientList()).length + 1];
      int var5 = 0;

      for (int var6 = 0; var6 < var9.length; var6++) {
         boolean var7 = false;
         if (var3 != null) {
            for (int var8 = 0; var8 < var3.length; var8++) {
               if (var3[var8].getIndex() == var9[var6]) {
                  var10[var5++] = new ListItem(var3[var8]);
                  var3[var8].setBlueprintAmount(0);
                  var7 = true;
                  break;
               }
            }
         }

         if (!var7) {
            var10[var5++] = new ListItem(var4[var9[var6]]);
            var4[var9[var6]].setBlueprintAmount(0);
         }
      }

      super.setEntries(4, var10);
      this.displayedEntriesCount = this.perTabEntries[4].length;
      this.listsLengths[4] = this.displayedEntriesCount;
      this.updateScroll();
   }

   public final boolean browsingInterrupted_() {
      return this.trading_ || this.popupOpen;
   }

   public final boolean isTrading() {
      return this.trading_;
   }

   public final void cancelTransaction(boolean var1) {
      if (this.trading_) {
         Item var2;
         (var2 = ((ListItem)this.perTabEntries[this.selectedTab][this.selectedEntry]).item).setStationAmount(this.lastStationAmount);
         var2.setAmount(this.lastOnShipAmount);
         var2.setBlueprintAmount(this.lastBluePrintAmount);
         Status.setCredits(this.credits);
         this.shipLoad = this.lastShipLoad;
      }

      this.lastStationAmount = 0;
      this.lastOnShipAmount = 0;
      this.lastBluePrintAmount = 0;
      this.trading_ = false;
   }

   public final void leftAction() {
      if (this.trading_ && !this.popupOpen) {
         if (this.selectedTab == 1) {
            int var1;
            if ((var1 = ((ListItem)this.perTabEntries[this.selectedTab][this.selectedEntry]).item.transaction(false)) > 0) {
               this.shipLoad--;
            }

            Status.changeCredits(var1);
         } else if (this.selectedTab == 4) {
            int var2;
            Item var4;
            if ((var2 = (var4 = ((ListItem)this.perTabEntries[this.selectedTab][this.selectedEntry]).item).transactionBlueprint(true)) > 0) {
               this.shipLoad--;
            } else if (var2 != 0) {
               this.amountToPutInBluePrint--;
            }

            Item[] var5;
            if ((var5 = Status.getShip().getCargo()) != null) {
               for (int var3 = 0; var3 < var5.length; var3++) {
                  if (var5[var3].getIndex() == var4.getIndex()) {
                     var5[var3].setAmount(var4.getAmount());
                     var5[var3].setBlueprintAmount(var4.getBlueprintAmount());
                  }
               }
            }
         }

         this.updateScroll();
      } else if (!this.popupOpen && this.selectedTab < 3) {
         super.leftAction();
      } else {
         if (this.popupOpen) {
            this.popup.left();
         }
      }
   }

   public final void rightAction() {
      if (this.trading_ && !this.popupOpen) {
         if (this.selectedTab == 1) {
            int var1;
            if ((var1 = ((ListItem)this.perTabEntries[this.selectedTab][this.selectedEntry]).item.transaction(true)) < 0) {
               this.shipLoad++;
            }

            Status.changeCredits(var1);
         } else if (this.selectedTab == 4) {
            Item var4;
            if ((var4 = ((ListItem)this.perTabEntries[this.selectedTab][this.selectedEntry]).item).getBlueprintAmount()
               < this.bluePrint.getRemainingAmount(var4.getIndex())) {
               int var2;
               if ((var2 = var4.transactionBlueprint(false)) < 0) {
                  this.shipLoad++;
               } else if (var2 != 0) {
                  this.amountToPutInBluePrint++;
               }
            }

            Item[] var5;
            if ((var5 = Status.getShip().getCargo()) != null) {
               for (int var3 = 0; var3 < var5.length; var3++) {
                  if (var5[var3].getIndex() == var4.getIndex()) {
                     var5[var3].setAmount(var4.getAmount());
                     var5[var3].setBlueprintAmount(var4.getBlueprintAmount());
                  }
               }
            }
         }

         this.updateScroll();
      } else {
         if (!this.popupOpen) {
            if (this.selectedTab < 2) {
               super.rightAction();
               return;
            }
         } else {
            this.popup.right();
         }
      }
   }

   public final void skipSell() {
      if (this.trading_) {
         for (int var1 = 0; var1 < 10; var1++) {
            this.leftAction();
         }
      }
   }

   public final void skipBuy() {
      if (this.trading_) {
         for (int var1 = 0; var1 < 10; var1++) {
            this.rightAction();
         }
      }
   }

   public final void scrollUp() {
      if (!this.trading_ && !this.popupOpen) {
         boolean var1 = false;
         int var2 = this.selectedEntry;

         for (int var3 = this.selectedEntry; var3 > 0; var3--) {
            if (((ListItem)this.perTabEntries[this.selectedTab][var3 - 1]).isSelectable) {
               var1 = true;
               break;
            }

            var2--;
         }

         if (this.selectedEntry == 0 || this.selectedEntry == 1 && !((ListItem)this.perTabEntries[this.selectedTab][0]).isSelectable) {
            var2 = this.listsLengths[this.selectedTab] - 1;
            this.selectedEntry = this.listsLengths[this.selectedTab] - 1;
            this.scrollPos = this.listsLengths[this.selectedTab] - this.displayedEntriesCount - 1;
         }

         if (var1) {
            super.scrollUp();
         }

         if (var2 > 0 && !((ListItem)this.perTabEntries[this.selectedTab][this.selectedEntry]).isSelectable) {
            this.scrollUp();
         }

         this.updateScroll();
      }
   }

   public final void scrollDown() {
      if (!this.trading_ && !this.popupOpen) {
         boolean var1 = false;
         int var2 = this.selectedEntry;

         for (int var3 = this.selectedEntry; var3 < this.listsLengths[this.selectedTab] - 1; var3++) {
            if (((ListItem)this.perTabEntries[this.selectedTab][var3 + 1]).isSelectable) {
               var1 = true;
               break;
            }

            var2++;
         }

         if (this.selectedEntry == this.listsLengths[this.selectedTab] - 1
            || this.selectedEntry == this.listsLengths[this.selectedTab] - 3
               && !((ListItem)this.perTabEntries[this.selectedTab][this.selectedEntry + 1]).isSelectable
               && !((ListItem)this.perTabEntries[this.selectedTab][this.selectedEntry + 2]).isSelectable) {
            var2 = 0;
            this.selectedEntry = 0;
            this.scrollPos = 0;
         }

         if (var1) {
            super.scrollDown();
         }

         if (var2 < this.listsLengths[this.selectedTab] - 1 && !((ListItem)this.perTabEntries[this.selectedTab][this.selectedEntry]).isSelectable) {
            this.scrollDown();
         }

         this.updateScroll();
      }
   }

   public final int selectItem() {
      if (this.popupOpen) {
         this.popupOpen = false;
         if (this.selectedTab == 1 && !this.isShipBuyPopup) {
            return 0;
         }

         if (this.trading_) {
            this.trading_ = this.popup.getChoice();
         }

         if (!this.isIngredientShippingPopup) {
            if (!this.isShipBuyPopup) {
               return 0;
            }

            this.isShipBuyPopup = false;
            this.popupOpen = false;
            if (this.popup.getChoice()) {
               ListItem var7 = (ListItem)this.perTabEntries[this.selectedTab][this.selectedEntry];
               Status.changeCredits(Status.getShip().getPrice() - var7.ship.getPrice());
               Ship var12;
               Item[] var17 = (var12 = Status.getShip()).getEquipment();
               Item[] var26 = var12.getCargo();
               Status.setShip(Globals.getShips()[var7.ship.getIndex()].cloneBase());
               Status.getShip().setRace(var7.ship.getRace());
               Status.getShip().adjustPrice();
               Status.getShip().setCargo(var26);
               if (var17 != null) {
                  for (int var32 = 0; var32 < var17.length; var32++) {
                     if (var17[var32] != null) {
                        Status.getShip().addCargo(var17[var32]);
                     }
                  }
               }

               Ship[] var33 = Status.getStation().getShopShips();

               for (int var37 = 0; var37 < var33.length; var37++) {
                  if (var33[var37].getIndex() == var7.ship.getIndex()) {
                     var33[var37] = Globals.getShips()[var12.getIndex()].cloneBase();
                     var33[var37].setRace(var12.getRace());
                     break;
                  }
               }

               this.initShipTab(Status.getShip());
               this.initShopTab(Item.combineItems(Status.getShip().getCargo(), Status.getStation().getShopItems()));
               this.setCurrentTab(0);
               String var38 = Status.replaceTokens(
                  new String(GlobalStatus.gameText.getText(143)), GlobalStatus.gameText.getText(532 + var7.ship.getIndex()), "#N"
               );
               this.popup.setAsWarning(var38);
               this.popupOpen = true;
               ((ModStation)GlobalStatus.scenes[1]).getCutScene().replacePlayerShip(Status.getShip().getIndex(), Status.getShip().getRace());
            }

            return 0;
         }

         this.isIngredientShippingPopup = false;
         if (this.popup.getChoice()) {
            if (!this.trading_) {
               Status.changeCredits(-((ListItem)this.perTabEntries[this.selectedTab][this.selectedEntry]).item.getBlueprintAmount() * 10);
               this.trading_ = true;
               int var2 = this.amountToPutInBluePrint;

               for (int var3 = 0; var3 < var2; var3++) {
                  this.leftAction();
               }

               this.trading_ = false;
               return 0;
            }
         } else {
            this.trading_ = true;
            this.cancelTransaction(false);
         }

         this.amountToPutInBluePrint = 0;
         this.trading_ = true;
      }

      if (this.perTabEntries[this.selectedTab] != null && this.perTabEntries[this.selectedTab][this.selectedEntry] != null) {
         ListItem var1 = (ListItem)this.perTabEntries[this.selectedTab][this.selectedEntry];
         if (this.selectedTab == 4
            && this.trading_
            && this.amountToPutInBluePrint > 0
            && !this.popupOpen
            && !this.bluePrint.isStarted()
            && this.bluePrint.getProductionStationId() != Status.getStation().getId()) {
            String var11 = Status.replaceTokens(
               Status.replaceTokens(new String(GlobalStatus.gameText.getText(142)), this.bluePrint.getProductionStationName(), "#S"),
               Layout.formatCredits(var1.item.getBlueprintAmount() * 10),
               "#C"
            );
            this.popup.set(var11, true);
            this.popupOpen = true;
            this.isIngredientShippingPopup = true;
            return 0;
         } else {
            if (this.selectedTab == 0) {
               this.mountingSlot = this.selectedEntry;
               this.preMountingScrollPos = this.scrollPos;
               this.initMountingWindow(var1);
               this.setCurrentTab(3);
               if (!GlobalStatus.itemMounting2HelpShown && var1.isMedal__()) {
                  this.popup.setAsWarning(GlobalStatus.gameText.getText(301));
                  GlobalStatus.itemMounting2HelpShown = true;
                  this.popupOpen = true;
               }
            } else if (this.selectedTab == 1) {
               if (var1.isShip()) {
                  if (var1.ship.getPrice() > Status.getCredits() + Status.getShip().getPrice()) {
                     this.popup
                        .setAsWarning(
                           Status.replaceTokens(
                              GlobalStatus.gameText.getText(83),
                              Layout.formatCredits(var1.getPrice() - Status.getCredits() - Status.getShip().getPrice()),
                              "#C"
                           )
                        );
                     this.popupOpen = true;
                     return 0;
                  }

                  if (Status.passengerCount > 0) {
                     this.popup.setAsWarning(GlobalStatus.gameText.getText(161));
                     this.popupOpen = true;
                     return 0;
                  }

                  this.isShipBuyPopup = true;
                  this.popup.set(GlobalStatus.gameText.getText(144), true);
                  this.popupOpen = true;
                  return 0;
               }

               if (var1.item.setUnsaleable()) {
                  this.popup.setAsWarning(GlobalStatus.gameText.getText(160));
                  this.popupOpen = true;
               } else if (var1.item.getAmount() == 0 && Status.getCredits() < var1.item.getSinglePrice()) {
                  this.popup
                     .setAsWarning(
                        Status.replaceTokens(GlobalStatus.gameText.getText(83), Layout.formatCredits(var1.item.getSinglePrice() - Status.getCredits()), "#C")
                     );
                  this.popupOpen = true;
               } else {
                  this.trading_ = !this.trading_;
                  if (!this.trading_) {
                     if (var1.isItem() && var1.item.getType() != 4 && !GlobalStatus.itemMountingHelpShown) {
                        this.popup.setAsWarning(GlobalStatus.gameText.getText(303));
                        GlobalStatus.itemMountingHelpShown = true;
                        this.popupOpen = true;
                     }

                     if (var1.getIndex() >= 132 && var1.getIndex() < 154) {
                        Status.drinkTypesPossesed[var1.getIndex() - 132] = true;
                     }

                     Item[] var10;
                     if (var1.isItem() && var1.item.getType() == 1 && var1.item.getAmount() > 0 && (var10 = Status.getShip().getEquipment(1)) != null) {
                        for (int var16 = 0; var16 < var10.length; var16++) {
                           Item var25;
                           if ((var25 = var10[var16]) != null && var25.getIndex() == var1.item.getIndex()) {
                              Item var31 = var1.item.makeItem(var1.item.getAmount() + var25.getAmount());
                              if (this.stationItems != null) {
                                 for (int var35 = 0; var35 < this.stationItems.length; var35++) {
                                    if (this.stationItems[var35].getIndex() == var31.getIndex()) {
                                       this.stationItems[var35].setAmount(0);
                                    }
                                 }
                              }

                              Status.getShip().setEquipment(var31, var16);
                              Status.getShip().removeCargo(var31.getIndex(), var31.getAmount());
                              this.initShipTab(Status.getShip());
                              String var36 = Status.replaceTokens(
                                 new String(GlobalStatus.gameText.getText(87)), GlobalStatus.gameText.particleItemName(569 + var31.getIndex()), "#N"
                              );
                              this.popup.setAsWarning(var36);
                              this.popupOpen = true;
                              break;
                           }
                        }
                     }

                     Status.getShip().setCargo(Item.extractItems(this.stationItems, true));
                     Status.getStation().setShopItems(Item.extractItems(this.stationItems, false));
                     this.initShopTab(Item.combineItems(Status.getShip().getCargo(), Status.getStation().getShopItems()));
                     this.updateScroll();
                  } else {
                     if (!GlobalStatus.buyingHelpShown) {
                        this.popup.setAsWarning(GlobalStatus.gameText.getText(302));
                        GlobalStatus.buyingHelpShown = true;
                        this.popupOpen = true;
                     }

                     this.lastStationAmount = var1.item.getStationAmount();
                     this.lastOnShipAmount = var1.item.getAmount();
                     this.credits = Status.getCredits();
                     this.lastShipLoad = this.shipLoad;
                  }
               }
            } else if (this.selectedTab == 2 && !var1.isPendingProduct()) {
               this.fillIngredientsList(var1.bluePrint);
               this.setCurrentTab(4);
            } else if (this.selectedTab == 3) {
               if (this.selectedEntry > 2) {
                  Item var8;
                  if ((var8 = ((ListItem)this.perTabEntries[this.selectedTab][1]).item) != null && var8.setUnsaleable()) {
                     this.popup.setAsWarning(GlobalStatus.gameText.getText(160));
                     this.popupOpen = true;
                     return 0;
                  }

                  if (var8 != null && var8.getSort() == Item.SORT_CABIN && Status.passengerCount > 0) {
                     this.popup.setAsWarning(GlobalStatus.gameText.getText(160));
                     this.popupOpen = true;
                     return 0;
                  }

                  if (var1.isShip()) {
                     if (var1.ship.getPrice() > Status.getCredits() + Status.getShip().getPrice()) {
                        this.popup
                           .setAsWarning(
                              Status.replaceTokens(
                                 GlobalStatus.gameText.getText(83),
                                 Layout.formatCredits(var1.getPrice() - Status.getCredits() - Status.getShip().getPrice()),
                                 "#C"
                              )
                           );
                        this.popupOpen = true;
                        return 0;
                     }

                     if (Status.passengerCount > 0) {
                        this.popup.setAsWarning(GlobalStatus.gameText.getText(161));
                        this.popupOpen = true;
                        return 0;
                     }

                     this.isShipBuyPopup = true;
                     this.popup.set(GlobalStatus.gameText.getText(144), true);
                     this.popupOpen = true;
                     return 0;
                  }

                  if (var1.isNonFancyHeader()) {
                     boolean var13 = var8.getType() == 1;
                     if (var1.isSellButton()) {
                        String var4 = Status.replaceTokens(
                           new String(GlobalStatus.gameText.getText(88)), GlobalStatus.gameText.particleItemName(569 + var8.getIndex()), "#N"
                        );
                        this.popup.setAsWarning(var4);
                        Item var5 = var8.makeItem(var13 ? var8.getAmount() : 1);
                        Status.getShip().addCargo(var5);
                        Status.getShip().freeSlot(var8);
                        this.initShipTab(Status.getShip());
                        this.initShopTab(Item.combineItems(Status.getShip().getCargo(), Status.getStation().getShopItems()));
                        this.setCurrentTab(0);
                     } else if (var1.isMoveToCargoButton()) {
                        String var18 = Status.replaceTokens(
                           new String(GlobalStatus.gameText.getText(86)), GlobalStatus.gameText.particleItemName(569 + var8.getIndex()), "#N"
                        );
                        this.popup.setAsWarning(var18);
                        Item var27 = var8.makeItem(var13 ? var8.getAmount() : 1);
                        Status.getStation().addItem(var27);
                        Status.changeCredits(var8.getTotalPrice());
                        Status.getShip().freeSlot(var8);
                        this.initShipTab(Status.getShip());
                        this.initShopTab(Item.combineItems(Status.getShip().getCargo(), Status.getStation().getShopItems()));
                        this.setCurrentTab(0);
                     }

                     this.popupOpen = true;
                  } else {
                     ListItem var14 = (ListItem)this.perTabEntries[this.selectedTab][1];
                     if (Status.getShip().getFirstEquipmentOfSort(var1.item.getSort()) != null
                        && !var1.item.canBeInstalledMultipleTimes()
                        && (!var14.isItem() || var14.item.getSort() != var1.item.getSort())) {
                        String var21 = new String(GlobalStatus.gameText.getText(164));
                        this.popup.setAsWarning(var21);
                        this.popupOpen = true;
                        return 0;
                     }

                     if (var14.isMedal__()) {
                        boolean var19 = var1.item.getType() == 1;
                        String var28 = Status.replaceTokens(
                           new String(GlobalStatus.gameText.getText(87)), GlobalStatus.gameText.particleItemName(569 + var1.item.getIndex()), "#N"
                        );
                        this.popup.setAsWarning(var28);
                        Item var6 = var1.item.makeItem(var19 ? var1.item.getAmount() : 1);
                        Status.getShip().setEquipment(var6, var14.inTabIndex);
                        Status.getShip().removeCargo(var6.getIndex(), var19 ? var6.getAmount() : 1);
                        this.initShipTab(Status.getShip());
                        this.initShopTab(Item.combineItems(Status.getShip().getCargo(), Status.getStation().getShopItems()));
                        this.setCurrentTab(0);
                     } else {
                        boolean var20 = var14.item.getType() == 1;
                        String var29 = Status.replaceTokens(
                           new String(GlobalStatus.gameText.getText(87)), GlobalStatus.gameText.particleItemName(569 + var1.item.getIndex()), "#N"
                        );
                        this.popup.setAsWarning(var29);
                        Item var34 = var14.item.makeItem(var20 ? var14.item.getAmount() : 1);
                        Status.getShip().addCargo(var34);
                        Status.getShip().freeSlot(var14.item, var14.inTabIndex);
                        Status.getShip().setEquipment(var1.item.makeItem(var20 ? var1.item.getAmount() : 1), var14.inTabIndex);
                        Status.getShip().removeCargo(var1.item.getIndex(), var20 ? var1.item.getAmount() : 1);
                        this.initShipTab(Status.getShip());
                        this.initShopTab(Item.combineItems(Status.getShip().getCargo(), Status.getStation().getShopItems()));
                        this.setCurrentTab(0);
                     }
                  }

                  this.selectedEntry = this.mountingSlot;
                  this.scrollPos = this.preMountingScrollPos;
               }
            } else if (this.selectedTab == 4) {
               if (this.trading_) {
                  boolean var9 = false;
                  boolean var15 = false;
                  this.bluePrint.startProduction(var1.item, var1.item.getBlueprintAmount(), Status.getStation().getId());
                  if (this.bluePrint.isComplete()) {
                     if (this.bluePrint.getProductionStationId() != Status.getStation().getId()) {
                        String var22 = Status.replaceTokens(
                           Status.replaceTokens(
                              new String(GlobalStatus.gameText.getText(89)), GlobalStatus.gameText.particleItemName(569 + this.bluePrint.getIndex()), "#N"
                           ),
                           this.bluePrint.getProductionStationName(),
                           "#S"
                        );
                        this.popup.setAsWarning(var22);
                        Status.appendProduced(this.bluePrint);
                        this.setCurrentTab(2);
                     } else {
                        String var23 = Status.replaceTokens(
                           new String(GlobalStatus.gameText.getText(90)), GlobalStatus.gameText.particleItemName(569 + this.bluePrint.getIndex()), "#N"
                        );
                        this.popup.setAsWarning(var23);
                        Item var30 = Globals.getItems()[this.bluePrint.getIndex()].makeItem(this.bluePrint.getTonsPerProduction2());
                        Status.getShip().addCargo(var30);
                        this.setCurrentTab(1);
                     }

                     var15 = true;
                     this.bluePrint.finishProduction();
                     var9 = true;
                  }

                  this.trading_ = false;
                  Status.getShip().setCargo(Item.extractItems(Status.getShip().getCargo(), true));
                  this.initShopTab(Item.combineItems(Status.getShip().getCargo(), Status.getStation().getShopItems()));
                  this.initBlueprintTab(Status.getBluePrints());
                  this.updateScroll();
                  if (var9) {
                     for (int var24 = 0; var24 < this.perTabEntries[this.selectedTab].length; var24++) {
                        this.scrollDown();
                        if (!((ListItem)this.perTabEntries[this.selectedTab][this.selectedEntry]).isBluePrint()
                           && ((ListItem)this.perTabEntries[this.selectedTab][this.selectedEntry]).getIndex() == this.bluePrint.getIndex()) {
                           break;
                        }
                     }
                  }

                  if (var15) {
                     this.popupOpen = true;
                  }

                  return 0;
               }

               this.amountToPutInBluePrint = 0;
               if (this.bluePrint.isStarted() && ((ListItem)this.perTabEntries[this.selectedTab][this.selectedEntry]).item.getAmount() > 0) {
                  this.popup.set(GlobalStatus.gameText.getText(91), true);
                  this.popupOpen = true;
               }

               this.lastBluePrintAmount = var1.item.getBlueprintAmount();
               this.lastOnShipAmount = var1.item.getAmount();
               this.credits = Status.getCredits();
               this.lastShipLoad = this.shipLoad;
               this.trading_ = !this.trading_;
            }

            return 0;
         }
      } else {
         return 0;
      }
   }

   public final void updateScroll() {
      if (this.perTabEntries.length >= 3) {
         if (this.selectedTab == 1) {
            this.itemListPosY = this.posY + 14 + this.tabHeight + this.rowHeight + 2;
         } else {
            this.itemListPosY = this.posY + 14 + this.tabHeight;
         }
      }

      super.updateScroll();
      if (this.listsLengths[this.selectedTab] > 0
         && this.selectedEntry == 0
         && (this.listsLengths[this.selectedTab] == 0 ? true : !((ListItem)this.perTabEntries[this.selectedTab][this.selectedEntry]).isSelectable)) {
         this.selectedEntry++;
         super.updateScroll();
      }
   }

   public void draw() {
      this.drawBG();
      Layout.drawFilledTitleBarWindow(this.titleBarText, this.posX, this.posY, this.width, this.height);
      GlobalStatus.graphics.drawImage(this.raceLogo, GlobalStatus.screenWidth - 20, GlobalStatus.screenHeight - 30 - 16, 40);
      if (this.selectedTab > 2) {
         this.tabHeight = 1;
      } else {
         this.tabHeight = Font.getFontSpacingY() + 4;
      }

      this.drawTabs();
      this.drawItems();
      this.drawScroll();
      if (this.popupOpen) {
         this.popup.draw();
      }
   }

   public void drawFrame() {
      GlobalStatus.graphics.setColor(Layout.uiOuterDownLeftOutlineInnerLabalBgColor);
      GlobalStatus.graphics.fillRect(this.posX + 2, this.posY + this.height - 14, this.width - 4, 12);
      GlobalStatus.graphics.setColor(0);
      GlobalStatus.graphics.drawLine(this.posX + 3, this.posY + this.height - 15, this.width - 3, this.posY + this.height - 15);
      GlobalStatus.graphics.drawLine(this.posX + 3, this.posY + this.height - 1, this.width - 3, this.posY + this.height - 1);
      GlobalStatus.graphics.drawRect(this.posX + 3, this.posY + this.height - 13, this.width - 6, 10);
      GlobalStatus.graphics.setColor(Layout.uiInnerOutlineColor);
      GlobalStatus.graphics.drawRect(this.posX + 2, this.posY + this.height - 14, this.width - 4, 12);
      boolean var1;
      if ((var1 = this.shipLoad > Status.getShip().getCargoPlus()) && Layout.quickClockHigh_() || !var1) {
         Font.drawString(this.shipLoad + "/" + Status.getShip().getCargoPlus() + "t", this.innerLeftMargin, this.posY + this.height - 14, var1 ? 2 : 1, 17);
      }

      Font.drawString(Layout.formatCredits(Status.getCredits()), this.posX + this.width - 3, this.posY + this.height - 13, 1, 18);
   }

   protected final void drawTabs() {
      if (!this.drawRefineryTabs()) {
         if (this.perTabEntries.length < 3) {
            super.drawTabs();
         } else {
            if (this.showTabs) {
               if (this.selectedTab > 2) {
                  return;
               }

               GlobalStatus.graphics.setColor(0);
               GlobalStatus.graphics.drawLine(this.posX + this.width / 3, this.posY + 14, this.posX + this.width / 3, this.posY + 14 + 14);
               GlobalStatus.graphics
                  .drawLine(this.posX + this.width - this.width / 3 - 1, this.posY + 14, this.posX + this.width - this.width / 3 - 1, this.posY + 14 + 14);
               GlobalStatus.graphics.setColor(Layout.uiInnerOutlineColor);
               GlobalStatus.graphics.drawLine(this.posX + this.width / 3 - 1, this.posY + 14, this.posX + this.width / 3 - 1, this.posY + 14 + 14);
               GlobalStatus.graphics.drawLine(this.posX + this.width / 3 + 1, this.posY + 14, this.posX + this.width / 3 + 1, this.posY + 14 + 14);
               GlobalStatus.graphics
                  .drawLine(this.posX + this.width - this.width / 3 - 2, this.posY + 14, this.posX + this.width - this.width / 3 - 2, this.posY + 14 + 14);
               GlobalStatus.graphics
                  .drawLine(this.posX + this.width - this.width / 3, this.posY + 14, this.posX + this.width - this.width / 3, this.posY + 14 + 14);
               switch (this.selectedTab) {
                  case 0:
                     GlobalStatus.graphics.drawLine(this.posX + this.width / 3 - 1, this.posY + 14 + 14, this.posX + this.width - 3, this.posY + 14 + 14);
                     break;
                  case 1:
                     GlobalStatus.graphics.drawLine(this.posX + 3, this.posY + 14 + 14, this.posX + this.width / 3 + 1, this.posY + 14 + 14);
                     GlobalStatus.graphics
                        .drawLine(this.posX + this.width - this.width / 3 - 2, this.posY + 14 + 14, this.posX + this.width - 3, this.posY + 14 + 14);
                     break;
                  case 2:
                     GlobalStatus.graphics.drawLine(this.posX + 3, this.posY + 14 + 14, this.posX + this.width - this.width / 3, this.posY + 14 + 14);
               }

               if (this.selectedTab != 0) {
                  GlobalStatus.graphics.setColor(0);
                  GlobalStatus.graphics.fillRect(this.posX + 3, this.posY + 14 + 1, this.width / 3 - 4, this.posY + 14 - 2);
                  GlobalStatus.graphics.setColor(Layout.uiInactiveInnerLabelColor);
                  GlobalStatus.graphics.fillRect(this.posX + 4, this.posY + 14 + 2, this.width / 3 - 6, this.posY + 14 - 3);
               }

               if (this.selectedTab != 1) {
                  GlobalStatus.graphics.setColor(0);
                  GlobalStatus.graphics.fillRect(this.posX + this.width / 3 + 2, this.posY + 14 + 1, this.width / 3 - 2, this.posY + 14 - 2);
                  GlobalStatus.graphics.setColor(Layout.uiInactiveInnerLabelColor);
                  GlobalStatus.graphics.fillRect(this.posX + this.width / 3 + 3, this.posY + 14 + 2, this.width / 3 - 4, this.posY + 14 - 3);
               }

               if (this.selectedTab != 2) {
                  GlobalStatus.graphics.setColor(0);
                  GlobalStatus.graphics.fillRect(this.posX + this.width - this.width / 3 + 1, this.posY + 14 + 1, this.width / 3 - 3, this.posY + 14 - 2);
                  GlobalStatus.graphics.setColor(Layout.uiInactiveInnerLabelColor);
                  GlobalStatus.graphics.fillRect(this.posX + this.width - this.width / 3 + 2, this.posY + 14 + 2, this.width / 3 - 5, this.posY + 14 - 3);
               }

               Layout.drawMenuPanelCorner(this.posX + 2, this.posY + 14, this.selectedTab == 0);
               Layout.drawMenuPanelCorner(this.posX + this.width / 3 + 1, this.posY + 14, this.selectedTab == 1);
               Layout.drawMenuPanelCorner(this.posX + this.width - this.width / 3, this.posY + 14, this.selectedTab == 2);
               Font.drawString(this.tabNames[0], this.posX + this.width / 6, this.posY + 14 + 1, this.selectedTab == 0 ? 2 : 1, 24);
               Font.drawString(this.tabNames[1], this.posX + this.width / 2, this.posY + 14 + 1, this.selectedTab == 1 ? 2 : 1, 24);
               Font.drawString(this.tabNames[2], this.posX + this.width - this.width / 6, this.posY + 14 + 1, this.selectedTab == 2 ? 2 : 1, 24);
            }
         }
      }
   }

   public final void drawItems() {
      if (this.perTabEntries[this.selectedTab] != null) {
         if (this.perTabEntries.length >= 3 && (this.selectedTab == 1 || this.selectedTab == 4)) {
            String var1 = GlobalStatus.gameText.getText(this.selectedTab == 1 ? 40 : 78);
            String var2 = this.selectedTab == 1 ? GlobalStatus.gameText.getText(78) : GlobalStatus.gameText.getText(129);
            this.itemListPosY = this.posY + 14 + this.tabHeight + this.rowHeight - 1;
            GlobalStatus.graphics.setColor(Layout.uiInnerOutlineColor);
            GlobalStatus.graphics.drawLine(this.posX + 3, this.itemListPosY - 2, this.posX + this.width - 3, this.itemListPosY - 2);
            Font.drawString(var1, this.innerLeftMargin + 3, this.itemListPosY - this.rowHeight + 3, 0);
            Font.drawString(var2, this.posX + this.width - 4 - 2, this.itemListPosY - this.rowHeight + 3, 0, 18);
         } else {
            this.itemListPosY = this.posY + 14 + this.tabHeight;
         }

         int var4 = -1;
         if (this.scrollPos == -1) {
            this.scrollPos = 0;
         }

         for (int var5 = this.scrollPos;
            var5 < this.perTabEntries[this.selectedTab].length
               && this.perTabEntries[this.selectedTab][var5] != null
               && var5 < this.scrollPos + this.displayedEntriesCount + 1;
            var5++
         ) {
            if (((ListItem)this.perTabEntries[this.selectedTab][var5]).isHeader()) {
               if (this.selectedEntry > var5) {
                  var4 = var5;
               }

               GlobalStatus.graphics.setColor(Layout.uiOuterDownLeftOutlineInnerLabalBgColor);
               GlobalStatus.graphics
                  .fillRect(
                     this.posX + 7,
                     this.itemListPosY + (var5 - this.scrollPos) * this.rowHeight + 3,
                     this.width - 7 - this.listRightPadding - 7,
                     this.rowHeight - 4
                  );
               GlobalStatus.graphics.setColor(0);
               GlobalStatus.graphics
                  .drawRect(
                     this.posX + 7,
                     this.itemListPosY + (var5 - this.scrollPos) * this.rowHeight + 3,
                     this.width - 7 - this.listRightPadding - 7,
                     this.rowHeight - 4
                  );
               GlobalStatus.graphics.setColor(Layout.uiInnerOutlineColor);
               GlobalStatus.graphics
                  .drawRect(
                     this.posX + 6,
                     this.itemListPosY + (var5 - this.scrollPos) * this.rowHeight + 2,
                     this.width - 7 - this.listRightPadding - 5,
                     this.rowHeight - 2
                  );
               Layout.drawMenuPanelCorner(this.posX + 6, this.itemListPosY + (var5 - this.scrollPos) * this.rowHeight + 2, false);
            }

            this.drawItem(this.perTabEntries[this.selectedTab][var5], var5);
         }

         if (var4 >= 0) {
            Layout.drawMenuPanelCorner(this.posX + 6, this.itemListPosY + (var4 - this.scrollPos) * this.rowHeight + 2, true);
         }
      }
   }

   protected void drawItem(Object var1, int var2) {
      if (!this.drawRefineryRow(var1, var2)) {
         ListItem var9 = (ListItem)var1;
         String var10000;
         int var10001;
         int var10002;
         int var10003;
         if (this.selectedTab != 0 && this.selectedTab != 3) {
            if (this.selectedTab != 1 && this.selectedTab != 4) {
               if (this.selectedTab != 2) {
                  return;
               }

               if (var9.isHeader()) {
                  var10000 = var9.label;
                  var10001 = this.innerLeftMargin + 3;
                  var10002 = this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + 5;
                  var10003 = 0;
               } else {
                  if (!var9.isBluePrint() && !var9.isPendingProduct()) {
                     return;
                  }

                  ImageFactory.drawWideItem(
                     var9.getIndex(),
                     Globals.getItems()[var9.getIndex()].getType(),
                     this.items,
                     this.itemTypes,
                     this.innerLeftMargin + 1,
                     this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + this.getRowHeight() / 2 + 1,
                     6
                  );
                  if (var2 == this.selectedEntry) {
                     GlobalStatus.graphics
                        .drawImage(
                           this.itemTypesSel,
                           this.innerLeftMargin + 1,
                           this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + this.getRowHeight() / 2 + 1,
                           6
                        );
                  }

                  if (var9.isBluePrint()) {
                     boolean var11 = false;
                     Item[] var12 = Status.getShip().getCargo();
                     int[] var5 = var9.bluePrint.getIngredientList();
                     int[] var6 = var9.bluePrint.missingComponentsTons;
                     if (var12 != null) {
                        for (int var7 = 0; var7 < var5.length && !var11; var7++) {
                           if (var6[var7] > 0) {
                              for (int var8 = 0; var8 < var12.length; var8++) {
                                 if (var12[var8].getIndex() == var5[var7]) {
                                    var11 = true;
                                    break;
                                 }
                              }
                           }
                        }
                     }

                     Layout.drawStringWidthLimited(
                        (var9.bluePrint.getTonsPerProduction2() > 1 ? var9.bluePrint.getTonsPerProduction() + "x " : "") + Globals.getItemName(var9.getIndex()),
                        this.innerLeftMargin + GoF2.ModConfig.CELL_WIDTH + 6,
                        this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + 1,
                        this.width - this.innerLeftMargin - GoF2.ModConfig.CELL_WIDTH - 20 - 9 - this.listRightPadding + 2,
                        this.selectedEntry == var2 ? 2 : 0
                     );
                     if (!var11 || var11 && Layout.quickClockHigh_()) {
                        Font.drawString(
                           (int)(var9.bluePrint.getCompletionRate() * 100.0F) + "%",
                           this.posX + this.width - 6 - this.listRightPadding,
                           this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + 1,
                           this.selectedEntry == var2 ? 2 : 1,
                           18
                        );
                     }

                     if (!var9.bluePrint.isStarted()) {
                        Font.drawString(
                           GlobalStatus.gameText.getText(133) + " " + var9.bluePrint.getProductionStationName(),
                           this.innerLeftMargin + GoF2.ModConfig.CELL_WIDTH + 6,
                           this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + 1 + 9,
                           this.selectedEntry == var2 ? 2 : 1
                        );
                     }

                     return;
                  }

                  Font.drawString(
                     (var9.producedGood.producedQuantity > 1 ? var9.producedGood.producedQuantity + "x " : "") + Globals.getItemName(var9.getIndex()),
                     this.innerLeftMargin + GoF2.ModConfig.CELL_WIDTH + 6,
                     this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + 1,
                     this.selectedEntry == var2 ? 2 : 0
                  );
                  var10000 = GlobalStatus.gameText.getText(133) + " " + var9.producedGood.stationName;
                  var10001 = this.innerLeftMargin + GoF2.ModConfig.CELL_WIDTH + 6;
                  var10002 = this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + 1 + 9;
                  var10003 = this.selectedEntry == var2 ? 2 : 1;
               }
            } else {
               if (!var9.isHeader()) {
                  if (var9.isNonFancyHeader()) {
                     Font.drawString(
                        var9.label,
                        this.innerLeftMargin + 3,
                        this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + 5,
                        this.selectedEntry == var2 ? 2 : 1
                     );
                     return;
                  }

                  if (var9.isShip()) {
                     ImageFactory.drawShip(
                        var9.ship.getIndex(),
                        var9.ship.getRace(),
                        this.ships,
                        this.shipsColor,
                        this.innerLeftMargin + 3 + 20,
                        this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + this.getRowHeight() / 2 + 1,
                        6
                     );
                     Font.drawString(
                        GlobalStatus.gameText.getText(532 + var9.ship.getIndex()),
                        this.innerLeftMargin + 20 + ImageFactory.itemFrameWidth + 6,
                        this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + 1,
                        this.selectedEntry == var2 ? 2 : 0
                     );
                     Font.drawString(
                        Layout.formatCredits(var9.ship.getPrice()) + " (" + Layout.formatCredits(var9.ship.getPrice() - Status.getShip().getPrice()) + ")",
                        this.innerLeftMargin + 20 + ImageFactory.itemFrameWidth + 6,
                        this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + 1 + 8,
                        this.selectedEntry == var2 ? 2 : 1,
                        0
                     );
                     return;
                  }

                  String var10 = this.selectedTab == 1 ? var9.item.getStationAmount() + "" : var9.item.getAmount() + "";
                  String var4 = this.selectedTab == 1
                     ? var9.item.getAmount() + ""
                     : this.bluePrint.getCurrentAmount(var9.item.getIndex())
                        + var9.item.getBlueprintAmount()
                        + "/"
                        + this.bluePrint.getTotalAmount(var9.item.getIndex());
                  ImageFactory.drawWideItem(
                     var9.item.getIndex(),
                     var9.item.getType(),
                     this.items,
                     this.itemTypes,
                     this.innerLeftMargin + 3 + 20,
                     this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + this.getRowHeight() / 2 + 1,
                     6
                  );
                  if (var2 == this.selectedEntry) {
                     GlobalStatus.graphics
                        .drawImage(
                           this.itemTypesSel,
                           this.innerLeftMargin + 3 + 20,
                           this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + this.getRowHeight() / 2 + 1,
                           6
                        );
                  }

                  Font.drawString(
                     var10, this.innerLeftMargin + 20, this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + 1, this.selectedEntry == var2 ? 2 : 1, 18
                  );
                  Layout.drawStringWidthLimited(
                     Globals.getItemName(var9.getIndex()),
                     this.innerLeftMargin + 20 + GoF2.ModConfig.CELL_WIDTH + 6,
                     this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + 1,
                     this.width - this.innerLeftMargin - GoF2.ModConfig.CELL_WIDTH - 40 - 9 - this.listRightPadding + 2 - (this.selectedTab == 4 ? 10 : 0),
                     this.selectedEntry == var2 ? 2 : 0
                  );
                  Font.drawString(
                     Layout.formatCredits(var9.item.getSinglePrice()),
                     this.innerLeftMargin + 20 + GoF2.ModConfig.CELL_WIDTH + 6,
                     this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + 1 + 8,
                     this.selectedEntry == var2 ? 2 : 1,
                     0
                  );
                  Font.drawString(
                     var4,
                     this.posX + this.width - 6 - this.listRightPadding,
                     this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + 1,
                     this.selectedEntry == var2 ? 2 : 1,
                     18
                  );
                  if (this.trading_ && !this.popupOpen && var2 == this.selectedEntry && Layout.quickClockHigh_()) {
                     Font.drawString("<", this.innerLeftMargin + 20, this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + 1 + 8, 2, 18);
                     Font.drawString(
                        ">", this.posX + this.width - 6 - this.listRightPadding, this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + 1 + 8, 2, 18
                     );
                  }

                  return;
               }

               var10000 = var9.label + (var9.showCountItemType >= 0 ? " (" + this.stationItemTypeCounts[var9.showCountItemType] + ")" : "");
               var10001 = this.innerLeftMargin + 3;
               var10002 = this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + 5;
               var10003 = 0;
            }
         } else {
            if (var9.isNonFancyHeader()) {
               Font.drawString(
                  var9.label, this.innerLeftMargin + 3, this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + 5, this.selectedEntry == var2 ? 2 : 1
               );
               return;
            }

            if (!var9.isHeader()) {
               if (var9.isShip()) {
                  ImageFactory.drawShip(
                     var9.ship.getIndex(),
                     var9.ship.getRace(),
                     this.ships,
                     this.shipsColor,
                     this.innerLeftMargin + 1,
                     this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + this.getRowHeight() / 2 + 1,
                     6
                  );
                  Font.drawString(
                     GlobalStatus.gameText.getText(532 + var9.ship.getIndex()),
                     this.innerLeftMargin + ImageFactory.itemFrameWidth + 5,
                     this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + 1,
                     this.selectedEntry == var2 ? 2 : 0
                  );
                  Font.drawString(
                     Layout.formatCredits(var9.ship.getPrice()),
                     this.innerLeftMargin + ImageFactory.itemFrameWidth + 5,
                     this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + 1 + 8,
                     this.selectedEntry == var2 ? 2 : 1,
                     0
                  );
                  return;
               }

               if (var9.isItem()) {
                  ImageFactory.drawWideItem(
                     var9.item.getIndex(),
                     var9.item.getType(),
                     this.items,
                     this.itemTypes,
                     this.innerLeftMargin + 1,
                     this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + this.getRowHeight() / 2 + 1,
                     6
                  );
                  if (var2 == this.selectedEntry) {
                     GlobalStatus.graphics
                        .drawImage(
                           this.itemTypesSel,
                           this.innerLeftMargin + 1,
                           this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + this.getRowHeight() / 2 + 1,
                           6
                        );
                  }

                  String var3 = Globals.getItemName(var9.item.getIndex());
                  if (var9.item.getType() == 1) {
                     var3 = var3 + " (" + var9.item.getAmount() + ")";
                  }

                  Layout.drawStringWidthLimited(
                     var3,
                     this.innerLeftMargin + GoF2.ModConfig.CELL_WIDTH + 5,
                     this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + 1,
                     this.width - this.innerLeftMargin - GoF2.ModConfig.CELL_WIDTH - 9 - this.listRightPadding + 2,
                     this.selectedEntry == var2 ? 2 : 0
                  );
                  Font.drawString(
                     Layout.formatCredits(var9.item.getSinglePrice()),
                     this.innerLeftMargin + GoF2.ModConfig.CELL_WIDTH + 5,
                     this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + 1 + 8,
                     this.selectedEntry == var2 ? 2 : 1,
                     0
                  );
                  return;
               }

               if (var9.isMedal__()) {
                  Font.drawString(
                     GlobalStatus.gameText.getText(69),
                     this.innerLeftMargin + ImageFactory.itemFrameWidth + 5,
                     this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + 3,
                     this.selectedEntry == var2 ? 2 : 1
                  );
                  return;
               }

               return;
            }

            var10000 = var9.label
               + (
                  var9.showCountItemType >= 0
                     ? " (" + Status.getShip().getUsedSlots(var9.showCountItemType) + "/" + Status.getShip().getSlots(var9.showCountItemType) + ")"
                     : ""
               );
            var10001 = this.innerLeftMargin + 5;
            var10002 = this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight + 5;
            var10003 = 0;
         }

         Font.drawString(var10000, var10001, var10002, var10003);
      }
   }

   public final int getRowHeight() {
      return 20;
   }

   public final int getTabHeight() {
      return Font.getFontSpacingY() + 4;
   }

   private static Item[] displayOrder(Item[] var0) {
      if (var0 != null && var0.length >= 2) {
         Item[] var1 = new Item[var0.length];
         System.arraycopy(var0, 0, var1, 0, var0.length);

         for (int var2 = 1; var2 < var1.length; var2++) {
            Item var3 = var1[var2];

            int var4;
            for (var4 = var2; var4 != 0; var4--) {
               Item var5 = var1[var4 - 1];
               if (itemSortKey(var5) <= itemSortKey(var3)) {
                  break;
               }

               var1[var4] = var5;
            }

            var1[var4] = var3;
         }

         return var1;
      } else {
         return var0;
      }
   }

   private static int itemSortKey(Item var0) {
      return (var0.getType() << 24) + (var0.getSort() << 16) + var0.getIndex();
   }

   private boolean drawRefineryTabs() {
      if (this.tabNames.length == 6 && (this.selectedTab <= 2 || this.selectedTab == 5)) {
         if (this.selectedTab == 5) {
            this.tabHeight = 17;
         }

         int var1 = this.width / 4;
         int var2 = this.posY + 14;
         int var3 = this.posX + 2 + var1 * 0;
         int var4 = this.selectedTab == 0 ? 2 : 1;
         GlobalStatus.graphics.setColor(Layout.uiInactiveInnerLabelColor);
         GlobalStatus.graphics.fillRect(var3, var2, var1 - 1, 14);
         Layout.drawMenuPanelCorner(var3, var2, var4 == 2);
         int var5 = var3 + var1 / 2;
         Font.drawString(this.tabNames[0], var5, var2 + 1, var4, 24);
         var3 = this.posX + 2 + var1 * 1;
         var4 = this.selectedTab == 1 ? 2 : 1;
         GlobalStatus.graphics.setColor(Layout.uiInactiveInnerLabelColor);
         GlobalStatus.graphics.fillRect(var3, var2, var1 - 1, 14);
         Layout.drawMenuPanelCorner(var3, var2, var4 == 2);
         var5 = var3 + var1 / 2;
         Font.drawString(this.tabNames[1], var5, var2 + 1, var4, 24);
         var3 = this.posX + 2 + var1 * 2;
         var4 = this.selectedTab == 5 ? 2 : 1;
         GlobalStatus.graphics.setColor(Layout.uiInactiveInnerLabelColor);
         GlobalStatus.graphics.fillRect(var3, var2, var1 - 1, 14);
         Layout.drawMenuPanelCorner(var3, var2, var4 == 2);
         var5 = var3 + var1 / 2;
         Font.drawString(this.tabNames[5], var5, var2 + 1, var4, 24);
         var3 = this.posX + 2 + var1 * 3;
         var4 = this.selectedTab == 2 ? 2 : 1;
         GlobalStatus.graphics.setColor(Layout.uiInactiveInnerLabelColor);
         GlobalStatus.graphics.fillRect(var3, var2, var1 - 1, 14);
         Layout.drawMenuPanelCorner(var3, var2, var4 == 2);
         var5 = var3 + var1 / 2;
         Font.drawString(this.tabNames[2], var5, var2 + 1, var4, 24);
         return true;
      } else {
         return false;
      }
   }

   private boolean drawRefineryRow(Object var1, int var2) {
      if (this.selectedTab == 5 && this.tabNames.length == 6) {
         ListItem var3 = (ListItem)var1;
         Item var4 = var3.item;
         int var5 = this.innerLeftMargin + 3;
         int var6 = this.itemListPosY + (var2 - this.scrollPos) * this.rowHeight;
         String var10000;
         if (var4 != null) {
            ImageFactory.drawWideItem(var4.getIndex(), var4.getType(), this.items, this.itemTypes, var5, var6 + this.rowHeight / 2 + 1, 6);
            if (this.selectedEntry == var2) {
               GlobalStatus.graphics.drawImage(this.itemTypesSel, var5, var6 + this.rowHeight / 2 + 1, 6);
            }

            var5 += GoF2.ModConfig.CELL_WIDTH + 5;
            var10000 = Globals.getItemName(var4.getIndex()) + "  " + var4.getAmount() + "t";
         } else {
            var10000 = var3.label;
         }

         Font.drawString(var10000, var5, var6 + 5, this.selectedEntry != var2 ? 1 : 2);
         return true;
      } else {
         return false;
      }
   }
}
