package GoF2;

/** Mission parameters come from StoryData. Only V3-specific scene setup lives here. */
final class Campaign {
   private static final int DELIVER_GOODS = 8;
   private static final int COMPLETE_JOBS = 13;
   static final int EQUIP_ITEM = 15;

   private Campaign() {}

   static void finish(int stage, Mission mission) {
      if (mission.getType() == DELIVER_GOODS) {
         Status.getShip().removeCargo(mission.getCommodityIndex(), mission.getCommodityAmount_());
         if (stage == StoryStage.COLLECT_VOID_ESSENCE) {
            unlockKhadorDrive(mission.getCommodityIndex(), mission.getCommodityAmount_());
         }
      }
   }

   static void enter(int stage) {
      int credits = 0;
      switch (stage) {
         case StoryStage.FILL_CARGO_HOLD:
            Status.getShip().setCargo(null);
            break;
         case StoryStage.EQUIP_SHIP:
            Status.getShip().removeAllCargo();
            break;
         case StoryStage.DOCK_AFTER_DEFENSE:
            allowTutorialSales(Status.getShip().getEquipment());
            allowTutorialSales(Status.getShip().getCargo());
            break;
         case StoryStage.TRAVEL_TO_KERNSTAL:
            Ship ship = Status.getShip();
            ship.removeEquipment(ship.getFirstEquipmentOfSort(ItemType.MINING_DRILL));
            break;
         case StoryStage.REACH_SUTTNAR:
            Status.getShip().setRace(0);
            break;
         case StoryStage.TRAVEL_TO_THYNOME:
            Status.setSystemVisibility(SystemIds.WOLF_REISER, true);
            credits = 20000;
            break;
         case StoryStage.SALVAGE_AT_SAHI:
            Status.wormholeStation = StationIds.SAHI;
            Status.wormholeSystem = SystemIds.WEYMIRE;
            break;
         case StoryStage.WAIT_IN_VOID:
            protectAlienRemains(Status.getShip().getCargo());
            break;
         case StoryStage.RETURN_TO_SAHI:
            Status.wormholeStation = Status.NO_WORMHOLE;
            Status.wormholeSystem = Status.NO_WORMHOLE;
            break;
         case StoryStage.ENTER_DIMA_WORMHOLE:
            Status.wormholeStation = StationIds.DIMA;
            Status.wormholeSystem = SystemIds.PESCAL_INARTU;
            break;
         case StoryStage.REPORT_TO_ALIOTH:
            credits = 30000;
            break;
         case StoryStage.ESCAPE_VOID:
         case StoryStage.COMPLETE:
            Status.wormholeStation = Status.WORMHOLES_DISABLED;
            Status.wormholeSystem = Status.WORMHOLES_DISABLED;
            break;
      }
      if (stage == StoryStage.COMPLETE) {
         Status.startStoryMission(Mission.emptyMission_);
         Status.getCampaignMission().setVisible(false);
         Status.changeCredits(40000);
         return;
      }

      int type = StoryData.TYPE[stage];
      Mission mission = new Mission(type, credits, StoryData.TARGET[stage]);
      int goal = StoryData.GOAL[stage];
      // Item objectives use the keyed item field even when nothing is consumed.
      if (type == DELIVER_GOODS || type == EQUIP_ITEM) {
         mission.setCommodity(StoryData.ITEM[stage], goal);
      } else {
         mission.setTasksTreshold_(type == COMPLETE_JOBS ? Status.getMissionCount() + goal : goal);
      }
      mission.setVisible(StoryData.VISIBLE[stage]);
      Status.startStoryMission(mission);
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

   private static void unlockKhadorDrive(int item, int amount) {
      BluePrint[] plans = Status.getBluePrints();
      for (int i = 0; i < plans.length; i++) {
         BluePrint plan = plans[i];
         if (plan.getIndex() == ItemIds.KHADOR_DRIVE) {
            plan.unlock();
            plan.startProduction(Globals.getItems()[item].makeItem(), amount, -1);
            plan.investedCredits = 0;
         }
      }
   }
}
