package GoF2;

public final class Achievements {
   public static final int[][] VALUES;
   private static int[] medals = new int[(
      VALUES = new int[][]{
         {0},
         {5, 15, 30},
         {11, 8, 5},
         {11, 8, 5},
         {250, 100, 50},
         {200, 100, 25},
         {1000, 500, 100},
         {25, 10, 3},
         {1000, 100, 25},
         {22, 16, 5},
         {150, 100, 30},
         {100, 50, 25},
         {22, 10, 5},
         {13, 6, 3},
         {13, 6, 3},
         {20, 10, 5},
         {50, 25, 5},
         {100, 50, 10},
         {50, 20, 5},
         {5, 3, 2},
         {50, 20, 5},
         {25, 10, 5},
         {0},
         {4, 3, 2},
         {500, 200, 50},
         {1000000, 500000, 125000},
         {100, 50, 20},
         {20, 10, 3},
         {1},
         {500, 250, 50},
         {0},
         {500, 250, 100},
         {50},
         {5},
         {10},
         {12},
         {0}
      }
   ).length];
   private static int[] newMedals = new int[VALUES.length];
   private static int killStreak;
   private static int pirateKillStreak;
   private static int weaponsEquipped;
   private static boolean isArmed;
   private static int maxCredits;
   private static boolean ALL_MEDALS;
   private static boolean ALL_GOLD_MEDALS;
   private static int goldMedalsCount;
   private static int unlockedMedalsCount;

   public static void checkForNewMedal(PlayerEgo var0) {
      int var1 = 0;
      int var2 = 0;
      if (Status.getCurrentCampaignMission() > 7) {
         Item[] var3;
         if ((var3 = Status.getShip().getEquipment()) != null) {
            for (int var4 = 0; var4 < var3.length; var4++) {
               if (var3[var4] != null && var3[var4].getType() != 4) {
                  if (var3[var4].getType() == 0) {
                     weaponsEquipped++;
                  } else if (var3[var4].getType() == 3) {
                     var1++;
                     continue;
                  }

                  var2++;
               }
            }
         }

         isArmed = var2 > 0 && var1 > 0;
      } else {
         isArmed = true;
      }

      boolean var7 = false;

      for (int var12 = 0; var12 < VALUES.length; var12++) {
         int var13 = 0;
         if (medals[var12] != 1) {
            for (int var14 = 0; var14 < VALUES[var12].length && var13 <= 0; var14++) {
               boolean var8 = false;
               switch (var12) {
                  case 1:
                     var8 = var0.getHullDamageRate() <= VALUES[var12][var14];
                     break;
                  case 2:
                  case 3:
                  case 9:
                  case 12:
                     boolean[] var15 = var12 == 2
                        ? Status.minedOreTypes
                        : (var12 == 3 ? Status.minedCoreTypes : (var12 == 9 ? Status.drinkTypesPossesed : Status.systemsVisited));
                     int var11 = 0;
                     int var18 = 0;

                     for (; var18 < var15.length; var18++) {
                        if (var15[var18]) {
                           var11++;
                        }
                     }

                     var8 = var11 >= VALUES[var12][var14];
                     break;
                  case 4:
                     var8 = Status.getKills() >= VALUES[var12][var14];
                     break;
                  case 5:
                     var8 = Status.missionGoodsCarried > VALUES[var12][var14];
                     break;
                  case 6:
                     var8 = Status.minedOre > VALUES[var12][var14];
                     break;
                  case 7:
                     var8 = Status.minedCores > VALUES[var12][var14];
                     break;
                  case 8:
                     var8 = Status.boughtBooze > VALUES[var12][var14];
                     break;
                  case 10:
                     var8 = Status.destroyedJunk > VALUES[var12][var14];
                     break;
                  case 11:
                     var8 = Status.getStationsVisited() >= VALUES[var12][var14];
                     break;
                  case 13:
                     int var10 = 0;

                     for (int var17 = 0; var17 < Status.blueprints.length; var17++) {
                        BluePrint var5;
                        if ((var5 = Status.blueprints[var17]).unlocked) {
                           var10++;
                        }
                     }

                     var8 = var10 >= VALUES[var12][var14];
                     break;
                  case 14:
                     int var9 = 0;

                     for (int var16 = 0; var16 < Status.blueprints.length; var16++) {
                        if (Status.blueprints[var16].timesProduced > 0) {
                           var9++;
                        }
                     }

                     var8 = var9 >= VALUES[var12][var14];
                     break;
                  case 15:
                     var8 = Status.getPlayingTime() > VALUES[var12][var14] * 3600000;
                     break;
                  case 16:
                     var8 = Status.getMissionCount() > VALUES[var12][var14];
                     break;
                  case 17:
                     var8 = Status.getJumpgateUsed() >= VALUES[var12][var14];
                     break;
                  case 18:
                     var8 = Status.passengersCarried > VALUES[var12][var14];
                     break;
                  case 19:
                     var8 = Status.invisibleTime / 60000L >= VALUES[var12][var14];
                     break;
                  case 20:
                     var8 = Status.bombsUsed > VALUES[var12][var14];
                     break;
                  case 21:
                     var8 = Status.alienJunkSalvaged > VALUES[var12][var14];
                     break;
                  case 22:
                     var8 = !isArmed;
                     break;
                  case 23:
                     var8 = weaponsEquipped >= VALUES[var12][var14];
                     break;
                  case 24:
                     var8 = Status.getCargoSalvaged() >= VALUES[var12][var14];
                     break;
                  case 25:
                     var8 = maxCredits >= VALUES[var12][var14];
                     break;
                  case 26:
                     var8 = Status.barInteractions > VALUES[var12][var14];
                     break;
                  case 27:
                     var8 = Status.commandedWingmen > VALUES[var12][var14];
                     break;
                  case 28:
                     var8 = Status.getStanding().atWar();
                     break;
                  case 29:
                     var8 = Status.asteroidsDestroyed > VALUES[var12][var14];
                     break;
                  case 30:
                     var8 = Status.gameWon();
                     break;
                  case 31:
                     var8 = Status.maxFreeCargo > VALUES[var12][var14];
                     break;
                  case 32:
                     var8 = Status.missionsRejected > VALUES[var12][var14];
                     break;
                  case 33:
                     var8 = Status.askedToRepeate > VALUES[var12][var14];
                     break;
                  case 34:
                     var8 = Status.acceptedNotAskingDifficulty > VALUES[var12][var14];
                     break;
                  case 35:
                     var8 = Status.acceptedNotAskingLocation > VALUES[var12][var14];
                     break;
                  case 36:
                     var8 = true;

                     for (int var6 = 0; var6 < medals.length - 1; var6++) {
                        if (medals[var6] == 0) {
                           var8 = false;
                           break;
                        }
                     }
               }

               if (var8) {
                  var13 = var14 + 1;
               }
            }
         }

         if (medals[var12] > var13 || medals[var12] == 0) {
            newMedals[var12] = var13;
         }
      }
   }

