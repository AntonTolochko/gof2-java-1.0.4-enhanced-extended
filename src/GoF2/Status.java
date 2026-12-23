package GoF2;

import AE.GlobalStatus;
import AE.Math.AEMath;
import java.util.Vector;

public final class Status {
   private static int credits;
   private static int rating;
   private static long playTime;
   private static int kills;
   private static int missionsCount;
   private static int level = 1;
   private static int lastXP;
   private static int stationsVisited;
   private static int bluePrintsProduced;
   private static int pirateKills;
   private static int jumpgatesUsed;
   private static int cargoSalvaged;
   private static int unused_;
   private static int currentCampaignMissionIndex;
   public static Standing standing;
   private static Ship playersShip;
   private static Mission mission;
   private static Mission[] currentMissions = new Mission[2];
   private static Station currentStation;
   private static Station[] lastVisitedStations = new Station[3];
   public static BluePrint[] blueprints;
   private static SolarSystem currentSolarSystem;
   private static String[] currSysPlanetNames;
   private static int[] currSysPlanetTextures;
   public static ProducedGood[] waitingGoods;
   public static Agent[] specialAgents;
   public static String[] wingmenNames;
   public static byte[] wingmanFace;
   public static int wingmanRace;
   public static int wingmenTimeRemaining;
   public static int passengerCount;
   public static boolean[] visibleSystems = new boolean[22];
   public static int[] lowestItemPrices;
   public static int[] highestItemPrices;
   public static byte[] lowestItemPriceSystems;
   public static byte[] highestItemPriceSystems;
   public static int shield;
   public static int additionalArmour;
   public static int baseArmour;
   public static long lastLoadingTime;
   public static Station voidStation = new Station();
   public static int wormholeSystem;
   public static int wormholeStation;
   public static int lastVisitedNonVoidOrbit;
   public static int wormHoleTick;
   public static long loadingTime;
   public static long loadingsCount;
   public static boolean[] minedOreTypes = new boolean[11];
   public static boolean[] minedCoreTypes = new boolean[11];
   public static int missionGoodsCarried;
   public static int minedOre;
   public static int minedCores;
   public static int boughtBooze;
   public static boolean[] drinkTypesPossesed = new boolean[22];
   public static int destroyedJunk;
   public static boolean[] systemsVisited = new boolean[22];
   public static int passengersCarried;
   public static long invisibleTime;
   public static int bombsUsed;
   public static int alienJunkSalvaged;
   public static int barInteractions;
   public static int commandedWingmen;
   public static int asteroidsDestroyed;
   public static int maxFreeCargo;
   public static int missionsRejected;
   public static int askedToRepeate;
   public static int acceptedNotAskingDifficulty;
   public static int acceptedNotAskingLocation;

   public static void appendProduced(BluePrint var0) {
      int var1 = 0;
      if (waitingGoods == null) {
         waitingGoods = new ProducedGood[1];
      } else {
         for (int var2 = 0; var2 < waitingGoods.length; var2++) {
            if (waitingGoods[var2] != null && waitingGoods[var2].index == var0.getIndex() && waitingGoods[var2].stationId == var0.productionStationId) {
               waitingGoods[var2].producedQuantity = waitingGoods[var2].producedQuantity + var0.getTonsPerProduction2();
               return;
            }
         }

         for (int var4 = 0; var4 < waitingGoods.length; var4++) {
            if (waitingGoods[var4] == null) {
               waitingGoods[var4] = new ProducedGood(var0);
               return;
            }
         }

         ProducedGood[] var5 = new ProducedGood[waitingGoods.length + 1];

         for (int var3 = 0; var3 < waitingGoods.length; var3++) {
            var5[var1++] = waitingGoods[var3];
         }

         waitingGoods = null;
         waitingGoods = var5;
      }

      waitingGoods[var1] = new ProducedGood(var0);
   }

   public static ProducedGood[] getWaitingGoods() {
      return waitingGoods;
   }

   public static boolean[] getVisibleSystems() {
      return visibleSystems;
   }

   public static void setSystemVisibility(int var0, boolean var1) {
      visibleSystems[var0] = true;
   }

