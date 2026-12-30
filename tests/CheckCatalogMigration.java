package GoF2;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Random;

// Compile against each fixture JAR separately so Java inlines that build's own ID constants.
public final class CheckCatalogMigration {
   private static final int SHIP = ShipIds.Z_TEST, SYSTEM = SystemIds.Z_TEST, STATION = StationIds.Z_TEST;
   private static final int ORE = ItemIds.Z_TEST_ORE, CORE = ItemIds.Z_TEST_CORE;
   private static final int DRINK = ItemIds.Z_TEST_DRINK, LASER = ItemIds.Z_TEST_LASER;
   private static final int PLAN = ModConfig.PLAN_Z_TEST_LASER;

   private static void check(boolean ok, String label) {
      if (!ok) throw new AssertionError(label);
   }

   private static int slot(int[] ids, int item) {
      for (int i = 0; i < ids.length; i++) if (ids[i] == item) return i;
      throw new AssertionError("Missing item " + item);
   }

   private static void prepare() {
      Status.setCurrentStation_andInitSystem_(Galaxy.getStation(STATION));
      Status.setShip(Globals.getShips()[SHIP].cloneBase());
      Item[] items = Globals.getItems();
      Status.getShip().setEquipment(items[LASER].makeItem(), 0);
      Status.getShip().addCargo(items[DRINK].makeItem(9));
      Mission job = new Mission(3, "Agent", new byte[5], 2, 650, STATION, 5);
      job.setCommodity(DRINK, 7);
      Status.setFreelanceMission(job);
      Mission equip = new Mission(Campaign.EQUIP_ITEM, 0, STATION);
      equip.setCommodity(LASER, 0);
      Status.startStoryMission(equip);
      Status.visibleSystems[SYSTEM] = true;
      Arrays.fill(Galaxy.getVisitedStations(), true);
      Status.wormholeSystem = SYSTEM;
      Status.wormholeStation = STATION;
      Status.minedOreTypes[slot(ModConfig.ORE_IDS, ORE)] = true;
      Arrays.fill(Status.minedCoreTypes, true);
      Status.drinkTypesPossesed[slot(ModConfig.DRINK_IDS, DRINK)] = true;
      Status.highestItemPrices[DRINK] = 270;
      Status.highestItemPriceSystems[DRINK] = SYSTEM;
      for (BluePrint plan : Status.getBluePrints()) {
         plan.unlock();
         plan.timesProduced = 1;
      }
      Status.getBluePrints()[PLAN].startProduction(items[CORE].makeItem(4), 4, STATION);
   }

   private static void verify(GameRecord r) {
      check(r.currentStation.getId() == STATION && r.currentStation.getSystemIndex() == SYSTEM, "destination");
      check(r.systemsVisited[SYSTEM] && r.visibleSystems[SYSTEM] && r.visitedStations[STATION], "exploration");
      check(r.wormholeSystem == SYSTEM && r.wormholeStation == STATION, "wormhole");
      check(r.egoShip.getIndex() == SHIP && r.egoShip.getEquipment()[0].getIndex() == LASER, "ship and laser");
      Item cargo = r.egoShip.getCargo()[0];
      check(cargo.getIndex() == DRINK && cargo.getAmount() == 9, "cargo");
      check(r.freelanceMission.getTargetStation() == STATION && r.freelanceMission.getCommodityIndex() == DRINK
            && r.freelanceMission.getCommodityAmount_() == 7, "freelance job");
      check(r.storyMission.getTargetStation() == STATION && r.storyMission.getCommodityIndex() == LASER
            && r.storyMission.getType() == Campaign.EQUIP_ITEM, "story objective");
      check(r.highestItemPrices[DRINK] == 270 && r.highestItemPriceSystems[DRINK] == SYSTEM, "price history");
      check(r.minedOreTypes[slot(ModConfig.ORE_IDS, ORE)] && r.minedCoreTypes[slot(ModConfig.CORE_IDS, CORE)]
            && r.drinkTypesPossesed[slot(ModConfig.DRINK_IDS, DRINK)], "collection");
      BluePrint plan = r.blueprints[PLAN];
      check(plan.unlocked && plan.getIndex() == LASER && plan.productionStationId == STATION &&
            plan.getRemainingAmount(CORE) == 3 && plan.getRemainingAmount(DRINK) == 2, "production");
   }

   public static void main(String[] args) throws Exception {
      Field resource = FileRead.class.getDeclaredField("varClass");
      resource.setAccessible(true);
      resource.set(null, FileRead.class);
      AE.GlobalStatus.random = new Random(1);
      Globals.OnInitialize();
      Status.startNewGame();
      check(ModConfig.ORE_CORE[ORE] == CORE && ModConfig.SYSTEM_DRINK[SYSTEM] == DRINK, "ore and drink links");
      check(ModConfig.weaponVisual(LASER) == ItemIds.NIRAI_IMPULSE_EX_1, "projectile");
      Path file = Paths.get(args[1]);
      SaveSerializer codec = new SaveSerializer();
      if ("write".equals(args[0])) {
         prepare();
         codec.decode(codec.encode()).restore(); // Award all three collections in the first catalog.
         Files.write(file, codec.encode());
      }
      GameRecord r = codec.decode(Files.readAllBytes(file));
      verify(r);
      check(r.achievements[MedalIds.EXPLORER] && r.achievements[MedalIds.GEOLOGIST] &&
            r.achievements[MedalIds.ENGINEER], "completed collections missing from original save");
      if ("read".equals(args[0])) {
         check(!r.minedOreTypes[slot(ModConfig.ORE_IDS, ORE) - 1] &&
               !r.minedCoreTypes[slot(ModConfig.CORE_IDS, CORE) - 1] &&
               !r.drinkTypesPossesed[slot(ModConfig.DRINK_IDS, DRINK) - 1] && !r.blueprints[PLAN - 1].unlocked,
               "new entries inherited progress");
         r.restore();
         GameRecord updated = codec.decode(codec.encode());
         verify(updated);
         check(!updated.achievements[MedalIds.EXPLORER] && !updated.achievements[MedalIds.GEOLOGIST] &&
               !updated.achievements[MedalIds.ENGINEER], "collection medals ignored new catalog entries");
      }
      System.out.println("PASS: " + args[0] + " G2SV, laser " + LASER + ", ship " + SHIP +
                         ", system " + SYSTEM + ", station " + STATION + ", plan " + PLAN);
   }
}
