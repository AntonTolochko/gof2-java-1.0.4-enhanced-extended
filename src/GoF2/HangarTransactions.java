package GoF2;

import AE.GlobalStatus;
import AE.Math.AEMath;

/** Inventory and credit changes shared by the hangar screens. */
public final class HangarTransactions {
   static final int FIRST_CORE = ItemIds.PURE_GOLD;
   public static final int FIRST_ORE = ItemIds.GOLD;
   public static final int ORE_COUNT = ItemIds.VOID_CRYSTALS - FIRST_ORE; // Void Crystals are excluded.
   public static final int TONS_PER_BATCH = 30;

   private HangarTransactions() {
   }

   static void updatePrices(Station station, Ship ship) {
      SolarSystem[] systems = Galaxy.getSystems();
      priceItems(station, systems, ship.getCargo());
      priceItems(station, systems, ship.getEquipment());
      priceItems(station, systems, station.getShopItems());
   }

   private static void priceItems(Station station, SolarSystem[] systems, Item[] items) {
      if (items == null) {
         return;
      }
      SolarSystem here = systems[station.getSystemIndex()];
      for (int i = 0; i < items.length; i++) {
         Item item = items[i];
         if (item == null || item.getSinglePrice() <= 0) {
            continue;
         }
         SolarSystem low = systems[item.getLowestPriceSystemId()];
         SolarSystem high = systems[item.getHighestPriceSystemId()];
         int span = Galaxy.distancePercent(low.getPosX(), low.getPosY(), high.getPosX(), high.getPosY());
         int distance = Galaxy.distancePercent(low.getPosX(), low.getPosY(), here.getPosX(), here.getPosY());
         // Retain V3's floating-point operation order and per-item reseeding.
         float fraction = AEMath.min(1.0F, 100.0F / span * distance / 100.0F);
         int price = item.getMinPrice() + (int)(fraction * (item.getMaxPrice() - item.getMinPrice()));
         GlobalStatus.random.setSeed(station.getId());
         int spread = AEMath.max(1, (int)(price * 0.05F));
         item.setPrice(price - spread + GlobalStatus.random.nextInt((spread << 1) + 1));
      }
      GlobalStatus.random.setSeed(System.currentTimeMillis());
   }

   public static int refinedItemId(int oreId) {
      // The corresponding pure materials start at 165, after Void Crystals.
      return FIRST_CORE + (oreId - FIRST_ORE);
   }

   public static Item oreInCargo(int oreId) {
      Ship ship = Status.getShip();
      if (ship == null || oreId < FIRST_ORE || oreId >= FIRST_ORE + ORE_COUNT) {
         return null;
      }

      Item[] cargo = ship.getCargo();
      if (cargo != null) {
         for (int i = 0; i < cargo.length; i++) {
            if (cargo[i] != null && cargo[i].getIndex() == oreId) {
               return cargo[i];
            }
         }
      }
      return null;
   }

   public static int availableBatches(int oreId) {
      Item ore = oreInCargo(oreId);
      return ore == null ? 0 : ore.getAmount() / TONS_PER_BATCH;
   }

   public static boolean refineCargo(int oreId, int batches) {
      if (batches <= 0 || batches > availableBatches(oreId)) {
         return false;
      }

      Item product = Globals.getItems()[refinedItemId(oreId)].makeItem(batches);
      Status.getShip().removeCargo(oreId, batches * TONS_PER_BATCH);
      Status.getShip().addCargo(product);
      return true;
   }

   /** Apply a confirmed trade-in. The old equipment goes into the new hold. */
   public static void exchangeShip(Ship offer) {
      Ship oldShip = Status.getShip();
      Status.changeCredits(oldShip.getPrice() - offer.getPrice());
      Item[] equipment = oldShip.getEquipment();
      Ship newShip = Globals.getShips()[offer.getIndex()].cloneBase();
      Status.setShip(newShip);
      newShip.setRace(offer.getRace());
      newShip.adjustPrice();
      newShip.setCargo(oldShip.getCargo());
      if (equipment != null) {
         for (int i = 0; i < equipment.length; i++) {
            if (equipment[i] != null) {
               newShip.addCargo(equipment[i]);
            }
         }
      }

      Ship[] stock = Status.getStation().getShopShips();
      for (int i = 0; i < stock.length; i++) {
         if (stock[i].getIndex() == offer.getIndex()) {
            stock[i] = Globals.getShips()[oldShip.getIndex()].cloneBase();
            stock[i].setRace(oldShip.getRace());
            break;
         }
      }
   }
}
