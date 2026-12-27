package GoF2;

import AE.GlobalStatus;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import javax.microedition.rms.RecordStore;
import javax.microedition.rms.RecordStoreException;

public final class RecordHandler {
   // V3 serializes these blocks positionally, without a count. Keep their sizes
   // independent of the runtime catalog, or every subsequent field moves.
   private static final int LEGACY_STATIONS = 100;
   private static final int LEGACY_SYSTEMS = 22;
   private static final int LEGACY_DRINKS = 22;
   private static final int LEGACY_ORES = 11;
   private static final int LEGACY_AGENTS = 16;
   private static final int LEGACY_ITEMS = 176;
   private static final int LEGACY_BLUEPRINTS = 13;
   private static final int RECENT_STATIONS = 3;

   // Enhanced appends the shield plan, then RCP1 and two recipe counters.
   private static final int SHIELD_MIN_BYTES = 35; // 5 slots, credits, unlocked, count, station ID and empty UTF name.
   private static final int RECIPE_PROGRESS = 0x52435031; // RCP1
   private static final int RECIPE_PROGRESS_BYTES = 12;
   private static final int PRICE_RECORD = 0x50524331; // PRC1
   private static final int PLAN_RECORD = 0x42504C31;  // BPL1
   private static final int SYSTEM_RECORD = 0x53595331;  // SYS1
   private static final int STATION_RECORD = 0x53544E31; // STN1

   private RecordStore recordStore = null;
   private Mission mission;
   private Agent agent;

   public final GameRecord[] readAllPreviews() {
      GameRecord[] var1 = new GameRecord[4];

      for (int var2 = 0; var2 < var1.length; var2++) {
         var1[var2] = this.readPreview(var2);
      }

      return var1;
   }

   public final void readOptions() {
      try {
         this.recordStore = RecordStore.openRecordStore("GOF2_Options", false);
         this.recordStore.closeRecordStore();
      } catch (RecordStoreException var5) {
      }

      try {
         this.recordStore = RecordStore.openRecordStore("GOF2_Options", false);
         byte[] var1 = this.recordStore.getRecord(this.recordStore.getNextRecordID() - 1);
         ByteArrayInputStream var6 = new ByteArrayInputStream(var1);
         DataInputStream var2;
         GlobalStatus.musicOn = (var2 = new DataInputStream(var6)).readBoolean();
         GlobalStatus.vibrationOn = var2.readBoolean();
         GlobalStatus.invertedControlsOn = var2.readBoolean();
         GlobalStatus.musicVolume = var2.readInt();
         GlobalStatus.sfxVolume = var2.readInt();
         GlobalStatus.sfxOn = var2.readBoolean();
         var2.close();
         var6.close();
         this.recordStore.closeRecordStore();
         this.recordStore = null;
      } catch (RecordStoreException var3) {
      } catch (IOException var4) {
      }
   }

   public final void writeOptions() {
      try {
         RecordStore.deleteRecordStore("GOF2_Options");
      } catch (RecordStoreException var6) {
      }

      try {
         this.recordStore = RecordStore.openRecordStore("GOF2_Options", true);
      } catch (RecordStoreException var5) {
      }

      ByteArrayOutputStream var1 = null;
      DataOutputStream var2 = null;

      try {
         var1 = new ByteArrayOutputStream();
         (var2 = new DataOutputStream(var1)).writeBoolean(GlobalStatus.musicOn);
         var2.writeBoolean(GlobalStatus.vibrationOn);
         var2.writeBoolean(GlobalStatus.invertedControlsOn);
         var2.writeInt(GlobalStatus.musicVolume);
         var2.writeInt(GlobalStatus.sfxVolume);
         var2.writeBoolean(GlobalStatus.sfxOn);
         var2.close();
         var1.close();
         this.recordStore.addRecord(var1.toByteArray(), 0, var1.toByteArray().length);
         this.recordStore.closeRecordStore();
         this.recordStore = null;
      } catch (IOException var3) {
      } catch (RecordStoreException var4) {
         var4.printStackTrace();
      }
   }

