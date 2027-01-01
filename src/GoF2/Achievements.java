package GoF2;

import AE.GlobalStatus;

public final class Achievements {
   private static final boolean[] earned = new boolean[MedalIds.keys.length];
   private static final boolean[] pending = new boolean[MedalIds.keys.length];

   private Achievements() {}

   public static boolean[] getMedals() {
      return earned;
   }

   public static boolean wingmenPayPlayer() {
      return earned[MedalIds.VOID_TERROR];
   }

   public static boolean gotAllMedals() {
      for (int id = 0; id < earned.length; id++) {
         if (!earned[id]) return false;
      }
      return true;
   }

   static void init() {
      for (int id = 0; id < earned.length; id++) {
         earned[id] = id == MedalIds.VETERAN;
         pending[id] = false;
      }
   }

   // Counts and Info use the same test for each member of a collection.
   private static int total(int id) {
      switch (id) {
         case MedalIds.GEOLOGIST: return Status.minedCoreTypes.length;
         case MedalIds.EXPLORER: return Galaxy.getVisitedStations().length;
         case MedalIds.ENGINEER: return Status.blueprints.length;
         default: return 1;
      }
   }

   private static boolean completed(int id, int slot) {
      switch (id) {
         case MedalIds.VETERAN: return true;
         case MedalIds.GEOLOGIST: return Status.minedCoreTypes[slot];
         case MedalIds.EXPLORER: return Galaxy.getVisitedStations()[slot];
         case MedalIds.ENGINEER: return Status.blueprints[slot].timesProduced > 0;
         case MedalIds.VOID_TERROR: return Status.gameWon();
         default: return false;
      }
   }

   private static boolean complete(int id) {
      int count = total(id);
      for (int slot = 0; slot < count; slot++) {
         if (!completed(id, slot)) return false;
      }
      return count > 0;
   }

   // Reconcile after restoring the full world, plans and story. A changed
   // catalog can add requirements even to a previously earned medal.
   static void restore(boolean[] saved) {
      for (int id = 0; id < earned.length; id++) {
         earned[id] = complete(id);
         pending[id] = earned[id] && !saved[id] && id != MedalIds.VETERAN;
      }
   }

   static void check(int id) {
      if (!earned[id] && complete(id)) {
         earned[id] = true;
         pending[id] = true;
      }
   }

   // Award immediately, then notify once when the station menu is available.
   public static int takeNewMedal() {
      for (int id = 0; id < pending.length; id++) {
         if (pending[id]) {
            pending[id] = false;
            return id;
         }
      }
      return -1;
   }

   public static String details(int id) {
      String description = MedalIds.descriptions[id];
      if (id == MedalIds.VETERAN || id == MedalIds.VOID_TERROR) return description;

      int count = total(id);
      int done = 0;
      StringBuffer missing = new StringBuffer();
      for (int slot = 0; slot < count; slot++) {
         if (completed(id, slot)) {
            done++;
         } else if (id == MedalIds.GEOLOGIST) {
            missing.append("\n- ").append(GlobalStatus.gameText.itemName(ModConfig.CORE_IDS[slot]));
         } else if (id == MedalIds.ENGINEER) {
            BluePrint plan = Status.blueprints[slot];
            missing.append("\n- ").append(plan.unlocked ? GlobalStatus.gameText.itemName(plan.getIndex()) : "???");
         }
      }

      StringBuffer text = new StringBuffer(description);
      text.append("\n\nProgress: ").append(done).append('/').append(count);
      if (missing.length() > 0) text.append("\n\n").append(GlobalStatus.gameText.getText(134)).append(missing.toString());
      return text.toString();
   }
}
