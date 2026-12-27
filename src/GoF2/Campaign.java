package GoF2;

/** Enter a story stage. Stage numbers also identify save progress, scenes and dialogue. */
final class Campaign {
   // Mission types are stored separately from stage numbers in RMS.
   private static final int COMBAT = 4;
   private static final int DELIVER_GOODS = 8;
   private static final int DOCK = 11;
   private static final int KILL_CONTEST = 12;
   private static final int COMPLETE_JOBS = 13;
   private static final int FILL_CARGO = 18;
   private static final int WAIT_IN_ORBIT = 20;
   private static final int EQUIP_WEAPON_AND_ARMOR = 22;
   private static final int EQUIP_SUBTYPE = 23;
   private static final int DOCK_OR_LEAVE = 24;
   private static final int FIND_WORMHOLE = 25;

   // The hidden freelance counter retains the original target field.
   private static final int JOBS_PLACEHOLDER = 0;
   private static final int NO_TARGET = -1;
   private static final int ESSENCE_REQUIRED = 5;

   private Campaign() {}

   static void enter(int stage) {
      switch (stage) {
         case StoryStage.DOCK_VAR_HASTRA:
            start(DOCK, StationIds.VAR_HASTRA);
            return;
         case StoryStage.MINE_FIRST_LOAD:
            start(FILL_CARGO, StationIds.VAR_HASTRA).setTasksTreshold_(10);
            return;
         case StoryStage.DELIVER_FIRST_LOAD:
            start(DOCK, StationIds.VAR_HASTRA);
            return;
         case StoryStage.FILL_CARGO_HOLD:
            Status.getShip().setCargo(null);
            start(FILL_CARGO, StationIds.VAR_HASTRA).setTasksTreshold_(25);
            return;
         case StoryStage.RETURN_TO_VAR_HASTRA:
            start(DOCK, StationIds.VAR_HASTRA);
            return;
         case StoryStage.EQUIP_SHIP:
            Status.getShip().removeAllCargo();
            start(EQUIP_WEAPON_AND_ARMOR, StationIds.VAR_HASTRA);
            return;
         case StoryStage.DEFEND_VAR_HASTRA:
            start(COMBAT, StationIds.VAR_HASTRA);
            return;
         case StoryStage.DOCK_AFTER_DEFENSE:
            allowTutorialSales(Status.getShip().getEquipment());
            allowTutorialSales(Status.getShip().getCargo());
            start(DOCK, StationIds.VAR_HASTRA);
            return;
         case StoryStage.FINISH_TUTORIAL:
            start(DOCK, StationIds.VAR_HASTRA);
            return;
         case StoryStage.TRAVEL_TO_KERNSTAL:
            Ship ship = Status.getShip();
            ship.removeEquipment(ship.getFirstEquipmentOfSort(ItemType.MINING_DRILL));
            start(DOCK, StationIds.KERNSTAL);
            return;
         case StoryStage.VISIT_YRDAL_GEDAL:
            start(DOCK, StationIds.YRDAL_GEDAL);
            return;
         case StoryStage.RETURN_TO_KERNSTAL:
            start(DOCK, StationIds.KERNSTAL);
            return;
         case StoryStage.TAKE_FREELANCE_JOBS:
            Mission jobs = start(COMPLETE_JOBS, JOBS_PLACEHOLDER);
            jobs.setTasksTreshold_(Status.getMissionCount() + 2);
            jobs.setVisible(false);
            return;
         case StoryStage.MEET_TERRAN_CONVOY:
            start(COMBAT, StationIds.KERNSTAL);
            return;
         case StoryStage.TRAVEL_TO_ALIOTH:
            start(DOCK, StationIds.ALIOTH);
            return;
         case StoryStage.DEFEND_ALIOTH:
            start(COMBAT, StationIds.ALIOTH);
            return;
         case StoryStage.DOCK_AT_ALIOTH:
            start(DOCK, StationIds.ALIOTH);
            return;
         case StoryStage.REACH_SUTTNAR:
            Status.getShip().setRace(0);
            start(WAIT_IN_ORBIT, StationIds.SUTTNAR);
            return;
         case StoryStage.REACH_KAPPA:
            start(WAIT_IN_ORBIT, StationIds.KAPPA);
            return;
         case StoryStage.EQUIP_EMP_BOMB:
            start(EQUIP_SUBTYPE, StationIds.KAPPA).setTasksTreshold_(ItemType.EMP_BOMB);
            return;
         case StoryStage.RESCUE_BOYLE:
            start(COMBAT, StationIds.KAPPA);
            return;
         case StoryStage.DOCK_AT_KAPPA:
            start(DOCK, StationIds.KAPPA);
            return;
         case StoryStage.TRAVEL_TO_THYNOME:
            Status.setSystemVisibility(SystemIds.WOLF_REISER, true);
            Status.startStoryMission(new Mission(DOCK, 20000, StationIds.THYNOME));
            return;
         case StoryStage.SALVAGE_AT_SAHI:
            Status.wormholeStation = StationIds.SAHI;
            Status.wormholeSystem = SystemIds.WEYMIRE;
            start(COMBAT, StationIds.SAHI);
            return;
         case StoryStage.WAIT_IN_VOID:
            protectAlienRemains(Status.getShip().getCargo());
            start(WAIT_IN_ORBIT, NO_TARGET);
            return;
         case StoryStage.RETURN_TO_SAHI:
            Status.wormholeStation = Status.NO_WORMHOLE;
            Status.wormholeSystem = Status.NO_WORMHOLE;
            start(COMBAT, StationIds.SAHI);
            return;
         case StoryStage.DELIVER_REMAINS:
            start(DOCK, StationIds.THYNOME);
            return;
         case StoryStage.ENTER_DIMA_WORMHOLE:
            Status.wormholeStation = StationIds.DIMA;
            Status.wormholeSystem = SystemIds.PESCAL_INARTU;
            start(COMBAT, StationIds.DIMA);
            return;
         case StoryStage.SURVIVE_VOID_SCAN:
            start(COMBAT, NO_TARGET);
            return;
         case StoryStage.RETURN_TO_DIMA:
            start(WAIT_IN_ORBIT, StationIds.DIMA);
            return;
         case StoryStage.REPORT_TO_ALIOTH:
            Status.startStoryMission(new Mission(DOCK, 30000, StationIds.ALIOTH));
            return;
         case StoryStage.RETURN_TO_THYNOME:
            start(DOCK, StationIds.THYNOME);
            return;
         case StoryStage.COLLECT_VOID_ESSENCE:
            start(DELIVER_GOODS, StationIds.THYNOME).setCommodity(ItemIds.VOID_ESSENCE, ESSENCE_REQUIRED);
            return;
         case StoryStage.MEET_BRENT_AT_NEHMA:
            unlockKhadorDrive();
            start(DOCK, StationIds.NEHMA);
            return;
         case StoryStage.TRAVEL_TO_GAKKRR:
            start(DOCK, StationIds.GAKKRR);
            return;
         case StoryStage.BAKKA_KILL_CONTEST:
            start(KILL_CONTEST, StationIds.BAKKA);
            return;
         case StoryStage.LEAVE_BAKKA:
            start(DOCK_OR_LEAVE, StationIds.BAKKA).setVisible(false);
            return;
         case StoryStage.INTERCEPT_CONVOY:
            start(COMBAT, StationIds.DEKATO);
            return;
         case StoryStage.RETURN_TO_NEHMA:
            start(DOCK, StationIds.NEHMA);
            return;
         case StoryStage.FIND_WORMHOLE:
            start(FIND_WORMHOLE, NO_TARGET);
            return;
         case StoryStage.ATTACK_MOTHERSHIP:
            start(COMBAT, NO_TARGET);
            return;
         case StoryStage.ESCAPE_VOID:
            Status.wormholeStation = Status.WORMHOLES_DISABLED;
            Status.wormholeSystem = Status.WORMHOLES_DISABLED;
            start(DOCK_OR_LEAVE, NO_TARGET);
            return;
         case StoryStage.RETURN_TO_ALIOTH:
         case StoryStage.EPILOGUE:
            start(DOCK, StationIds.ALIOTH);
            return;
         case StoryStage.COMPLETE:
            Status.wormholeStation = Status.WORMHOLES_DISABLED;
            Status.wormholeSystem = Status.WORMHOLES_DISABLED;
            Status.startStoryMission(Mission.emptyMission_);
            Status.getCampaignMission().setVisible(false);
            Status.changeCredits(40000);
      }
   }