   private GameRecord readRecordFromByteArray(byte[] var1) {
      ByteArrayInputStream var16 = new ByteArrayInputStream(var1);
      DataInputStream var2 = new DataInputStream(var16);
      GameRecord var3 = new GameRecord();

      try {
         readFlags(var2, var3.visitedStations, LEGACY_STATIONS);

         var3.credits = var2.readInt();
         var3.rating = var2.readInt();
         var3.playTime = var2.readLong();
         var3.kills = var2.readInt();
         var3.missionCount = var2.readInt();
         var3.level = var2.readInt();
         var3.lastWorth = var2.readInt();
         var3.goodsProduced = var2.readInt();
         var3.stationsVisited = var2.readInt();
         var3.currentCampaignMissionIndex = var2.readInt();
         var3.freelanceMission = this.readMission(var2);
         var3.storyMission = this.readMission(var2);
         var3.jumpGateUses = var2.readInt();
         var3.cargoSalvaged = var2.readInt();
         var3.unused__ = var2.readInt();
         var3.pirateKills = var2.readInt();
         var3.wormholeStation = var2.readInt();
         var3.wormholeSystem = var2.readInt();
         var3.lastVisitedNonVoidOrbit = var2.readInt();
         var3.wormHoleTick = var2.readInt();

         readFlags(var2, var3.minedOreTypes, LEGACY_ORES);
         readFlags(var2, var3.minedCoreTypes, LEGACY_ORES);

         var3.missionGoodsCarried = var2.readInt();
         var3.minedOre = var2.readInt();
         var3.minedCores = var2.readInt();
         var3.boughtBooze = var2.readInt();

         readFlags(var2, var3.drinkTypesPossesed, LEGACY_DRINKS);

         var3.destroyedJunk = var2.readInt();

         readFlags(var2, var3.systemsVisited, LEGACY_SYSTEMS);

         var3.passengersCarried = var2.readInt();
         var3.invisibleTime = var2.readLong();
         var3.bombsUsed = var2.readInt();
         var3.alienJunkSalvaged = var2.readInt();
         var3.barInteractions = var2.readInt();
         var3.commandedWingmen = var2.readInt();
         var2.readInt();
         var3.asteroidsDestroyed = var2.readInt();
         var3.maxFreeCargo = var2.readInt();
         var3.missionsRejected = var2.readInt();
         var3.askedToRepeate = var2.readInt();
         var3.acceptedNotAskingDifficulty = var2.readInt();
         var3.acceptedNotAskingLocation = var2.readInt();
         int var21 = var2.readInt();
         var3.achievements = new int[var21];

         for (int var22 = 0; var22 < var3.achievements.length; var22++) {
            var3.achievements[var22] = var2.readInt();
         }

         var3.egoShip = Globals.getShips()[var2.readInt()].cloneBase();
         var3.egoShip.setRace(var2.readInt());
         var21 = var2.readInt();
         if (var21 > 0) {
            Item[] equipment = new Item[var21];

            for (int var6 = 0; var6 < var21; var6++) {
               int var7;
               if ((var7 = var2.readInt()) == -1) {
                  equipment[var6] = null;
               } else {
                  int var8 = var2.readInt();
                  equipment[var6] = Globals.getItems()[var7].getCopyInAmmount(var8, Globals.getItems()[var7].getMaxPrice());
                  equipment[var6].setUnsaleable(var2.readBoolean());
               }
            }

            var3.egoShip.replaceEquipment(equipment);
         }

         Item[] cargo = readItems(var2);
         if (cargo != null) {
            var3.egoShip.refreshCargoSpaceUnsafe(cargo);
         }

         var3.lastVisitedStations = new Station[RECENT_STATIONS];
         for (int i = 0; i < RECENT_STATIONS; i++) {
            var3.lastVisitedStations[i] = readStation(var2);
         }
         var3.currentStation = readStation(var2);
         int[] var26 = Status.getStanding().getStanding();

         for (int var31 = 0; var31 < var26.length; var31++) {
            var26[var31] = var2.readInt();
         }

         var2.readInt();
         var2.readInt();
         var3.standing = new Standing();
         var3.standing.setStanding(var26);
         BluePrint[] plans = Status.getBluePrints();
         var3.blueprints = new BluePrint[plans.length];
         for (int i = 0; i < plans.length; i++) {
            var3.blueprints[i] = new BluePrint(plans[i].getIndex());
            if (i < LEGACY_BLUEPRINTS) {
               readBlueprint(var2, var3.blueprints[i]);
            }
         }
         int var56;
         if ((var56 = var2.readInt()) <= 0) {
            var3.waitingGoods = null;
         } else {
            ProducedGood[] var63 = new ProducedGood[var56];

            for (int var41 = 0; var41 < var63.length; var41++) {
               var56 = var2.readInt();
               int var67 = var2.readInt();
               int var72 = var2.readInt();
               String var74;
               if ((var74 = var2.readUTF()).equals("")) {
                  var74 = null;
               }

               var63[var41] = new ProducedGood(var56, var74, var72, var67);
            }

            var3.waitingGoods = var63;
         }

         int var64;
         if ((var64 = var2.readInt()) <= 0) {
            var3.wingmenNames = null;
         } else {
            var3.wingmenNames = new String[var64];
            for (int i = 0; i < var64; i++) {
               var3.wingmenNames[i] = var2.readUTF();
            }
            var3.wingmanRace = var2.readInt();
            var3.wingmenTimeRemaining = var2.readInt();
            var56 = var2.readInt();
            var3.wingmanFace = new byte[var56];

            for (int var68 = 0; var68 < var3.wingmanFace.length; var68++) {
               var3.wingmanFace[var68] = var2.readByte();
            }
         }

         var3.passengerCount = var2.readInt();
         var3.visibleSystems = new boolean[ModConfig.SYSTEM_COUNT];
         readFlags(var2, var3.visibleSystems, LEGACY_SYSTEMS);
         // Old saves have no discovery flags for systems added since they were written.
         for (int id = LEGACY_SYSTEMS; id < var3.visibleSystems.length; id++) {
            var3.visibleSystems[id] = Galaxy.getSystems()[id].isVisibleByDeafult();
         }
         readPriceHistory(var2, var3);

         var3.specialAgents = new Agent[ModConfig.AGENT_COUNT];
         for (int i = 0; i < LEGACY_AGENTS; i++) {
            var3.specialAgents[i] = readAgent(var2);
         }
         for (int i = LEGACY_AGENTS; i < var3.specialAgents.length; i++) {
            var3.specialAgents[i] = Status.getSpecialAgents()[i];
         }

         var3.shopHelpShown = var2.readBoolean();
         var3.shipHelpShown = var2.readBoolean();
         var3.actionsHelpShown = var2.readBoolean();
         var3.bluePrintsHelpShown = var2.readBoolean();
         var3.bluePrintInfoHelpShown = var2.readBoolean();
         var3.barHelpShown = var2.readBoolean();
         var3.galaxyMapHelpShown = var2.readBoolean();
         var3.systemMapHelpShown = var2.readBoolean();
         var3.unused12121_ = var2.readBoolean();
         var3.miningHelpShown = var2.readBoolean();
         var3.asteroidHelpShown = var2.readBoolean();
         var3.missionsHelpShown = var2.readBoolean();
         var3.cargoFullHelpShown = var2.readBoolean();
         var3.wingmenHelpShown = var2.readBoolean();
         var3.actionMenuHelpShown = var2.readBoolean();
         var3.boosterHelpShown = var2.readBoolean();
         var3.statusHelpShown = var2.readBoolean();
         var3.medalsHelpShown = var2.readBoolean();
         var3.fanWingmenNoticeShown = var2.readBoolean();
         var3.voidxNoticeShown = var2.readBoolean();
         var3.reputationHelpShown = var2.readBoolean();
         var3.buyingHelpShown = var2.readBoolean();
         var3.itemMountingHelpShown = var2.readBoolean();
         var3.itemMounting2HelpShown = var2.readBoolean();
         var3.interplanetHelpShown = var2.readBoolean();
         var3.loadingsCount = var2.readLong();
         var3.timeSpentLoading = var2.readLong();

         try {
            var3.jumpDriveHelpShown = var2.readBoolean();
            var3.cloakHelpShown = var2.readBoolean();
         } catch (Exception var14) {
         }

         readEnhancedProgress(var2, var3);
         var2.close();
         var16.close();
      } catch (Exception var15) {
         System.err.println("Error in readRecordFromByteArray!");
      }

      return var3;
   }

