package GoF2;

import AE.Math.AEMath;
import AE.Math.AEVector3D;

public final class Galaxy {
   private static AEVector3D tempSysPos1 = new AEVector3D();
   private static AEVector3D tempSysPos2 = new AEVector3D();
   private static boolean[] visitedStations = new boolean[ModConfig.STATION_COUNT];

   // Only the system definitions and their ID lists are shared. Discovery, prices,
   // bar agents and shop stock belong to the current game and stay outside this cache.
   private static SolarSystem[] systems;

   public static SolarSystem[] getSystems() {
      if (systems == null) {
         systems = FileRead.loadSystemsBinary();
      }
      return systems;
   }

   static void releaseSystems() {
      systems = null;
   }

   public static SolarSystem loadSystem_(int systemId) {
      if (systemId < 0) {
         return null;
      }
      SolarSystem[] catalog = getSystems();
      if (Status.getPlayingTime() == 0L) {
         boolean[] visible = Status.getVisibleSystems();
         for (int i = 0; i < visible.length; i++) {
            visible[i] = catalog[i].isVisibleByDeafult();
         }
      }
      return catalog[systemId];
   }

   public static Station getStation(int var0) {
      return var0 < 0 ? Status.voidStation : new FileRead().loadStation(var0);
   }

   public static void setVisitedStations(boolean[] var0) {
      visitedStations = var0;
   }

   public static boolean[] getVisitedStations() {
      return visitedStations;
   }

   public static void visitStation(int var0) {
      visitedStations[var0] = true;
   }

   public static int invDistancePercent(int var0, int var1, int var2, int var3) {
      return 100 - (AEMath.sqrt((var2 - var0) * (var2 - var0) + (var3 - var1) * (var3 - var1) << 12) >> 12);
   }

   public static int distancePercent(int var0, int var1, int var2, int var3) {
      return AEMath.sqrt((var2 - var0) * (var2 - var0) + (var3 - var1) * (var3 - var1) << 12) >> 12;
   }

   public static float distance(SolarSystem var0, SolarSystem var1) {
      if (var0.equals(var1)) {
         return 0.0F;
      } else {
         tempSysPos1.set(var0.getPosX(), var0.getPosY(), var0.getPosZ() / 10);
         tempSysPos2.set(var1.getPosX(), var1.getPosY(), var1.getPosZ() / 10);
         tempSysPos1.subtract(tempSysPos2);
         return (AEMath.sqrt(tempSysPos1.x * tempSysPos1.x + tempSysPos1.y * tempSysPos1.y + tempSysPos1.z * tempSysPos1.z << 12) >> 12) * 18.85F;
      }
   }

   public static int[] getAsteroidProbabilities(Station var0) {
      boolean inAlienOrbit = Status.inAlienOrbit();
      SolarSystem[] var2 = null;
      if (!inAlienOrbit) {
         var2 = getSystems();
      }

      Item[] var14 = Globals.getItems();
      int[] var4 = new int[Item.ORE_COUNT];
      int[] var5 = new int[Item.ORE_COUNT];
      int var6 = 0;
      int nearest = 0;

      for (int var7 = HangarTransactions.FIRST_ORE; var7 < ItemIds.VOID_CRYSTALS; var7++) {
         var5[var6] = var7;
         if (inAlienOrbit) {
            var4[var6] = 0;
         } else {
            var4[var6] = (byte)invDistancePercent(
               var2[var0.getSystemIndex()].getPosX(),
               var2[var0.getSystemIndex()].getPosY(),
               var2[var14[var7].getLowestPriceSystemId()].getPosX(),
               var2[var14[var7].getLowestPriceSystemId()].getPosY()
            );
            if (var4[var6] > var4[nearest]) nearest = var6;
            var6++;
         }
      }

      // Level.createAsteroids retries until an ore is rolled. A remote system
      // beyond every ore's radius still needs one possible local material.
      if (!inAlienOrbit && var4[nearest] < 50) var4[nearest] = 50;
      for (int i = 0; i < var6; i++) {
         if (var4[i] < 50) var4[i] = 0;
      }

      var5[HangarTransactions.ORE_COUNT] = ItemIds.VOID_CRYSTALS;
      var4[HangarTransactions.ORE_COUNT] = inAlienOrbit ? 100 : 0;

      boolean var15;
      do {
         var15 = true;

         for (int var8 = 1; var8 < var4.length; var8++) {
            if (var4[var8 - 1] < var4[var8]) {
               int previousProbability = var4[var8 - 1];
               int var13 = var5[var8 - 1];
               var4[var8 - 1] = var4[var8];
               var5[var8 - 1] = var5[var8];
               var4[var8] = previousProbability;
               var5[var8] = var13;
               var15 = false;
            }
         }
      } while (!var15);

      for (int var9 = 0; var9 < var4.length; var9++) {
         if (var4[var9] > 0) {
            var4[var9] = (byte)(var4[var9] - var9 * 2);
         }
      }

      int[] var10 = new int[var4.length << 1];

      for (int var12 = 0; var12 < var10.length; var12 += 2) {
         var10[var12] = var5[var12 / 2];
         var10[var12 + 1] = var4[var12 / 2];
      }

      return var10;
   }
}
