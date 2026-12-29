package GoF2;

import AE.GlobalStatus;
import AE.Time;

public final class GameRecord {
   public boolean[] visitedStations;
   public int credits;
   public int rating;
   public long playTime;
   public int kills;
   public int missionCount;
   public int level;
   public int lastWorth;
   public int goodsProduced;
   public int pirateKills;
   public int jumpGateUses;
   public int cargoSalvaged;
   public int unused__;
   public int stationsVisited;
   public int currentCampaignMissionIndex;
   public int wormholeStation;
   public int wormholeSystem;
   public int lastVisitedNonVoidOrbit;
   public int wormHoleTick;
   public Mission freelanceMission;
   public Mission storyMission;
   public Station[] lastVisitedStations;
   public int[] achievements;
   public boolean[] minedOreTypes = new boolean[ModConfig.ORE_IDS.length];
   public boolean[] minedCoreTypes = new boolean[ModConfig.CORE_IDS.length];
   public int missionGoodsCarried;
   public int minedOre;
   public int minedCores;
   public int boughtBooze;
   public boolean[] drinkTypesPossesed = new boolean[ModConfig.DRINK_IDS.length];
   public int destroyedJunk;
   public boolean[] systemsVisited = new boolean[ModConfig.SYSTEM_COUNT];
   public int passengersCarried;
   public long invisibleTime;
   public int bombsUsed;
   public int alienJunkSalvaged;
   public int barInteractions;
   public int commandedWingmen;
   public int asteroidsDestroyed;
   public int maxFreeCargo;
   public int missionsRejected;
   public int askedToRepeate;
   public int acceptedNotAskingDifficulty;
   public int acceptedNotAskingLocation;
   public boolean shopHelpShown = false;
   public boolean shipHelpShown = false;
   public boolean actionsHelpShown = false;
   public boolean bluePrintsHelpShown = false;
   public boolean bluePrintInfoHelpShown = false;
   public boolean barHelpShown = false;
   public boolean galaxyMapHelpShown = false;
   public boolean systemMapHelpShown = false;
   public boolean unused12121_ = false;
   public boolean miningHelpShown = false;
   public boolean asteroidHelpShown = false;
   public boolean missionsHelpShown = false;
   public boolean cargoFullHelpShown = false;
   public boolean wingmenHelpShown = false;
   public boolean actionMenuHelpShown = false;
   public boolean boosterHelpShown = false;
   public boolean statusHelpShown = false;
   public boolean medalsHelpShown = false;
   public boolean fanWingmenNoticeShown = false;
   public boolean voidxNoticeShown = false;
   public boolean reputationHelpShown = false;
   public boolean buyingHelpShown = false;
   public boolean itemMountingHelpShown = false;
   public boolean itemMounting2HelpShown = false;
   public boolean interplanetHelpShown = false;
   public boolean jumpDriveHelpShown = false;
   public boolean cloakHelpShown = false;
   public long loadingsCount = 0L;
   public long timeSpentLoading = 0L;
   public Ship egoShip;
   public Station currentStation;
   public Standing standing;
   public BluePrint[] blueprints;
   public ProducedGood[] waitingGoods;
   public Agent[] specialAgents;
   public String[] wingmenNames;
   public int wingmanRace;
   public int wingmenTimeRemaining;
   public byte[] wingmanFace;
   public int passengerCount;
   public boolean[] visibleSystems;
   public int[] lowestItemPrices;
   public int[] highestItemPrices;
   public byte[] lowestItemPriceSystems;
   public byte[] highestItemPriceSystems;

   public GameRecord() {
      this.visitedStations = new boolean[ModConfig.STATION_COUNT];
   }

