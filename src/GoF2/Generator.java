package GoF2;

import AE.GlobalStatus;
import AE.Math.AEMath;
import AE.PaintCanvas.ImageFactory;
import java.util.Random;
import java.util.Vector;

public final class Generator {
   // The introductory Mido jobs have their own target list, including Yrdal Gedal.
   private static final int[] MIDO_JOB_STATIONS = {
      StationIds.DEUTER_IV, StationIds.YRDAL_GEDAL, StationIds.HEINSTEN, StationIds.VAR_HASTRA
   };
   private final int[] GENERATOR_CAMPAIGN_STATIONS = new int[]{
      StationIds.THYNOME, StationIds.DEKATO, StationIds.BAKKA, StationIds.GAKKRR,
      StationIds.NEHMA, StationIds.SAHI, StationIds.KAPPA, StationIds.SUTTNAR,
      StationIds.YRDAL_GEDAL, StationIds.KERNSTAL, StationIds.DIMA, StationIds.ALIOTH
   };
   private final int[] GENERATOR_TYPE_PROBS = new int[]{5, 20, 2, 5, 100};

   static Item[] createShopItems(Station station, int campaignStage) {
      Item[] catalog = Globals.getItems();
      if (station.getId() == StationIds.VAR_HASTRA && campaignStage < StoryStage.DEFEND_VAR_HASTRA) {
         return new Item[]{
            catalog[ItemIds.NIRAI_IMPULSE_EX_1].getCopyInAmmount(1, 0), catalog[ItemIds.MICRO_GUN_MK_I].getCopyInAmmount(1, 0), catalog[ItemIds.E2_EXOCLAD].getCopyInAmmount(1, 0)
         };
      }

      Vector stock = new Vector();
      SolarSystem[] systems = Galaxy.getSystems();
      SolarSystem here = systems[station.getSystemIndex()];
      int tech = station.getTecLevel();
      int minimum = tech < 4 ? 1 : tech / 2;
      if (campaignStage > StoryStage.DEFEND_ALIOTH && campaignStage < StoryStage.WAIT_IN_VOID && GlobalStatus.random.nextInt(100) < 40) {
         stock.addElement(catalog[ItemIds.AB_1_RETRACTOR].makeItem());
      }

      GlobalStatus.random.setSeed(System.currentTimeMillis());
      for (int id = 0; id < catalog.length; id++) {
         Item item = catalog[id];
         if (station.getId() != item.getAttribute(Item.ATTR_STOCK_STATION)) {
            boolean drink = Item.isDrink(id);
            if (item.getBluePrintComponentsIds() != null || id == ItemIds.VOID_ESSENCE || id == ItemIds.VOID_CRYSTALS
               || item.getTecLevel() > tech || item.getOccurance() == 0 || item.getSinglePrice() == 0
               || (item.getAttribute(Item.ATTR_RACE_RESTRICTED) == 1 && here.getRace() != 1)
               || (drink ? id != ModConfig.SYSTEM_DRINK[station.getSystemIndex()] : item.getTecLevel() < minimum)
               || GlobalStatus.random.nextInt(100) >= item.getOccurance()) {
               continue;
            }
         }

         SolarSystem origin = systems[item.getLowestPriceSystemId()];
         int proximity = Galaxy.invDistancePercent(here.getPosX(), here.getPosY(), origin.getPosX(), origin.getPosY());
         int quantity = 5 + GlobalStatus.random.nextInt(15);
         if (item.getType() != ItemGroup.CARGO && item.getType() != ItemGroup.SECONDARY) {
            quantity = AEMath.max(1, quantity / 5);
         } else if (item.getType() == ItemGroup.CARGO && proximity > 50) {
            quantity *= AEMath.max(1, (int)((proximity - 50) / 50.0F * 20.0F));
         }
         stock.addElement(item.makeItem(quantity));
      }
      Item[] inventory = new Item[stock.size()];
      stock.copyInto(inventory);
      return inventory;
   }

