package GoF2;

import AE.GlobalStatus;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

// G2SV. All integers are big endian. Directory entries are tag + byte length.
// Use array views for decoding so a malformed block cannot consume its neighbor.
final class SaveSerializer extends SaveFields {
   private static final int MAGIC = 0x47325356; // G2SV
   private static final int VERSION = 2;
   private static final int META = 0, PLAYER = 1, SHIP = 2, CARGO = 3, WORLD = 4;
   private static final int ECONOMY = 5, MISSIONS = 6, PLANS = 7, MEDALS = 8, HINTS = 9;
   private static final int[] TAGS = {
      0x4D455441, 0x504C5952, 0x53484950, 0x43415247, 0x57524C44,
      0x45434F4E, 0x4D495353, 0x504C414E, 0x41434856, 0x48494E54
   };

   byte[] encode() throws IOException {
      keyed = true;
      SaveBuffer buffer = new SaveBuffer(MAGIC, VERSION);
      DataOutputStream out = buffer.out;
      Station station = Status.getStation();
      buffer.begin(TAGS[META]);
      out.writeLong(Status.getPlayingTime());
      writeRef(out, StationIds.keys, station.getId());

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
      writeSet(out, Galaxy.getVisitedStations(), StationIds.keys, 0);
      out.writeInt(Status.systemsVisited.length);
      for (int i = 0; i < Status.systemsVisited.length; i++) {
         writeRef(out, SystemIds.keys, i);
         out.writeBoolean(Status.systemsVisited[i]);
         out.writeBoolean(Status.visibleSystems[i]);
      }
      writeWormhole(out);

      buffer.begin(TAGS[ECONOMY]);
      writePriceHistory(out);
      writeRecent(out);
      writeStationData(out, station);

      buffer.begin(TAGS[MISSIONS]);
      writeRef(out, StoryStage.keys, Status.getCurrentCampaignMission());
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

   private void readWorld(DataInputStream in, GameRecord r) throws IOException {
      r.visibleSystems = new boolean[ModConfig.SYSTEM_COUNT];
      for (int i = 0; i < r.visibleSystems.length; i++) {
         r.visibleSystems[i] = Galaxy.getSystems()[i].isVisibleByDeafult();
      }
      if (!keyed) {
         int stations = in.readInt();
         require(stations >= ModConfig.STOCK_STATION_COUNT && stations <= r.visitedStations.length);
         readFlags(in, r.visitedStations, stations);
         int systems = in.readInt();
         require(systems >= ModConfig.STOCK_SYSTEM_COUNT && systems <= r.systemsVisited.length);
         readFlags(in, r.systemsVisited, systems);
         readFlags(in, r.visibleSystems, systems);
      } else {
         readSet(in, r.visitedStations, StationIds.keys, 0);
         boolean[] seen = new boolean[ModConfig.SYSTEM_COUNT];
         int n = in.readInt();
         require(n >= 0 && n <= seen.length);
         for (int i = 0; i < n; i++) {
            int id = readId(in, SystemIds.keys);
            require(!seen[id]);
            seen[id] = true;
            r.systemsVisited[id] = in.readBoolean();
            r.visibleSystems[id] = in.readBoolean();
         }
      }
      readWormhole(in, r);
   }

   private static boolean hasPrice(int id) {
      return Status.highestItemPrices[id] != 0 || Status.lowestItemPrices[id] != 0
         || Status.highestItemPriceSystems[id] != 0 || Status.lowestItemPriceSystems[id] != 0;
   }

   private void writePriceHistory(DataOutputStream out) throws IOException {
      int n = 0;
      for (int i = 0; i < ModConfig.ITEM_COUNT; i++) if (hasPrice(i)) n++;
      out.writeInt(n);
      for (int i = 0; i < ModConfig.ITEM_COUNT; i++) {
         if (!hasPrice(i)) continue;
         writeRef(out, ItemIds.keys, i);
         out.writeInt(Status.highestItemPrices[i]);
         writeRef(out, SystemIds.keys, Status.highestItemPriceSystems[i]);
         out.writeInt(Status.lowestItemPrices[i]);
         writeRef(out, SystemIds.keys, Status.lowestItemPriceSystems[i]);
      }
   }

   private void readPriceHistory(DataInputStream in, GameRecord r) throws IOException {
      int n = in.readInt();
      if (!keyed) {
         require(n >= ModConfig.STOCK_ITEM_COUNT + 1);
         readPrices(in, r, n);
         return;
      }
      require(n >= 0 && n <= ModConfig.ITEM_COUNT);
      initPrices(r);
      boolean[] seen = new boolean[ModConfig.ITEM_COUNT];
      for (int i = 0; i < n; i++) {
         int id = readId(in, ItemIds.keys);
         require(!seen[id]);
         seen[id] = true;
         r.highestItemPrices[id] = in.readInt();
         r.highestItemPriceSystems[id] = (byte)readId(in, SystemIds.keys);
         r.lowestItemPrices[id] = in.readInt();
         r.lowestItemPriceSystems[id] = (byte)readId(in, SystemIds.keys);
      }
   }

   private void writePlans(DataOutputStream out, BluePrint[] plans) throws IOException {
      int count = 0;
      for (int i = 0; i < plans.length; i++) if (plans[i].hasProgress()) count++;
      out.writeInt(count);
      for (int i = 0; i < plans.length; i++) {
         BluePrint plan = plans[i];
         if (!plan.hasProgress()) continue;
         writeRef(out, ItemIds.keys, plan.getIndex());
         int[] parts = plan.getIngredientList();
         out.writeInt(parts.length);
         for (int j = 0; j < parts.length; j++) {
            writeRef(out, ItemIds.keys, parts[j]);
            // The player owns the supplied material. Recipe requirements belong to the catalog.
            out.writeInt(Math.max(0, plan.getCurrentAmount(parts[j])));
         }
         out.writeBoolean(plan.unlocked);
         out.writeInt(plan.investedCredits);
         out.writeInt(plan.timesProduced);
         writeRef(out, StationIds.keys, plan.productionStationId);
      }
   }

   private BluePrint[] readPlans(DataInputStream in) throws IOException {
      BluePrint[] plans = BluePrint.forItems(Globals.getItems());
      int count = in.readInt();
      require(count >= 0 && count <= plans.length);
      if (!keyed) require(count > ModConfig.PLAN_PARTICLE_SHIELD);
      BluePrint[] byProduct = new BluePrint[ModConfig.ITEM_COUNT];
      for (int i = 0; i < plans.length; i++) byProduct[plans[i].getIndex()] = plans[i];
      for (int i = 0; i < count; i++) {
         int product = readId(in, ItemIds.keys);
         BluePrint plan = byProduct[product];
         require(plan != null && (keyed || plan == plans[i]));
         byProduct[product] = null; // Reject duplicate products.
         int[] parts = plan.getIngredientList();
         require(in.readInt() == parts.length);
         boolean[] filled = new boolean[parts.length];
         for (int j = 0; j < parts.length; j++) {
            int ingredient = readId(in, ItemIds.keys);
            int k = 0;
            while (k < parts.length && parts[k] != ingredient) k++;
            require(k < parts.length && !filled[k] && (keyed || k == j));
            filled[k] = true;
            int tons = in.readInt();
            require(tons >= 0);
            int required = plan.missingComponentsTons[k];
            plan.missingComponentsTons[k] = keyed ? Math.max(0, required - tons) : Math.min(tons, required);
         }
         plan.unlocked = in.readBoolean();
         plan.investedCredits = in.readInt();
         plan.timesProduced = in.readInt();
         plan.productionStationId = readRef(in, StationIds.keys);
         if (!keyed) in.readUTF(); // Cached station name.
         if (plan.productionStationId != -1) {
            plan.productionStationName = Galaxy.getStation(plan.productionStationId).getName();
         }
      }
      return plans;
   }

   private static int word(byte[] bytes, int offset) {
      return (bytes[offset] << 24) | ((bytes[offset + 1] & 255) << 16)
         | ((bytes[offset + 2] & 255) << 8) | (bytes[offset + 3] & 255);
   }

   // Check integrity even for menu entries. No ship, cargo or missions are
   // constructed until the player chooses a slot.
   private int[] directory(byte[] bytes) throws IOException {
      int end = bytes.length - 4;
      require(end >= 12 && word(bytes, 0) == MAGIC);
      require(word(bytes, 4) == 1 || word(bytes, 4) == VERSION);
      require(word(bytes, 8) == bytes.length && word(bytes, end) == SaveBuffer.checksum(bytes, end));
      keyed = word(bytes, 4) == VERSION;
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
      return offsets;
   }

   private static DataInputStream section(byte[] bytes, int offset) {
      return new DataInputStream(new ByteArrayInputStream(bytes, offset, word(bytes, offset - 4)));
   }

   static SaveSummary summary(byte[] bytes) throws IOException {
      SaveSerializer reader = new SaveSerializer();
      DataInputStream in = section(bytes, reader.directory(bytes)[META]);
      long time = in.readLong();
      require(time >= 0);
      int station = reader.readId(in, StationIds.keys);
      require(in.available() == 0);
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
               station = readId(in, StationIds.keys);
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
               readWorld(in, r);
               break;
            case ECONOMY:
               readPriceHistory(in, r);
               readRecent(in, r);
               r.currentStation = readStationData(in, station);
               break;
            case MISSIONS:
               r.currentCampaignMissionIndex = readId(in, StoryStage.keys);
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