   public final GameRecord recordStoreRead(int var1) {
      this.agent = null;
      this.mission = null;
      GameRecord var2 = null;

      try {
         this.recordStore = RecordStore.openRecordStore("GOF2_" + var1, false);
         this.recordStore.closeRecordStore();
      } catch (RecordStoreException var4) {
      }

      try {
         this.recordStore = RecordStore.openRecordStore("GOF2_" + var1, false);
         byte[] var6 = this.recordStore.getRecord(this.recordStore.getNextRecordID() - 1);
         var2 = this.readRecordFromByteArray(var6);
         this.recordStore.closeRecordStore();
         this.recordStore = null;
      } catch (Exception var3) {
         var2 = null;
      }

      return var2;
   }

   public final void saveGame(int var1) {
      this.agent = null;
      this.mission = null;

      try {
         RecordStore.deleteRecordStore("GOF2_" + var1);
      } catch (RecordStoreException var10) {
      }

      try {
         this.recordStore = RecordStore.openRecordStore("GOF2_" + var1, true);
      } catch (RecordStoreException var9) {
      }

      try {
         byte[] var2 = this.recordStoreToByteArray();
         this.recordStore.addRecord(var2, 0, var2.length);
         this.recordStore.closeRecordStore();
         this.recordStore = null;
         int var12 = var1;
         RecordHandler var11 = this;

         try {
            RecordStore.deleteRecordStore("GOF2_Preview_" + var12);
         } catch (RecordStoreException var7) {
         }

         try {
            var11.recordStore = RecordStore.openRecordStore("GOF2_Preview_" + var12, true);
         } catch (RecordStoreException var6) {
         }

         ByteArrayOutputStream var3 = null;
         var2 = null;

         try {
            var3 = new ByteArrayOutputStream();
            DataOutputStream var14;
            (var14 = new DataOutputStream(var3)).writeLong(Status.getPlayingTime());
            var14.writeInt(Status.getCredits());
            var14.writeUTF(Status.getStation().getName());
            var14.writeUTF(Status.getSystem().getName());
            var14.writeInt(Status.getCurrentCampaignMission());
            var14.close();
            var3.close();
            var11.recordStore.addRecord(var3.toByteArray(), 0, var3.toByteArray().length);
            var11.recordStore.closeRecordStore();
            var11.recordStore = null;
         } catch (IOException var4) {
         } catch (RecordStoreException var5) {
            return;
         }
      } catch (Exception var8) {
      }
   }

