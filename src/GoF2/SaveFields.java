package GoF2;

import AE.GlobalStatus;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

// Shared wire fields for Enhanced and the desktop V3 importer.
// Each operation owns its own mission/agent recursion guard.
abstract class SaveFields {
   static final int RECENT_STATIONS = 3;
   private Mission mission;
   private Agent agent;
   private int depth;

   // V3 and G2SV v1 use numeric slots. V2 stores the catalog key directly.
   boolean keyed;

   final int readRef(DataInputStream in, String[] keys) throws IOException {
      if (!keyed) {
         int id = in.readInt();
         return id == -1 ? -1 : index(id, keys.length);
      }
      String key = in.readUTF();
      if (key.length() == 0) return -1;
      for (int id = 0; id < keys.length; id++) {
         if (key.equals(keys[id])) return id;
      }
      throw new IOException("Unknown catalog key: " + key);
   }

   final int readId(DataInputStream in, String[] keys) throws IOException {
      int id = readRef(in, keys);
      require(id >= 0);
      return id;
   }

   final void writeRef(DataOutputStream out, String[] keys, int id) throws IOException {
      if (keyed) out.writeUTF(id == -1 ? "" : keys[index(id, keys.length)]);
      else out.writeInt(id);
   }

   static void require(boolean valid) throws IOException {
      if (!valid) throw new IOException("Invalid save data");
   }

   static int count(DataInputStream in, int bytesPerEntry) throws IOException {
      int n = in.readInt();
      require(n >= -1 && n <= in.available() / bytesPerEntry);
      return n;
   }

   static int index(int value, int limit) throws IOException {
      require(value >= 0 && value < limit);
      return value;
   }

   final void validate(GameRecord r) throws IOException {
      require(r.currentStation != null && r.egoShip != null && r.playTime >= 0);
      index(r.currentCampaignMissionIndex, keyed ? StoryStage.keys.length : StoryStage.COMPLETE + 1);
      // Only the original Khador hand-in changed from 50 crystals to 5 essence.
      Mission story = r.storyMission;
      int stage = r.currentCampaignMissionIndex;
      if (!keyed && stage == StoryStage.COLLECT_VOID_ESSENCE && story != null && story.getType() == 8
            && story.getCommodityIndex() == ItemIds.VOID_CRYSTALS && story.getCommodityAmount_() == 50) {
         story.setCommodity(StoryData.ITEM[stage], StoryData.GOAL[stage]);
      }
      require(r.wormholeSystem == Status.WORMHOLES_DISABLED ||
            (r.wormholeSystem >= Status.NO_WORMHOLE && r.wormholeSystem < ModConfig.SYSTEM_COUNT));
      require(r.wormholeStation == Status.WORMHOLES_DISABLED ||
            (r.wormholeStation >= Status.NO_WORMHOLE && r.wormholeStation < ModConfig.STATION_COUNT));
      index(r.lastVisitedNonVoidOrbit, ModConfig.STATION_COUNT);
      for (int i = 0; i < r.highestItemPriceSystems.length; i++) {
         index(r.highestItemPriceSystems[i], ModConfig.SYSTEM_COUNT);
         index(r.lowestItemPriceSystems[i], ModConfig.SYSTEM_COUNT);
      }
   }

   final void readExperience(DataInputStream in, GameRecord record) throws IOException {
      record.kills = in.readInt();
      record.missionCount = in.readInt();
      record.level = in.readInt();
      record.lastWorth = in.readInt();
      record.goodsProduced = in.readInt();
      record.stationsVisited = in.readInt();
   }

   final void writeExperience(DataOutputStream out) throws IOException {
      out.writeInt(Status.getKills());
      out.writeInt(Status.getMissionCount());
      out.writeInt(Status.getLevel());
      out.writeInt(Status.getLastXP());
      out.writeInt(Status.getGoodsProduced());
      out.writeInt(Status.getStationsVisited());
   }

   final void readCounters(DataInputStream in, GameRecord record) throws IOException {
      record.jumpGateUses = in.readInt();
      record.cargoSalvaged = in.readInt();
      record.unused__ = in.readInt();
      record.pirateKills = in.readInt();
   }

