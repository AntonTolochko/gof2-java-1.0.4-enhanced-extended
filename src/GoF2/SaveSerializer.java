package GoF2;

import AE.GlobalStatus;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

// G2SV v1. All integers are big endian. Directory entries are tag + byte length.
// Use array views for decoding so a malformed block cannot consume its neighbor.
final class SaveSerializer extends SaveFields {
   private static final int MAGIC = 0x47325356; // G2SV
   private static final int VERSION = 1;
   private static final int META = 0, PLAYER = 1, SHIP = 2, CARGO = 3, WORLD = 4;
   private static final int ECONOMY = 5, MISSIONS = 6, PLANS = 7, MEDALS = 8, HINTS = 9;
   private static final int[] TAGS = {
      0x4D455441, 0x504C5952, 0x53484950, 0x43415247, 0x57524C44,
      0x45434F4E, 0x4D495353, 0x504C414E, 0x41434856, 0x48494E54
   };

   byte[] encode() throws IOException {
      SaveBuffer buffer = new SaveBuffer(MAGIC, VERSION);
      DataOutputStream out = buffer.out;
      Station station = Status.getStation();
      buffer.begin(TAGS[META]);
      out.writeLong(Status.getPlayingTime());
      out.writeInt(index(station.getId(), ModConfig.STATION_COUNT));

      buffer.begin(TAGS[PLAYER]);
      out.writeInt(Status.getCredits());
      out.writeInt(Status.getRating());
      writeStanding(out);
      writeWingmen(out);

      buffer.begin(TAGS[SHIP]);
      writeShip(out);
      buffer.begin(TAGS[CARGO]);
      writeItems(out, Status.getShip().getCargo());

      buffer.begin(TAGS[WORLD]);
      boolean[] stations = Galaxy.getVisitedStations();
      out.writeInt(stations.length);
      writeFlags(out, stations, stations.length);
      out.writeInt(Status.systemsVisited.length);
      writeFlags(out, Status.systemsVisited, Status.systemsVisited.length);
      writeFlags(out, Status.visibleSystems, Status.systemsVisited.length);
      writeWormhole(out);

      buffer.begin(TAGS[ECONOMY]);
      out.writeInt(Status.highestItemPrices.length);
      writePrices(out, Status.highestItemPrices.length);
      writeRecent(out);
      writeStationData(out, station);

      buffer.begin(TAGS[MISSIONS]);
      out.writeInt(Status.getCurrentCampaignMission());
      writeMission(out, Status.getFreelanceMission());
      writeMission(out, Status.getCampaignMission());
      Agent[] agents = Status.getSpecialAgents();
      require(agents != null && agents.length == ModConfig.AGENT_COUNT);
      out.writeInt(agents.length);
      for (int i = 0; i < agents.length; i++) writeAgent(out, agents[i]);

      buffer.begin(TAGS[PLANS]);
      writePlans(out, Status.getBluePrints());
      writeGoods(out);
      buffer.begin(TAGS[MEDALS]);
      writeExperience(out);
      writeCounters(out);
      writeMining(out);
      writeStatistics(out);
      writeMedals(out);
      buffer.begin(TAGS[HINTS]);
      writeHints(out);
      out.writeBoolean(GlobalStatus.jumpDriveHelpShown);
      out.writeBoolean(GlobalStatus.cloakHelpShown);
      return buffer.finish();
   }

   private static void writePlans(DataOutputStream out, BluePrint[] plans) throws IOException {
      out.writeInt(plans.length);
      for (int i = 0; i < plans.length; i++) {
         BluePrint plan = plans[i];
         out.writeInt(plan.getIndex());
         int[] parts = plan.getIngredientList();
         out.writeInt(parts.length);
         for (int j = 0; j < parts.length; j++) {
            out.writeInt(parts[j]);
            out.writeInt(plan.missingComponentsTons[j]);
         }
         out.writeBoolean(plan.unlocked);
         out.writeInt(plan.investedCredits);
         out.writeInt(plan.timesProduced);
         out.writeInt(plan.productionStationId);
         out.writeUTF(plan.productionStationName == null ? "" : plan.productionStationName);
      }
   }

   private static BluePrint[] readPlans(DataInputStream in) throws IOException {
      BluePrint[] plans = BluePrint.forItems(Globals.getItems());
      int count = in.readInt();
      require(count > ModConfig.PLAN_PARTICLE_SHIELD && count <= plans.length);
      // Product IDs are ordered. New definitions can only append to the catalog.
      for (int i = 0; i < count; i++) {
         BluePrint plan = plans[i];
         require(in.readInt() == plan.getIndex());
         int[] parts = plan.getIngredientList();
         require(in.readInt() == parts.length);
         for (int j = 0; j < parts.length; j++) {
            require(in.readInt() == parts[j]);
            int remaining = in.readInt();
            require(remaining >= 0);
            plan.missingComponentsTons[j] = Math.min(remaining, plan.getTotalAmount(parts[j]));
         }
         plan.unlocked = in.readBoolean();
         plan.investedCredits = in.readInt();
         plan.timesProduced = in.readInt();
         plan.productionStationId = in.readInt();
         require(plan.productionStationId >= -1 && plan.productionStationId < ModConfig.STATION_COUNT);
         String name = in.readUTF();
         plan.productionStationName = name.length() == 0 ? null : name;
      }
      return plans;
   }