   public static Station[] getLastVisitedStations() {
      return lastVisitedStations;
   }

   public static void setLastVisitedStations(Station[] var0) {
      lastVisitedStations = var0;
   }

   private static Station inLastVisitedStations(Station var0) {
      for (int var1 = 0; var1 < 3; var1++) {
         if (lastVisitedStations[var1] != null && lastVisitedStations[var1].equals(var0)) {
            return lastVisitedStations[var1];
         }
      }

      return null;
   }

   public static void departStation(Station var0) {
      if (var0 != voidStation) {
         Station var1;
         label232: {
            var1 = inLastVisitedStations(var0);
            Station var3;
            if ((var3 = inLastVisitedStations(var0)) != null) {
               setCurrentStation_andInitSystem_(var3);
            } else {
               if (lastVisitedStations[0] != null) {
                  for (int var22 = 2; var22 > 0; var22--) {
                     lastVisitedStations[var22] = lastVisitedStations[var22 - 1];
                  }

                  lastVisitedStations[0] = var0;
                  setCurrentStation_andInitSystem_(var0);
                  boolean var34 = true;
                  break label232;
               }

               for (int var4 = 2; var4 >= 0; var4--) {
                  if (lastVisitedStations[var4] == null) {
                     lastVisitedStations[var4] = var0;
                     setCurrentStation_andInitSystem_(var0);
                     boolean var10000 = true;
                     break label232;
                  }
               }
            }

            boolean var33 = false;
         }

         if (var1 == null) {
            Generator var5 = new Generator();
            Station var2 = var0;
            Item[] var10001;
            if (var0.getId() == 78 && currentCampaignMissionIndex < 7) {
               Item[] var21;
               (var21 = new Item[3])[0] = Globals.getItems()[0].getCopyInAmmount(1, 0);
               var21[1] = Globals.getItems()[22].getCopyInAmmount(1, 0);
               var21[2] = Globals.getItems()[55].getCopyInAmmount(1, 0);
               var10001 = var21;
            } else {
               Vector var20 = new Vector();
               Item[] var23 = Globals.getItems();
               new FileRead();
               SolarSystem[] var14 = FileRead.loadSystemsBinary();
               int var6;
               int var7 = (var6 = var0.getTecLevel()) < 4 ? 1 : var6 / 2;
               if (currentCampaignMissionIndex > 16 && currentCampaignMissionIndex < 25 && GlobalStatus.random.nextInt(100) < 40) {
                  Item var8 = var23[68].makeItem();
                  var20.addElement(var8);
               }

               GlobalStatus.random.setSeed(System.currentTimeMillis());

               for (int var25 = 0; var25 < var23.length; var25++) {
                  Item var9 = var23[var25];
                  boolean guaranteedStock = var2.getId() == var9.getAttribute(36);

                  int var11 = var9.getTecLevel();
                  boolean var12 = var9.getIndex() >= 132 && var9.getIndex() < 154;
                  if (guaranteedStock
                     || var9.getBluePrintComponentsIds() == null
                        && var25 != 175
                        && var25 != 164
                        && var11 <= var2.getTecLevel()
                        && var9.getOccurance() != 0
                        && var9.getSinglePrice() != 0
                        && (var9.getAttribute(35) != 1 || var14[var2.getSystemIndex()].getRace() == 1)
                        && (!var12 || var9.getIndex() == 132 + var2.getSystemIndex())) {
                     int var13 = var9.getOccurance();
                     if (guaranteedStock || (var12 || var11 <= var6 && var11 >= var7) && GlobalStatus.random.nextInt(100) < var13) {
                        int var10 = var14[var9.getLowestPriceSystemId()].getPosX();
                        var11 = var14[var9.getLowestPriceSystemId()].getPosY();
                        int var29 = Galaxy.invDistancePercent(var14[var2.getSystemIndex()].getPosX(), var14[var2.getSystemIndex()].getPosY(), var10, var11);
                        int var32 = 5 + GlobalStatus.random.nextInt(15);
                        if (var9.getType() != 4 && var9.getType() != 1) {
                           var32 = AEMath.max(1, var32 / 5);
                        } else if (var9.getType() == 4 && var29 > 50) {
                           var32 *= AEMath.max(1, (int)((var29 - 50) / 50.0F * 20.0F));
                        }

                        var20.addElement(var9.makeItem(var32));
                     }
                  }
               }

               int var26;
               Item[] var27 = new Item[var26 = var20.size()];

               for (int var30 = 0; var30 < var26; var30++) {
                  var27[var30] = (Item)var20.elementAt(var30);
               }

               var10001 = var27;
            }

            var0.setShopItems(var10001);
            var0.setShopShips(Generator.getShipBuyList(var0));
            var0.setBarAgents(var5.createAgents(var0));
         }

         lastLoadingTime = playTime;
      }

      Mission var15 = Mission.emptyMission_;
      mission = Mission.emptyMission_;

      for (int var16 = 0; var16 < currentMissions.length; var16++) {
         if (currentMissions[var16] != null) {
            if (currentMissions[var16].isCampaignMission() && currentMissions[var16].getType() == 25 && var0.getId() == wormholeStation) {
               mission = var15 = currentMissions[var16];
               break;
            }

            if (currentMissions[var16].getTargetStation() == var0.getId()
               && currentMissions[var16].getType() != 8
               && currentMissions[var16].getType() != 19
               && currentMissions[var16].getType() != 16
               && currentMissions[var16].getType() != 14
               && currentMissions[var16].getType() != 13) {
               if (currentMissions[var16].isCampaignMission() || currentMissions[var16].getType() != 11) {
                  mission = var15 = currentMissions[var16];
               }
               break;
            }
         }
      }

      if (!gameWon() && currentCampaignMissionIndex >= 32 && var0.getId() != currentMissions[0].getTargetStation()) {
         if (++wormHoleTick > 10) {
            wormHoleTick = 0;
            boolean var19 = false;

            while (!var19) {
               wormholeSystem = GlobalStatus.random.nextInt(22);
               if (visibleSystems[wormholeSystem]
                  && wormholeSystem != 10
                  && wormholeSystem != 15
                  && (!mission.isCampaignMission() || mission.getTargetStation() != wormholeStation)) {
                  var19 = true;
                  SolarSystem var24;
                  wormholeStation = (var24 = Galaxy.loadSystem_(wormholeSystem)).getStations()[GlobalStatus.random.nextInt(var24.getStations().length)];
               }
            }

            return;
         }
      } else if (gameWon()) {
         wormholeStation = -10;
         wormholeSystem = -10;
      }
   }