   private byte[] recordStoreToByteArray() {
      ByteArrayOutputStream var1 = null;
      DataOutputStream var2 = null;

      try {
         var1 = new ByteArrayOutputStream();
         var2 = new DataOutputStream(var1);
         writeFlags(var2, Galaxy.getVisitedStations(), LEGACY_STATIONS);

         var2.writeInt(Status.getCredits());
         var2.writeInt(Status.getRating());
         var2.writeLong(Status.getPlayingTime());
         var2.writeInt(Status.getKills());
         var2.writeInt(Status.getMissionCount());
         var2.writeInt(Status.getLevel());
         var2.writeInt(Status.getLastXP());
         var2.writeInt(Status.getGoodsProduced());
         var2.writeInt(Status.getStationsVisited());
         var2.writeInt(Status.getCurrentCampaignMission());
         this.writeMission(var2, Status.getFreelanceMission());
         this.writeMission(var2, Status.getCampaignMission());
         var2.writeInt(Status.getJumpgateUsed());
         var2.writeInt(Status.getCargoSalvaged());
         var2.writeInt(Status.setUnusedVar());
         var2.writeInt(Status.getPirateKills());
         var2.writeInt(Status.wormholeStation);
         var2.writeInt(Status.wormholeSystem);
         var2.writeInt(Status.lastVisitedNonVoidOrbit);
         var2.writeInt(Status.wormHoleTick);

         writeFlags(var2, Status.minedOreTypes, LEGACY_ORES);
         writeFlags(var2, Status.minedCoreTypes, LEGACY_ORES);

         var2.writeInt(Status.missionGoodsCarried);
         var2.writeInt(Status.minedOre);
         var2.writeInt(Status.minedCores);
         var2.writeInt(Status.boughtBooze);

         writeFlags(var2, Status.drinkTypesPossesed, LEGACY_DRINKS);

         var2.writeInt(Status.destroyedJunk);

         writeFlags(var2, Status.systemsVisited, LEGACY_SYSTEMS);

         var2.writeInt(Status.passengersCarried);
         var2.writeLong(Status.invisibleTime);
         var2.writeInt(Status.bombsUsed);
         var2.writeInt(Status.alienJunkSalvaged);
         var2.writeInt(Status.barInteractions);
         var2.writeInt(Status.commandedWingmen);
         var2.writeInt(1);
         var2.writeInt(Status.asteroidsDestroyed);
         var2.writeInt(Status.maxFreeCargo);
         var2.writeInt(Status.missionsRejected);
         var2.writeInt(Status.askedToRepeate);
         var2.writeInt(Status.acceptedNotAskingDifficulty);
         var2.writeInt(Status.acceptedNotAskingLocation);
         int[] var19 = Achievements.getMedals();
         var2.writeInt(var19.length);

         for (int var10 = 0; var10 < var19.length; var10++) {
            var2.writeInt(var19[var10]);
         }

         var2.writeInt(Status.getShip().getIndex());
         var2.writeInt(Status.getShip().getRace());
         Item[] var11;
         if ((var11 = Status.getShip().getEquipment()) == null) {
            var2.writeInt(0);
         } else {
            var2.writeInt(var11.length);

            for (int var20 = 0; var20 < var11.length; var20++) {
               if (var11[var20] != null) {
                  var2.writeInt(var11[var20].getIndex());
                  var2.writeInt(var11[var20].getAmount());
                  var2.writeBoolean(var11[var20].setUnsaleable());
               } else {
                  var2.writeInt(-1);
               }
            }
         }

         writeItems(var2, Status.getShip().getCargo());
         Station[] recent = Status.getLastVisitedStations();
         for (int i = 0; i < RECENT_STATIONS; i++) {
            writeStation(var2, recent[i]);
         }
         writeStation(var2, Status.getStation());

         int[] var14 = Status.getStanding().getStanding();

         for (int var37 = 0; var37 < var14.length; var37++) {
            var2.writeInt(var14[var37]);
         }

         var2.writeInt(1);
         var2.writeInt(1);
         BluePrint[] plans = Status.getBluePrints();
         for (int i = 0; i < LEGACY_BLUEPRINTS; i++) {
            writeBlueprint(var2, plans[i]);
         }

         ProducedGood[] var41;
         if ((var41 = Status.getWaitingGoods()) == null) {
            var2.writeInt(-1);
         } else {
            int var26 = 0;

            for (int var43 = 0; var43 < var41.length; var43++) {
               if (var41[var43] != null) {
                  var26++;
               }
            }

            if (var26 == 0) {
               var2.writeInt(-1);
            } else {
               var2.writeInt(var26);

               for (int var44 = 0; var44 < var41.length; var44++) {
                  if (var41[var44] != null) {
                     var2.writeInt(var41[var44].index);
                     var2.writeInt(var41[var44].producedQuantity);
                     var2.writeInt(var41[var44].stationId);
                     if (var41[var44].stationName == null) {
                        var2.writeUTF("");
                     } else {
                        var2.writeUTF(var41[var44].stationName);
                     }
                  }
               }
            }
         }

         if (Status.wingmenNames == null) {
            var2.writeInt(-1);
         } else {
            var2.writeInt(Status.wingmenNames.length);

            for (int var27 = 0; var27 < Status.wingmenNames.length; var27++) {
               var2.writeUTF(Status.wingmenNames[var27]);
            }

            var2.writeInt(Status.wingmanRace);
            var2.writeInt(Status.wingmenTimeRemaining);
            var2.writeInt(Status.wingmanFace.length);

            for (int var28 = 0; var28 < Status.wingmanFace.length; var28++) {
               var2.writeByte(Status.wingmanFace[var28]);
            }
         }

         var2.writeInt(Status.passengerCount);

         writeFlags(var2, Status.visibleSystems, LEGACY_SYSTEMS);
         writePriceHistory(var2);
         Agent[] agents = Status.getSpecialAgents();
         for (int i = 0; i < LEGACY_AGENTS; i++) {
            writeAgent(var2, agents[i]);
         }

         var2.writeBoolean(GlobalStatus.shopHelpShown);
         var2.writeBoolean(GlobalStatus.shipHelpShown);
         var2.writeBoolean(GlobalStatus.actionsHelpShown);
         var2.writeBoolean(GlobalStatus.bluePrintsHelpShown);
         var2.writeBoolean(GlobalStatus.bluePrintInfoHelpShown);
         var2.writeBoolean(GlobalStatus.barHelpShown);
         var2.writeBoolean(GlobalStatus.galaxyMapHelpShown);
         var2.writeBoolean(GlobalStatus.systemMapHelpShown);
         var2.writeBoolean(GlobalStatus.somehelpShown_unused_);
         var2.writeBoolean(GlobalStatus.miningHelpShown);
         var2.writeBoolean(GlobalStatus.asteroidHelpShown);
         var2.writeBoolean(GlobalStatus.missionsHelpShown);
         var2.writeBoolean(GlobalStatus.cargoFullHelpShown);
         var2.writeBoolean(GlobalStatus.wingmenHelpShown);
         var2.writeBoolean(GlobalStatus.actionMenuHelpShown);
         var2.writeBoolean(GlobalStatus.boosterHelpShown);
         var2.writeBoolean(GlobalStatus.statusHelpShown);
         var2.writeBoolean(GlobalStatus.medalsHelpShown);
         var2.writeBoolean(GlobalStatus.fanWingmenNoticeShown);
         var2.writeBoolean(GlobalStatus.voidxNoticeShown);
         var2.writeBoolean(GlobalStatus.reputationHelpShown);
         var2.writeBoolean(GlobalStatus.buyingHelpShown);
         var2.writeBoolean(GlobalStatus.itemMountingHelpShown);
         var2.writeBoolean(GlobalStatus.itemMounting2HelpShown);
         var2.writeBoolean(GlobalStatus.interplanetHelpShown);
         var2.writeLong(Status.loadingsCount);
         var2.writeLong(Status.loadingTime);
         var2.writeBoolean(GlobalStatus.jumpDriveHelpShown);
         var2.writeBoolean(GlobalStatus.cloakHelpShown);
         writeEnhancedProgress(var2, plans);
         var2.close();
         var1.close();
      } catch (Exception var8) {
         var8.printStackTrace();
      }

      return var1.toByteArray();
   }

