package GoF2;

import java.io.DataInputStream;
import java.io.IOException;

// Desktop only. RMS and G2SV v1 share numeric references and fixed-length flag sets.
abstract class LegacySaveFields extends SaveSerializer {
   static final int LEGACY_MINERALS = 11;
   static final int LEGACY_DRINKS = 22;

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
