package GoF2;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;

// Desktop converter for G2SV v1 and the older Stock and Enhanced RMS formats.
class LegacySaveReader extends LegacySaveFields {
   // V3 serializes these blocks positionally, without a count. Keep their sizes
   // independent of the runtime catalog, or every subsequent field moves.
   static final int LEGACY_STATIONS = 100;
   static final int LEGACY_SYSTEMS = 22;
   static final int LEGACY_AGENTS = 16;
   static final int LEGACY_ITEMS = 176;
   static final int LEGACY_BLUEPRINTS = 13;

   // Enhanced appends the shield plan, then RCP1 and two recipe counters.
   static final int SHIELD_MIN_BYTES = 35; // 5 slots, credits, unlocked, count, station ID and empty UTF name.
   static final int RECIPE_PROGRESS = 0x52435031; // RCP1
   static final int RECIPE_PROGRESS_BYTES = 12;
   static final int PRICE_RECORD = 0x50524331; // PRC1
   static final int PLAN_RECORD = 0x42504C31;  // BPL1
   static final int SYSTEM_RECORD = 0x53595331;  // SYS1
   static final int STATION_RECORD = 0x53544E31; // STN1

   int version() {
      return 1;
   }

   void readExploration(DataInputStream in, GameRecord r) throws IOException {
      int stations = in.readInt();
      require(stations >= ModConfig.STOCK_STATION_COUNT && stations <= r.visitedStations.length);
      readFlags(in, r.visitedStations, stations);
      int systems = in.readInt();
      require(systems >= ModConfig.STOCK_SYSTEM_COUNT && systems <= r.systemsVisited.length);
      readFlags(in, r.systemsVisited, systems);
      readFlags(in, r.visibleSystems, systems);
   }

   void readPriceHistory(DataInputStream in, GameRecord r) throws IOException {
      int n = in.readInt();
      require(n >= ModConfig.STOCK_ITEM_COUNT + 1);
      readPrices(in, r, n);
   }

   // V1 stored the amount still missing in recipe order, not the supplied tons.
   BluePrint[] readPlans(DataInputStream in) throws IOException {
      BluePrint[] plans = BluePrint.forItems(Globals.getItems());
      int count = in.readInt();
      require(count > ModConfig.PLAN_PARTICLE_SHIELD && count <= plans.length);
      for (int i = 0; i < count; i++) {
         BluePrint plan = plans[i];
         require(readId(in, ItemIds.keys) == plan.getIndex());
         int[] parts = plan.getIngredientList();
         require(in.readInt() == parts.length);
         for (int j = 0; j < parts.length; j++) {
            require(readId(in, ItemIds.keys) == parts[j]);
            int missing = in.readInt();
            require(missing >= 0);
            plan.missingComponentsTons[j] = Math.min(missing, plan.missingComponentsTons[j]);
         }
         plan.unlocked = in.readBoolean();
         plan.investedCredits = in.readInt();
         plan.timesProduced = in.readInt();
         plan.productionStationId = readRef(in, StationIds.keys);
         in.readUTF();
         if (plan.productionStationId != -1) {
            plan.productionStationName = Galaxy.getStation(plan.productionStationId).getName();
         }
      }
      return plans;
   }

   final GameRecord readRecordFromByteArray(byte[] data) throws IOException {
      DataInputStream in = new DataInputStream(new ByteArrayInputStream(data));
      GameRecord record = new GameRecord();
      readFlags(in, record.visitedStations, LEGACY_STATIONS);

      record.credits = in.readInt();
      record.rating = in.readInt();
      record.playTime = in.readLong();
      readExperience(in, record);
      record.currentCampaignMissionIndex = in.readInt();
      record.freelanceMission = this.readMission(in);
      record.storyMission = this.readMission(in);
      readCounters(in, record);
      readWormhole(in, record);

      readMining(in, record);

      readFlags(in, record.systemsVisited, LEGACY_SYSTEMS);

      readStatistics(in, record);
      readMedals(in, record);

      readShip(in, record);

      Item[] cargo = readItems(in);
      if (cargo != null) {
         record.egoShip.restoreCargo(cargo);
      }

      readRecent(in, record);
      record.currentStation = readStation(in);
      readStanding(in, record);
      in.readInt();
      in.readInt();
      record.blueprints = BluePrint.forItems(Globals.getItems());
      for (int i = 0; i < LEGACY_BLUEPRINTS; i++) readBlueprint(in, record.blueprints[i]);
      readGoods(in, record);

      readWingmen(in, record);
      record.visibleSystems = new boolean[ModConfig.SYSTEM_COUNT];
      readFlags(in, record.visibleSystems, LEGACY_SYSTEMS);
      // Old saves have no discovery flags for systems added since they were written.
      for (int id = LEGACY_SYSTEMS; id < record.visibleSystems.length; id++) {
         record.visibleSystems[id] = Galaxy.getSystems()[id].isVisibleByDeafult();
      }
      readPrices(in, record, LEGACY_ITEMS);

      record.specialAgents = new Agent[ModConfig.AGENT_COUNT];
      for (int i = 0; i < LEGACY_AGENTS; i++) {
         record.specialAgents[i] = readAgent(in);
      }
      readHints(in, record);
      // The two newest help flags were missing in early V3 records.
      if (in.available() > 0) record.jumpDriveHelpShown = in.readBoolean();
      if (in.available() > 0) record.cloakHelpShown = in.readBoolean();
      readEnhancedProgress(in, record);
      validate(record);
      return record;
   }

