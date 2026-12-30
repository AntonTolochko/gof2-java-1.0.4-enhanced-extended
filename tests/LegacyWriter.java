package GoF2;

import AE.GlobalStatus;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;

// Test fixtures only. The Enhanced MIDlet never writes legacy records.
public final class LegacyWriter extends LegacySaveReader {
   private static void writeGrades(DataOutputStream out, int count) throws IOException {
      // Deliberately stale. Gold for the systems and plans, no medal for cores.
      int[] grades = new int[count];
      grades[0] = grades[12] = grades[14] = 1;
      grades[2] = 2;
      grades[11] = 3;
      out.writeInt(count);
      for (int grade : grades) out.writeInt(grade);
   }

   static byte[] versionTwo(int count) throws IOException {
      // Only ACHV changed from v2 to v3. Keep the other nine sections intact.
      SaveSerializer writer = new SaveSerializer();
      byte[] current = writer.encode();
      ByteBuffer header = ByteBuffer.wrap(current);
      SaveBuffer old = new SaveBuffer(MAGIC, 2);
      for (int pos = 12; pos < current.length - 4; ) {
         int tag = header.getInt(pos), size = header.getInt(pos + 4);
         old.begin(tag);
         if (tag == 0x41434856) {
            writer.writeExperience(old.out);
            writer.writeCounters(old.out);
            writer.writeMining(old.out);
            writer.writeStatistics(old.out);
            writeGrades(old.out, count);
         } else {
            old.out.write(current, pos + 8, size);
         }
         pos += 8 + size;
      }
      return old.finish();
   }

   private byte[] recordStoreToByteArray() throws IOException {
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      DataOutputStream out = new DataOutputStream(bytes);
      writeFlags(out, Galaxy.getVisitedStations(), LEGACY_STATIONS);

      out.writeInt(Status.getCredits());
      out.writeInt(Status.getRating());
      out.writeLong(Status.getPlayingTime());
      writeExperience(out);
      out.writeInt(Status.getCurrentCampaignMission());
      this.writeMission(out, Status.getFreelanceMission());
      this.writeMission(out, Status.getCampaignMission());
      writeCounters(out);
      writeWormhole(out);

      writeMining(out);

      writeFlags(out, Status.systemsVisited, LEGACY_SYSTEMS);

      writeStatistics(out);
      writeGrades(out, 37);

      writeShip(out);

      writeItems(out, Status.getShip().getCargo());
      writeRecent(out);
      writeStation(out, Status.getStation());
      writeStanding(out);
      out.writeInt(1);
      out.writeInt(1);
      BluePrint[] plans = Status.getBluePrints();
      for (int i = 0; i < LEGACY_BLUEPRINTS; i++) {
         writeBlueprint(out, plans[i]);
      }

      writeGoods(out);

      writeWingmen(out);

      writeFlags(out, Status.visibleSystems, LEGACY_SYSTEMS);
      writePrices(out, LEGACY_ITEMS);
      Agent[] agents = Status.getSpecialAgents();
      for (int i = 0; i < LEGACY_AGENTS; i++) {
         writeAgent(out, agents[i]);
      }

      writeHints(out);
      out.writeBoolean(GlobalStatus.jumpDriveHelpShown);
      out.writeBoolean(GlobalStatus.cloakHelpShown);
      writeEnhancedProgress(out, plans);
      return bytes.toByteArray();
   }

   void writeRef(DataOutputStream out, String[] keys, int id) throws IOException {
      out.writeInt(id);
   }

   void writeWormhole(DataOutputStream out) throws IOException {
      out.writeInt(Status.wormholeStation);
      out.writeInt(Status.wormholeSystem);
      out.writeInt(Status.lastVisitedNonVoidOrbit);
      out.writeInt(Status.wormHoleTick);
   }

   void writeMining(DataOutputStream out) throws IOException {
      writeFlags(out, Status.minedOreTypes, LEGACY_MINERALS);
      writeFlags(out, Status.minedCoreTypes, LEGACY_MINERALS);
      out.writeInt(Status.missionGoodsCarried);
      out.writeInt(Status.minedOre);
      out.writeInt(Status.minedCores);
      out.writeInt(Status.boughtBooze);
      writeFlags(out, Status.drinkTypesPossesed, LEGACY_DRINKS);
      out.writeInt(Status.destroyedJunk);
   }

   void writeMissionStatistics(DataOutputStream out) throws IOException {
      out.writeInt(1);
      super.writeMissionStatistics(out);
   }

   void writeGood(DataOutputStream out, ProducedGood good) throws IOException {
      super.writeGood(out, good);
      writeText(out, good.stationName);
   }