   final void writeCounters(DataOutputStream out) throws IOException {
      out.writeInt(Status.getJumpgateUsed());
      out.writeInt(Status.getCargoSalvaged());
      out.writeInt(Status.setUnusedVar());
      out.writeInt(Status.getPirateKills());
   }

   final void readWormhole(DataInputStream in, GameRecord record) throws IOException {
      if (!keyed) {
         record.wormholeStation = in.readInt();
         record.wormholeSystem = in.readInt();
      } else if (in.readBoolean()) {
         record.wormholeStation = record.wormholeSystem = Status.WORMHOLES_DISABLED;
      } else {
         record.wormholeStation = readRef(in, StationIds.keys);
         record.wormholeSystem = readRef(in, SystemIds.keys);
      }
      record.lastVisitedNonVoidOrbit = readId(in, StationIds.keys);
      record.wormHoleTick = in.readInt();
   }

   final void writeWormhole(DataOutputStream out) throws IOException {
      if (!keyed) {
         out.writeInt(Status.wormholeStation);
         out.writeInt(Status.wormholeSystem);
      } else {
         boolean disabled = Status.wormholeSystem == Status.WORMHOLES_DISABLED;
         require(disabled == (Status.wormholeStation == Status.WORMHOLES_DISABLED));
         out.writeBoolean(disabled);
         if (!disabled) {
            writeRef(out, StationIds.keys, Status.wormholeStation);
            writeRef(out, SystemIds.keys, Status.wormholeSystem);
         }
      }
      writeRef(out, StationIds.keys, Status.lastVisitedNonVoidOrbit);
      out.writeInt(Status.wormHoleTick);
   }

   // V3 and G2SV v1 have no length prefix here. New types start uncollected.
   private static final int LEGACY_MINERALS = 11;
   private static final int LEGACY_DRINKS = 22;
   private static final String[] ORES = itemKeys(ModConfig.ORE_IDS);
   private static final String[] CORES = itemKeys(ModConfig.CORE_IDS);
   private static final String[] DRINKS = itemKeys(ModConfig.DRINK_IDS);

   private static String[] itemKeys(int[] ids) {
      String[] keys = new String[ids.length];
      for (int i = 0; i < ids.length; i++) keys[i] = ItemIds.keys[ids[i]];
      return keys;
   }

   // Keyed sets contain only the flags that have been earned.
   final void readSet(DataInputStream in, boolean[] flags, String[] keys, int legacyCount) throws IOException {
      if (!keyed) {
         readFlags(in, flags, legacyCount);
         return;
      }
      int n = in.readInt();
      require(n >= 0 && n <= flags.length);
      for (int i = 0; i < n; i++) {
         int slot = readId(in, keys);
         require(!flags[slot]);
         flags[slot] = true;
      }
   }

   final void writeSet(DataOutputStream out, boolean[] flags, String[] keys, int legacyCount) throws IOException {
      if (!keyed) {
         writeFlags(out, flags, legacyCount);
         return;
      }
      int n = 0;
      for (int i = 0; i < flags.length; i++) if (flags[i]) n++;
      out.writeInt(n);
      for (int i = 0; i < flags.length; i++) {
         if (flags[i]) writeRef(out, keys, i);
      }
   }

   final void readMining(DataInputStream in, GameRecord record) throws IOException {
      readSet(in, record.minedOreTypes, ORES, LEGACY_MINERALS);
      readSet(in, record.minedCoreTypes, CORES, LEGACY_MINERALS);

      record.missionGoodsCarried = in.readInt();
      record.minedOre = in.readInt();
      record.minedCores = in.readInt();
      record.boughtBooze = in.readInt();

      readSet(in, record.drinkTypesPossesed, DRINKS, LEGACY_DRINKS);

      record.destroyedJunk = in.readInt();
   }

   final void writeMining(DataOutputStream out) throws IOException {
      writeSet(out, Status.minedOreTypes, ORES, LEGACY_MINERALS);
      writeSet(out, Status.minedCoreTypes, CORES, LEGACY_MINERALS);

      out.writeInt(Status.missionGoodsCarried);
      out.writeInt(Status.minedOre);
      out.writeInt(Status.minedCores);
      out.writeInt(Status.boughtBooze);

      writeSet(out, Status.drinkTypesPossesed, DRINKS, LEGACY_DRINKS);

      out.writeInt(Status.destroyedJunk);
   }