   public static void setPassengers(int var0) {
      passengerCount = var0;
   }

   public static Mission getMission() {
      return mission;
   }

   public static void setMission(Mission var0) {
      mission = var0;
   }

   public static Mission getFreelanceMission() {
      return currentMissions[1];
   }

   public static void setFreelanceMission(Mission var0) {
      currentMissions[1] = var0;
   }

   public static Mission getCampaignMission() {
      return currentMissions[0];
   }

   public static void startStoryMission(Mission var0) {
      var0.setCampaignMission(true);
      currentMissions[0] = var0;
   }

   public static void incMissionCount() {
      missionsCount++;
   }

   public static void setCurrentCampaignMission(int var0) {
      currentCampaignMissionIndex = var0;
   }

   public static int getCurrentCampaignMission() {
      return currentCampaignMissionIndex;
   }

   public static void nextCampaignMission() {
      switch (++currentCampaignMissionIndex) {
         case 1:
            startStoryMission(new Mission(11, 0, 78));
            return;
         case 2:
            startStoryMission(new Mission(18, 0, 78));
            currentMissions[0].setTasksTreshold_(10);
            return;
         case 3:
            startStoryMission(new Mission(11, 0, 78));
            return;
         case 4:
            playersShip.setCargo(null);
            startStoryMission(new Mission(18, 0, 78));
            currentMissions[0].setTasksTreshold_(25);
            return;
         case 5:
            startStoryMission(new Mission(11, 0, 78));
            return;
         case 6:
            playersShip.removeAllCargo();
            startStoryMission(new Mission(22, 0, 78));
            return;
         case 7:
            startStoryMission(new Mission(4, 0, 78));
            return;
         case 8:
            Item[] var7;
            if ((var7 = playersShip.getEquipment()) != null) {
               for (int var10 = 0; var10 < var7.length; var10++) {
                  if (var7[var10] != null) {
                     var7[var10].setUnsaleable(false);
                     var7[var10].setPrice(Globals.getItems()[var10].getSinglePrice());
                  }
               }
            }

            Item[] var11;
            if ((var11 = playersShip.getCargo()) != null) {
               for (int var8 = 0; var8 < var11.length; var8++) {
                  if (var11[var8] != null) {
                     var11[var8].setUnsaleable(false);
                     var11[var8].setPrice(Globals.getItems()[var8].getSinglePrice());
                  }
               }
            }

            startStoryMission(new Mission(11, 0, 78));
            return;
         case 9:
            startStoryMission(new Mission(11, 0, 78));
            return;
         case 10:
            Item var6 = playersShip.getFirstEquipmentOfSort(19);
            playersShip.removeEquipment(var6);
            startStoryMission(new Mission(11, 0, 79));
            return;
         case 11:
            startStoryMission(new Mission(11, 0, 76));
            return;
         case 12:
            startStoryMission(new Mission(11, 0, 79));
            return;
         case 13:
            startStoryMission(new Mission(13, 0, 0));
            currentMissions[0].setTasksTreshold_(missionsCount + 2);
            currentMissions[0].setVisible(false);
            return;
         case 14:
            startStoryMission(new Mission(4, 0, 79));
            return;
         case 15:
            startStoryMission(new Mission(11, 0, 98));
            return;
         case 16:
            startStoryMission(new Mission(4, 0, 98));
            return;
         case 17:
            startStoryMission(new Mission(11, 0, 98));
            return;
         case 18:
            playersShip.setRace(0);
            startStoryMission(new Mission(20, 0, 56));
            return;
         case 19:
            startStoryMission(new Mission(20, 0, 55));
            return;
         case 20:
            startStoryMission(new Mission(23, 0, 55));
            currentMissions[0].setTasksTreshold_(6);
            return;
         case 21:
            startStoryMission(new Mission(4, 0, 55));
            return;
         case 22:
            startStoryMission(new Mission(11, 0, 55));
            return;
         case 23:
            byte var4 = 1;
            var4 = 6;
            visibleSystems[var4] = true;
            startStoryMission(new Mission(11, 20000, 10));
            return;
         case 24:
            wormholeStation = 48;
            wormholeSystem = 9;
            startStoryMission(new Mission(4, 0, 48));
            return;
         case 25:
            Item[] var3;
            if ((var3 = playersShip.getCargo()) != null) {
               for (int var9 = 0; var9 < var3.length; var9++) {
                  if (var3[var9].getIndex() == 131) {
                     var3[var9].setUnsaleable(true);
                     break;
                  }
               }
            }

            startStoryMission(new Mission(20, 0, -1));
            return;
         case 26:
            wormholeStation = -1;
            wormholeSystem = -1;
            startStoryMission(new Mission(4, 0, 48));
            return;
         case 27:
            startStoryMission(new Mission(11, 0, 10));
            return;
         case 28:
            wormholeStation = 91;
            wormholeSystem = 18;
            startStoryMission(new Mission(4, 0, 91));
            return;
         case 29:
            startStoryMission(new Mission(4, 0, -1));
            return;
         case 30:
            startStoryMission(new Mission(20, 0, 91));
            return;
         case 31:
            startStoryMission(new Mission(11, 30000, 98));
            return;
         case 32:
            startStoryMission(new Mission(11, 0, 10));
            return;
         case 33:
            startStoryMission(new Mission(8, 0, 10));
            currentMissions[0].setCommodity(164, 50);
            return;
         case 34:
            playersShip.removeCargo(164, 50);

            for (int var1 = 0; var1 < blueprints.length; var1++) {
               if (blueprints[var1].getIndex() == 85) {
                  BluePrint var0;
                  (var0 = blueprints[var1]).unlocked = true;
                  blueprints[var1].startProduction(Globals.getItems()[164].makeItem(), 50, -1);
                  BluePrint var10000 = blueprints[var1];
                  boolean var2 = false;
                  var10000.investedCredits = 0;
               }
            }

            startStoryMission(new Mission(11, 0, 30));
            return;
         case 35:
            startStoryMission(new Mission(11, 0, 29));
            return;
         case 36:
            startStoryMission(new Mission(12, 0, 27));
            return;
         case 37:
            startStoryMission(new Mission(24, 0, 27));
            currentMissions[0].setVisible(false);
            return;
         case 38:
            startStoryMission(new Mission(4, 0, 22));
            return;
         case 39:
            startStoryMission(new Mission(11, 0, 30));
            return;
         case 40:
            startStoryMission(new Mission(25, 0, -1));
            return;
         case 41:
            startStoryMission(new Mission(4, 0, -1));
            return;
         case 42:
            wormholeStation = -10;
            wormholeSystem = -10;
            startStoryMission(new Mission(24, 0, -1));
            return;
         case 43:
            startStoryMission(new Mission(11, 0, 98));
            return;
         case 44:
            startStoryMission(new Mission(11, 0, 98));
            return;
         case 45:
            wormholeStation = -10;
            wormholeSystem = -10;
            startStoryMission(Mission.emptyMission_);
            currentMissions[0].setVisible(false);
            changeCredits(40000);
      }
   }