   private static Ship[] originalShipStock(Station var0) {
      if (var0.getSystemIndex() == SystemIds.MIDO && Status.getStoryProgress() < StoryStage.DEFEND_ALIOTH) {
         return null;
      } else {
         Ship[] var1 = null;
         int var2 = Status.getSystem().getRace();
         boolean var7 = var0.getId() == StationIds.THYNOME && Achievements.gotAllMedals();
         int var8;
         if ((var8 = var2 != 1 && !var7 ? GlobalStatus.random.nextInt(6) : 1) == 0) {
            return null;
         } else {
            var1 = new Ship[var8];

            for (int var3 = 0; var3 < var1.length; var3++) {
               int var4 = 0;
               boolean var5 = false;

               while (!var5) {
                  var4 = var7 ? ShipIds.VOIDX : Globals.randomFighter(var2, ModConfig.RANDOM_SHOP);
                  var5 = true;

                  for (int var6 = 0; var6 < var1.length; var6++) {
                     if (var1[var6] != null && var1[var6].getIndex() == var4) {
                        var5 = false;
                        break;
                     }
                  }
               }

               var1[var3] = Globals.getShips()[var4].cloneBase();
               var1[var3].setRace(Status.getSystem().getRace());
               var1[var3].adjustPrice();
            }

            return var1;
         }
      }
   }

   public final int[] getLootList() {
      Item[] var1 = Globals.getItems();
      int var2;
      if ((var2 = GlobalStatus.random.nextInt(3)) == 0) {
         return null;
      } else {
         int[] var9 = new int[var2 << 1];
         Item[] var3 = Globals.getItems();
         int var4 = 0;

         for (int var5 = 0; var5 < var9.length; var5 += 2) {
            boolean var6 = false;
            int var7 = 0;

            for (int var8 = 0; var8 < 100 && !var6; var8++) {
               var7 = GlobalStatus.random.nextInt(var1.length);
               var4 = var3[var7].getType();
               if (var3[var7].getBluePrintComponentsIds() == null
                  && GlobalStatus.random.nextInt(100) < this.GENERATOR_TYPE_PROBS[var4]
                  && GlobalStatus.random.nextInt(100) < var1[var7].getOccurance()
                  && var3[var7].getSinglePrice() > 0
                  && var7 != ItemIds.VOID_ESSENCE
                  && var7 != ItemIds.VOID_CRYSTALS
                  && (var4 == ItemGroup.CARGO || var3[var7].getTecLevel() <= 7)) {
                  var6 = true;
               }
            }

            if (!var6) {
               var7 = HangarTransactions.randomOreId();
               var4 = ItemGroup.CARGO;
            }

            var9[var5] = var7;
            if (var4 == ItemGroup.CARGO) {
               var9[var5 + 1] = 1 + GlobalStatus.random.nextInt(9);
            } else {
               var9[var5 + 1] = 1;
            }
         }

         return var9;
      }
   }

   private int generateStationIndex(SolarSystem[] systems, int origin, int excluded) {
      SolarSystem here = Status.getSystem();
      boolean mido = here.getId() == SystemIds.MIDO;
      boolean[] reachable = SystemPathFinder.reachableSystems(systems, here.getId());
      boolean[] eligible = new boolean[ModConfig.STATION_COUNT];
      for (int i = 0; i < systems.length; i++) {
         if (!Status.getVisibleSystems()[i]) continue;
         if (i != here.getId() && (mido || !reachable[i])) continue;
         int[] stations = systems[i].getStations();
         for (int j = 0; j < stations.length; j++) eligible[stations[j]] = true;
      }
      for (int i = 0; i < GENERATOR_CAMPAIGN_STATIONS.length; i++) {
         eligible[GENERATOR_CAMPAIGN_STATIONS[i]] = false;
      }
      if (excluded >= 0) eligible[excluded] = false;
      int first = 0;
      while (first < eligible.length && !eligible[first]) first++;
      if (first == eligible.length) return -1;

      // Preserve the original weighted draws and rejection order, including
      // the extra draw in Mido. Never retry an empty set of destinations.
      int[] local = here.getStations();
      int target;
      do {
         if (GlobalStatus.random.nextInt(100) < 20) {
            target = origin;
         } else if (GlobalStatus.random.nextInt(100) < 40) {
            target = local[GlobalStatus.random.nextInt(local.length)];
         } else {
            target = GlobalStatus.random.nextInt(ModConfig.STATION_COUNT);
         }
         if (mido) target = local[GlobalStatus.random.nextInt(local.length)];
      } while (!eligible[target]);
      return target;
   }