   final void readStatistics(DataInputStream in, GameRecord record) throws IOException {
      record.passengersCarried = in.readInt();
      record.invisibleTime = in.readLong();
      record.bombsUsed = in.readInt();
      record.alienJunkSalvaged = in.readInt();
      record.barInteractions = in.readInt();
      record.commandedWingmen = in.readInt();
      if (!keyed) in.readInt(); // Reserved V3 field.
      record.asteroidsDestroyed = in.readInt();
      record.maxFreeCargo = in.readInt();
      record.missionsRejected = in.readInt();
      record.askedToRepeate = in.readInt();
      record.acceptedNotAskingDifficulty = in.readInt();
      record.acceptedNotAskingLocation = in.readInt();
   }

   final void writeStatistics(DataOutputStream out) throws IOException {
      out.writeInt(Status.passengersCarried);
      out.writeLong(Status.invisibleTime);
      out.writeInt(Status.bombsUsed);
      out.writeInt(Status.alienJunkSalvaged);
      out.writeInt(Status.barInteractions);
      out.writeInt(Status.commandedWingmen);
      if (!keyed) out.writeInt(1);
      out.writeInt(Status.asteroidsDestroyed);
      out.writeInt(Status.maxFreeCargo);
      out.writeInt(Status.missionsRejected);
      out.writeInt(Status.askedToRepeate);
      out.writeInt(Status.acceptedNotAskingDifficulty);
      out.writeInt(Status.acceptedNotAskingLocation);
   }

   final void readMedals(DataInputStream in, GameRecord record) throws IOException {
      int length = count(in, 4);
      require(length == Achievements.VALUES.length);
      record.achievements = new int[length];

      for (int i = 0; i < record.achievements.length; i++) {
         record.achievements[i] = in.readInt();
      }
   }

   final void writeMedals(DataOutputStream out) throws IOException {
      int[] medals = Achievements.getMedals();
      out.writeInt(medals.length);

      for (int i = 0; i < medals.length; i++) {
         out.writeInt(medals[i]);
      }
   }

   final void readShip(DataInputStream in, GameRecord record) throws IOException {
      record.egoShip = Globals.getShips()[readId(in, ShipIds.keys)].cloneBase();
      record.egoShip.setRace(in.readInt());
      int length = count(in, keyed ? 2 : 4);
      require(length == record.egoShip.getEquipment().length);
      if (length > 0) {
         Item[] equipment = new Item[length];

         for (int i = 0; i < length; i++) {
            int id = readRef(in, ItemIds.keys);
            if (id != -1) {
               int amount = in.readInt();
               equipment[i] = Globals.getItems()[id].getCopyInAmmount(amount, Globals.getItems()[id].getMaxPrice());
               equipment[i].setUnsaleable(in.readBoolean());
            }
         }

         record.egoShip.replaceEquipment(equipment);
      }
   }

   final void writeShip(DataOutputStream out) throws IOException {
      writeRef(out, ShipIds.keys, Status.getShip().getIndex());
      out.writeInt(Status.getShip().getRace());
      Item[] equipment;
      if ((equipment = Status.getShip().getEquipment()) == null) {
         out.writeInt(0);
      } else {
         out.writeInt(equipment.length);

         for (int i = 0; i < equipment.length; i++) {
            writeRef(out, ItemIds.keys, equipment[i] == null ? -1 : equipment[i].getIndex());
            if (equipment[i] != null) {
               out.writeInt(equipment[i].getAmount());
               out.writeBoolean(equipment[i].setUnsaleable());
            }
         }
      }
   }

   final void readRecent(DataInputStream in, GameRecord record) throws IOException {
      record.lastVisitedStations = new Station[RECENT_STATIONS];
      for (int i = 0; i < RECENT_STATIONS; i++) {
         record.lastVisitedStations[i] = readStation(in);
      }
   }

   final void writeRecent(DataOutputStream out) throws IOException {
      Station[] recent = Status.getLastVisitedStations();
      for (int i = 0; i < RECENT_STATIONS; i++) {
         writeStation(out, recent == null ? null : recent[i]);
      }
   }