   public static boolean gameWon() {
      return currentCampaignMissionIndex > 44;
   }

   public static boolean inEmptyOrbit() {
      return currentCampaignMissionIndex < 2 && currentStation.getId() == 78 || inAlienOrbit() && currentCampaignMissionIndex > 42;
   }

   public static boolean inAlienOrbit() {
      return currentStation.equals(voidStation);
   }

   public static Mission missionCompleted_(boolean var0, long var1) {
      for (int var3 = 0; var3 < currentMissions.length; var3++) {
         Mission var4;
         if ((var4 = currentMissions[var3]).hasWon()) {
            return null;
         }

         if (var4 != null) {
            switch (var4.getType()) {
               case 0:
               case 11:
                  if (var0 && currentStation.getId() == var4.getTargetStation()) {
                     return var4;
                  }
               case 1:
               case 2:
               case 3:
               case 4:
               case 5:
               case 6:
               case 7:
               case 9:
               case 10:
               case 12:
               case 17:
               default:
                  break;
               case 8:
                  if (var0
                     && currentStation.getId() == var4.getTargetStation()
                     && Item.isInList(var4.getCommodityIndex(), var4.getCommodityAmount_(), playersShip.getCargo())) {
                     return var4;
                  }
                  break;
               case 13:
                  if (missionsCount >= var4.getStatusValue_()) {
                     var4.setWon(true);
                     return var4;
                  }
                  break;
               case 14:
                  if (kills >= var4.getStatusValue_()) {
                     var4.setWon(true);
                     return var4;
                  }
                  break;
               case 15:
                  Item[] var11 = playersShip.getEquipment();

                  for (int var14 = 0; var14 < var11.length; var14++) {
                     if (var11[var14] != null && var11[var14].getIndex() == var4.getStatusValue_()) {
                        return var4;
                     }
                  }
                  break;
               case 16:
                  if (stationsVisited >= var4.getStatusValue_()) {
                     var4.setWon(true);
                     return var4;
                  }
                  break;
               case 18:
                  if (playersShip.getCurrentLoad() >= var4.getStatusValue_()) {
                     var4.setWon(true);
                     return var4;
                  }
                  break;
               case 19:
                  if (bluePrintsProduced >= var4.getStatusValue_()) {
                     var4.setWon(true);
                     return var4;
                  }
                  break;
               case 20:
                  if (!var0 && currentStation.getId() == var4.getTargetStation() && var1 > 10000L) {
                     return var4;
                  }
                  break;
               case 21:
                  Item[] var10 = playersShip.getEquipment();

                  for (int var13 = 0; var13 < var10.length; var13++) {
                     if (var10[var13] != null && var10[var13].getType() == var4.getStatusValue_()) {
                        return var4;
                     }
                  }
                  break;
               case 22:
                  Item[] var9 = playersShip.getEquipment();
                  boolean var12 = false;
                  boolean var7 = false;

                  for (int var8 = 0; var8 < var9.length; var8++) {
                     if (var9[var8] != null && var9[var8].getType() == 0) {
                        var12 = true;
                     } else if (var9[var8] != null && var9[var8].getSort() == 10) {
                        var7 = true;
                     }
                  }

                  if (var12 && var7) {
                     return var4;
                  }
                  break;
               case 23:
                  if (var0) {
                     Item[] var5 = playersShip.getEquipment();

                     for (int var6 = 0; var6 < var5.length; var6++) {
                        if (var5[var6] != null && var5[var6].getSort() == var4.getStatusValue_()) {
                           return var4;
                        }
                     }
                  }
                  break;
               case 24:
                  if (var0 || !var0 && currentStation.getId() != var4.getTargetStation() && var1 > 10000L) {
                     return var4;
                  }
            }
         }
      }

      return null;
   }

