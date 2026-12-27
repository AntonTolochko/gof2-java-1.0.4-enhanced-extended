package GoF2;

public final class Item {
   // Positional V3 ranges used by mining, station drinks and RMS flags.
   public static final int FIRST_DRINK = ItemIds.SUTEO_LIQUEUR;
   public static final int DRINK_COUNT = ItemIds.NIMRROD_MUCK - FIRST_DRINK + 1;
   public static final int ORE_COUNT = ItemIds.VOID_CRYSTALS - ItemIds.GOLD + 1;

   // Attribute IDs are independent of equipment subtypes.
   public static final int ATTR_ID = 0;
   public static final int ATTR_GROUP = 1;
   public static final int ATTR_TYPE = 2;
   public static final int ATTR_TECH_LEVEL = 3;
   public static final int ATTR_MIN_SYSTEM = 4;
   public static final int ATTR_MAX_SYSTEM = 5;
   public static final int ATTR_CHANCE = 6;
   public static final int ATTR_MIN_PRICE = 7;
   public static final int ATTR_MAX_PRICE = 8;
   public static final int ATTR_DAMAGE = 9;
   public static final int ATTR_EMP_DAMAGE = 10;
   public static final int ATTR_WEAPON_RECHARGE_MS = 11;
   public static final int ATTR_LIFETIME_MS = 12;
   public static final int ATTR_SPEED = 13;
   public static final int ATTR_MAGNITUDE = 14;
   public static final int ATTR_ROTATION_SPEED = 15;
   public static final int ATTR_SHIELD_CAPACITY = 16;
   public static final int ATTR_SHIELD_RECHARGE_MS = 17;
   public static final int ATTR_ARMOUR = 18;
   public static final int ATTR_EMP_DEFENSE_PERCENT = 19;
   public static final int ATTR_CARGO_PERCENT = 20;
   public static final int ATTR_BEAM_AUTOMATIC = 21;
   public static final int ATTR_BEAM_SCAN_MS = 22;
   public static final int ATTR_BOOST_PERCENT = 23;
   public static final int ATTR_BOOST_RECHARGE_MS = 24;
   public static final int ATTR_BOOST_DURATION_MS = 25;
   public static final int ATTR_HANDLING_PERCENT = 26;
   public static final int ATTR_SCANNER_SCAN_MS = 27;
   public static final int ATTR_SHOW_CLASS_A = 28;
   public static final int ATTR_SHOW_CARGO = 29;
   public static final int ATTR_DRILL_HANDLING_PERCENT = 30;
   public static final int ATTR_DRILL_YIELD_PERCENT = 31;
   public static final int ATTR_PASSENGERS = 32;
   public static final int ATTR_CLOAK_DURATION_MS = 33;
   public static final int ATTR_CLOAK_RECHARGE_MS = 34;
   public static final int ATTR_RACE_RESTRICTED = 35;
   public static final int ATTR_STOCK_STATION = 36;
   public static final int ATTR_CORE_YIELD = 37;
   public static final int ATTR_HULL_REPAIR_MS = 38;
   public static final int ATTR_ARMOR_REPAIR_MS = 39;
   public static final int NO_ATTRIBUTE = -979797979;


   private final ItemDefinition definition;
   private int price;
   private int amount;
   private int stationAmount;
   private int blueprintAmount;
   private boolean unsaleable;

   public Item(int[] ingredients, int[] quantities, int[] attributes) {
      this.definition = new ItemDefinition(ingredients, quantities, attributes);
      this.price = getMinPrice() + (getMaxPrice() - getMinPrice()) / 2;
   }

   private Item(ItemDefinition definition) {
      this.definition = definition;
   }

   public final boolean canBeInstalledMultipleTimes() {
      switch (getSort()) {
         case ItemType.TURRET:
         case ItemType.SHIELD:
         case ItemType.ARMOR:
         case ItemType.TRACTOR_BEAM:
         case ItemType.BOOSTER:
         case ItemType.REPAIR_BOT:
         case ItemType.STEERING_NOZZLE:
         case ItemType.SCANNER:
         case ItemType.JUMP_DRIVE:
         case ItemType.MINING_DRILL:
         case ItemType.CLOAK:
            return false;
         default:
            return true;
      }
   }

   public final int getIndex() {
      return this.definition.core(ATTR_ID);
   }

   public final int getType() {
      return this.definition.core(ATTR_GROUP);
   }

   public final int getTecLevel() {
      return this.definition.core(ATTR_TECH_LEVEL);
   }

   public final int getSort() {
      return this.definition.core(ATTR_TYPE);
   }

   public final int getSinglePrice() {
      return this.price;
   }

   public final int getTotalPrice() {
      return this.price * this.amount;
   }

