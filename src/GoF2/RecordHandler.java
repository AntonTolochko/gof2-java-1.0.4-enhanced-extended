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
         for (int var4 = 0; var4 < var3.visitedStations.length; var4++) {
            var3.visitedStations[var4] = var2.readBoolean();
         }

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

         for (int var17 = 0; var17 < Status.minedOreTypes.length; var17++) {
            var3.minedOreTypes[var17] = var2.readBoolean();
         }

         for (int var18 = 0; var18 < Status.minedCoreTypes.length; var18++) {
            var3.minedCoreTypes[var18] = var2.readBoolean();
         }

         var3.missionGoodsCarried = var2.readInt();
         var3.minedOre = var2.readInt();
         var3.minedCores = var2.readInt();
         var3.boughtBooze = var2.readInt();

         for (int var19 = 0; var19 < Status.drinkTypesPossesed.length; var19++) {
            var3.drinkTypesPossesed[var19] = var2.readBoolean();
         }

         var3.destroyedJunk = var2.readInt();

         for (int var20 = 0; var20 < Status.systemsVisited.length; var20++) {
            var3.systemsVisited[var20] = var2.readBoolean();
         }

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
         Station var5 = null;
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

         int var33 = var2.readInt();
         Object var35 = null;
         if (var33 > 0) {
            var35 = new Item[var33];

            for (int var49 = 0; var49 < var33; var49++) {
               var21 = var2.readInt();
               int var28 = var2.readInt();
               int var9 = var2.readInt();
               boolean var10 = var2.readBoolean();
               ((Object[])var35)[var49] = Globals.getItems()[var21].getCopyInAmmount(var28, Globals.getItems()[var21].getMaxPrice());
               ((Item)((Object[])var35)[var49]).setPrice(var9);
               ((Item)((Object[])var35)[var49]).setUnsaleable(var10);
            }

            var3.egoShip.refreshCargoSpaceUnsafe((Item[])var35);
         }

         Station[] var50 = new Station[3];

         for (int var25 = 0; var25 < var50.length + 1; var25++) {
            var5 = null;
            short var51;
            if ((var51 = var2.readShort()) == -1) {
               var5 = null;
            } else {
               var5 = Galaxy.getStation(var51);
               var33 = var2.readInt();
               Object var60 = null;
               if (var33 > 0) {
                  var60 = new Item[var33];

                  for (int var37 = 0; var37 < var33; var37++) {
                     int itemId = var2.readInt();
                     int var11 = var2.readInt();
                     int var12 = var2.readInt();
                     boolean var13 = var2.readBoolean();
                     ((Object[])var60)[var37] = Globals.getItems()[itemId].getCopyInAmmount(var11, Globals.getItems()[itemId].getMaxPrice());
                     ((Item)((Object[])var60)[var37]).setPrice(var12);
                     ((Item)((Object[])var60)[var37]).setUnsaleable(var13);
                  }

                  var5.setShopItems((Item[])var60);
               }

               int var38 = var2.readInt();
               Object var53 = null;
               if (var38 > 0) {
                  Ship[] var54 = new Ship[var38];

                  for (int var65 = 0; var65 < var38; var65++) {
                     int var69 = var2.readInt();
                     var54[var65] = Globals.getShips()[var69].cloneBase();
                     var54[var65].setRace(var2.readInt());
                  }

                  var5.setShopShips(var54);
               }

               int var66 = var2.readInt();
               Object var70 = null;
               if (var66 > 0) {
                  var70 = new Agent[var66];

                  for (int var73 = 0; var73 < var66; var73++) {
                     ((Object[])var70)[var73] = this.readAgent(var2);
                  }

                  var5.setBarAgents((Agent[])var70);
               }
            }

            if (var25 == var50.length) {
               var3.currentStation = var5;
            } else {
               var50[var25] = var5;
            }
         }

         var3.lastVisitedStations = var50;
         int[] var26 = Status.getStanding().getStanding();

         for (int var31 = 0; var31 < var26.length; var31++) {
            var26[var31] = var2.readInt();
         }

         var2.readInt();
         var2.readInt();
         var3.standing = new Standing();
         var3.standing.setStanding(var26);
         BluePrint[] var32 = new BluePrint[Status.getBluePrints().length];

         for (int var55 = 0; var55 < LEGACY_BLUEPRINTS; var55++) {
            var32[var55] = new BluePrint(Status.getBluePrints()[var55].getIndex());
            readBlueprint(var2, var32[var55]);
         }

         var3.blueprints = var32;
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
            var35 = new String[var64];

            for (int var58 = 0; var58 < var64; var58++) {
               ((Object[])var35)[var58] = var2.readUTF();
            }

            var3.wingmenNames = (String[])var35;
            var3.wingmanRace = var2.readInt();
            var3.wingmenTimeRemaining = var2.readInt();
            var56 = var2.readInt();
            var3.wingmanFace = new byte[var56];

            for (int var68 = 0; var68 < var3.wingmanFace.length; var68++) {
               var3.wingmanFace[var68] = var2.readByte();
            }
         }

         var3.passengerCount = var2.readInt();
         var3.visibleSystems = new boolean[Status.visibleSystems.length];

         for (int var43 = 0; var43 < Status.visibleSystems.length; var43++) {
            var3.visibleSystems[var43] = var2.readBoolean();
         }

         var3.highestItemPrices = new int[Status.highestItemPrices.length];

         for (int var44 = 0; var44 < LEGACY_ITEMS; var44++) {
            var3.highestItemPrices[var44] = var2.readInt();
         }

         var3.lowestItemPrices = new int[Status.lowestItemPrices.length];

         for (int var45 = 0; var45 < LEGACY_ITEMS; var45++) {
            var3.lowestItemPrices[var45] = var2.readInt();
         }

         var3.highestItemPriceSystems = new byte[Status.highestItemPriceSystems.length];

         for (int var46 = 0; var46 < LEGACY_ITEMS; var46++) {
            var3.highestItemPriceSystems[var46] = var2.readByte();
         }

         var3.lowestItemPriceSystems = new byte[Status.lowestItemPriceSystems.length];

         for (int var47 = 0; var47 < LEGACY_ITEMS; var47++) {
            var3.lowestItemPriceSystems[var47] = var2.readByte();
         }

         var3.specialAgents = new Agent[Status.getSpecialAgents().length];

         for (int var48 = 0; var48 < var3.specialAgents.length; var48++) {
            var3.specialAgents[var48] = this.readAgent(var2);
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

         readParticleBlueprint(var2, var3);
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
         boolean[] var3 = Galaxy.getVisitedStations();

         for (int var4 = 0; var4 < var3.length; var4++) {
            var2.writeBoolean(var3[var4]);
         }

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

         for (int var15 = 0; var15 < Status.minedOreTypes.length; var15++) {
            var2.writeBoolean(Status.minedOreTypes[var15]);
         }

         for (int var16 = 0; var16 < Status.minedCoreTypes.length; var16++) {
            var2.writeBoolean(Status.minedCoreTypes[var16]);
         }

         var2.writeInt(Status.missionGoodsCarried);
         var2.writeInt(Status.minedOre);
         var2.writeInt(Status.minedCores);
         var2.writeInt(Status.boughtBooze);

         for (int var17 = 0; var17 < Status.drinkTypesPossesed.length; var17++) {
            var2.writeBoolean(Status.drinkTypesPossesed[var17]);
         }

         var2.writeInt(Status.destroyedJunk);

         for (int var18 = 0; var18 < Status.systemsVisited.length; var18++) {
            var2.writeBoolean(Status.systemsVisited[var18]);
         }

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

         Item[] var21;
         if ((var21 = Status.getShip().getCargo()) == null) {
            var2.writeInt(0);
         } else {
            var2.writeInt(var21.length);

            for (int var12 = 0; var12 < var21.length; var12++) {
               var2.writeInt(var21[var12].getIndex());
               var2.writeInt(var21[var12].getAmount());
               var2.writeInt(var21[var12].getSinglePrice());
               var2.writeBoolean(var21[var12].setUnsaleable());
            }
         }

         for (int var13 = 0; var13 < Status.getLastVisitedStations().length + 1; var13++) {
            Object var5 = null;
            if (var13 == Status.getLastVisitedStations().length) {
               var5 = Status.getStation();
            } else {
               var5 = Status.getLastVisitedStations()[var13];
            }

            if (var5 == null) {
               var2.writeShort(-1);
            } else {
               var2.writeShort(((Station)var5).getId());
               Item[] var22;
               if ((var22 = ((Station)var5).getShopItems()) == null) {
                  var2.writeInt(0);
               } else {
                  var2.writeInt(var22.length);

                  for (int var6 = 0; var6 < var22.length; var6++) {
                     var2.writeInt(var22[var6].getIndex());
                     var2.writeInt(var22[var6].getAmount());
                     var2.writeInt(var22[var6].getSinglePrice());
                     var2.writeBoolean(var22[var6].setUnsaleable());
                  }
               }

               Ship[] var39;
               if ((var39 = ((Station)var5).getShopShips()) == null) {
                  var2.writeInt(0);
               } else {
                  var2.writeInt(var39.length);

                  for (int var23 = 0; var23 < var39.length; var23++) {
                     var2.writeInt(var39[var23].getIndex());
                     var2.writeInt(var39[var23].getRace());
                  }
               }

               Agent[] var24;
               if ((var24 = ((Station)var5).getBarAgents()) == null) {
                  var2.writeInt(0);
               } else {
                  var2.writeInt(var24.length);

                  for (int var7 = 0; var7 < var24.length; var7++) {
                     var5 = var24[var7];
                     this.writeAgent(var2, (Agent)var5);
                  }
               }
            }
         }

         int[] var14 = Status.getStanding().getStanding();

         for (int var37 = 0; var37 < var14.length; var37++) {
            var2.writeInt(var14[var37]);
         }

         var2.writeInt(1);
         var2.writeInt(1);
         BluePrint[] var38 = Status.getBluePrints();

         for (int var40 = 0; var40 < LEGACY_BLUEPRINTS; var40++) {
            writeBlueprint(var2, var38[var40]);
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

         for (int var29 = 0; var29 < Status.visibleSystems.length; var29++) {
            var2.writeBoolean(Status.visibleSystems[var29]);
         }

         for (int var30 = 0; var30 < LEGACY_ITEMS; var30++) {
            var2.writeInt(Status.highestItemPrices[var30]);
         }

         for (int var31 = 0; var31 < LEGACY_ITEMS; var31++) {
            var2.writeInt(Status.lowestItemPrices[var31]);
         }

         for (int var32 = 0; var32 < LEGACY_ITEMS; var32++) {
            var2.writeByte(Status.highestItemPriceSystems[var32]);
         }

         for (int var33 = 0; var33 < LEGACY_ITEMS; var33++) {
            var2.writeByte(Status.lowestItemPriceSystems[var33]);
         }

         Agent[] var34 = Status.getSpecialAgents();

         for (int var45 = 0; var45 < var34.length; var45++) {
            this.writeAgent(var2, var34[var45]);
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
         writeParticleBlueprint(var2);
         var2.close();
         var1.close();
      } catch (Exception var8) {
         var8.printStackTrace();
      }

      return var1.toByteArray();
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

   // These limits belong to the RMS format, even when the in-memory tables grow.
   private static final int LEGACY_ITEMS = 176;
   private static final int LEGACY_BLUEPRINTS = 13;
   private static final int RECIPE_PROGRESS = 0x52435031; // RCP1

   private static int stockRecipeWireSlots(BluePrint recipe) {
      switch (recipe.getIndex()) {
         case 90: return 5; // Gunant's Drill lost a slot.
         case 67: return 4; // Rhoda Blackhole gained a slot.
         case 96: return 6; // Shadow Ninja gained a slot.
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

   private static void writeParticleBlueprint(DataOutputStream out) throws IOException {
      BluePrint[] plans = Status.getBluePrints();
      writeBlueprint(out, plans[LEGACY_BLUEPRINTS]);
      out.writeInt(RECIPE_PROGRESS);
      out.writeInt(plans[9].missingComponentsTons[4]);
      out.writeInt(plans[12].missingComponentsTons[6]);
   }

   private static void replaceOutstandingSlot(BluePrint plan, int slot) {
      if (plan.missingComponentsTons[slot] > 0) {
         plan.missingComponentsTons[slot] = Globals.getItems()[plan.getIndex()].getBlueprintComponentsQuantities()[slot];
      }
   }

   private static void readParticleBlueprint(DataInputStream in, GameRecord record) throws IOException {
      BluePrint[] plans = record.blueprints;
      BluePrint shield = new BluePrint(176);
      // A five-slot blueprint uses at least 35 bytes, including an empty station name.
      if (in.available() >= 35) {
         readBlueprint(in, shield);
      }
      plans[LEGACY_BLUEPRINTS] = shield;

      if (in.available() >= 12 && in.readInt() == RECIPE_PROGRESS) {
         plans[9].missingComponentsTons[4] = in.readInt();
         plans[12].missingComponentsTons[6] = in.readInt();
      } else {
         // Old slots changed material. Preserve completed slots and credited uranium.
         replaceOutstandingSlot(plans[7], 0);
         replaceOutstandingSlot(plans[8], 0);
         replaceOutstandingSlot(plans[8], 2);
         replaceOutstandingSlot(plans[8], 3);
         int[] tyol = plans[8].missingComponentsTons;
         tyol[1] = Math.max(0, tyol[1] - 5);
      }

      // Earlier builds required 15 Wueterion cores. Follow the configured position.
      int[] ingredients = shield.getIngredientList();
      for (int i = 0; i < ingredients.length; i++) {
         if (ingredients[i] == 174 && shield.getTotalAmount(174) < 15) {
            shield.missingComponentsTons[i] = Math.min(shield.missingComponentsTons[i], shield.getTotalAmount(174));
         }
      }
      int[] khador = plans[10].missingComponentsTons;
      int[] required = Globals.getItems()[plans[10].getIndex()].getBlueprintComponentsQuantities();
      for (int slot = 0; slot < 4; slot++) {
         khador[slot] = Math.min(khador[slot], required[slot]);
      }

      // Recheck old gold medals when the configured threshold includes the new plan.
      if (Achievements.VALUES[13][0] > LEGACY_BLUEPRINTS && !shield.unlocked && record.achievements[13] == 1) {
         record.achievements[13] = 2;
      }
      if (Achievements.VALUES[14][0] > LEGACY_BLUEPRINTS && shield.timesProduced <= 0 && record.achievements[14] == 1) {
         record.achievements[14] = 2;
      }
   }
}
