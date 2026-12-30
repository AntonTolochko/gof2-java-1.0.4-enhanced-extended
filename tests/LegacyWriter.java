package GoF2;

import AE.GlobalStatus;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;

// Test fixtures only. The Enhanced MIDlet never writes legacy records.
public final class LegacyWriter extends LegacySaveReader {
   private static void writeGrades(DataOutputStream out) throws IOException {
      // Deliberately stale. Gold for the systems and plans, no medal for cores.
      int[] grades = new int[37];
      grades[0] = grades[12] = grades[14] = 1;
      grades[2] = 2;
      grades[11] = 3;
      out.writeInt(grades.length);
      for (int grade : grades) out.writeInt(grade);
   }

   static byte[] particle(byte[] stock, int wueterionLeft) throws IOException {
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      bytes.write(stock);
      DataOutputStream out = new DataOutputStream(bytes);
      for (int tons : new int[]{1, wueterionLeft, 30, 20, 25}) out.writeInt(tons);
      out.writeInt(10000);
      out.writeBoolean(true);
      out.writeInt(3);
      out.writeInt(55);
      out.writeUTF("Kappa");
      return bytes.toByteArray();
   }

   byte[] recordStoreToByteArray() throws IOException {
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
      writeGrades(out);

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
}