   public final int getMaxPrice() {
      return this.definition.core(ATTR_MAX_PRICE);
   }

   public final int getMinPrice() {
      return this.definition.core(ATTR_MIN_PRICE);
   }

   public final int getHighestPriceSystemId() {
      return this.definition.core(ATTR_MAX_SYSTEM);
   }

   public final int getLowestPriceSystemId() {
      return this.definition.core(ATTR_MIN_SYSTEM);
   }

   public final void setPrice(int var1) {
      this.price = var1;
   }

   public final void setAmount(int var1) {
      this.amount = var1;
   }

   public final int getOccurance() {
      return this.definition.core(ATTR_CHANCE);
   }

   public final int getAmount() {
      return this.amount;
   }

   public final void changeAmount(int var1) {
      this.amount += var1;
   }

   public final void setStationAmount(int var1) {
      this.stationAmount = var1;
   }

   public final int getStationAmount() {
      return this.stationAmount;
   }

   private void changeStationAmount(int var1) {
      this.stationAmount += var1;
   }

   public final void setBlueprintAmount(int var1) {
      this.blueprintAmount = var1;
   }

   public final int getBlueprintAmount() {
      return this.blueprintAmount;
   }

   private void incBlueprintAmount(int var1) {
      this.blueprintAmount += var1;
   }

   public final int[] getBluePrintComponentsIds() {
      return this.definition.ingredients;
   }

   public final int[] getBlueprintComponentsQuantities() {
      return this.definition.quantities;
   }

   public final int getAttribute(int key) {
      return this.definition.attribute(key);
   }

   // Stock bots predate interval attributes. Combat and Info share the V3 defaults.
   public final int getHullRepairMs() {
      int ms = getAttribute(ATTR_HULL_REPAIR_MS);
      return ms > 0 ? ms : 600;
   }

   public final int getArmorRepairMs() {
      int ms = getAttribute(ATTR_ARMOR_REPAIR_MS);
      return ms > 0 ? ms : 1000;
   }

   public final int transaction(boolean var1) {
      int var2 = 0;
      if (var1 && this.stationAmount > 0 && Status.getCredits() >= this.price) {
         this.changeStationAmount(-1);
         this.changeAmount(1);
         var2 = -this.price;
      } else {
         if (var1 || this.amount <= 0) {
            return 0;
         }

         this.changeAmount(-1);
         this.changeStationAmount(1);
         var2 = this.price;
      }

      return var2;
   }

   public final int transactionBlueprint(boolean var1) {
      if (var1 && this.blueprintAmount > 0) {
         this.incBlueprintAmount(-1);
         this.changeAmount(1);
         return -this.price;
      } else if (!var1 && this.amount > 0) {
         this.changeAmount(-1);
         this.incBlueprintAmount(1);
         return this.price;
      } else {
         return 0;
      }
   }

   public static boolean isInList(int var0, int var1, Item[] var2) {
      if (var2 == null) {
         return false;
      } else {
         for (int var3 = 0; var3 < var2.length; var3++) {
            Item var4;
            if ((var4 = var2[var3]).getIndex() == var0 && (var4 = var2[var3]).amount >= var1) {
               return true;
            }
         }

         return false;
      }
   }

   public static Item[] extractItems(Item[] var0, boolean var1) {
      if (var0 == null) {
         return null;
      } else {
         Item[] var2 = new Item[var0.length];
         Item[] var3 = new Item[var0.length];
         System.arraycopy(var0, 0, var3, 0, var0.length);
         int var6 = 0;

         for (int var4 = 0; var4 < var3.length; var4++) {
            Item var5;
            if (var1 && (var5 = var3[var4]).amount > 0) {
               var2[var6] = var3[var4].makeItem((var5 = var3[var4]).amount);
               var6++;
            } else if (!var1 && (var5 = var3[var4]).stationAmount > 0) {
               var2[var6] = var3[var4].makeItem((var5 = var3[var4]).stationAmount);
               var6++;
            }
         }

         Item[] var7 = new Item[var6];
         System.arraycopy(var2, 0, var7, 0, var6);
         return var7.length == 0 ? null : var7;
      }
   }