   final void readGoods(DataInputStream in, GameRecord record) throws IOException {
      int n;
      if ((n = count(in, keyed ? 10 : 14)) <= 0) {
         record.waitingGoods = null;
      } else {
         ProducedGood[] goods = new ProducedGood[n];

         for (int i = 0; i < goods.length; i++) {
            int product = readId(in, ItemIds.keys);
            int quantity = in.readInt();
            int station = readId(in, StationIds.keys);
            String name = keyed ? Galaxy.getStation(station).getName() : optionalText(in);
            goods[i] = new ProducedGood(product, name, station, quantity);
         }

         record.waitingGoods = goods;
      }
   }

   final void writeGoods(DataOutputStream out) throws IOException {
      ProducedGood[] goods;
      if ((goods = Status.getWaitingGoods()) == null) {
         out.writeInt(-1);
      } else {
         int n = 0;

         for (int i = 0; i < goods.length; i++) {
            if (goods[i] != null) {
               n++;
            }
         }

         if (n == 0) {
            out.writeInt(-1);
         } else {
            out.writeInt(n);

            for (int i = 0; i < goods.length; i++) {
               if (goods[i] != null) {
                  writeRef(out, ItemIds.keys, goods[i].index);
                  out.writeInt(goods[i].producedQuantity);
                  writeRef(out, StationIds.keys, goods[i].stationId);
                  if (!keyed) writeText(out, goods[i].stationName);
               }
            }
         }
      }
   }

   final void readWingmen(DataInputStream in, GameRecord record) throws IOException {
      int n;
      if ((n = count(in, 2)) <= 0) {
         record.wingmenNames = null;
      } else {
         record.wingmenNames = new String[n];
         for (int i = 0; i < n; i++) {
            record.wingmenNames[i] = in.readUTF();
         }
         record.wingmanRace = in.readInt();
         record.wingmenTimeRemaining = in.readInt();
         int faceLength = count(in, 1);
         require(faceLength >= 0);
         record.wingmanFace = new byte[faceLength];

         for (int i = 0; i < record.wingmanFace.length; i++) {
            record.wingmanFace[i] = in.readByte();
         }
      }

      record.passengerCount = in.readInt();
   }

   final void writeWingmen(DataOutputStream out) throws IOException {
      if (Status.wingmenNames == null || Status.wingmenNames.length == 0) {
         out.writeInt(-1);
      } else {
         out.writeInt(Status.wingmenNames.length);

         for (int i = 0; i < Status.wingmenNames.length; i++) {
            out.writeUTF(Status.wingmenNames[i]);
         }

         out.writeInt(Status.wingmanRace);
         out.writeInt(Status.wingmenTimeRemaining);
         out.writeInt(Status.wingmanFace.length);

         for (int i = 0; i < Status.wingmanFace.length; i++) {
            out.writeByte(Status.wingmanFace[i]);
         }
      }

      out.writeInt(Status.passengerCount);
   }

   final void readHints(DataInputStream in, GameRecord record) throws IOException {
      record.shopHelpShown = in.readBoolean();
      record.shipHelpShown = in.readBoolean();
      record.actionsHelpShown = in.readBoolean();
      record.bluePrintsHelpShown = in.readBoolean();
      record.bluePrintInfoHelpShown = in.readBoolean();
      record.barHelpShown = in.readBoolean();
      record.galaxyMapHelpShown = in.readBoolean();
      record.systemMapHelpShown = in.readBoolean();
      record.unused12121_ = in.readBoolean();
      record.miningHelpShown = in.readBoolean();
      record.asteroidHelpShown = in.readBoolean();
      record.missionsHelpShown = in.readBoolean();
      record.cargoFullHelpShown = in.readBoolean();
      record.wingmenHelpShown = in.readBoolean();
      record.actionMenuHelpShown = in.readBoolean();
      record.boosterHelpShown = in.readBoolean();
      record.statusHelpShown = in.readBoolean();
      record.medalsHelpShown = in.readBoolean();
      record.fanWingmenNoticeShown = in.readBoolean();
      record.voidxNoticeShown = in.readBoolean();
      record.reputationHelpShown = in.readBoolean();
      record.buyingHelpShown = in.readBoolean();
      record.itemMountingHelpShown = in.readBoolean();
      record.itemMounting2HelpShown = in.readBoolean();
      record.interplanetHelpShown = in.readBoolean();
      record.loadingsCount = in.readLong();
      record.timeSpentLoading = in.readLong();
   }

