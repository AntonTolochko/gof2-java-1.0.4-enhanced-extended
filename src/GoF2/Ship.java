package GoF2;

public final class Ship {
   public static final short[] SHIP_PREVIEW_SCALING = new short[]{
      622,
      1338,
      1066,
      783,
      1181,
      912,
      939,
      1471,
      1199,
      1192,
      763,
      1633,
      1103,
      2000,
      2000,
      2000,
      1802,
      1930,
      1590,
      1205,
      1024,
      1623,
      1266,
      1038,
      1370,
      1370,
      1110,
      1276,
      1722,
      1553,
      975,
      1175,
      627,
      1185,
      916,
      767,
      1738
   };
   public static final short[] SHIP_HANGAR_OFFSETS = new short[]{
      24,
      -51,
      -37,
      78,
      -197,
      8,
      -14,
      37,
      -104,
      121,
      -100,
      -381,
      -132,
      0,
      0,
      0,
      -520,
      -137,
      -206,
      0,
      -182,
      -347,
      2,
      -61,
      -116,
      -254,
      -316,
      -40,
      -182,
      -372,
      -68,
      -160,
      -142,
      131,
      -102,
      -72,
      -402
   };
   private final int id;
   private final int baseHP;
   private int basePrice;
   private final int baseCargo;
   private int cargo;
   private int price;
   private final int[] itemTypeSlots;
   private final float handling;
   private int shield;
   private int additionalArmour;
   private int shieldRegenTime;
   private int extendedCargo;
   private int boostPercent;
   private int boostRegenTime;
   private int boostDuration;
   private int extendedHandlingPercent;
   private int passengersCapacity;
   private int firePower;
   private int hullRepairMs;
   private int armorRepairMs;
   private boolean jumpDrive;
   private boolean cloak;
   private int race;
   private Item[] equipped;
   private Item[] cargoHold;

   public Ship(int id, int hull, int cargoCapacity, int price, int primarySlots, int secondarySlots, int turretSlots, int equipmentSlots, float handlingHundredths) {
      this.id = id;
      this.baseHP = hull;
      this.baseCargo = cargoCapacity;
      this.cargo = 0;
      this.price = price;
      this.basePrice = price;
      this.itemTypeSlots = new int[ItemGroup.SLOT_COUNT];
      this.itemTypeSlots[ItemGroup.PRIMARY] = primarySlots;
      this.itemTypeSlots[ItemGroup.SECONDARY] = secondarySlots;
      this.itemTypeSlots[ItemGroup.TURRET] = turretSlots;
      this.itemTypeSlots[ItemGroup.EQUIPMENT] = equipmentSlots;
      this.handling = handlingHundredths / 100.0F;
      this.equipped = new Item[primarySlots + secondarySlots + turretSlots + equipmentSlots];
      this.cargoHold = null;
      this.race = 0;
      this.refreshValue();
   }

   public final void setRace(int var1) {
      this.race = var1;
   }

   public final int getRace() {
      return this.race;
   }

   public final int getIndex() {
      return this.id;
   }

   public final int getPrice() {
      return this.price;
   }

   public final float getHandling() {
      return this.handling;
   }

   public final int getBaseHP() {
      return this.baseHP;
   }

   public final int getCombinedHP() {
      return this.baseHP + this.shield + this.additionalArmour;
   }

   public final int getAdditionalArmour() {
      return this.additionalArmour;
   }

   public final int getBaseArmour() {
      return this.baseHP;
   }

   public final int getShield() {
      return this.shield;
   }

   public final int getShieldRegenTime() {
      return this.shieldRegenTime;
   }

   public final int getBoostPercent() {
      return this.boostPercent;
   }

   public final int getBoostDuration() {
      return this.boostDuration;
   }

   public final int getBoostDelay() {
      return this.boostRegenTime;
   }

   public final int getAddHandlingPercent() {
      return this.extendedHandlingPercent;
   }

   public final boolean hasBooster() {
      return this.boostPercent > 0;
   }

   public final boolean hasJumpDrive() {
      return this.jumpDrive;
   }

   public final boolean hasCloak() {
      return this.cloak;
   }

   public final boolean hasRepairBot() {
      return this.hullRepairMs > 0;
   }

   public final int getHullRepairMs() {
      return this.hullRepairMs;
   }

   public final int getArmorRepairMs() {
      return this.armorRepairMs;
   }

   public final int getFirePower() {
      return this.firePower;
   }

   public final int getBaseLoad() {
      return this.baseCargo;
   }

   public final int getCargoPlus() {
      return this.baseCargo + this.extendedCargo;
   }

   public final int getCurrentLoad() {
      return this.cargo;
   }

   public final Item[] getEquipment() {
      return this.equipped;
   }

   public final Item[] getCargo() {
      return this.cargoHold;
   }

   public final void refreshCargoSpaceUnsafe(Item[] var1) {
      this.cargoHold = var1;
      this.cargo = 0;

      for (int var2 = 0; var2 < this.cargoHold.length; var2++) {
         this.cargo = this.cargo + this.cargoHold[var2].getAmount();
      }

      this.refreshValue();
      if (Status.maxFreeCargo < this.getFreeCargo()) {
         Status.maxFreeCargo = this.getFreeCargo();
      }
   }

