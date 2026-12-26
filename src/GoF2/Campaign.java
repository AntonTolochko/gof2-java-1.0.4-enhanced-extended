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

   private static final int ALIEN_REMAINS = 131;
   private static final int KHADOR_DRIVE = 85;
   private static final int VOID_ESSENCE = 175;
   private static final int ESSENCE_REQUIRED = 5;

   private Campaign() {}

   static void enter(int stage) {
      switch (stage) {
         case 1:
            start(DOCK, 78);
            return;
         case 2:
            start(FILL_CARGO, 78).setTasksTreshold_(10);
            return;
         case 3:
            start(DOCK, 78);
            return;
         case 4:
            Status.getShip().setCargo(null);
            start(FILL_CARGO, 78).setTasksTreshold_(25);
            return;
         case 5:
            start(DOCK, 78);
            return;
         case 6:
            Status.getShip().removeAllCargo();
            start(EQUIP_WEAPON_AND_ARMOR, 78);
            return;
         case 7:
            start(COMBAT, 78);
            return;
         case 8:
            allowTutorialSales(Status.getShip().getEquipment());
            allowTutorialSales(Status.getShip().getCargo());
            start(DOCK, 78);
            return;
         case 9:
            start(DOCK, 78);
            return;
         case 10:
            Ship ship = Status.getShip();
            ship.removeEquipment(ship.getFirstEquipmentOfSort(Item.SORT_DRILL));
            start(DOCK, 79);
            return;
         case 11:
            start(DOCK, 76);
            return;
         case 12:
            start(DOCK, 79);
            return;
         case 13:
            Mission jobs = start(COMPLETE_JOBS, 0);
            jobs.setTasksTreshold_(Status.getMissionCount() + 2);
            jobs.setVisible(false);
            return;
         case 14:
            start(COMBAT, 79);
            return;
         case 15:
            start(DOCK, 98);
            return;
         case 16:
            start(COMBAT, 98);
            return;
         case 17:
            start(DOCK, 98);
            return;
         case 18:
            Status.getShip().setRace(0);
            start(WAIT_IN_ORBIT, 56);
            return;
         case 19:
            start(WAIT_IN_ORBIT, 55);
            return;
         case 20:
            start(EQUIP_SUBTYPE, 55).setTasksTreshold_(6);
            return;
         case 21:
            start(COMBAT, 55);
            return;
         case 22:
            start(DOCK, 55);
            return;
         case 23:
            Status.setSystemVisibility(6, true);
            Status.startStoryMission(new Mission(DOCK, 20000, 10));
            return;
         case 24:
            Status.wormholeStation = 48;
            Status.wormholeSystem = 9;
            start(COMBAT, 48);
            return;
         case 25:
            protectAlienRemains(Status.getShip().getCargo());
            start(WAIT_IN_ORBIT, -1);
            return;
         case 26:
            Status.wormholeStation = -1;
            Status.wormholeSystem = -1;
            start(COMBAT, 48);
            return;
         case 27:
            start(DOCK, 10);
            return;
         case 28:
            Status.wormholeStation = 91;
            Status.wormholeSystem = 18;
            start(COMBAT, 91);
            return;
         case 29:
            start(COMBAT, -1);
            return;
         case 30:
            start(WAIT_IN_ORBIT, 91);
            return;
         case 31:
            Status.startStoryMission(new Mission(DOCK, 30000, 98));
            return;
         case 32:
            start(DOCK, 10);
            return;
         case 33:
            start(DELIVER_GOODS, 10).setCommodity(VOID_ESSENCE, ESSENCE_REQUIRED);
            return;
         case 34:
            unlockKhadorDrive();
            start(DOCK, 30);
            return;
         case 35:
            start(DOCK, 29);
            return;
         case 36:
            start(KILL_CONTEST, 27);
            return;
         case 37:
            start(DOCK_OR_LEAVE, 27).setVisible(false);
            return;
         case 38:
            start(COMBAT, 22);
            return;
         case 39:
            start(DOCK, 30);
            return;
         case 40:
            start(FIND_WORMHOLE, -1);
            return;
         case 41:
            start(COMBAT, -1);
            return;
         case 42:
            Status.wormholeStation = -10;
            Status.wormholeSystem = -10;
            start(DOCK_OR_LEAVE, -1);
            return;
         case 43:
         case 44:
            start(DOCK, 98);
            return;
         case 45:
            Status.wormholeStation = -10;
            Status.wormholeSystem = -10;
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
         if (cargo[slot].getIndex() == ALIEN_REMAINS) {
            cargo[slot].setUnsaleable(true);
            return;
         }
      }
   }

   private static void unlockKhadorDrive() {
      Status.getShip().removeCargo(VOID_ESSENCE, ESSENCE_REQUIRED);
      BluePrint[] plans = Status.getBluePrints();
      for (int i = 0; i < plans.length; i++) {
         BluePrint plan = plans[i];
         if (plan.getIndex() == KHADOR_DRIVE) {
            plan.unlock();
            plan.startProduction(Globals.getItems()[VOID_ESSENCE].makeItem(), ESSENCE_REQUIRED, -1);
            plan.investedCredits = 0;
         }
      }
   }
}