   private static Mission start(int type, int stationId) {
      Mission mission = new Mission(type, 0, stationId);
      Status.startStoryMission(mission);
      return mission;
   }

   private static void allowTutorialSales(Item[] items) {
      if (items == null) return;
      for (int slot = 0; slot < items.length; slot++) {
         if (items[slot] != null) {
            items[slot].setUnsaleable(false);
            // V3 looks up the tutorial price by slot index.
            items[slot].setPrice(Globals.getItems()[slot].getSinglePrice());
         }
      }
   }

   private static void protectAlienRemains(Item[] cargo) {
      if (cargo == null) return;
      for (int slot = 0; slot < cargo.length; slot++) {
         if (cargo[slot].getIndex() == ItemIds.ALIEN_REMAINS) {
            cargo[slot].setUnsaleable(true);
            return;
         }
      }
   }

   private static void unlockKhadorDrive() {
      Status.getShip().removeCargo(ItemIds.VOID_ESSENCE, ESSENCE_REQUIRED);
      BluePrint[] plans = Status.getBluePrints();
      for (int i = 0; i < plans.length; i++) {
         BluePrint plan = plans[i];
         if (plan.getIndex() == ItemIds.KHADOR_DRIVE) {
            plan.unlock();
            plan.startProduction(Globals.getItems()[ItemIds.VOID_ESSENCE].makeItem(), ESSENCE_REQUIRED, -1);
            plan.investedCredits = 0;
         }
      }
   }
}