   private static void readFlags(DataInputStream in, boolean[] flags, int count) throws IOException {
      for (int i = 0; i < count; i++) {
         flags[i] = in.readBoolean();
      }
   }

   private static void writeFlags(DataOutputStream out, boolean[] flags, int count) throws IOException {
      for (int i = 0; i < count; i++) {
         out.writeBoolean(flags[i]);
      }
   }

   // Cargo and station stock have the same layout. Equipment slots use a
   // separate encoding with -1 for an empty slot and no price field.
   private static Item[] readItems(DataInputStream in) throws IOException {
      int count = in.readInt();
      if (count <= 0) {
         return null;
      }

      Item[] items = new Item[count];
      for (int i = 0; i < count; i++) {
         Item model = Globals.getItems()[in.readInt()];
         int amount = in.readInt();
         int price = in.readInt();
         Item item = model.getCopyInAmmount(amount, price);
         item.setUnsaleable(in.readBoolean());
         items[i] = item;
      }
      return items;
   }

   private static void writeItems(DataOutputStream out, Item[] items) throws IOException {
      int count = items == null ? 0 : items.length;
      out.writeInt(count);
      for (int i = 0; i < count; i++) {
         out.writeInt(items[i].getIndex());
         out.writeInt(items[i].getAmount());
         out.writeInt(items[i].getSinglePrice());
         out.writeBoolean(items[i].setUnsaleable());
      }
   }