   public static void setJumpgateUsed(int var0) {
      jumpgatesUsed = var0;
   }

   public static void jumpgateUsed() {
      jumpgatesUsed++;
   }

   public static int getJumpgateUsed() {
      return jumpgatesUsed;
   }

   public static void incCargoSalvaged(int var0) {
      cargoSalvaged += var0;
   }

   public static void setCargoSalvaged(int var0) {
      cargoSalvaged = var0;
   }

   public static int getCargoSalvaged() {
      return cargoSalvaged;
   }

   public static void getUnusedVar(int var0) {
      unused_ = var0;
   }

   public static int setUnusedVar() {
      return unused_;
   }

   public static void removeMission_(Mission var0) {
      for (int var1 = 0; var1 < currentMissions.length; var1++) {
         if (currentMissions[var1] == var0) {
            currentMissions[var1] = Mission.emptyMission_;
         }
      }

      if (mission == var0) {
         mission = null;
      }
   }

   public static void incStationsVisited() {
      stationsVisited++;
   }

   public static int getStationsVisited() {
      return stationsVisited;
   }

   public static Ship getShip() {
      return playersShip;
   }

   public static void setShip(Ship var0) {
      playersShip = var0;
   }

   public static Station getStation() {
      return currentStation;
   }

   public static void setCurrentStation_andInitSystem_(Station var0) {
      currentStation = var0;
      if ((currentSolarSystem = Galaxy.loadSystem_(var0.getSystemIndex())) != null) {
         systemsVisited[currentStation.getSystemIndex()] = true;
         new FileRead();
         Station[] var3 = FileRead.loadStationsBinary(currentSolarSystem);
         currSysPlanetNames = null;
         currSysPlanetNames = new String[var3.length];
         currSysPlanetTextures = new int[var3.length];

         for (int var1 = 0; var1 < currentSolarSystem.getStations().length; var1++) {
            for (int var2 = 0; var2 < var3.length; var2++) {
               if (currentSolarSystem.getStations()[var1] == var3[var2].getId()) {
                  if (currentCampaignMissionIndex == 0) {
                     currSysPlanetNames[var1] = "";
                  } else {
                     currSysPlanetNames[var1] = var3[var2].getName();
                  }

                  currSysPlanetTextures[var1] = var3[var2].getPlanetTextureId();
                  break;
               }
            }
         }
      }
   }