   // The slot count in V3 can differ from the current in-game recipe.
   static int stockRecipeWireSlots(BluePrint recipe) {
      switch (recipe.getIndex()) {
         case ItemIds.GUNANTS_DRILL: return 5; // Gunant's Drill lost a slot.
         case ItemIds.RHODA_BLACKHOLE: return 4; // Rhoda Blackhole gained a slot.
         case ItemIds.YIN_CO_SHADOW_NINJA: return 6; // Shadow Ninja gained a slot.
         default: return recipe.missingComponentsTons.length;
      }
   }

   private static void readBlueprint(DataInputStream in, BluePrint recipe) throws IOException {
      int slots = stockRecipeWireSlots(recipe);
      for (int i = 0; i < slots; i++) {
         int remaining = in.readInt();
         if (i < recipe.missingComponentsTons.length) {
            recipe.missingComponentsTons[i] = remaining;
         }
      }
      recipe.investedCredits = in.readInt();
      recipe.unlocked = in.readBoolean();
      recipe.timesProduced = in.readInt();
      recipe.productionStationId = in.readInt();
      String name = in.readUTF();
      recipe.productionStationName = name.length() == 0 ? null : name;
   }


   private static void readCatalogProgress(DataInputStream in, GameRecord record) throws IOException {
      while (in.available() >= 8) {
         int tag = in.readInt();
         int size = in.readInt();
         if (size < 0 || size > in.available()) {
            return; // Truncated tail. Keep the last complete record.
         }
         if (tag == PRICE_RECORD && size == 14) {
            int id = in.readInt();
            int high = in.readInt();
            int low = in.readInt();
            int highSystem = in.readUnsignedByte();
            int lowSystem = in.readUnsignedByte();
            if (id >= LEGACY_ITEMS && id < record.highestItemPrices.length && high >= 0 && low >= 0
               && highSystem < ModConfig.SYSTEM_COUNT && lowSystem < ModConfig.SYSTEM_COUNT) {
               record.highestItemPrices[id] = high;
               record.lowestItemPrices[id] = low;
               record.highestItemPriceSystems[id] = (byte)highSystem;
               record.lowestItemPriceSystems[id] = (byte)lowSystem;
            }
         } else if (tag == PLAN_RECORD && size >= 23) {
            int id = in.readInt();
            readExtraPlan(in, record.blueprints, id, size - 4);
         } else if (tag == SYSTEM_RECORD && size == 6) {
            int id = in.readInt();
            boolean visited = in.readBoolean();
            boolean visible = in.readBoolean();
            if (id >= LEGACY_SYSTEMS && id < record.systemsVisited.length) {
               record.systemsVisited[id] = visited;
               record.visibleSystems[id] = visible;
            }
         } else if (tag == STATION_RECORD && size == 5) {
            int id = in.readInt();
            boolean visited = in.readBoolean();
            if (id >= LEGACY_STATIONS && id < record.visitedStations.length) {
               record.visitedStations[id] = visited;
            }
         } else {
            in.skipBytes(size);
         }
      }
   }

   private static void readExtraPlan(DataInputStream in, BluePrint[] plans, int id, int size) throws IOException {
      int slot = LEGACY_BLUEPRINTS + 1;
      while (slot < plans.length && plans[slot].getIndex() != id) slot++;
      if (slot == plans.length) {
         in.skipBytes(size);
         return;
      }
      // Count, ingredient IDs and quantities, then 15 fixed bytes plus modified UTF.
      int min = 19 + 8 * plans[slot].missingComponentsTons.length;
      if (size < min || size > min + 65535) {
         in.skipBytes(size);
         return;
      }
      byte[] bytes = new byte[size];
      in.readFully(bytes);
      try {
         BluePrint loaded = decodeExtraPlan(new DataInputStream(new ByteArrayInputStream(bytes)), id);
         if (loaded != null) {
            plans[slot] = loaded;
         }
      } catch (IOException badRecord) {
         // Ignore a malformed optional record without consuming the next one.
      }
   }

