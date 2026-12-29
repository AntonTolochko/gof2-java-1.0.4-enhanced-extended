package GoF2;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;

// Original Mascot V3 1.0.4 RMS only.
class LegacySaveReader extends SaveFields {
   // V3 serializes these blocks positionally, without a count. Keep their sizes
   // independent of the runtime catalog, or every subsequent field moves.
   static final int LEGACY_STATIONS = 100;
   static final int LEGACY_SYSTEMS = 22;
   static final int LEGACY_AGENTS = 16;
   static final int LEGACY_ITEMS = 176;
   static final int LEGACY_BLUEPRINTS = 13;

   static final int LEGACY_MINERALS = 11;
   static final int LEGACY_DRINKS = 22;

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
      record.jumpDriveHelpShown = in.readBoolean();
      record.cloakHelpShown = in.readBoolean();
      if (in.available() != 0) throw new IOException("Expected an original 1.0.4 RMS record without extensions");
      migrateStockRecipes(record.blueprints);
      checkBlueprintMedals(record.achievements);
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

   private static void replaceOutstandingSlot(BluePrint plan, int slot) {
      if (plan.missingComponentsTons[slot] > 0) {
         plan.missingComponentsTons[slot] = Globals.getItems()[plan.getIndex()].getBlueprintComponentsQuantities()[slot];
      }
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
      BluePrint drive = plans[ModConfig.PLAN_KHADOR_DRIVE];
      int[] khador = drive.missingComponentsTons;
      int[] required = Globals.getItems()[drive.getIndex()].getBlueprintComponentsQuantities();
      for (int slot = 0; slot < 4; slot++) {
         khador[slot] = Math.min(khador[slot], required[slot]);
      }
   }

   private static void checkBlueprintMedals(int[] medals) {
      // Recheck old gold medals when the configured threshold includes the new plan.
      if (Achievements.VALUES[13][0] > LEGACY_BLUEPRINTS && medals[13] == 1) {
         medals[13] = 2;
      }
      if (Achievements.VALUES[14][0] > LEGACY_BLUEPRINTS && medals[14] == 1) {
         medals[14] = 2;
      }
   }

   int readRef(DataInputStream in, String[] keys) throws IOException {
      int id = in.readInt();
      return id == -1 ? -1 : index(id, keys.length);
   }

   int optionalRefBytes() {
      return 4;
   }

   int requiredRefBytes() {
      return 4;
   }

   void validate(GameRecord r) throws IOException {
      super.validate(r);
      int stage = index(r.currentCampaignMissionIndex, StoryStage.COMPLETE + 1);
      Mission story = r.storyMission;
      // Only Khador's original hand-in changes from 50 crystals to 5 essence.
      if (stage == StoryStage.COLLECT_VOID_ESSENCE && story != null && story.getType() == 8
            && story.getCommodityIndex() == ItemIds.VOID_CRYSTALS && story.getCommodityAmount_() == 50) {
         story.setCommodity(StoryData.ITEM[stage], StoryData.GOAL[stage]);
      }
   }

   void readWormhole(DataInputStream in, GameRecord record) throws IOException {
      record.wormholeStation = in.readInt();
      record.wormholeSystem = in.readInt();
      record.lastVisitedNonVoidOrbit = readId(in, StationIds.keys);
      record.wormHoleTick = in.readInt();
   }

   void readMining(DataInputStream in, GameRecord record) throws IOException {
      readFlags(in, record.minedOreTypes, LEGACY_MINERALS);
      readFlags(in, record.minedCoreTypes, LEGACY_MINERALS);
      record.missionGoodsCarried = in.readInt();
      record.minedOre = in.readInt();
      record.minedCores = in.readInt();
      record.boughtBooze = in.readInt();
      readFlags(in, record.drinkTypesPossesed, LEGACY_DRINKS);
      record.destroyedJunk = in.readInt();
   }

   void readMissionStatistics(DataInputStream in, GameRecord record) throws IOException {
      in.readInt(); // Reserved after the wingman counter.
      super.readMissionStatistics(in, record);
   }

   void readGoods(DataInputStream in, GameRecord record) throws IOException {
      int n = count(in, 14);
      record.waitingGoods = n > 0 ? new ProducedGood[n] : null;
      for (int i = 0; i < n; i++) {
         int product = readId(in, ItemIds.keys);
         int quantity = in.readInt();
         int station = readId(in, StationIds.keys);
         record.waitingGoods[i] = new ProducedGood(product, optionalText(in), station, quantity);
      }
   }

   static void readPrices(DataInputStream in, GameRecord record, int n) throws IOException {
      require(n >= 0 && n <= ModConfig.ITEM_COUNT);
      initPrices(record);
      for (int i = 0; i < n; i++) {
         record.highestItemPrices[i] = in.readInt();
      }
      for (int i = 0; i < n; i++) {
         record.lowestItemPrices[i] = in.readInt();
      }
      in.readFully(record.highestItemPriceSystems, 0, n);
      in.readFully(record.lowestItemPriceSystems, 0, n);
   }

   static void readFlags(DataInputStream in, boolean[] flags, int count) throws IOException {
      for (int i = 0; i < count; i++) {
         flags[i] = in.readBoolean();
      }
   }

   Station readStation(DataInputStream in) throws IOException {
      int id = in.readShort();
      return id == -1 ? null : readStationData(in, id);
   }

   String readMissionTarget(DataInputStream in) throws IOException {
      String name = super.readMissionTarget(in);
      in.readUTF(); // Discard the cached station name.
      return name;
   }
}