   public static String[] getPlanetNames() {
      return currSysPlanetNames;
   }

   public static int[] getPlanetTextures() {
      return currSysPlanetTextures;
   }

   public static SolarSystem getSystem() {
      return currentSolarSystem;
   }

   public static int getCredits() {
      return credits;
   }

   public static void setRating(int var0) {
      rating = var0;
   }

   public static void setPlayingTime(long var0) {
      playTime = var0;
   }

   public static void setKills(int var0) {
      kills = var0;
   }

   public static void setMissionCount(int var0) {
      missionsCount = var0;
   }

   public static void setLevel(int var0) {
      level = var0;
   }

   public static void setLastXP(int var0) {
      lastXP = var0;
   }

   public static void setGoodsProduced(int var0) {
      bluePrintsProduced = var0;
   }

   public static int getGoodsProduced() {
      return bluePrintsProduced;
   }

   public static void incGoodsProduced(int var0) {
      bluePrintsProduced++;
   }

   public static void setStationsVisited(int var0) {
      stationsVisited = var0;
   }

   public static void changeCredits(int var0) {
      credits += var0;
   }

   public static void setCredits(int var0) {
      credits = var0;
   }

   public static void checkForLevelUp() {
      int var0 = kills + commandedWingmen / 2 + minedOre / 50 + minedCores + 2 * missionsCount;
      if (lastXP * 1.3F < var0) {
         lastXP = var0;
         level++;
      }
   }

