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
         {ModConfig.HANDYMAN_GOLD, 6, 3},
         {ModConfig.ENGINEER_GOLD, 6, 3},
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
   public static final int[] retainedMedalIds = new int[]{0, 2, 3, 11, 12, 13, 14, 30};

   public static void checkForNewMedal(PlayerEgo var0) {
      int var1 = 0;
      int var2 = 0;
      if (Status.getCurrentCampaignMission() > StoryStage.DEFEND_VAR_HASTRA) {
         Item[] var3;
         if ((var3 = Status.getShip().getEquipment()) != null) {
            for (int var4 = 0; var4 < var3.length; var4++) {
               if (var3[var4] != null && var3[var4].getType() != ItemGroup.CARGO) {
                  if (var3[var4].getType() == ItemGroup.PRIMARY) {
                     weaponsEquipped++;
                  } else if (var3[var4].getType() == ItemGroup.EQUIPMENT) {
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
                  case 4:
                  case 5:
                  case 6:
                  case 7:
                  case 8:
                  case 9:
                  case 10:
                  case 15:
                  case 16:
                  case 17:
                  case 18:
                  case 19:
                  case 20:
                  case 21:
                  case 22:
                  case 23:
                  case 24:
                  case 25:
                  case 26:
                  case 27:
                  case 28:
                  case 29:
                  case 31:
                  case 32:
                  case 33:
                  case 34:
                  case 35:
                  case 36:
                  default:
                     break;
                  case 2:
                  case 3:
                  case 12:
                     boolean[] var15 = var12 == 2
                        ? Status.minedOreTypes
                        : (var12 == 3 ? Status.minedCoreTypes : (var12 == 9 ? Status.drinkTypesPossesed : Status.systemsVisited));
                     int var11 = 0;
                     int var17 = 0;

                     for (; var17 < var15.length; var17++) {
                        if (var15[var17]) {
                           var11++;
                        }
                     }

                     var8 = var11 >= VALUES[var12][var14];
                     break;
                  case 11:
                     var8 = Status.getStationsVisited() >= VALUES[var12][var14];
                     break;
                  case 13:
                     int var10 = 0;

                     for (int var16 = 0; var16 < Status.blueprints.length; var16++) {
                        BluePrint var5;
                        if ((var5 = Status.blueprints[var16]).unlocked) {
                           var10++;
                        }
                     }

                     var8 = var10 >= VALUES[var12][var14];
                     break;
                  case 14:
                     int var9 = 0;

                     for (int var6 = 0; var6 < Status.blueprints.length; var6++) {
                        if (Status.blueprints[var6].timesProduced > 0) {
                           var9++;
                        }
                     }

                     var8 = var9 >= VALUES[var12][var14];
                     break;
                  case 30:
                     var8 = Status.gameWon();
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
      int[] var0 = retainedMedalLevels();
      unlockedMedalsCount = 0;
      goldMedalsCount = 0;

      for (int var1 = 0; var1 < var0.length; var1++) {
         if (var0[var1] == 1) {
            unlockedMedalsCount++;
            goldMedalsCount++;
         } else if (var0[var1] != 0) {
            unlockedMedalsCount++;
         }
      }

      ALL_MEDALS = unlockedMedalsCount == var0.length;
      ALL_GOLD_MEDALS = goldMedalsCount == var0.length;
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
      countMedals();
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

   public static int[] retainedMedalLevels() {
      return new int[]{medals[0], medals[2], medals[3], medals[11], medals[12], medals[13], medals[14], medals[30]};
   }
}