   static void writeFlags(DataOutputStream out, boolean[] flags, int count) throws IOException {
      for (int i = 0; i < count; i++) {
         out.writeBoolean(flags[i]);
      }
   }

   void writeStation(DataOutputStream out, Station station) throws IOException {
      out.writeShort(station == null ? -1 : station.getId());
      if (station != null) writeStationData(out, station);
   }

   int offeredItemId(Agent person) {
      return person.getSellItemIndex();
   }

   void writeMissionTarget(DataOutputStream out, Mission task) throws IOException {
      super.writeMissionTarget(out, task);
      writeText(out, task.getTargetStationName());
   }

   private static void writePrices(DataOutputStream out, int n) throws IOException {
      for (int i = 0; i < n; i++) {
         out.writeInt(Status.highestItemPrices[i]);
      }
      for (int i = 0; i < n; i++) {
         out.writeInt(Status.lowestItemPrices[i]);
      }
      out.write(Status.highestItemPriceSystems, 0, n);
      out.write(Status.lowestItemPriceSystems, 0, n);
   }

   private static void writeBlueprint(DataOutputStream out, BluePrint recipe) throws IOException {
      int slots = stockRecipeWireSlots(recipe);
      for (int i = 0; i < slots; i++) {
         out.writeInt(i < recipe.missingComponentsTons.length ? recipe.missingComponentsTons[i] : 0);
      }
      out.writeInt(recipe.investedCredits);
      out.writeBoolean(recipe.unlocked);
      out.writeInt(recipe.timesProduced);
      out.writeInt(recipe.productionStationId);
      out.writeUTF(recipe.productionStationName == null ? "" : recipe.productionStationName);
   }

   private static void writeEnhancedProgress(DataOutputStream out, BluePrint[] plans) throws IOException {
      writeBlueprint(out, plans[LEGACY_BLUEPRINTS]);
      out.writeInt(RECIPE_PROGRESS);
      out.writeInt(plans[ModConfig.PLAN_RHODA_BLACKHOLE].missingComponentsTons[4]);
      out.writeInt(plans[ModConfig.PLAN_YIN_CO_SHADOW_NINJA].missingComponentsTons[6]);
      writeCatalogProgress(out, plans);
   }

   // Extra records after RCP1 use tag, byte length, catalog ID, payload.
   // Nothing is appended until there is state beyond the original slots.
   private static void writeCatalogProgress(DataOutputStream out, BluePrint[] plans) throws IOException {
      for (int id = LEGACY_ITEMS; id < Status.highestItemPrices.length; id++) {
         if (Status.highestItemPrices[id] != 0 || Status.lowestItemPrices[id] != 0) {
            out.writeInt(PRICE_RECORD);
            out.writeInt(14);
            out.writeInt(id);
            out.writeInt(Status.highestItemPrices[id]);
            out.writeInt(Status.lowestItemPrices[id]);
            out.writeByte(Status.highestItemPriceSystems[id]);
            out.writeByte(Status.lowestItemPriceSystems[id]);
         }
      }
      for (int i = LEGACY_BLUEPRINTS + 1; i < plans.length; i++) {
         BluePrint plan = plans[i];
         if (!plan.unlocked && plan.timesProduced == 0 && plan.productionStationId < 0 && plan.investedCredits == 0) {
            continue;
         }
         ByteArrayOutputStream bytes = new ByteArrayOutputStream();
         DataOutputStream block = new DataOutputStream(bytes);
         block.writeInt(plan.getIndex());
         int[] parts = plan.getIngredientList();
         block.writeInt(parts.length);
         for (int j = 0; j < parts.length; j++) {
            block.writeInt(parts[j]);
         }
         writeBlueprint(block, plan);
         block.close();
         out.writeInt(PLAN_RECORD);
         out.writeInt(bytes.size());
         out.write(bytes.toByteArray());
      }
      for (int id = LEGACY_SYSTEMS; id < Status.systemsVisited.length; id++) {
         out.writeInt(SYSTEM_RECORD);
         out.writeInt(6);
         out.writeInt(id);
         out.writeBoolean(Status.systemsVisited[id]);
         out.writeBoolean(Status.visibleSystems[id]);
      }
      boolean[] stations = Galaxy.getVisitedStations();
      for (int id = LEGACY_STATIONS; id < stations.length; id++) {
         if (stations[id]) {
            out.writeInt(STATION_RECORD);
            out.writeInt(5);
            out.writeInt(id);
            out.writeBoolean(true);
         }
      }
   }
}