   // Apply a fully decoded slot only after the player confirms the load.
   // Reading a summary or validating a write must never enter this path.
   public void restore() {
      Status.startNewGame();
      Galaxy.setVisitedStations(this.visitedStations);
      Status.setCredits(this.credits);
      Status.setRating(this.rating);
      Status.setPlayingTime(this.playTime);
      Status.setKills(this.kills);
      Status.setMissionCount(this.missionCount);
      Status.setLevel(this.level);
      Status.setLastXP(this.lastWorth);
      Status.setGoodsProduced(this.goodsProduced);
      Status.setPirateKills(this.pirateKills);
      Status.setJumpgateUsed(this.jumpGateUses);
      Status.setCargoSalvaged(this.cargoSalvaged);
      Status.getUnusedVar(this.unused__);
      Status.setStationsVisited(this.stationsVisited);
      Status.wormholeStation = this.wormholeStation;
      Status.wormholeSystem = this.wormholeSystem;
      Status.lastVisitedNonVoidOrbit = this.lastVisitedNonVoidOrbit;
      Status.wormHoleTick = this.wormHoleTick;
      Status.setCurrentCampaignMission(this.currentCampaignMissionIndex);
      Status.setFreelanceMission(this.freelanceMission);
      Status.startStoryMission(this.storyMission);
      Status.setLastVisitedStations(this.lastVisitedStations);
      Status.minedOreTypes = this.minedOreTypes;
      Status.minedCoreTypes = this.minedCoreTypes;
      Status.missionGoodsCarried = this.missionGoodsCarried;
      Status.minedOre = this.minedOre;
      Status.minedCores = this.minedCores;
      Status.boughtBooze = this.boughtBooze;
      Status.drinkTypesPossesed = this.drinkTypesPossesed;
      Status.destroyedJunk = this.destroyedJunk;
      Status.systemsVisited = this.systemsVisited;
      Status.passengersCarried = this.passengersCarried;
      Status.invisibleTime = this.invisibleTime;
      Status.bombsUsed = this.bombsUsed;
      Status.alienJunkSalvaged = this.alienJunkSalvaged;
      Status.barInteractions = this.barInteractions;
      Status.commandedWingmen = this.commandedWingmen;
      Status.asteroidsDestroyed = this.asteroidsDestroyed;
      Status.maxFreeCargo = this.maxFreeCargo;
      Status.missionsRejected = this.missionsRejected;
      Status.askedToRepeate = this.askedToRepeate;
      Status.acceptedNotAskingDifficulty = this.acceptedNotAskingDifficulty;
      Status.acceptedNotAskingLocation = this.acceptedNotAskingLocation;

      Achievements.init();
      if (this.achievements != null) {
         Achievements.setMedals(this.achievements);
      }

      Status.setShip(this.egoShip);
      Status.setCurrentStation_andInitSystem_(this.currentStation);
      Status.setMission(Mission.emptyMission_);
      Status.standing = this.standing;
      Status.blueprints = this.blueprints;
      Status.waitingGoods = this.waitingGoods;
      Status.specialAgents = this.specialAgents;
      Status.wingmenNames = this.wingmenNames;
      Status.wingmanRace = this.wingmanRace;
      Status.wingmenTimeRemaining = this.wingmenTimeRemaining;
      Status.wingmanFace = this.wingmanFace;
      Status.passengerCount = this.passengerCount;
      Status.visibleSystems = this.visibleSystems;
      Status.lowestItemPrices = this.lowestItemPrices;
      Status.highestItemPrices = this.highestItemPrices;
      Status.lowestItemPriceSystems = this.lowestItemPriceSystems;
      Status.highestItemPriceSystems = this.highestItemPriceSystems;

      GlobalStatus.shopHelpShown = this.shopHelpShown;
      GlobalStatus.shipHelpShown = this.shipHelpShown;
      GlobalStatus.actionsHelpShown = this.actionsHelpShown;
      GlobalStatus.bluePrintsHelpShown = this.bluePrintsHelpShown;
      GlobalStatus.bluePrintInfoHelpShown = this.bluePrintInfoHelpShown;
      GlobalStatus.barHelpShown = this.barHelpShown;
      GlobalStatus.galaxyMapHelpShown = this.galaxyMapHelpShown;
      GlobalStatus.systemMapHelpShown = this.systemMapHelpShown;
      GlobalStatus.somehelpShown_unused_ = this.unused12121_;
      GlobalStatus.miningHelpShown = this.miningHelpShown;
      GlobalStatus.asteroidHelpShown = this.asteroidHelpShown;
      GlobalStatus.missionsHelpShown = this.missionsHelpShown;
      GlobalStatus.cargoFullHelpShown = this.cargoFullHelpShown;
      GlobalStatus.wingmenHelpShown = this.wingmenHelpShown;
      GlobalStatus.actionMenuHelpShown = this.actionMenuHelpShown;
      GlobalStatus.boosterHelpShown = this.boosterHelpShown;
      GlobalStatus.statusHelpShown = this.statusHelpShown;
      GlobalStatus.medalsHelpShown = this.medalsHelpShown;
      GlobalStatus.fanWingmenNoticeShown = this.fanWingmenNoticeShown;
      GlobalStatus.voidxNoticeShown = this.voidxNoticeShown;
      GlobalStatus.reputationHelpShown = this.reputationHelpShown;
      GlobalStatus.buyingHelpShown = this.buyingHelpShown;
      GlobalStatus.itemMountingHelpShown = this.itemMountingHelpShown;
      GlobalStatus.itemMounting2HelpShown = this.itemMounting2HelpShown;
      GlobalStatus.interplanetHelpShown = this.interplanetHelpShown;
      GlobalStatus.jumpDriveHelpShown = this.jumpDriveHelpShown;
      GlobalStatus.cloakHelpShown = this.cloakHelpShown;
      Status.loadingsCount = this.loadingsCount;
      Status.loadingTime = this.timeSpentLoading;
   }

   public final String toString() {
      return "Playing time: \t\t"
         + Time.timeToHMS(this.playTime)
         + "\n"
         + "Level: \t\t"
         + this.level
         + "\n"
         + "Credits: \t\t"
         + this.credits
         + "\n\n"
         + "Rating: \t\t"
         + this.rating
         + "\n"
         + "Kills: \t\t"
         + this.kills
         + "\n"
         + "MissionCount: \t\t"
         + this.missionCount
         + "\n"
         + "LastWorth: \t\t"
         + this.lastWorth
         + "\n"
         + "StationsVisited: \t\t"
         + this.stationsVisited
         + "\n";
   }
}