   private Station readStation(DataInputStream in) throws IOException {
      int stationId = in.readShort();
      if (stationId == -1) {
         return null;
      }
      Station station = Galaxy.getStation(stationId);
      Item[] stock = readItems(in);
      if (stock != null) {
         station.setShopItems(stock);
      }

      int shipCount = in.readInt();
      if (shipCount > 0) {
         Ship[] ships = new Ship[shipCount];
         for (int i = 0; i < shipCount; i++) {
            ships[i] = Globals.getShips()[in.readInt()].cloneBase();
            ships[i].setRace(in.readInt());
         }
         station.setShopShips(ships);
      }

      int agentCount = in.readInt();
      if (agentCount > 0) {
         Agent[] agents = new Agent[agentCount];
         for (int i = 0; i < agentCount; i++) {
            agents[i] = readAgent(in);
         }
         station.setBarAgents(agents);
      }
      return station;
   }

   private void writeStation(DataOutputStream out, Station station) throws IOException {
      if (station == null) {
         out.writeShort(-1);
         return;
      }
      out.writeShort(station.getId());
      writeItems(out, station.getShopItems());

      Ship[] ships = station.getShopShips();
      int shipCount = ships == null ? 0 : ships.length;
      out.writeInt(shipCount);
      for (int i = 0; i < shipCount; i++) {
         out.writeInt(ships[i].getIndex());
         out.writeInt(ships[i].getRace());
      }

      Agent[] agents = station.getBarAgents();
      int agentCount = agents == null ? 0 : agents.length;
      out.writeInt(agentCount);
      for (int i = 0; i < agentCount; i++) {
         writeAgent(out, agents[i]);
      }
   }

   private static void readPriceHistory(DataInputStream in, GameRecord record) throws IOException {
      record.highestItemPrices = new int[ModConfig.ITEM_COUNT];
      record.lowestItemPrices = new int[ModConfig.ITEM_COUNT];
      record.highestItemPriceSystems = new byte[ModConfig.ITEM_COUNT];
      record.lowestItemPriceSystems = new byte[ModConfig.ITEM_COUNT];
      for (int i = 0; i < LEGACY_ITEMS; i++) {
         record.highestItemPrices[i] = in.readInt();
      }
      for (int i = 0; i < LEGACY_ITEMS; i++) {
         record.lowestItemPrices[i] = in.readInt();
      }
      in.readFully(record.highestItemPriceSystems, 0, LEGACY_ITEMS);
      in.readFully(record.lowestItemPriceSystems, 0, LEGACY_ITEMS);
   }

   private static void writePriceHistory(DataOutputStream out) throws IOException {
      for (int i = 0; i < LEGACY_ITEMS; i++) {
         out.writeInt(Status.highestItemPrices[i]);
      }
      for (int i = 0; i < LEGACY_ITEMS; i++) {
         out.writeInt(Status.lowestItemPrices[i]);
      }
      out.write(Status.highestItemPriceSystems, 0, LEGACY_ITEMS);
      out.write(Status.lowestItemPriceSystems, 0, LEGACY_ITEMS);
   }