   private static BluePrint decodeExtraPlan(DataInputStream in, int id) throws IOException {
      BluePrint plan = new BluePrint(id);
      int[] parts = plan.getIngredientList();
      if (in.readInt() != parts.length) return null;
      for (int i = 0; i < parts.length; i++) {
         if (in.readInt() != parts[i]) return null;
      }
      readBlueprint(in, plan);
      if (in.available() != 0 || plan.investedCredits < 0 || plan.timesProduced < 0
         || plan.productionStationId < -1 || plan.productionStationId >= ModConfig.STATION_COUNT) return null;
      for (int i = 0; i < parts.length; i++) {
         int remaining = plan.missingComponentsTons[i];
         if (remaining < 0 || remaining > plan.getTotalAmount(parts[i])) return null;
      }
      return plan;
   }

   private static void replaceOutstandingSlot(BluePrint plan, int slot) {
      if (plan.missingComponentsTons[slot] > 0) {
         plan.missingComponentsTons[slot] = Globals.getItems()[plan.getIndex()].getBlueprintComponentsQuantities()[slot];
      }
   }

   private static void readEnhancedProgress(DataInputStream in, GameRecord record) throws IOException {
      BluePrint[] plans = record.blueprints;
      BluePrint shield = plans[LEGACY_BLUEPRINTS];
      if (in.available() >= SHIELD_MIN_BYTES) {
         readBlueprint(in, shield);
      }

      // Stock saves end before the shield. Early mod saves end before RCP1.
      if (in.available() >= RECIPE_PROGRESS_BYTES && in.readInt() == RECIPE_PROGRESS) {
         plans[ModConfig.PLAN_RHODA_BLACKHOLE].missingComponentsTons[4] = in.readInt();  // Rhoda Blackhole
         plans[ModConfig.PLAN_YIN_CO_SHADOW_NINJA].missingComponentsTons[6] = in.readInt(); // Shadow Ninja
         readCatalogProgress(in, record);
      } else {
         migrateStockRecipes(plans);
      }
      reconcileRecipeAmounts(shield, plans[ModConfig.PLAN_KHADOR_DRIVE]);
      checkBlueprintMedals(record.achievements, shield);
   }

   private static void migrateStockRecipes(BluePrint[] plans) {
      // Preserve completed slots and credited uranium when materials change.
      BluePrint fluxed = plans[ModConfig.PLAN_FLUXED_MATTER_SHIELD];
      BluePrint tyol = plans[ModConfig.PLAN_TYOL];
      replaceOutstandingSlot(fluxed, 0);
      replaceOutstandingSlot(tyol, 0);
      replaceOutstandingSlot(tyol, 2);
      replaceOutstandingSlot(tyol, 3);
      tyol.missingComponentsTons[1] = Math.max(0, tyol.missingComponentsTons[1] - 5);
   }

   private static void reconcileRecipeAmounts(BluePrint shield, BluePrint drive) {
      // Earlier builds required 15 Wueterion cores. Follow the configured position.
      int[] ingredients = shield.getIngredientList();
      for (int i = 0; i < ingredients.length; i++) {
         if (ingredients[i] == ItemIds.PURE_WUETERION) {
            shield.missingComponentsTons[i] = Math.min(shield.missingComponentsTons[i], shield.getTotalAmount(ItemIds.PURE_WUETERION));
         }
      }
      int[] khador = drive.missingComponentsTons;
      int[] required = Globals.getItems()[drive.getIndex()].getBlueprintComponentsQuantities();
      for (int slot = 0; slot < 4; slot++) {
         khador[slot] = Math.min(khador[slot], required[slot]);
      }
   }

   private static void checkBlueprintMedals(int[] medals, BluePrint shield) {
      // Recheck old gold medals when the configured threshold includes the new plan.
      if (Achievements.VALUES[13][0] > LEGACY_BLUEPRINTS && !shield.unlocked && medals[13] == 1) {
         medals[13] = 2;
      }
      if (Achievements.VALUES[14][0] > LEGACY_BLUEPRINTS && shield.timesProduced <= 0 && medals[14] == 1) {
         medals[14] = 2;
      }
   }
}