   public final Agent[] createAgents(Station var1) {
      Agent[] var2 = Status.getSpecialAgents();
      int var3 = 0;
      boolean var4 = Status.getStoryProgress() > StoryStage.DEFEND_ALIOTH;

      for (int var5 = 0; var5 < var2.length; var5++) {
         if (var2[var5].getStationId() == var1.getId() && var4) {
            var3++;
         }
      }

      Agent[] var11 = new Agent[AEMath.min(5, var3 + 3 + GlobalStatus.random.nextInt(2))];
      int var14 = 0;

      for (int var6 = 0; var6 < var2.length; var6++) {
         if (var2[var6].getStationId() == var1.getId() && var4) {
            var11[var14++] = var2[var6];
         }
      }

      boolean hasWingmanOffer = false;

      for (int var9 = var14; var9 < var11.length; var9++) {
         int var15 = 0;
         int var16 = Status.getSystem().getRace();
         if (GlobalStatus.random.nextInt(100) < 20) {
            var16 = GlobalStatus.random.nextInt(8);
         }

         boolean validOffer = false;
         int var8 = -1;

         while (!validOffer) {
            var8 = GlobalStatus.random.nextInt(7);
            if ((var16 != 1 || var8 != 6) && var8 != 4 && var8 != 3) {
               validOffer = true;
            }
         }

         if (GlobalStatus.random.nextInt(100) < 33 || (var8 == 5 || var8 == 6) && Status.getStoryProgress() < StoryStage.DEFEND_ALIOTH) {
            var8 = 0;
         }

         boolean male = var8 != 6 && var16 == 0 ? GlobalStatus.random.nextInt(100) < 60 : true;
         Agent var12;
         (var12 = new Agent(-1, Globals.getRandomName(var16, male), var1.getId(), Status.getSystem().getId(), var16, male, -1, -1, -1)).setOffer(var8);
         var12.setImageParts(ImageFactory.createChar(male, var16));
         if (var12.getType() == 6) {
            String[] var26 = new String[var15 = GlobalStatus.random.nextInt(3)];

            for (int var30 = 0; var30 < var15; var30++) {
               var26[var30] = Globals.getRandomName(var12.getRace(), true);
            }

            var12.wingman1Name = null;
            var12.wingman2Name = null;
            var12.wingmanFriendsCount = 0;
            if (var26.length > 0 && var26[0] != null) {
               var12.wingman1Name = var26[0];
               var12.wingmanFriendsCount++;
            }

            if (var26.length > 1 && var26[1] != null) {
               var12.wingman2Name = var26[1];
               var12.wingmanFriendsCount++;
            }

            var12.setCosts((var15 + 1) * (700 + GlobalStatus.random.nextInt(1300)));
         } else if (var12.getType() == 2) {
            Item[] var17 = Globals.getItems();
            int itemId = 0;

            do {
               while ((itemId = GlobalStatus.random.nextInt(var17.length)) == ItemIds.VOID_ESSENCE) {
               }
            } while (itemId == ItemIds.VOID_CRYSTALS || itemId == ItemIds.ALIEN_REMAINS || var17[itemId].getBluePrintComponentsIds() != null || var17[itemId].getSinglePrice() == 0);

            Item var28 = var17[itemId];
            int var18 = 5 + GlobalStatus.random.nextInt(15);
            if (var28.getType() == ItemGroup.EQUIPMENT || var28.getType() == ItemGroup.PRIMARY || var28.getType() == ItemGroup.TURRET) {
               var18 = 1;
            }

            var8 = var18 * (int)((40 + GlobalStatus.random.nextInt(120)) / 100.0F * Globals.getItems()[itemId].getSinglePrice());
            var12.setSellItemData(itemId, var18, var8);
         }

         var11[var9] = var12;
         if (var11[var9].getType() == 6) {
            if (hasWingmanOffer) {
               var11[var9].setOffer(1);
            }

            hasWingmanOffer = true;
         } else if (var11[var9].getType() == 0 || var11[var9].getType() == 5) {
            var11[var9].setMission(this.createFreelanceMission(var11[var9]));
         }
      }

      Standing var10 = Status.getStanding();
      int[] var13 = new int[]{2, 3, 0, 1};

      for (int var20 = 0; var20 < var13.length; var20++) {
         int var21 = var13[var20];
         if (var10.isEnemy(var21)) {
            for (int var27 = 0; var27 < var11.length; var27++) {
               if (var11[var27].isGenericAgent_() && var11[var27].getType() != 7) {
                  var11[var27] = null;
                  var11[var27] = new Agent(-1, Globals.getRandomName(var21, true), var1.getId(), Status.getSystem().getId(), var21, true, -1, -1, -1);
                  var11[var27].setOffer(7);
                  var11[var27].setImageParts(ImageFactory.createChar(true, var21));
                  break;
               }
            }
         }
      }

      return var11;
   }