   public static int getRating() {
      return rating;
   }

   public static int getLastXP() {
      return lastXP;
   }

   public static int getKills() {
      return kills;
   }

   public static void incKills() {
      kills++;
      Achievements.incKills();
   }

   public static void setPirateKills(int var0) {
      pirateKills = var0;
   }

   public static int getPirateKills() {
      return pirateKills;
   }

   public static void incPirateKills() {
      pirateKills++;
      Achievements.incPirateKills();
   }

   public static int getMissionCount() {
      return missionsCount;
   }

   public static int getLevel() {
      return level;
   }

   public static Standing getStanding() {
      return standing;
   }

   public static BluePrint[] getBluePrints() {
      return blueprints;
   }

   public static Agent[] getSpecialAgents() {
      return specialAgents;
   }

   public static void incPlayingTime(long var0) {
      playTime += var0;
   }

   public static long getPlayingTime() {
      return playTime;
   }

   public static String[] getWingmenNames() {
      return wingmenNames;
   }

   public static void setWingmenNames(String[] var0) {
      wingmenNames = var0;
   }

   public static String replaceToken(String var0, String var1) {
      int var2;
      return (var2 = var0.indexOf(35)) >= 0 ? var0.substring(0, var2) + var1 + var0.substring(var2 + 1) : var0;
   }

   public static String replaceTokens(String var0, String var1, String var2) {
      int var3;
      return (var3 = var0.indexOf(var2)) >= 0 ? var0.substring(0, var3) + var1 + var0.substring(var3 + var2.length()) : var0;
   }

   public static void calcCargoPrices() {
      new FileRead();
      SolarSystem[] var0 = FileRead.loadSystemsBinary();

      for (int var1 = 0; var1 < 3; var1++) {
         Item[] var2;
         if ((var2 = var1 == 0 ? playersShip.getCargo() : (var1 == 1 ? playersShip.getEquipment() : currentStation.getShopItems())) != null) {
            for (int var3 = 0; var3 < var2.length; var3++) {
               Item var4;
               if ((var4 = var2[var3]) != null) {
                  int var5 = Galaxy.distancePercent(
                     var0[var4.getLowestPriceSystemId()].getPosX(),
                     var0[var4.getLowestPriceSystemId()].getPosY(),
                     var0[var4.getHighestPriceSystemId()].getPosX(),
                     var0[var4.getHighestPriceSystemId()].getPosY()
                  );
                  int var6 = Galaxy.distancePercent(
                     var0[var2[var3].getLowestPriceSystemId()].getPosX(),
                     var0[var2[var3].getLowestPriceSystemId()].getPosY(),
                     var0[currentStation.getSystemIndex()].getPosX(),
                     var0[currentStation.getSystemIndex()].getPosY()
                  );
                  int var8 = var4.getMinPrice() + (int)(AEMath.min(1.0F, 100.0F / var5 * var6 / 100.0F) * (var4.getMaxPrice() - var4.getMinPrice()));
                  if (var4.getSinglePrice() > 0) {
                     GlobalStatus.random.setSeed(currentStation.getId());
                     var5 = AEMath.max(1, (int)(var8 * 0.05F));
                     var6 = var8 + -var5 + GlobalStatus.random.nextInt((var5 << 1) + 1);
                     var4.setPrice(var6);
                  }
               }
            }

            GlobalStatus.random.setSeed(System.currentTimeMillis());
         }
      }
   }