   private void writeAgent(DataOutputStream var1, Agent var2) throws IOException {
      var1.writeInt(var2.getCosts());
      var1.writeInt(var2.getSellSystemIndex());
      var1.writeInt(var2.getSellBlueprintIndex());
      var1.writeInt(var2.getEvent());
      var1.writeInt(var2.getMessageId());
      var1.writeInt(var2.getType());
      var1.writeInt(var2.getRace());
      var1.writeInt(var2.getSellItemIndex());
      var1.writeInt(var2.getSellItemPrice());
      var1.writeInt(var2.getSellItemQuantity());
      var1.writeInt(var2.getStationId());
      var1.writeInt(var2.getSystemId());
      var1.writeInt(var2.wingmanFriendsCount);
      var1.writeBoolean(var2.isMale());
      var1.writeBoolean(var2.hasReward());
      var1.writeBoolean(var2.hasAcceptedOffer());
      var1.writeBoolean(var2.wasAskedForDifficulty);
      var1.writeBoolean(var2.wasAskedForLocation);
      if (var2.getImageParts() != null) {
         var1.writeInt(var2.getImageParts().length);

         for (int var3 = 0; var3 < var2.getImageParts().length; var3++) {
            var1.writeByte(var2.getImageParts()[var3]);
         }
      } else {
         var1.writeInt(-1);
      }

      if (var2.getMessage() == null) {
         var1.writeUTF("");
      } else {
         var1.writeUTF(var2.getMessage());
      }

      if (var2.fullName == null) {
         var1.writeUTF("");
      } else {
         var1.writeUTF(var2.fullName);
      }

      if (var2.getStationName() == null) {
         var1.writeUTF("");
      } else {
         var1.writeUTF(var2.getStationName());
      }

      if (var2.systemName == null) {
         var1.writeUTF("");
      } else {
         var1.writeUTF(var2.systemName);
      }

      if (var2.wingman1Name == null) {
         var1.writeUTF("");
      } else {
         var1.writeUTF(var2.wingman1Name);
      }

      if (var2.wingman2Name == null) {
         var1.writeUTF("");
      } else {
         var1.writeUTF(var2.wingman2Name);
      }

      this.agent = var2;
      if (var2.getMission() != null && this.mission != var2.getMission()) {
         var1.writeInt(1);
         this.writeMission(var1, var2.getMission());
      } else {
         var1.writeInt(-1);
      }
   }

   private Agent readAgent(DataInputStream var1) throws IOException {
      int var2 = var1.readInt();
      int var3 = var1.readInt();
      int var4 = var1.readInt();
      int var5 = var1.readInt();
      int var6 = var1.readInt();
      int var7 = var1.readInt();
      int var8 = var1.readInt();
      int var9 = var1.readInt();
      int var10 = var1.readInt();
      int var11 = var1.readInt();
      int var12 = var1.readInt();
      int var13 = var1.readInt();
      int var14 = var1.readInt();
      boolean var15 = var1.readBoolean();
      boolean var16 = var1.readBoolean();
      boolean var17 = var1.readBoolean();
      boolean var18 = var1.readBoolean();
      boolean var19 = var1.readBoolean();
      int var20 = var1.readInt();
      byte[] var21 = null;
      if (var20 > 0) {
         var21 = new byte[var20];

         for (int var29 = 0; var29 < var21.length; var29++) {
            var21[var29] = var1.readByte();
         }
      }

      String var30 = var1.readUTF();
      String var22 = var1.readUTF();
      String var23 = var1.readUTF();
      String var24 = var1.readUTF();
      String var25 = var1.readUTF();
      String var26 = var1.readUTF();
      if (var25.equals("")) {
         var25 = null;
      }

      if (var26.equals("")) {
         var26 = null;
      }

      Mission var27 = null;
      if (var1.readInt() > 0) {
         var27 = this.readMission(var1);
      }

      Agent var28;
      (var28 = new Agent(var6, var22, var12, var13, var8, var15, var3, var4, var10)).setCosts(var2);
      var28.setEvent(var5);
      var28.setOffer(var7);
      var28.setSellItemData(var9, var11, var10);
      var28.wingman1Name = var25;
      var28.wingman2Name = var26;
      var28.wingmanFriendsCount = var14;
      var28.giveRewardAtNextChat(var16);
      var28.setOfferAccepted(var17);
      var28.setImageParts(var21);
      var28.setMessage(var30);
      var28.setStationName(var23);
      var28.setSystemName(var24);
      var28.setMission(var27);
      var28.wasAskedForDifficulty = var18;
      var28.wasAskedForLocation = var19;
      return var28;
   }

