package GoF2;

public final class SolarSystem {
   private final String name;
   private final int id;
   private final int safety;
   private final int race;
   private final int posX;
   private final int posY;
   private final int posZ;
   private final int jumpgateStationId;
   private final int starTextureId;
   private final int[] stationIDs;
   private final int[] neighbourSystems;
   private final boolean visibleByDefault;
   public final int starR;
   public final int starG;
   public final int starB;

   public SolarSystem(
      int id,
      String name,
      int safety,
      boolean visibleByDefault,
      int race,
      int posX,
      int posY,
      int posZ,
      int jumpgateStationId,
      int starTextureId,
      int[] starRGB,
      int[] stationIDs,
      int[] neighbourSystems,
      int[] unused
   ) {
      this.id = id;
      this.name = name;
      this.safety = safety;
      this.visibleByDefault = visibleByDefault;
      this.race = race;
      this.posX = posX;
      this.posY = posY;
      this.posZ = posZ;
      this.jumpgateStationId = jumpgateStationId;
      this.starTextureId = starTextureId;
      this.starR = starRGB[0];
      this.starG = starRGB[1];
      this.starB = starRGB[2];
      this.stationIDs = stationIDs;
      this.neighbourSystems = neighbourSystems;
   }

   public final int getId() {
      return this.id;
   }

   public final String getName() {
      return this.name;
   }

   public final int getSafety() {
      return this.safety;
   }

   public final int getRace() {
      return this.race;
   }

   public final int getPosX() {
      return this.posX;
   }

   public final int getPosY() {
      return this.posY;
   }

   public final int getPosZ() {
      return this.posZ;
   }

   public final int getStarTextureIndex() {
      return this.starTextureId;
   }

   public final int getJumpgateStationIndex() {
      return this.jumpgateStationId;
   }

   public final int getJumpGateEnumIndex() {
      return this.getStationEnumIndex(this.jumpgateStationId);
   }

   public final int getStationEnumIndex(int var1) {
      for (int var2 = 0; var2 < this.stationIDs.length; var2++) {
         if (this.stationIDs[var2] == var1) {
            return var2;
         }
      }

      return -1;
   }

   public final boolean currentOrbitHasJumpgate() {
      return this.jumpgateStationId == Status.getStation().getId();
   }

   public final boolean stationIsInSystem(int var1) {
      for (int var2 = 0; var2 < this.stationIDs.length; var2++) {
         if (this.stationIDs[var2] == var1) {
            return true;
         }
      }

      return false;
   }

   public final boolean isFullyDiscovered() {
      for (int var1 = 0; var1 < this.stationIDs.length; var1++) {
         if (!Galaxy.getVisitedStations()[this.stationIDs[var1]]) {
            return false;
         }
      }

      return true;
   }

   public final int[] getStations() {
      return this.stationIDs;
   }

   public final int[] getNeighbourSystems() {
      return this.neighbourSystems;
   }

   public final boolean inJumpageRange(int var1) {
      if (var1 == this.id) {
         return true;
      } else {
         if (this.neighbourSystems != null) {
            for (int var2 = 0; var2 < this.neighbourSystems.length; var2++) {
               if (this.neighbourSystems[var2] == var1) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public final boolean isVisibleByDeafult() {
      return this.visibleByDefault;
   }
}