   public final Item getFirstEquipmentOfSort(int var1) {
      if (this.equipped == null) return null;
      for (int var2 = 0; var2 < this.equipped.length; var2++) {
         if (this.equipped[var2] != null && this.equipped[var2].getSort() == var1) {
            return this.equipped[var2];
         }
      }

      return null;
   }

   public final boolean hasEquipment(int var1) {
      if (this.equipped == null) {
         return false;
      } else {
         for (int var2 = 0; var2 < this.equipped.length; var2++) {
            if (this.equipped[var2] != null && this.equipped[var2].getIndex() == var1) {
               return true;
            }
         }

         return false;
      }
   }

   public final boolean hasCargoType_FIX_ME_() {
      if (this.cargoHold == null) {
         return false;
      } else {
         for (int var1 = 0; var1 < this.cargoHold.length; var1++) {
            if (this.cargoHold[var1] != null && this.cargoHold[var1].getType() == this.id) {
               return true;
            }
         }

         return false;
      }
   }

   public final void removeCargo(Item var1) {
      this.removeCargo(var1.getIndex(), var1.getAmount());
   }

   public final void removeAllCargo() {
      this.cargoHold = null;
   }

   public final boolean removeCargo(int var1) {
      return this.removeCargo(ItemIds.ALIEN_REMAINS, 9999999);
   }

   public final boolean removeCargo(int var1, int var2) {
      if (this.cargoHold == null) {
         return false;
      } else {
         boolean var3 = false;

         for (int var4 = 0; var4 < this.cargoHold.length; var4++) {
            if (this.cargoHold[var4].getIndex() == var1) {
               this.cargoHold[var4].changeAmount(-var2);
               if (this.cargoHold[var4].getAmount() <= 0) {
                  var3 = true;
               }
               break;
            }
         }

         if (var3) {
            this.setCargo(Item.extractItems(this.cargoHold, true));
         } else {
            this.setCargo(this.cargoHold);
         }

         return var3;
      }
   }

   public final void setCargo(Item[] var1) {
      this.cargoHold = var1;
      this.cargo = 0;
      if (var1 != null) {
         for (int var2 = 0; var2 < this.cargoHold.length; var2++) {
            this.cargo = this.cargo + this.cargoHold[var2].getAmount();
         }
      }

      this.refreshValue();
      if (Status.maxFreeCargo < this.getFreeCargo()) {
         Status.maxFreeCargo = this.getFreeCargo();
      }
   }

   public final boolean spaceAvailable(int var1) {
      return this.cargo + var1 <= this.baseCargo + this.extendedCargo;
   }

   public final int getFreeCargo() {
      return this.getCargoPlus() - this.cargo;
   }

   public final void addCargo(Item var1) {
      Item[] var2 = new Item[]{var1};
      this.setCargo(Item.mixItems(this.cargoHold, var2));
   }

   public final void replaceEquipment(Item[] var1) {
      this.equipped = var1;
      this.refreshValue();
   }

   public final void removeEquipment(Item var1) {
      if (this.equipped != null) {
         for (int var2 = 0; var2 < this.equipped.length; var2++) {
            if (this.equipped[var2] != null && this.equipped[var2].equals(var1)) {
               this.equipped[var2] = null;
               return;
            }
         }
      }
   }

   public final Item[] getEquipment(int var1) {
      if (var1 < this.itemTypeSlots.length && this.itemTypeSlots[var1] != 0) {
         Item[] var2 = new Item[this.itemTypeSlots[var1]];
         int var3 = 0;

         for (int var4 = 0; var4 < var1; var4++) {
            var3 += this.itemTypeSlots[var4];
         }

         int var6 = 0;

         for (int var5 = var3; var5 < var3 + this.itemTypeSlots[var1]; var5++) {
            if (var6 < var2.length) {
               var2[var6++] = this.equipped[var5];
            } else {
               System.err.println("Ship.getEquipment() failed");
            }
         }

         return var2;
      } else {
         return null;
      }
   }

   public final void setEquipment(Item var1, int var2) {
      int var4 = var2;

      for (int var3 = 0; var3 < var1.getType(); var3++) {
         var4 += this.itemTypeSlots[var3];
      }

      if (var4 < this.equipped.length) {
         this.equipped[var4] = var1;
         this.refreshValue();
      } else {
         System.out.println("Ship.setEquipment() Array Index out of bounds");
      }
   }