   public static Item[] combineItems(Item[] var0, Item[] var1) {
      int var2 = var0 == null ? 0 : var0.length;
      int var3 = var1 == null ? 0 : var1.length;
      Item[] var4 = new Item[var2 + var3];
      if (var2 > 0 && var3 == 0) {
         for (int var18 = 0; var18 < var0.length; var18++) {
            Item var25;
            var4[var18] = var0[var18].makeItem((var25 = var0[var18]).amount);
         }

         return var4;
      } else if (var3 > 0 && var2 == 0) {
         for (int var17 = 0; var17 < var1.length; var17++) {
            var4[var17] = var1[var17].makeItem(0);
            Item var27 = var4[var17];
            Item var24;
            var2 = (var24 = var1[var17]).amount;
            var27.stationAmount = var2;
         }

         return var4;
      } else if (var3 == 0 && var2 == 0) {
         return null;
      } else {
         for (int var15 = 0; var15 < var0.length; var15++) {
            Item var5;
            var4[var15] = var0[var15].makeItem((var5 = var0[var15]).amount);
         }

         int var16 = var2;

         for (int var6 = 0; var6 < var1.length; var6++) {
            for (var2 = 0; var2 < var4.length; var2++) {
               if (var4[var2] == null) {
                  var4[var2] = var1[var6].makeItem(0);
                  Item var26 = var4[var2];
                  Item var21;
                  var2 = (var21 = var1[var6]).amount;
                  var26.stationAmount = var2;
                  var16++;
                  break;
               }

               if (var1[var6].equals(var4[var2])) {
                  Item var19;
                  var4[var2] = var1[var6].makeItem((var19 = var4[var2]).amount);
                  Item var10000 = var4[var2];
                  var2 = (var19 = var1[var6]).amount;
                  var10000.stationAmount = var2;
                  break;
               }
            }
         }

         var0 = new Item[var16];
         System.arraycopy(var4, 0, var0, 0, var16);

         boolean sorted;
         do {
            sorted = true;

            for (int var8 = 1; var8 < var0.length; var8++) {
               Item var22;
               if ((var22 = var0[var8 - 1]).getIndex() > (var22 = var0[var8]).getIndex()) {
                  Item var13 = var0[var8 - 1];
                  var0[var8 - 1] = var0[var8];
                  var0[var8] = var13;
                  sorted = false;
               }
            }
         } while (!sorted);

         return var0;
      }
   }

   public static Item[] mixItems(Item[] var0, Item[] var1) {
      if (var0 == null) {
         return var1;
      } else if (var1 == null) {
         return var0;
      } else {
         Item[] var2 = new Item[var1.length];

         for (int var3 = 0; var3 < var1.length; var3++) {
            var2[var3] = var1[var3];
         }

         Object var9 = null;
         int var6 = var2.length;

         for (int var4 = 0; var4 < var0.length; var4++) {
            for (int var5 = 0; var5 < var2.length; var5++) {
               if (var2[var5] != null && ((Item)(var9 = var0[var4])).getIndex() == ((Item)(var9 = var2[var5])).getIndex()) {
                  var0[var4].changeAmount(((Item)(var9 = var2[var5])).amount);
                  var6--;
                  var2[var5] = null;
               }
            }
         }

         if (var6 <= 0) {
            return var0;
         } else {
            var9 = new Item[var6];
            int var14 = 0;

            for (int var15 = 0; var15 < var2.length; var15++) {
               if (var2[var15] != null) {
                  ((Object[])var9)[var14++] = var2[var15];
               }
            }

            Item[] var16 = new Item[var0.length + ((Object[])var9).length];

            for (int var7 = 0; var7 < var0.length; var7++) {
               var16[var7] = var0[var7];
            }

            for (int var8 = 0; var8 < ((Object[])var9).length; var8++) {
               var16[var8 + var0.length] = (Item)((Object[])var9)[var8];
            }

            return var16;
         }
      }
   }

   public final boolean isBeamLaser() {
      return getSort() == ItemType.LASER && Globals.TYPE_WEAPONS[ModConfig.weaponVisual(getIndex())] < 0;
   }

   public final boolean isWeapon() {
      int type = getType();
      return type == ItemGroup.PRIMARY || type == ItemGroup.SECONDARY || type == ItemGroup.TURRET;
   }

   public final Item makeItem(int amount) {
      return this.getCopyInAmmount(amount, this.price);
   }

   public final Item getCopyInAmmount(int amount, int price) {
      Item copy = new Item(this.definition);
      copy.unsaleable = this.unsaleable;
      copy.price = price;
      copy.amount = amount;
      return copy;
   }

   public final Item makeItem() {
      return this.getCopyInAmmount(1, this.price);
   }

   public final boolean equals(Item var1) {
      return var1 == null ? false : this.getIndex() == var1.getIndex();
   }

   public final String toString() {
      return Globals.getItemName(this.getIndex());
   }

   public final boolean setUnsaleable() {
      return this.unsaleable;
   }

   public final void setUnsaleable(boolean var1) {
      this.unsaleable = var1;
   }

   public static int coreYield(Item drill) {
      return drill != null ? Math.max(1, drill.getAttribute(ATTR_CORE_YIELD)) : 1;
   }
}