   private static void countMedals() {
      unlockedMedalsCount = 0;
      goldMedalsCount = 0;

      for (int var0 = 0; var0 < medals.length; var0++) {
         if (medals[var0] == 1) {
            unlockedMedalsCount++;
            goldMedalsCount++;
         } else if (medals[var0] != 0) {
            unlockedMedalsCount++;
         }
      }

      ALL_MEDALS = unlockedMedalsCount == medals.length;
      ALL_GOLD_MEDALS = goldMedalsCount == medals.length;
   }

   public static boolean gotAllMedals() {
      return ALL_MEDALS;
   }

   public static boolean gotAllGoldMedals() {
      return ALL_GOLD_MEDALS;
   }

   public static int[] getMedals() {
      return medals;
   }

   public static int[] getNewMedals() {
      return newMedals;
   }

   public static void incKills() {
      killStreak++;
   }

   public static void incPirateKills() {
      pirateKillStreak++;
   }

   public static void updateMaxCredits(int var0) {
      if (var0 > maxCredits) {
         maxCredits = var0;
      }
   }

   public static void setMedals(int[] var0) {
      medals = var0;
   }

   public static void init() {
      for (int var0 = 0; var0 < medals.length; var0++) {
         medals[var0] = 0;
      }

      medals[0] = 1;
      resetNewMedals();
      maxCredits = 0;
   }

   public static void applyNewMedals() {
      for (int var0 = 0; var0 < medals.length; var0++) {
         if (newMedals[var0] > 0 && (newMedals[var0] < medals[var0] || medals[var0] == 0)) {
            medals[var0] = newMedals[var0];
         }
      }

      countMedals();
      if (unlockedMedalsCount == medals.length - 1) {
         newMedals[medals.length - 1] = 1;
         medals[medals.length - 1] = 1;
         countMedals();
      }
   }

   public static void resetNewMedals() {
      for (int var0 = 0; var0 < newMedals.length; var0++) {
         newMedals[var0] = 0;
      }

      killStreak = 0;
      pirateKillStreak = 0;
      weaponsEquipped = 0;
      isArmed = false;
   }
}