   final void writeHints(DataOutputStream out) throws IOException {
      out.writeBoolean(GlobalStatus.shopHelpShown);
      out.writeBoolean(GlobalStatus.shipHelpShown);
      out.writeBoolean(GlobalStatus.actionsHelpShown);
      out.writeBoolean(GlobalStatus.bluePrintsHelpShown);
      out.writeBoolean(GlobalStatus.bluePrintInfoHelpShown);
      out.writeBoolean(GlobalStatus.barHelpShown);
      out.writeBoolean(GlobalStatus.galaxyMapHelpShown);
      out.writeBoolean(GlobalStatus.systemMapHelpShown);
      out.writeBoolean(GlobalStatus.somehelpShown_unused_);
      out.writeBoolean(GlobalStatus.miningHelpShown);
      out.writeBoolean(GlobalStatus.asteroidHelpShown);
      out.writeBoolean(GlobalStatus.missionsHelpShown);
      out.writeBoolean(GlobalStatus.cargoFullHelpShown);
      out.writeBoolean(GlobalStatus.wingmenHelpShown);
      out.writeBoolean(GlobalStatus.actionMenuHelpShown);
      out.writeBoolean(GlobalStatus.boosterHelpShown);
      out.writeBoolean(GlobalStatus.statusHelpShown);
      out.writeBoolean(GlobalStatus.medalsHelpShown);
      out.writeBoolean(GlobalStatus.fanWingmenNoticeShown);
      out.writeBoolean(GlobalStatus.voidxNoticeShown);
      out.writeBoolean(GlobalStatus.reputationHelpShown);
      out.writeBoolean(GlobalStatus.buyingHelpShown);
      out.writeBoolean(GlobalStatus.itemMountingHelpShown);
      out.writeBoolean(GlobalStatus.itemMounting2HelpShown);
      out.writeBoolean(GlobalStatus.interplanetHelpShown);
      out.writeLong(Status.loadingsCount);
      out.writeLong(Status.loadingTime);
   }


   static void readStanding(DataInputStream in, GameRecord record) throws IOException {
      record.standing = new Standing();
      int[] values = record.standing.getStanding();
      for (int i = 0; i < values.length; i++) values[i] = in.readInt();
   }

   static void writeStanding(DataOutputStream out) throws IOException {
      int[] values = Status.getStanding().getStanding();
      for (int i = 0; i < values.length; i++) out.writeInt(values[i]);
   }