   public static void startNewGame() {
      credits = 0;
      rating = 0;
      kills = 0;
      missionsCount = 0;
      bluePrintsProduced = 0;
      pirateKills = 0;
      jumpgatesUsed = 0;
      cargoSalvaged = 0;
      unused_ = 0;
      level = 1;
      lastXP = 15;
      stationsVisited = 0;
      playTime = 0L;
      wingmanFace = null;
      wingmenNames = null;
      wingmenTimeRemaining = 0;

      for (int var0 = 0; var0 < minedOreTypes.length; var0++) {
         minedOreTypes[var0] = false;
      }

      for (int var3 = 0; var3 < minedCoreTypes.length; var3++) {
         minedCoreTypes[var3] = false;
      }

      missionGoodsCarried = 0;
      minedOre = 0;
      minedCores = 0;
      boughtBooze = 0;

      for (int var4 = 0; var4 < drinkTypesPossesed.length; var4++) {
         drinkTypesPossesed[var4] = false;
      }

      destroyedJunk = 0;

      for (int var5 = 0; var5 < systemsVisited.length; var5++) {
         systemsVisited[var5] = false;
      }

      passengersCarried = 0;
      invisibleTime = 0L;
      bombsUsed = 0;
      alienJunkSalvaged = 0;
      barInteractions = 0;
      commandedWingmen = 0;
      asteroidsDestroyed = 0;
      maxFreeCargo = 0;
      missionsRejected = 0;
      askedToRepeate = 0;
      acceptedNotAskingDifficulty = 0;
      acceptedNotAskingLocation = 0;
      Achievements.init();
      highestItemPrices = new int[176];
      lowestItemPrices = new int[176];
      highestItemPriceSystems = new byte[176];
      lowestItemPriceSystems = new byte[176];
      boolean[] var6 = Galaxy.getVisitedStations();

      for (int var1 = 0; var1 < var6.length; var1++) {
         var6[var1] = false;
      }

      Galaxy.setVisitedStations(var6);
      int var14 = 0;
      Item[] var7 = Globals.getItems();

      for (int var2 = 0; var2 < var7.length; var2++) {
         if (var7[var2].getBluePrintComponentsIds() != null) {
            var14++;
         }
      }

      if (var14 > 0) {
         blueprints = new BluePrint[var14];
         int var17 = 0;

         for (int var15 = 0; var15 < var7.length; var15++) {
            if (var7[var15].getBluePrintComponentsIds() != null) {
               blueprints[var17++] = new BluePrint(var15);
            }
         }
      }

      waitingGoods = null;
      new FileRead();
      specialAgents = FileRead.loadAgents();
      standing = new Standing();
      wormholeStation = -1;
      wormholeSystem = -1;
      lastVisitedNonVoidOrbit = 0;
      GlobalStatus.resetHints();
      Mission var8 = Mission.emptyMission_;
      currentMissions[1] = var8;
      boolean var9 = false;
      currentCampaignMissionIndex = 0;
      startStoryMission(new Mission(4, 0, 78));
      Mission var10;
      mission = var10 = currentMissions[0];
      (playersShip = Globals.getShips()[10].cloneBase()).setRace(0);
      playersShip.setSellingPrice();
      setCurrentStation_andInitSystem_(Galaxy.getStation(78));
      playersShip.setCargo(null);
      Item var18 = Globals.getItems()[3].makeItem();
      playersShip.setEquipment(var18, 0);
      Item var16 = Globals.getItems()[3].makeItem();
      playersShip.setEquipment(var16, 1);
      Item var11 = Globals.getItems()[54].makeItem();
      playersShip.setEquipment(var11, 0);
      Item var12 = Globals.getItems()[59].makeItem();
      playersShip.setEquipment(var12, 0);
      Item var13 = Globals.getItems()[82].makeItem();
      playersShip.setEquipment(var13, 0);
      baseArmour = playersShip.getBaseArmour();
      shield = playersShip.getShield();
      additionalArmour = playersShip.getAdditionalArmour();
   }
}