   private void writeMission(DataOutputStream var1, Mission var2) throws IOException {
      var1.writeInt(var2.getType());
      if (!var2.isEmpty()) {
         if (var2.getClientName() == null) {
            var1.writeUTF("");
         } else {
            var1.writeUTF(var2.getClientName());
         }

         if (var2.getTargetName() == null) {
            var1.writeUTF("");
         } else {
            var1.writeUTF(var2.getTargetName());
         }

         if (var2.getTargetStationName() == null) {
            var1.writeUTF("");
         } else {
            var1.writeUTF(var2.getTargetStationName());
         }

         var1.writeBoolean(var2.isCampaignMission());
         if (var2.getClientImage() != null) {
            var1.writeInt(var2.getClientImage().length);

            for (int var3 = 0; var3 < var2.getClientImage().length; var3++) {
               var1.writeByte(var2.getClientImage()[var3]);
            }
         } else {
            var1.writeInt(-1);
         }

         var1.writeInt(var2.getClientRace());
         var1.writeInt(var2.getBonus());
         var1.writeInt(var2.getReward());
         var1.writeInt(var2.getTargetStation());
         var1.writeInt(var2.getDifficulty());
         var1.writeInt(var2.getCommodityIndex());
         var1.writeInt(var2.getCommodityAmount_());
         var1.writeInt(var2.getStatusValue_());
         var1.writeBoolean(var2.isVisible());
         this.mission = var2;
         if (var2.getAgent() != null && this.agent != var2.getAgent()) {
            var1.writeInt(1);
            this.writeAgent(var1, var2.getAgent());
         } else {
            var1.writeInt(-1);
         }
      }
   }

   private Mission readMission(DataInputStream var1) throws IOException {
      int var2;
      if ((var2 = var1.readInt()) == -1) {
         return Mission.emptyMission_;
      } else {
         String var3;
         if ((var3 = var1.readUTF()).equals("")) {
            var3 = null;
         }

         String var4;
         if ((var4 = var1.readUTF()).equals("")) {
            var4 = null;
         }

         var1.readUTF().equals("");
         boolean var5 = var1.readBoolean();
         byte[] var6 = null;
         int var7;
         if ((var7 = var1.readInt()) > 0) {
            var6 = new byte[var7];

            for (int var8 = 0; var8 < var7; var8++) {
               var6[var8] = var1.readByte();
            }
         }

         int var21 = var1.readInt();
         var7 = var1.readInt();
         int var9 = var1.readInt();
         int var10 = var1.readInt();
         int var11 = var1.readInt();
         int var12 = var1.readInt();
         int var13 = var1.readInt();
         int var14 = var1.readInt();
         boolean var15 = var1.readBoolean();
         int var16 = var1.readInt();
         Agent var17 = null;
         if (var16 > 0) {
            var17 = this.readAgent(var1);
         }

         Mission var18 = null;
         if (var5) {
            var18 = new Mission(var2, var9, var10);
         } else {
            var18 = new Mission(var2, var3, var6, var21, var9, var10, var11);
         }

         var18.setBonus(var7);
         var18.setCommodity(var12, var13);
         var18.setTasksTreshold_(var14);
         var18.setVisible(var15);
         var18.setAgent(var17);
         var18.setTargetName(var4);
         return var18;
      }
   }

   public final GameRecord readPreview(int var1) {
      GameRecord var2 = null;

      try {
         this.recordStore = RecordStore.openRecordStore("GOF2_Preview_" + var1, false);
         this.recordStore.closeRecordStore();
      } catch (RecordStoreException var5) {
      }

      try {
         this.recordStore = RecordStore.openRecordStore("GOF2_Preview_" + var1, false);
         byte[] var8 = this.recordStore.getRecord(this.recordStore.getNextRecordID() - 1);
         ByteArrayInputStream var6 = new ByteArrayInputStream(var8);
         DataInputStream var3 = new DataInputStream(var6);
         (var2 = new GameRecord()).playTime = var3.readLong();
         var2.credits = var3.readInt();
         var2.stationName = var3.readUTF();
         var3.readUTF();
         var2.currentCampaignMissionIndex = var3.readInt();
         var3.close();
         var6.close();
         this.recordStore.closeRecordStore();
         this.recordStore = null;
      } catch (Exception var4) {
         var2 = null;
      }

      return var2;
   }

   // The slot count in V3 can differ from the current in-game recipe.
   private static int stockRecipeWireSlots(BluePrint recipe) {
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
         if (ingredients[i] == 174 && shield.getTotalAmount(174) < 15) {
            shield.missingComponentsTons[i] = Math.min(shield.missingComponentsTons[i], shield.getTotalAmount(174));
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