   private static int word(byte[] bytes, int offset) {
      return (bytes[offset] << 24) | ((bytes[offset + 1] & 255) << 16)
         | ((bytes[offset + 2] & 255) << 8) | (bytes[offset + 3] & 255);
   }

   // Check integrity even for menu entries. No ship, cargo or missions are
   // constructed until the player chooses a slot.
   private static int[] directory(byte[] bytes) throws IOException {
      int end = bytes.length - 4;
      require(end >= 12 && word(bytes, 0) == MAGIC && word(bytes, 4) == VERSION);
      require(word(bytes, 8) == bytes.length && word(bytes, end) == SaveBuffer.checksum(bytes, end));
      int[] offsets = new int[TAGS.length];
      int pos = 12;
      while (pos < end) {
         require(end - pos >= 8);
         int tag = word(bytes, pos);
         int size = word(bytes, pos + 4);
         pos += 8;
         require(size >= 0 && size <= end - pos);
         for (int i = 0; i < TAGS.length; i++) {
            if (tag == TAGS[i]) {
               require(offsets[i] == 0 && size > 0);
               offsets[i] = pos;
               break;
            }
         }
         pos += size;
      }
      for (int i = 0; i < offsets.length; i++) require(offsets[i] != 0);
      require(word(bytes, offsets[META] - 4) == 12);
      return offsets;
   }

   private static DataInputStream section(byte[] bytes, int offset) {
      return new DataInputStream(new ByteArrayInputStream(bytes, offset, word(bytes, offset - 4)));
   }

   static SaveSummary summary(byte[] bytes) throws IOException {
      DataInputStream in = section(bytes, directory(bytes)[META]);
      long time = in.readLong();
      require(time >= 0);
      int station = index(in.readInt(), ModConfig.STATION_COUNT);
      return new SaveSummary(time, Galaxy.getStation(station).getName());
   }

   GameRecord decode(byte[] bytes) throws IOException {
      int[] offsets = directory(bytes);
      GameRecord r = new GameRecord();
      int station = -1;
      for (int i = 0; i < offsets.length; i++) {
         DataInputStream in = section(bytes, offsets[i]);
         switch (i) {
            case META:
               r.playTime = in.readLong();
               station = index(in.readInt(), ModConfig.STATION_COUNT);
               break;
            case PLAYER:
               r.credits = in.readInt();
               r.rating = in.readInt();
               readStanding(in, r);
               readWingmen(in, r);
               break;
            case SHIP:
               readShip(in, r);
               break;
            case CARGO:
               Item[] cargo = readItems(in);
               if (cargo != null) r.egoShip.restoreCargo(cargo);
               break;
            case WORLD:
               int stations = in.readInt();
               require(stations >= ModConfig.STOCK_STATION_COUNT && stations <= r.visitedStations.length);
               readFlags(in, r.visitedStations, stations);
               int systems = in.readInt();
               require(systems >= ModConfig.STOCK_SYSTEM_COUNT && systems <= r.systemsVisited.length);
               r.visibleSystems = new boolean[ModConfig.SYSTEM_COUNT];
               readFlags(in, r.systemsVisited, systems);
               readFlags(in, r.visibleSystems, systems);
               for (int id = systems; id < r.visibleSystems.length; id++) {
                  r.visibleSystems[id] = Galaxy.getSystems()[id].isVisibleByDeafult();
               }
               readWormhole(in, r);
               break;
            case ECONOMY:
               int items = in.readInt();
               require(items >= ModConfig.STOCK_ITEM_COUNT + 1);
               readPrices(in, r, items);
               readRecent(in, r);
               r.currentStation = readStationData(in, station);
               break;
            case MISSIONS:
               r.currentCampaignMissionIndex = in.readInt();
               r.freelanceMission = readMission(in);
               r.storyMission = readMission(in);
               require(in.readInt() == ModConfig.AGENT_COUNT);
               r.specialAgents = new Agent[ModConfig.AGENT_COUNT];
               for (int j = 0; j < r.specialAgents.length; j++) r.specialAgents[j] = readAgent(in);
               break;
            case PLANS:
               r.blueprints = readPlans(in);
               readGoods(in, r);
               break;
            case MEDALS:
               readExperience(in, r);
               readCounters(in, r);
               readMining(in, r);
               readStatistics(in, r);
               readMedals(in, r);
               break;
            case HINTS:
               readHints(in, r);
               r.jumpDriveHelpShown = in.readBoolean();
               r.cloakHelpShown = in.readBoolean();
               break;
         }
         require(in.available() == 0);
      }
      validate(r);
      return r;
   }
}