   private static boolean deliveryCandidate(Item item) {
      // Particle Shield was already selectable in Enhanced. Preserve that exception.
      return item.getType() == ItemGroup.CARGO || item.getIndex() == ItemIds.PARTICLE_SHIELD;
   }

   private static Item chooseDeliveryItem(Item[] items, Random random) {
      // Keep the original RNG order: sample first, then reject restricted goods.
      int count = 0;
      for (int i = 0; i < items.length; i++) {
         if (deliveryCandidate(items[i])) count++;
      }

      while (true) {
         int pick = random.nextInt(count);
         for (int i = 0; i < items.length; i++) {
            Item item = items[i];
            if (deliveryCandidate(item) && pick-- == 0) {
               int id = item.getIndex();
               if (item.getSinglePrice() != 0 && id != ItemIds.VOID_ESSENCE && id != ItemIds.VOID_CRYSTALS && id != ItemIds.ALIEN_REMAINS) return item;
               break;
            }
         }
      }
   }

   public final Mission createFreelanceMission(Agent var1) {
      if (var1.getType() == 5) return createBuyerRequest(var1);
      SolarSystem[] var2 = Galaxy.getSystems();
      int var3 = this.generateStationIndex(var2, var1.getStationId(), -1);
      if (Status.getSystem().getId() == SystemIds.MIDO) {
         var3 = MIDO_JOB_STATIONS[GlobalStatus.random.nextInt(MIDO_JOB_STATIONS.length)];
      }

      boolean validType = false;
      int var5 = 0;

      while (!validType) {
         if ((var5 = GlobalStatus.random.nextInt(13)) != 8) {
            validType = true;
         }
      }

      if (Status.getStoryProgress() < StoryStage.DEFEND_ALIOTH) {
         switch (GlobalStatus.random.nextInt(5)) {
            case 0:
               var5 = 11;
               break;
            case 1:
               var5 = 0;
               break;
            case 2:
               var5 = 7;
               break;
            case 3:
               var5 = 4;
               break;
            case 4:
               var5 = 12;
         }
      }

      if (var5 == 12) {
         var3 = var1.getStationId();
      }

      if ((var5 == 11 || var5 == 0) && var3 == Status.getStation().getId()) {
         var3 = this.generateStationIndex(var2, var1.getStationId(), Status.getStation().getId());
      }
      if (var3 < 0) {
         // No eligible destination, e.g. only one visible station. Offer
         // the same local assignment as an ordinary type 12 roll.
         var5 = 12;
         var3 = var1.getStationId();
      }

      return createMission(var1, var3, var5, GlobalStatus.random);
   }

   // Use the generated buyer's saved identity so old saves without a request
   // reproduce it too, without shifting the stock rolls for other stations.
   public static Mission createBuyerRequest(Agent buyer) {
      long seed = 31L * buyer.getFullName().hashCode() + buyer.getStationId();
      byte[] face = buyer.getImageParts();
      if (face != null) {
         for (int i = 0; i < face.length; i++) seed = 31L * seed + face[i];
      }
      return createMission(buyer, buyer.getStationId(), 8, new Random(seed));
   }

