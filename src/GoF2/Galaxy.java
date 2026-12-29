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
      if (Status.inAlienOrbit()) return new int[]{ItemIds.VOID_CRYSTALS, 100};

      SolarSystem[] systems = getSystems();
      SolarSystem here = systems[var0.getSystemIndex()];
      Item[] items = Globals.getItems();
      int[] ores = ModConfig.REFINABLE_ORES;
      int[] chances = new int[ores.length];
      int[] ids = new int[ores.length];
      int nearest = 0;
      for (int i = 0; i < ores.length; i++) {
         ids[i] = ores[i];
         SolarSystem origin = systems[items[ores[i]].getLowestPriceSystemId()];
         chances[i] = invDistancePercent(here.getPosX(), here.getPosY(), origin.getPosX(), origin.getPosY());
         if (chances[i] > chances[nearest]) nearest = i;
      }

      // Even remote systems need one reachable roll in Level.createAsteroids.
      if (chances[nearest] < 50) chances[nearest] = 50;
      for (int i = 0; i < chances.length; i++) {
         if (chances[i] < 50) chances[i] = 0;
      }

      // Keep ties in catalog order. Lower-ranked ores lose two points per place.
      for (int i = 1; i < chances.length; i++) {
         int chance = chances[i], id = ids[i], j = i;
         while (j > 0 && chances[j - 1] < chance) {
            chances[j] = chances[j - 1];
            ids[j] = ids[j - 1];
            j--;
         }
         chances[j] = chance;
         ids[j] = id;
      }
      int[] result = new int[ids.length * 2];
      for (int i = 0; i < ids.length; i++) {
         result[2 * i] = ids[i];
         result[2 * i + 1] = Math.max(0, chances[i] - 2 * i);
      }
      return result;
   }
}