   static void initPrices(GameRecord record) {
      record.highestItemPrices = new int[ModConfig.ITEM_COUNT];
      record.lowestItemPrices = new int[ModConfig.ITEM_COUNT];
      record.highestItemPriceSystems = new byte[ModConfig.ITEM_COUNT];
      record.lowestItemPriceSystems = new byte[ModConfig.ITEM_COUNT];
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

   static void writeFlags(DataOutputStream out, boolean[] flags, int count) throws IOException {
      for (int i = 0; i < count; i++) {
         out.writeBoolean(flags[i]);
      }
   }

   // Cargo and station stock have the same layout. Equipment slots use a
   // separate encoding with an optional item and no price field.
   final Item[] readItems(DataInputStream in) throws IOException {
      int count = count(in, keyed ? 12 : 13);
      if (count <= 0) {
         return null;
      }

      Item[] items = new Item[count];
      for (int i = 0; i < count; i++) {
         Item model = Globals.getItems()[readId(in, ItemIds.keys)];
         int amount = in.readInt();
         int price = in.readInt();
         Item item = model.getCopyInAmmount(amount, price);
         item.setUnsaleable(in.readBoolean());
         items[i] = item;
      }
      return items;
   }

   final void writeItems(DataOutputStream out, Item[] items) throws IOException {
      int count = items == null ? 0 : items.length;
      out.writeInt(count);
      for (int i = 0; i < count; i++) {
         writeRef(out, ItemIds.keys, items[i].getIndex());
         out.writeInt(items[i].getAmount());
         out.writeInt(items[i].getSinglePrice());
         out.writeBoolean(items[i].setUnsaleable());
      }
   }

   final Station readStation(DataInputStream in) throws IOException {
      int stationId = keyed ? readRef(in, StationIds.keys) : in.readShort();
      if (stationId == -1) {
         return null;
      }
      return readStationData(in, stationId);
   }

   final Station readStationData(DataInputStream in, int stationId) throws IOException {
      Station station = Galaxy.getStation(index(stationId, ModConfig.STATION_COUNT));
      Item[] stock = readItems(in);
      if (stock != null) {
         station.setShopItems(stock);
      }

      int shipCount = count(in, keyed ? 7 : 8);
      if (shipCount > 0) {
         Ship[] ships = new Ship[shipCount];
         for (int i = 0; i < shipCount; i++) {
            ships[i] = Globals.getShips()[readId(in, ShipIds.keys)].cloneBase();
            ships[i].setRace(in.readInt());
         }
         station.setShopShips(ships);
      }

      // Minimum payload includes five optional keys (two bytes each when absent).
      int agentCount = count(in, keyed ? 67 : 77);
      if (agentCount > 0) {
         Agent[] agents = new Agent[agentCount];
         for (int i = 0; i < agentCount; i++) {
            agents[i] = readAgent(in);
         }
         station.setBarAgents(agents);
      }
      return station;
   }

   final void writeStation(DataOutputStream out, Station station) throws IOException {
      int id = station == null ? -1 : station.getId();
      if (keyed) writeRef(out, StationIds.keys, id);
      else out.writeShort(id);
      if (station != null) writeStationData(out, station);
   }

   final void writeStationData(DataOutputStream out, Station station) throws IOException {
      writeItems(out, station.getShopItems());

      Ship[] ships = station.getShopShips();
      int shipCount = ships == null ? 0 : ships.length;
      out.writeInt(shipCount);
      for (int i = 0; i < shipCount; i++) {
         writeRef(out, ShipIds.keys, ships[i].getIndex());
         out.writeInt(ships[i].getRace());
      }

      Agent[] agents = station.getBarAgents();
      int agentCount = agents == null ? 0 : agents.length;
      out.writeInt(agentCount);
      for (int i = 0; i < agentCount; i++) {
         writeAgent(out, agents[i]);
      }
   }

   private static void writeText(DataOutputStream out, String text) throws IOException {
      out.writeUTF(text == null ? "" : text);
   }

   private static String optionalText(DataInputStream in) throws IOException {
      String text = in.readUTF();
      return text.length() == 0 ? null : text;
   }

   private static void writeFace(DataOutputStream out, byte[] face) throws IOException {
      out.writeInt(face == null ? -1 : face.length);
      if (face != null) out.write(face);
   }

   private static byte[] readFace(DataInputStream in) throws IOException {
      int length = count(in, 1);
      if (length <= 0) return null;
      byte[] face = new byte[length];
      in.readFully(face);
      return face;
   }

   final void writeAgent(DataOutputStream out, Agent person) throws IOException {
      out.writeInt(person.getCosts());
      writeRef(out, SystemIds.keys, person.getSellSystemIndex());
      writeRef(out, ItemIds.keys, person.getSellBlueprintIndex());
      out.writeInt(person.getEvent());
      out.writeInt(person.getMessageId());
      out.writeInt(person.getType());
      out.writeInt(person.getRace());
      writeRef(out, ItemIds.keys, keyed && person.getSellItemQuantity() == 0 ? -1 : person.getSellItemIndex());
      out.writeInt(person.getSellItemPrice());
      out.writeInt(person.getSellItemQuantity());
      writeRef(out, StationIds.keys, person.getStationId());
      writeRef(out, SystemIds.keys, person.getSystemId());
      out.writeInt(person.wingmanFriendsCount);
      out.writeBoolean(person.isMale());
      out.writeBoolean(person.hasReward());
      out.writeBoolean(person.hasAcceptedOffer());
      out.writeBoolean(person.wasAskedForDifficulty);
      out.writeBoolean(person.wasAskedForLocation);
      writeFace(out, person.getImageParts());
      writeText(out, person.getMessage());
      writeText(out, person.fullName);
      writeText(out, person.getStationName());
      writeText(out, person.systemName);
      writeText(out, person.wingman1Name);
      writeText(out, person.wingman2Name);

      // Agent and mission can point back to one another. Only suppress a
      // back-reference on the current path, never data from another section.
      Mission offer = person.getMission();
      if (offer == null || offer == mission) {
         out.writeInt(-1);
         return;
      }
      out.writeInt(1);
      require(++depth <= 8);
      Agent previous = agent;
      agent = person;
      writeMission(out, offer);
      agent = previous;
      depth--;
   }

   final Agent readAgent(DataInputStream in) throws IOException {
      int costs = in.readInt();
      int secretSystem = readRef(in, SystemIds.keys);
      int blueprint = readRef(in, ItemIds.keys);
      int event = in.readInt();
      int messageId = in.readInt();
      int type = in.readInt();
      int race = in.readInt();
      int item = readRef(in, ItemIds.keys);
      int price = in.readInt();
      int quantity = in.readInt();
      int station = readRef(in, StationIds.keys);
      int system = readRef(in, SystemIds.keys);
      int friends = in.readInt();
      boolean male = in.readBoolean();
      boolean reward = in.readBoolean();
      boolean accepted = in.readBoolean();
      boolean askedDifficulty = in.readBoolean();
      boolean askedLocation = in.readBoolean();
      byte[] face = readFace(in);
      String message = in.readUTF();
      String name = in.readUTF();
      Agent person = new Agent(messageId, name, station, system, race, male, secretSystem, blueprint, price);
      person.setCosts(costs);
      person.setEvent(event);
      person.setOffer(type);
      person.setSellItemData(item, quantity, price);
      person.wingmanFriendsCount = friends;
      person.giveRewardAtNextChat(reward);
      person.setOfferAccepted(accepted);
      person.wasAskedForDifficulty = askedDifficulty;
      person.wasAskedForLocation = askedLocation;
      person.setImageParts(face);
      person.setMessage(message);
      person.setStationName(in.readUTF());
      person.setSystemName(in.readUTF());
      person.wingman1Name = optionalText(in);
      person.wingman2Name = optionalText(in);
      if (in.readInt() > 0) {
         require(++depth <= 8);
         person.setMission(readMission(in));
         depth--;
      }
      return person;
   }

   final void writeMission(DataOutputStream out, Mission task) throws IOException {
      out.writeInt(task.getType());
      if (task.isEmpty()) return;
      writeText(out, task.getClientName());
      writeText(out, task.getTargetName());
      if (!keyed) writeText(out, task.getTargetStationName());
      out.writeBoolean(task.isCampaignMission());
      writeFace(out, task.getClientImage());
      out.writeInt(task.getClientRace());
      out.writeInt(task.getBonus());
      out.writeInt(task.getReward());
      writeRef(out, StationIds.keys, task.getTargetStation());
      out.writeInt(task.getDifficulty());
      writeRef(out, ItemIds.keys, task.getCommodityIndex());
      out.writeInt(task.getCommodityAmount_());
      out.writeInt(task.getStatusValue_());
      out.writeBoolean(task.isVisible());
      Agent client = task.getAgent();
      if (client == null || client == agent) {
         out.writeInt(-1);
         return;
      }
      out.writeInt(1);
      require(++depth <= 8);
      Mission previous = mission;
      mission = task;
      writeAgent(out, client);
      mission = previous;
      depth--;
   }

   final Mission readMission(DataInputStream in) throws IOException {
      int type = in.readInt();
      if (type == -1) return Mission.emptyMission_;
      String clientName = optionalText(in);
      String targetName = optionalText(in);
      if (!keyed) in.readUTF(); // Cached station name.
      boolean campaign = in.readBoolean();
      byte[] face = readFace(in);
      int race = in.readInt();
      int bonus = in.readInt();
      int reward = in.readInt();
      int station = readRef(in, StationIds.keys);
      int difficulty = in.readInt();
      Mission task = campaign ? new Mission(type, reward, station)
         : new Mission(type, clientName, face, race, reward, station, difficulty);
      task.setBonus(bonus);
      task.setCommodity(readRef(in, ItemIds.keys), in.readInt());
      task.setTasksTreshold_(in.readInt());
      task.setVisible(in.readBoolean());
      if (in.readInt() > 0) {
         require(++depth <= 8);
         task.setAgent(readAgent(in));
         depth--;
      }
      task.setTargetName(targetName);
      return task;
   }
}