   private void refreshValue() {
      this.hullRepairMs = 0;
      this.armorRepairMs = 0;
      this.jumpDrive = false;
      this.cloak = false;
      this.shield = 0;
      this.shieldRegenTime = 0;
      this.extendedCargo = 0;
      this.boostRegenTime = 0;
      this.boostPercent = 0;
      this.boostDuration = 0;
      this.extendedHandlingPercent = 0;
      this.additionalArmour = 0;
      this.firePower = 0;
      this.passengersCapacity = 0;
      this.basePrice = this.price;

      for (int slot = 0; slot < this.equipped.length; slot++) {
         Item module = this.equipped[slot];
         if (module != null) {
            applyEquipment(module);
            this.basePrice += module.getTotalPrice();
         }
      }
      this.extendedCargo = (int)((float)this.baseCargo * this.extendedCargo / 100.0F);
      if (this.cargoHold != null) {
         for (int i = 0; i < this.cargoHold.length; i++) {
            if (this.cargoHold[i] != null) {
               this.basePrice += this.cargoHold[i].getTotalPrice();
            }
         }
      }
   }

   private void applyEquipment(Item module) {
      switch (module.getSort()) {
         case ItemType.LASER:
         case ItemType.BLASTER:
         case ItemType.AUTOCANNON:
         case ItemType.THERMO:
         case ItemType.TURRET:
            this.firePower += module.getAttribute(Item.ATTR_DAMAGE);
            break;
         case ItemType.SHIELD:
            this.shield = module.getAttribute(Item.ATTR_SHIELD_CAPACITY);
            this.shieldRegenTime = module.getAttribute(Item.ATTR_SHIELD_RECHARGE_MS);
            break;
         case ItemType.ARMOR:
            this.additionalArmour = module.getAttribute(Item.ATTR_ARMOUR);
            break;
         case ItemType.CARGO_COMPRESSOR:
            this.extendedCargo += module.getAttribute(Item.ATTR_CARGO_PERCENT);
            break;
         case ItemType.BOOSTER:
            this.boostPercent = module.getAttribute(Item.ATTR_BOOST_PERCENT);
            this.boostDuration = module.getAttribute(Item.ATTR_BOOST_DURATION_MS);
            this.boostRegenTime = module.getAttribute(Item.ATTR_BOOST_RECHARGE_MS);
            break;
         case ItemType.REPAIR_BOT:
            this.hullRepairMs = module.getHullRepairMs();
            this.armorRepairMs = module.getArmorRepairMs();
            break;
         case ItemType.STEERING_NOZZLE:
            this.extendedHandlingPercent = module.getAttribute(Item.ATTR_HANDLING_PERCENT);
            break;
         case ItemType.JUMP_DRIVE:
            this.jumpDrive = true;
            break;
         case ItemType.CABIN:
            this.passengersCapacity += module.getAttribute(Item.ATTR_PASSENGERS);
            break;
         case ItemType.CLOAK:
            this.cloak = true;
            break;
      }
   }

   public final int getMaxPassengers() {
      return this.passengersCapacity;
   }

   public final void freeSlot(Item var1, int var2) {
      for (int var3 = 0; var3 < this.equipped.length; var3++) {
         if (this.equipped[var3] != null && this.equipped[var3].equals(var1) && var3 == var2) {
            this.equipped[var3] = null;
            break;
         }
      }

      this.refreshValue();
   }

   public final void freeSlot(Item var1) {
      for (int var2 = 0; var2 < this.equipped.length; var2++) {
         if (this.equipped[var2] != null && this.equipped[var2].equals(var1)) {
            this.equipped[var2] = null;
            break;
         }
      }

      this.refreshValue();
   }

   public final int getSlots(int var1) {
      return this.itemTypeSlots[var1];
   }

   public final int getSlotTypes() {
      int var1 = 0;

      for (int var2 = 0; var2 < this.itemTypeSlots.length; var2++) {
         if (this.itemTypeSlots[var2] > 0) {
            var1++;
         }
      }

      return var1;
   }

   public final int getUsedSlots(int var1) {
      int var2 = 0;

      for (int var3 = 0; var3 < this.equipped.length; var3++) {
         if (this.equipped[var3] != null && this.equipped[var3].getType() == var1) {
            var2++;
         }
      }

      return var2;
   }

   // Slot counts are fixed by the hull. Equipment, cargo, race and prices are per ship.
   private Ship(Ship hull) {
      this.id = hull.id;
      this.baseHP = hull.baseHP;
      this.baseCargo = hull.baseCargo;
      this.itemTypeSlots = hull.itemTypeSlots;
      this.price = hull.price;
      // Preserve the original conversion through hundredths on each clone.
      this.handling = hull.handling * 100.0F / 100.0F;
      this.equipped = new Item[itemTypeSlots[ItemGroup.PRIMARY] + itemTypeSlots[ItemGroup.SECONDARY] + itemTypeSlots[ItemGroup.TURRET] + itemTypeSlots[ItemGroup.EQUIPMENT]];
      this.refreshValue();
   }

   public final Ship cloneBase() {
      return new Ship(this);
   }

   public final void setSellingPrice() {
      this.price = (int)(Globals.getShips()[this.id].getPrice() / 1.25F);
   }

   public final void adjustPrice() {
      if (Status.getStation() != null) {
         this.price = Globals.getShips()[this.id].getPrice() - (int)(Status.getStation().getTecLevel() / 100.0F * Globals.getShips()[this.id].getPrice());
      }
   }
}