   private static Mission createMission(Agent var1, int var3, int var5, Random random) {
      SolarSystem[] var2 = Galaxy.getSystems();
      int var4 = var1.getRace();
      String var6 = var1.fullName;
      int var7 = 0;
      int var8 = 0;
      int var9 = 0;
      if (Status.getStoryProgress() < StoryStage.DEFEND_ALIOTH) {
         var7 = 1 + random.nextInt(2);
      } else {
         var7 = 1 + random.nextInt(9);
      }

      if (var5 == 8) {
         Item delivery = chooseDeliveryItem(Globals.getItems(), random);
         var9 = delivery.getIndex();
         var8 = 5 + random.nextInt(15);
         var7 = delivery.getTecLevel();
      } else if (var5 == 3 || var5 == 5) {
         var8 = 2 + (int)(8.0F * (var7 / 10.0F));
         var9 = var5 == 3 ? ItemIds.SECURE_CONTAINER : ItemIds.SECURE_CABIN;
      } else if (var5 == 0) {
         var8 = 5 + (int)(95.0F * (var7 / 10.0F));
         var9 = random.nextInt(7);
      } else if (var5 == 11) {
         var8 = 2 + (int)(18.0F * (var7 / 10.0F));
      } else if (var5 == 2) {
         var8 = 2 + (int)random.nextInt(4);
      }

      int var19 = AEMath.min(10, var7);
      float var20 = 1.0F + Galaxy.distance(var2[Status.getStation().getSystemIndex()], var2[Galaxy.getStation(var3).getSystemIndex()]) / 1200.0F;
      float var22;
      float var23 = (var22 = 1500 + (int)(var19 / 10.0F * 5500.0F)) * var20 + Status.getLevel() * 200;
      if (var5 == 7) {
         var23 *= 0.7F;
      } else if (var5 == 9) {
         var23 *= 1.2F;
      } else if (var5 == 8) {
         var23 = var23 / 2.0F + var8 * Globals.getItems()[var9].getMaxPrice() * 3;
      } else if (var5 == 11) {
         var23 = (var22 = var23 * 0.6F) + var8 * (var22 / 5.0F);
      } else if (var5 == 5 || var5 == 3) {
         var23 *= 2.0F;
      }

      int var13 = (int)var23 % 50;
      var22 = (var23 + var13) % 50.0F == 0.0F ? var23 + var13 : var23 - var13;
      Mission var12 = new Mission(var5, var6, var1.getImageParts(), var4, (int)var22, var3, var19);
      int var15 = (int)(var22 / 10.0F + random.nextInt((int)var22 / 10));
      if (var5 == 8) {
         var15 = (int)(var15 * 0.5F);
      } else if (var5 == 6) {
         var12.setTargetName(Globals.getRandomName(0, true));
      }

      int var14 = var15 % 50;
      var3 = (var15 + var14) % 50 == 0 ? var15 + var14 : var15 - var14;
      var12.setBonus(var3);
      var12.setCommodity(var9, var8);
      return var12;
   }

   public static Ship[] getShipBuyList(Station var0) {
      Ship[] offers = originalShipStock(var0);
      for (int id = 0; id < ModConfig.SHIP_STATION.length; id++) {
         if (ModConfig.SHIP_STATION[id] == var0.getId()) {
            offers = appendOffer(offers, id);
         }
      }
      return offers;
   }

   // Station stock can predate the final docking, a build in the hangar
   // or a catalog change. Reconcile just the reward without rerolling stock.
   public static void refreshVoidXOffer(Station station) {
      if (station.getId() != StationIds.THYNOME) return;
      Ship[] offers = station.getShopShips();
      if (Achievements.gotAllMedals()) {
         if (Status.getShip().getIndex() != ShipIds.VOIDX) {
            station.setShopShips(appendOffer(offers, ShipIds.VOIDX));
         }
      } else if (offers != null) {
         for (int i = 0; i < offers.length; i++) {
            if (offers[i].getIndex() != ShipIds.VOIDX) continue;
            Ship[] remaining = new Ship[offers.length - 1];
            System.arraycopy(offers, 0, remaining, 0, i);
            System.arraycopy(offers, i + 1, remaining, i, remaining.length - i);
            station.setShopShips(remaining.length == 0 ? null : remaining);
            return;
         }
      }
   }

   private static Ship[] appendOffer(Ship[] offers, int id) {
      int count = offers == null ? 0 : offers.length;
      for (int i = 0; i < count; i++) {
         if (offers[i].getIndex() == id) return offers;
      }
      Ship[] result = new Ship[count + 1];
      if (count > 0) System.arraycopy(offers, 0, result, 0, count);
      Ship ship = Globals.getShips()[id].cloneBase();
      ship.setRace(Status.getSystem().getRace());
      ship.adjustPrice();
      result[count] = ship;
      return result;
   }
}
