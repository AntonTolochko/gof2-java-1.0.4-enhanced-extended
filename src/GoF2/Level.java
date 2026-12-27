package GoF2;

import AE.AEResourceManager;
import AE.AbstractGun;
import AE.AbstractMesh;
import AE.BoundingAAB;
import AE.BoundingSphere;
import AE.BoundingVolume;
import AE.GlobalStatus;
import AE.Math.AEMath;
import AE.Math.AEVector3D;
import AE.Math.Matrix;

public final class Level {
   private int currentMod;
   private BoundingVolume asteroidField;
   private final int[] barFigurePositions = new int[]{630, 0, 175, 1570, 0, 340, 1024, 0, 600, 1260, 0, 650, 880, 0, 950};
   private AEVector3D asteroidFieldCenter;
   private Waypoint asteroidsWaypoint;
   private AbstractMesh skybox;
   private Sparks gunSparks;
   private Sparks missilesSparks;
   private AbstractMesh[] egoGuns;
   private AbstractMesh[] enemyGuns;
   private StarSystem starSystem;
   private PlayerEgo ego;
   private KIPlayer[] ships;
   private KIPlayer[] asteroids;
   private KIPlayer[] stationaries;
   private Route missionRoute;
   private Route kamikazePath;
   private Route enemyRoute_;
   private RadioMessage[] radioMessages;
   private int enemiesIntact;
   private int friendsAlive;
   private int asteroidsIntact;
   private int enemiesDestroyed;
   public int capturedCargoCount;
   public int challengerScore;
   public int egoScore;
   public Objective successObjective;
   public Objective failObjective_;
   private int timeLimit;
   private int spaceCreationStep__;
   private boolean spaceCreated_;
   private int mgameIntroCamRotY;
   private boolean stolenFromFriend;
   public static float starR;
   public static float starG;
   public static float starB;
   public static int spaceR;
   public static int spaceG;
   public static int spaceB;
   public static int bgR;
   public static int bgG;
   public static int bgB;
   private float explosionR;
   private float explosionG;
   private float explosionB;
   private int flashIntensity;
   private int lastFlashDuration;
   private boolean exploding_ = false;
   private int flashType;
   private int localFightersCnt;
   private int jumperCnt;
   private int bigShipsCnt;
   private int raidersCnt;
   private int alienRespawnTick;
   private int commonRespawnTick;
   private int jumperRespawnTick;
   private Route raidRoute;
   private int raidWavesCounter;
   private boolean friendlyFireAlerted;
   private boolean localsAlarmed;
   public static boolean initStreamOutPosition = false;
   public static boolean comingFromAlienWorld = false;
   public static int lastMissionFreighterHitpoints;
   public static Station programmedStation;
   public static boolean driveJumping = false;
   private AEVector3D tempVec = new AEVector3D();

   public Level() {
      this(3);
   }

   public Level(int var1) {
      this.currentMod = var1;
      this.spaceCreationStep__ = 0;
      this.spaceCreated_ = false;
   }

   public static void setInitStreamOut() {
      initStreamOutPosition = true;
   }

   public final boolean createSpace() {
      if (this.spaceCreationStep__ == 0 || this.spaceCreated_) {
         this.missionRoute = null;
         this.enemyRoute_ = null;
         this.kamikazePath = null;
         this.failObjective_ = null;
         this.successObjective = null;
         this.gunSparks = new Sparks(AEResourceManager.getTextureResource(0), 33, 225, 63, 255, 10, 700, 100, 500);
         this.missilesSparks = new Sparks(AEResourceManager.getTextureResource(0), 33, 225, 63, 255, 10, 700, 100, 500);
         Level var1 = this;
         if (this.skybox == null) {
            this.skybox = AEResourceManager.getGeometryResource(9991);
         }

         if (this.currentMod != 23 && this.currentMod != 4) {
            boolean var2 = comingFromAlienWorld || Status.getStation().isAttackedByAliens() || Status.inAlienOrbit();
            if (Status.getCurrentCampaignMission() > StoryStage.ESCAPE_VOID) {
               var2 = false;
            }

            this.stationaries = new KIPlayer[4];
            if (Status.inEmptyOrbit()) {
               this.stationaries[0] = null;
            } else {
               this.stationaries[0] = new PlayerStation(Status.getStation());
            }

            AEVector3D var3 = new AEVector3D(this.tempVec);
            this.mgameIntroCamRotY = 0;
            GlobalStatus.random.setSeed(Status.getStation() != null ? Status.getStation().getId() << 1 : -1L);

            for (int var4 = 1; var4 < 3; var4++) {
               if (var4 != 1 || Status.getSystem() != null && Status.getSystem().currentOrbitHasJumpgate()) {
                  if (Status.getStation() != null) {
                     if (var4 == 0) {
                        var1.mgameIntroCamRotY = Status.getStation().getName().length() + Status.getStation().getTecLevel() * 3;
                        var1.mgameIntroCamRotY = var1.mgameIntroCamRotY % 16 << 8;
                     } else {
                        var1.mgameIntroCamRotY = var1.mgameIntroCamRotY
                           + (GlobalStatus.random.nextInt(2) == 0 ? -250 - GlobalStatus.random.nextInt(500) : 250 + GlobalStatus.random.nextInt(500));
                     }

                     var1.tempVec.z = var4 == 1 ? 90000 : 120000;
                     var1.tempVec.z = var1.tempVec.z + var1.mgameIntroCamRotY * 3;
                     Matrix var5;
                     (var5 = new Matrix()).setEulerY(var1.mgameIntroCamRotY);
                     (var3 = var5.transformVectorNoScale(var1.tempVec, var3)).y = 0;
                  }

                  var1.stationaries[var4] = new PlayerJumpgate(15, AEResourceManager.getGeometryResource(15), var3.x, var3.y, var3.z, var4 != 2);
               } else {
                  var1.stationaries[var4] = null;
               }
            }

            GlobalStatus.random.setSeed(System.currentTimeMillis());
            if (Status.inAlienOrbit()) {
               int var16 = (GlobalStatus.random.nextInt(2) == 0 ? 1 : -1) * (50000 + GlobalStatus.random.nextInt(50000));
               int var20 = (GlobalStatus.random.nextInt(2) == 0 ? 1 : -1) * (50000 + GlobalStatus.random.nextInt(50000));
               int var6 = (GlobalStatus.random.nextInt(2) == 0 ? 1 : -1) * (50000 + GlobalStatus.random.nextInt(50000));
               var1.stationaries[2].setPosition(var16, var20, var6);
               var1.stationaries[2]
                  .mainMesh_
                  .setRotation(-4096 + GlobalStatus.random.nextInt(8192), -4096 + GlobalStatus.random.nextInt(8192), -4096 + GlobalStatus.random.nextInt(8192));
            }

            if (!Status.gameWon()) {
               var1.stationaries[3] = new PlayerWormHole(
                  6805,
                  AEResourceManager.getGeometryResource(6805),
                  -40000 + GlobalStatus.random.nextInt(80000),
                  -20000 + GlobalStatus.random.nextInt(40000),
                  40000 + GlobalStatus.random.nextInt(40000),
                  var2
               );
               var1.stationaries[3].setLevel(var1);
            }

            var1.mgameIntroCamRotY += 2048;
            if (!initStreamOutPosition) {
               var1.mgameIntroCamRotY = 0;
            }
         }

         var1.starSystem = new StarSystem();
         SolarSystem var11;
         if ((var11 = Status.getSystem()) == null) {
            starR = 10.0F;
            starG = 136.0F;
            starB = 10.0F;
         } else {
            starR = var11.starR;
            starG = var11.starG;
            starB = var11.starB;
         }

         spaceR = (int)(starR / 3.0F);
         spaceG = (int)(starG / 3.0F);
         spaceB = (int)(starB / 3.0F);
         if (this.currentMod == 3) {
            var1 = this;

            try {
               Ship var12 = Status.getShip();
               Item[] var14 = Status.getShip().getEquipment();
               int[] var17;
               (var17 = new int[ItemGroup.WEAPON_COUNT])[ItemGroup.PRIMARY] = var12.getUsedSlots(ItemGroup.PRIMARY);
               var17[ItemGroup.SECONDARY] = var12.getUsedSlots(ItemGroup.SECONDARY);
               var17[ItemGroup.TURRET] = var12.getUsedSlots(ItemGroup.TURRET);
               Player var21;
               (var21 = new Player(1200.0F, Status.getShip().getBaseArmour(), var17[0], var17[1], var17[2])).setMaxShieldHP(Status.getShip().getShield());
               var21.setMaxArmorHP(Status.getShip().getAdditionalArmour());
               var1.ego = new PlayerEgo(var21);
               var1.ego.setShip(Status.getShip().getIndex(), Status.getShip().getRace());
               var1.ego.setLevel(var1);
               var1.ego.shipGrandGroup_.setRotation(0, var1.mgameIntroCamRotY, 0);
               int[] var24 = new int[]{0, 0, 0};
               Explosion var22 = new Explosion(var24.length / 3);
               var1.ego.setExplosion(var22);
               Gun[][] var23 = new Gun[ItemGroup.WEAPON_COUNT][];

               for (int var25 = 0; var25 < var23.length; var25++) {
                  if (var17[var25] > 0) {
                     var23[var25] = new Gun[var17[var25]];
                  }
               }

               if (var14 != null) {
                  for (int var26 = 0; var26 < var14.length; var26++) {
                     if (var14[var26] != null) {
                        Gun var7 = null;
                        if (var14[var26].isWeapon()) {
                           int var28 = var14[var26].getType() == ItemGroup.SECONDARY ? var14[var26].getAmount() : -1;
                           (var7 = var1.createGun(
                                 ModConfig.weaponVisual(var14[var26].getIndex()),
                                 var26,
                                 var14[var26].getSort(),
                                 var28,
                                 var14[var26].getAttribute(Item.ATTR_DAMAGE),
                                 var14[var26].getAttribute(Item.ATTR_WEAPON_RECHARGE_MS),
                                 var14[var26].getAttribute(Item.ATTR_LIFETIME_MS),
                                 var14[var26].getAttribute(Item.ATTR_SPEED)
                              ))
                              .index = var14[var26].getIndex();
                           var7.subType = var14[var26].getSort();
                           var7.setMagnitude(var14[var26].getAttribute(Item.ATTR_MAGNITUDE));
                           switch (var14[var26].getType()) {
                              case ItemGroup.PRIMARY:
                                 var7.setOffset(var17[ItemGroup.PRIMARY] - 1, var12.getUsedSlots(ItemGroup.PRIMARY));
                                 var23[ItemGroup.PRIMARY][var17[ItemGroup.PRIMARY]-- - 1] = var7;
                                 break;
                              case ItemGroup.SECONDARY:
                                 var23[ItemGroup.SECONDARY][var17[ItemGroup.SECONDARY]-- - 1] = var7;
                                 break;
                              case ItemGroup.TURRET:
                                 var23[ItemGroup.TURRET][var17[ItemGroup.TURRET]-- - 1] = var7;
                           }
                        }
                     }
                  }
               }

               for (int var27 = 0; var27 < var23.length; var27++) {
                  if (var23[var27] != null) {
                     var1.ego.setGuns(var23[var27], var27);
                  }
               }
            } catch (Exception var8) {
               var8.printStackTrace();
            }

            if (initStreamOutPosition && this.ego.shipGrandGroup_ != null) {
               Station[] var10;
               if ((var10 = Status.getLastVisitedStations()) != null
                  && var10[1] != null
                  && Status.getSystem() != null
                  && !Status.getSystem().currentOrbitHasJumpgate()) {
                  int[] var13 = Status.getSystem().getStations();
                  int var15 = 0;

                  for (int var18 = 0; var18 < var13.length; var18++) {
                     if (var13[var18] == var10[1].getId()) {
                        var15 = var18;
                        break;
                     }
                  }

                  AEVector3D var19;
                  (var19 = new AEVector3D(this.starSystem.getPlanets()[var15 + 1].getLocalPos())).scale(16384);
                  this.ego.setPosition_(var19);
                  var19.x = -var19.x;
                  var19.y = -var19.y;
                  var19.z = -var19.z;
                  var19.normalize();
                  this.ego.shipGrandGroup_.getToParentTransform().setOrientation(var19);
               } else {
                  this.ego
                     .setPosition_(this.stationaries[2].mainMesh_.getPosX(), this.stationaries[2].mainMesh_.getPosY(), this.stationaries[2].mainMesh_.getPosZ());
               }
            } else {
               this.ego.setPosition_(10, 10, 10000);
            }

            if (Status.getCurrentCampaignMission() == StoryStage.DOCK_VAR_HASTRA) {
               this.ego.setPosition_(0, 0, -110000);
            }
         }
      }

      if (this.spaceCreationStep__ != 1 && !this.spaceCreated_) {
         if (this.spaceCreated_) {
            this.spaceCreationStep__ = 0;
            return true;
         }
      } else {
         if (this.currentMod != 4) {
            this.createAsteroids();
         }

         if (Status.getMission() == null) {
            Status.setMission(Mission.emptyMission_);
         }

         if ((this.currentMod != 3 || Status.getMission().isCampaignMission()) && (this.currentMod != 3 || !Status.gameWon())) {
            if (this.currentMod != 3) {
               this.createScene();
               this.currentMod = 3;
            } else if (!Status.getMission().isEmpty() && Status.getMission().isCampaignMission()) {
               this.createCampaignMission();
            }
         } else {
            this.createMission();
         }

         this.createWingmen();
         this.assignGuns();
         this.connectPlayers();
         if (this.ego != null) {
            this.ego.setRoute(this.missionRoute);
         }

         this.enemiesIntact = this.ships != null ? this.ships.length : 0;
         this.asteroidsIntact = 0;
         this.asteroidsIntact = this.asteroids != null ? this.asteroids.length : 0;
         this.raidWavesCounter = 0;
         this.friendlyFireAlerted = false;
         this.localsAlarmed = false;
         this.capturedCargoCount = 0;
         this.enemiesDestroyed = 0;
         this.stolenFromFriend = false;
         this.spaceCreated_ = true;
      }

      this.spaceCreationStep__++;
      return this.spaceCreated_;
   }

   private void createAsteroids() {
      int var1 = ItemIds.GOLD;
      int var2 = 0;
      boolean var3 = false;
      this.asteroids = new KIPlayer[50];
      int[] var4 = Galaxy.getAsteroidProbabilities(Status.getStation());
      GlobalStatus.random.setSeed(Status.getStation().getId());
      int var5 = -50000 + GlobalStatus.random.nextInt(100000);
      int var6 = -50000 + GlobalStatus.random.nextInt(100000);
      int var7 = 10000 + GlobalStatus.random.nextInt(100000);
      GlobalStatus.random.setSeed(System.currentTimeMillis());
      this.asteroidFieldCenter = new AEVector3D(var5, var6, var7);
      this.asteroidsWaypoint = new Waypoint(var5, var6, var7, null);
      this.asteroidField = new BoundingSphere(var5, var6, var7, 0, 0, 0, 50000);

      for (int var8 = 0; var8 < this.asteroids.length; var8++) {
         if (Status.inAlienOrbit()) {
            var1 = ItemIds.VOID_CRYSTALS;
         } else if (Status.inEmptyOrbit()) {
            var1 = ItemIds.GOLD;
         } else {
            boolean var16 = false;

            while (!var16) {
               if (GlobalStatus.random.nextInt(100) < var4[var2 + 1]) {
                  if ((var1 = var4[var2]) < ItemIds.VOID_CRYSTALS) {
                     var16 = true;
                  }

                  var2 += 2;
                  if (var2 >= var4.length) {
                     var2 = 0;
                  }
               } else {
                  var2 = 0;
               }
            }
         }

         var3 = var8 < this.asteroids.length / 2;
         Waypoint var9 = null;
         if (var3) {
            var9 = new Waypoint(0, 0, 20000, null);
         } else {
            var9 = new Waypoint(var5, var6, var7, null);
         }

         KIPlayer[] var10000 = this.asteroids;
         int var12 = Status.inAlienOrbit() ? 6804 : 6769;
         int var13 = 0;
         int var14 = 0;
         int var15 = 0;
         var15 = (char)60000;
         var13 = var9.x - 30000 + GlobalStatus.random.nextInt(var15);
         var14 = var9.y - 30000 + GlobalStatus.random.nextInt(var15);
         var15 = var9.z - 30000 + GlobalStatus.random.nextInt(var15);
         PlayerAsteroid var24;
         (var24 = new PlayerAsteroid(var12, AEResourceManager.getGeometryResource(var12), var1, var3, var13, var14, var15)).setLevel(this);
         var24.setAsteroidCenter(this.asteroidFieldCenter);
         if (this.currentMod == 23) {
            var24.mainMesh_.setRenderLayer(1);
         } else {
            var24.mainMesh_.setRenderLayer(2);
         }

         Explosion var18 = new Explosion(1);
         var24.setExplosion(var18);
         var10000[var8] = var24;
      }
   }

   private Gun createGun(int visualId, int var2, int var3, int var4, int var5, int var6, int var7, int var8) {
      Gun var9 = null;
      AbstractMesh var10 = null;
      Object var14 = null;
      Sparks var11 = this.gunSparks;
      switch (var3) {
         case ItemType.LASER:
         case ItemType.BLASTER:
         case ItemType.THERMO:
            if (Globals.TYPE_WEAPONS[visualId] >= 0) {
               int var20 = var3 == ItemType.LASER ? 800 : 400;
               var9 = new Gun(var2, var5, 15, var4, var7, var6, var8, new AEVector3D(0, 0, var20), new AEVector3D());
               var10 = AEResourceManager.getGeometryResource(Globals.TYPE_WEAPONS[visualId]);
               if (var3 == ItemType.THERMO) {
                  var3 = 300 + 70 * (visualId - ItemIds.THERMIC_O5);
                  var10.setScale(var3, var3, var3);
                  var10.setAnimationRangeInTime(visualId - ItemIds.THERMIC_O5 + 10, visualId - ItemIds.THERMIC_O5 + 10);
                  var10.setAnimationMode((byte)1);
                  (var9 = new Gun(var2, var5, 15, var4, var7, var6, var8, new AEVector3D(0, 0, 200), new AEVector3D())).setSpread(20);
               }

               var14 = new ObjectGun(var9, var10);
            } else {
               var9 = new Gun(var2, var5, 1, var4, var7, var6, var8, new AEVector3D(0, 0, 400), new AEVector3D());
               var14 = new LaserGun(var9, visualId, this);
            }
            break;
         case ItemType.AUTOCANNON:
            var9 = new Gun(var2, var5, 15, var4, var7, var6, var8, new AEVector3D(0, 0, 200), new AEVector3D());
            var14 = new ObjectGun(var9, AEResourceManager.getGeometryResource(Globals.TYPE_WEAPONS[visualId]));
            break;
         case ItemType.ROCKET:
         case ItemType.TORPEDO:
            var9 = new Gun(var2, var5, 1, var4, var7, var6, var8, new AEVector3D(), new AEVector3D());
            ((AbstractMesh)(var10 = AEResourceManager.getGeometryResource(Globals.TYPE_WEAPONS[visualId]))).setRenderLayer(2);
            var14 = new RocketGun(var9, (AbstractMesh)var10, var3 == ItemType.TORPEDO);
            var11 = this.missilesSparks;
            break;
         case ItemType.EMP_BOMB:
         case ItemType.NUKE:
            var9 = new Gun(var2, var5, 1, var4, var7, var6, var8, new AEVector3D(0, -200, 400), new AEVector3D());
            AbstractMesh var12 = null;
            if (var3 == ItemType.NUKE) {
               var12 = AEResourceManager.getGeometryResource(18);
               int var15 = visualId - ItemIds.AMR_TORMENTOR + 1 << 9;
               var12.setScale(var15, var15, var15);
            } else {
               var12 = AEResourceManager.getGeometryResource(16);
               int var16 = visualId - ItemIds.EMP_GL_I + 1 << 9;
               var12.setScale(var16, var16, var16);
            }

            var12.setRenderLayer(2);
            var14 = new RocketGun(var9, var12, false);
            var11 = this.missilesSparks;
            break;
         case ItemType.TURRET:
            var9 = new Gun(var2, var5, 15, var4, var7, var6, var8, new AEVector3D(0, 0, 0), new AEVector3D());
            var14 = new ObjectGun(var9, AEResourceManager.getGeometryResource(Globals.TYPE_WEAPONS[visualId]));
      }

      var9.setLevel(this);
      var9.setSparks(var11);
      if (this.egoGuns == null) {
         this.egoGuns = new AbstractMesh[]{(AbstractMesh)var14};
      } else {
         AbstractMesh[] var21 = new AbstractMesh[this.egoGuns.length + 1];
         System.arraycopy(this.egoGuns, 0, var21, 0, this.egoGuns.length);
         var21[var21.length - 1] = (AbstractMesh)var14;
         this.egoGuns = var21;
      }

      return var9;
   }

   private void createWingmen() {
      if (Status.getWingmenNames() != null && Status.wingmenTimeRemaining <= 0) {
         Status.setWingmenNames(null);
         Status.wingmenTimeRemaining = 0;
         Status.wingmanFace = null;
      } else {
         if (Status.getWingmenNames() != null && this.ego != null) {
            KIPlayer[] var1 = new KIPlayer[Status.getWingmenNames().length];

            for (int var2 = 0; var2 < var1.length; var2++) {
               GlobalStatus.random.setSeed(Status.getWingmenNames()[var2].length() * 5);
               int var3 = Globals.getRandomEnemyFighter(Status.wingmanRace);
               GlobalStatus.random.setSeed(System.currentTimeMillis());
               var1[var2] = this.createShip(5, 0, var3, null);
               if (initStreamOutPosition && this.ego.shipGrandGroup_ != null) {
                  ((PlayerFighter)var1[var2])
                     .setPosition(
                        this.stationaries[2].mainMesh_.getPosX() - 3000,
                        this.stationaries[2].mainMesh_.getPosY() + 1000,
                        this.stationaries[2].mainMesh_.getPosZ() + 5000
                     );
               } else {
                  ((PlayerFighter)var1[var2])
                     .setPosition(
                        this.ego.shipGrandGroup_.getPosX() + -700 + GlobalStatus.random.nextInt(1400),
                        this.ego.shipGrandGroup_.getPosY() + -700 + GlobalStatus.random.nextInt(1400),
                        this.ego.shipGrandGroup_.getPosZ() + 2000
                     );
               }

               var1[var2].setWingman(true, var2);
               var1[var2].player.setAlwaysFriend(true);
               var1[var2].player.setHitPoints(600);
               var1[var2].name = Status.getWingmenNames()[var2];
               var1[var2].race = Status.wingmanRace;
               if (Status.getMission().getType() == 12) {
                  var1[var2].armed = false;
               }
            }

            if (this.ships != null) {
               KIPlayer[] var4 = new KIPlayer[this.ships.length + var1.length];
               System.arraycopy(this.ships, 0, var4, 0, this.ships.length);
               System.arraycopy(var1, 0, var4, this.ships.length, var1.length);
               this.ships = var4;
               return;
            }

            this.ships = var1;
         }
      }
   }

   private void createMission() {
      Mission var1;
      if ((var1 = Status.getMission()) != null) {
         if (Status.inAlienOrbit()) {
            int var22 = 1 + GlobalStatus.random.nextInt(3);
            this.ships = new KIPlayer[var22];

            for (int var30 = 0; var30 < var22; var30++) {
               this.ships[var30] = this.createShip(9, 0, Globals.getRandomEnemyFighter(9), null);
               this.ships[var30]
                  .setPosition(
                     -40000 + GlobalStatus.random.nextInt(80000), -40000 + GlobalStatus.random.nextInt(80000), -40000 + GlobalStatus.random.nextInt(80000)
                  );
               this.ships[var30].player.setAlwaysEnemy(true);
            }
         } else if (var1.isEmpty()) {
            this.currentMod = 0;
            this.createScene();
            this.currentMod = 3;
            boolean var19 = Status.getSystem().getId() == SystemIds.MIDO && Status.getCurrentCampaignMission() < StoryStage.DEFEND_ALIOTH;
            boolean var28 = Status.getStation().getId() == StationIds.VAR_HASTRA;
            int var38 = GlobalStatus.random.nextInt(100);
            int var40 = 0;
            Mission var44;
            if ((var44 = Status.getFreelanceMission()) != null && (var44.getType() == 0 || var44.getType() == 11)) {
               var40 = (int)(var44.getDifficulty() / 10.0F * 5.0F);
            }

            int var50 = Status.getSystem().getSafety();
            boolean var14 = !var19 && var38 < (var50 == 0 ? 80 : (var50 == 1 ? 60 : (var50 == 2 ? 35 : 10)));
            this.raidRoute = new Route(new int[]{-50000 + GlobalStatus.random.nextInt(100000), 0, 50000 + GlobalStatus.random.nextInt(50000)});
            var38 = Status.getSystem().getRace();
            int var56 = GlobalStatus.random.nextInt(100) < 75 ? 8 : Standing.enemyRace(var38);
            this.raidersCnt = var14 ? 0 + GlobalStatus.random.nextInt(4) : 0;
            this.jumperCnt = var28 ? 0 : 0 + GlobalStatus.random.nextInt(2);
            this.bigShipsCnt = !var28 && !var19 ? 0 + GlobalStatus.random.nextInt(5) : 0;
            this.localFightersCnt = (var28 ? 0 : GlobalStatus.random.nextInt(2)) + (var19 ? 0 : var50) + this.bigShipsCnt / 4;
            if (Status.getStation().getId() == StationIds.THYNOME || this.localFightersCnt + this.jumperCnt + this.bigShipsCnt + this.raidersCnt + var40 == 0) {
               this.localFightersCnt = 4;
            }

            this.ships = new KIPlayer[this.localFightersCnt + this.jumperCnt + this.bigShipsCnt + this.raidersCnt + var40];
            Route var29 = new Route(new int[]{0, 0, 10000});

            for (int var20 = 0; var20 < this.localFightersCnt; var20++) {
               this.ships[var20] = this.createShip(var38, 0, Globals.getRandomEnemyFighter(var38), var29.getDockingTarget_());
            }

            AbstractMesh var21 = null;
            if (this.jumperCnt > 0) {
               (var21 = AEResourceManager.getGeometryResource(6783)).setRenderLayer(2);
            }

            for (int var45 = this.localFightersCnt; var45 < this.localFightersCnt + this.jumperCnt; var45++) {
               this.ships[var45] = this.createShip(var38, 0, Globals.getRandomEnemyFighter(var56), null);
               this.ships[var45].setDead();
               Route var51 = new Route(
                  new int[]{
                     -200000 + GlobalStatus.random.nextInt(400000), -100000 + GlobalStatus.random.nextInt(200000), 50000 + GlobalStatus.random.nextInt(100000)
                  }
               );
               this.ships[var45].setRoute(var51);
               this.ships[var45].setJumper(true);
               this.ships[var45].setJumpMesh(var21);
            }

            boolean var46 = var38 == 0 && GlobalStatus.random.nextInt(100) < 30;

            for (int var52 = this.localFightersCnt + this.jumperCnt; var52 < this.localFightersCnt + this.jumperCnt + this.bigShipsCnt; var52++) {
               if (var46 && var52 == this.localFightersCnt + this.jumperCnt) {
                  this.ships[var52] = this.createShip(var38, 1, ShipIds.TERRAN_BATTLESHIP, null);
                  ((PlayerFixedObject)this.ships[var52]).setMoving(false);
                  this.ships[var52]
                     .setPosition(
                        -40000 + GlobalStatus.random.nextInt(80000), -5000 + GlobalStatus.random.nextInt(10000), 40000 + GlobalStatus.random.nextInt(80000)
                     );
               } else {
                  this.ships[var52] = this.createShip(var38, 1, var38 == 1 ? ShipIds.VOSSK_TRANSPORT : ShipIds.TERRAN_TRANSPORT, null);
                  ((PlayerFixedObject)this.ships[var52]).setMoving(true);
                  this.ships[var52]
                     .setPosition(
                        (-80000 + GlobalStatus.random.nextInt(60000)) * (GlobalStatus.random.nextInt(2) == 0 ? 1 : -1),
                        -20000 + GlobalStatus.random.nextInt(40000),
                        -80000 + GlobalStatus.random.nextInt(160000)
                     );
               }
            }

            if (var14) {
               var50 = Globals.getRandomEnemyFighter(var56);

               for (int var15 = this.localFightersCnt + this.jumperCnt + this.bigShipsCnt; var15 < this.ships.length - var40; var15++) {
                  this.ships[var15] = this.createShip(var56, 0, var50, this.raidRoute.getDockingTarget_());
               }
            }

            for (int var54 = this.localFightersCnt + this.jumperCnt + this.bigShipsCnt + this.raidersCnt; var54 < this.ships.length; var54++) {
               this.ships[var54] = this.createShip(8, 0, Globals.getRandomEnemyFighter(8), null);
               this.tempVec = this.ego.getPosition();
               this.ships[var54]
                  .setPosition(
                     -30000 + this.tempVec.x + GlobalStatus.random.nextInt(60000),
                     -30000 + this.tempVec.y + GlobalStatus.random.nextInt(60000),
                     -30000 + this.tempVec.z + GlobalStatus.random.nextInt(60000)
                  );
            }
         } else {
            int var2 = Status.getSystem().getRace();
            int var3 = GlobalStatus.random.nextInt(100) < 75 ? 8 : Standing.enemyRace(var2);
            boolean routeSide = GlobalStatus.random.nextInt(2) == 0;
            switch (var1.getType()) {
               case 1:
                  this.enemyRoute_ = new Route(
                     new int[]{
                        -50000 + GlobalStatus.random.nextInt(100000),
                        0,
                        routeSide ? -50000 : '\uc350',
                        -50000 + GlobalStatus.random.nextInt(100000),
                        0,
                        routeSide ? -75000 : 75000,
                        -50000 + GlobalStatus.random.nextInt(100000),
                        0,
                        routeSide ? -100000 : 100000
                     }
                  );
                  int var13 = 3 + (int)(5.0F * (Status.getMission().getDifficulty() / 10.0F));
                  int friendlyCount = 2 + GlobalStatus.random.nextInt(6);
                  this.ships = new KIPlayer[var13 + friendlyCount];

                  for (int var36 = 0; var36 < var13; var36++) {
                     this.ships[var36] = this.createShip(var3, 0, Globals.getRandomEnemyFighter(var3), null);
                     this.ships[var36].player.setAlwaysEnemy(true);
                  }

                  for (int var37 = var13; var37 < this.ships.length; var37++) {
                     this.ships[var37] = this.createShip(
                        var2, 0, Globals.getRandomEnemyFighter(var2), this.enemyRoute_.getWaypoint(GlobalStatus.random.nextInt(this.enemyRoute_.length()))
                     );
                     this.ships[var37].player.setAlwaysFriend(true);
                  }

                  this.successObjective = new Objective(7, var13, this);
                  return;
               case 2:
                  AEVector3D var43 = new AEVector3D();
                  this.enemyRoute_ = new Route(
                     new int[]{
                        var43.x + (routeSide ? 1 : -1) * (20000 + GlobalStatus.random.nextInt(20000)),
                        var43.y,
                        var43.z + (routeSide ? 1 : -1) * (20000 + GlobalStatus.random.nextInt(20000)),
                        var43.x,
                        var43.y,
                        var43.z
                     }
                  );
                  int var49 = var1.getCommodityAmount_();
                  int var12 = 2 + (int)(4.0F * (var1.getDifficulty() / 10.0F));
                  this.ships = new KIPlayer[var12 + var49];

                  for (int var33 = 0; var33 < var12; var33++) {
                     this.ships[var33] = this.createShip(var3, 0, Globals.getRandomEnemyFighter(var3), null);
                     ((PlayerFighter)this.ships[var33])
                        .setPosition(
                           this.enemyRoute_.getWaypoint(0).x + var33 * 2000,
                           this.enemyRoute_.getWaypoint(0).y + var33 * 2000,
                           this.enemyRoute_.getWaypoint(0).z + var33 * 2000
                        );
                     this.ships[var33].player.setAlwaysEnemy(true);
                     this.ships[var33].setRoute(this.enemyRoute_.clone());
                     this.ships[var33].getRoute().reachWaypoint_(0);
                  }

                  int var34 = 0;

                  for (int var55 = var12; var55 < this.ships.length; var55++) {
                     this.ships[var55] = this.createShip(var2, 0, Globals.getRandomEnemyFighter(var2), null);
                     this.ships[var55].player.setAlwaysFriend(true);
                     var3 = this.asteroids.length / 2 + var34++;
                     var43.set(this.asteroids[var3].getPosition(var43));
                     this.ships[var55].setPosition(var43.x, var43.y + 2000, var43.z);
                     this.ships[var55].hasCargo = false;
                     this.ships[var55].cargo = null;
                     this.ships[var55].setSpeed(0);
                     this.ships[var55].player.setHitPoints(this.ships[var55].player.getMaxHitpoints() * 3);
                  }

                  this.successObjective = new Objective(18, 0, var12, this);
                  this.failObjective_ = new Objective(18, var12, var12 + var49, this);
                  return;
               case 3:
               case 5:
                  this.missionRoute = new Route(
                     new int[]{
                        (40000 + GlobalStatus.random.nextInt(80000)) * (GlobalStatus.random.nextInt(2) == 0 ? 1 : -1),
                        0,
                        (40000 + GlobalStatus.random.nextInt(80000)) * (GlobalStatus.random.nextInt(2) == 0 ? 1 : -1)
                     }
                  );
                  this.ships = new KIPlayer[var1.getCommodityAmount_()];

                  for (int var42 = 0; var42 < this.ships.length; var42++) {
                     this.ships[var42] = this.createShip(8, 0, Globals.getRandomEnemyFighter(8), this.missionRoute.getWaypoint(0));
                     this.ships[var42].setToSleep();
                  }

                  ((PlayerFighter)this.ships[this.ships.length - 1]).setMissionCrate(true);
                  ((PlayerFighter)this.ships[this.ships.length - 1]).name = GlobalStatus.gameText.getText(833);
                  this.successObjective = new Objective(11, this.ships.length - 1, this);
                  this.failObjective_ = new Objective(12, this.ships.length - 1, this);
                  return;
               case 4:
                  if (GlobalStatus.random.nextInt(2) == 0) {
                     this.missionRoute = new Route(new int[]{this.asteroidFieldCenter.x, this.asteroidFieldCenter.y, this.asteroidFieldCenter.z});
                  } else {
                     this.missionRoute = createRoute(2 + GlobalStatus.random.nextInt(2));
                  }

                  int var8 = 2 + (int)(5.0F * (Status.getMission().getDifficulty() / 10.0F));
                  this.ships = new KIPlayer[var8];

                  for (int var26 = 0; var26 < this.ships.length; var26++) {
                     this.ships[var26] = this.createShip(
                        8, 0, Globals.getRandomEnemyFighter(8), this.missionRoute.getWaypoint(GlobalStatus.random.nextInt(this.missionRoute.length()))
                     );
                     this.ships[var26].setToSleep();
                  }

                  this.successObjective = new Objective(18, 0, var8, this);
                  return;
               case 6:
                  this.missionRoute = new Route(
                     new int[]{
                        (60000 + GlobalStatus.random.nextInt(80000)) * (GlobalStatus.random.nextInt(2) == 0 ? 1 : -1),
                        0,
                        (60000 + GlobalStatus.random.nextInt(80000)) * (GlobalStatus.random.nextInt(2) == 0 ? 1 : -1)
                     }
                  );
                  this.ships = new KIPlayer[1];
                  this.ships[0] = this.createShip(8, 0, Globals.getRandomEnemyFighter(8), this.missionRoute.getWaypoint(0));
                  this.ships[0].setToSleep();
                  int var48 = Status.getMission().getDifficulty() * AEMath.min(Status.getLevel(), 20);
                  this.ships[0].player.setMaxHP(var48 + 300);
                  this.successObjective = new Objective(1, 0, this);
                  return;
               case 7:
                  Route var25 = new Route(new int[]{-20000 + GlobalStatus.random.nextInt(40000), 0, 20000 + GlobalStatus.random.nextInt(40000)});
                  var2 = (int)(2.0F * (Status.getMission().getDifficulty() / 10.0F));
                  int var41 = 15 + (int)(35.0F * (Status.getMission().getDifficulty() / 10.0F));
                  this.ships = new KIPlayer[var41 + var2];

                  for (int var7 = 0; var7 < this.ships.length - var2; var7++) {
                     this.ships[var7] = this.createJunk(var25.getWaypoint(0), 9996);
                     this.ships[var7].player.setAlwaysEnemy(true);
                  }

                  for (int var47 = this.ships.length - var2; var47 < this.ships.length; var47++) {
                     this.ships[var47] = this.createShip(8, 0, Globals.getRandomEnemyFighter(8), null);
                  }

                  this.successObjective = new Objective(7, this.ships.length - var2, this);
                  this.timeLimit = 121000;
                  return;
               case 9:
                  this.enemyRoute_ = new Route(new int[]{10000, 0, 100000, 10000, 0, 150000, 10000, 0, 200000});
                  var2 = 2 + (int)(6.0F * (Status.getMission().getDifficulty() / 10.0F));
                  this.ships = new KIPlayer[var2 + 5];
                  var3 = Standing.enemyRace(var1.getClientRace());
                  int var11 = var1.getClientRace();

                  for (int var32 = 0; var32 < this.ships.length; var32++) {
                     if (var32 < var2) {
                        this.ships[var32] = this.createShip(
                           var3, 0, Globals.getRandomEnemyFighter(var3), this.enemyRoute_.getWaypoint(GlobalStatus.random.nextInt(this.enemyRoute_.length()))
                        );
                        this.ships[var32].setToSleep();
                        this.ships[var32].player.setAlwaysEnemy(true);
                     } else {
                        this.ships[var32] = this.createShip(var11, 1, var11 == 1 ? ShipIds.VOSSK_TRANSPORT : ShipIds.TERRAN_TRANSPORT, null);
                        this.ships[var32].player.setMaxHP(100 + (AEMath.min(Status.getLevel(), 20) << 1) + (Status.getCurrentCampaignMission() << 1));
                        ((PlayerFixedObject)this.ships[var32]).setMoving(true);
                        this.ships[var32].player.setAlwaysFriend(true);
                        this.ships[var32].hasCargo = false;
                        this.ships[var32].cargo = null;
                     }
                  }

                  ((PlayerFixedObject)this.ships[var2]).setPosition(-2500, -300, 27000);
                  ((PlayerFixedObject)this.ships[var2 + 1]).setPosition(6500, 3000, 24000);
                  ((PlayerFixedObject)this.ships[var2 + 2]).setPosition(-4000, -2000, 19000);
                  ((PlayerFixedObject)this.ships[var2 + 3]).setPosition(9000, -6000, 17000);
                  ((PlayerFixedObject)this.ships[var2 + 4]).setPosition(3000, 7000, 15000);
                  this.successObjective = new Objective(18, 0, var2, this);
                  this.failObjective_ = new Objective(18, var2, var2 + 5, this);
                  return;
               case 10:
                  this.missionRoute = new Route(
                     new int[]{
                        -2500 + GlobalStatus.random.nextInt(5000),
                        -2500 + GlobalStatus.random.nextInt(5000),
                        80000 + GlobalStatus.random.nextInt(30000),
                        -2500 + GlobalStatus.random.nextInt(5000),
                        -2500 + GlobalStatus.random.nextInt(5000),
                        120000 + GlobalStatus.random.nextInt(30000)
                     }
                  );
                  var2 = 2 + GlobalStatus.random.nextInt(2);
                  int var4 = 2 + (int)(2.0F * (Status.getMission().getDifficulty() / 10.0F));
                  var3 = Standing.enemyRace(var1.getClientRace());
                  this.ships = new KIPlayer[var2 + var4];

                  for (int var9 = 0; var9 < var2; var9++) {
                     this.ships[var9] = this.createShip(var3, 1, var3 == 1 ? ShipIds.VOSSK_TRANSPORT : ShipIds.TERRAN_TRANSPORT, this.missionRoute.getWaypoint(1));
                     this.ships[var9].setToSleep();
                     this.ships[var9].player.setAlwaysEnemy(true);
                     ((PlayerFixedObject)this.ships[var9]).setMoving(false);
                     ((PlayerFixedObject)this.ships[var9])
                        .setPosition(
                           this.missionRoute.getWaypoint(1).x + -10000 + GlobalStatus.random.nextInt(20000),
                           this.missionRoute.getWaypoint(1).y + -10000 + GlobalStatus.random.nextInt(20000),
                           this.missionRoute.getWaypoint(1).z + -10000 + GlobalStatus.random.nextInt(20000)
                        );
                  }

                  for (int var10 = var2; var10 < this.ships.length; var10++) {
                     this.ships[var10] = this.createShip(
                        var3, 0, Globals.getRandomEnemyFighter(var3), this.missionRoute.getWaypoint(GlobalStatus.random.nextInt(this.missionRoute.length()))
                     );
                     this.ships[var10].setToSleep();
                     this.ships[var10].player.setAlwaysEnemy(true);
                  }

                  this.successObjective = new Objective(7, var2, this);
               case 8:
               default:
                  return;
               case 11:
                  return;
               case 12:
                  this.missionRoute = createRoute(3 + GlobalStatus.random.nextInt(2));
                  int var5;
                  if ((var5 = 3 + (int)(4.0F * (var1.getDifficulty() / 10.0F))) % 2 == 0) {
                     var5++;
                  }

                  if (var1.isCampaignMission()) {
                     var5 = 7;
                     this.missionRoute = new Route(new int[]{80000, -20000, 80000, 70000, 0, -80000, -100000, 10000, -80000, -80000, 20000, 90000});
                  }

                  this.ships = new KIPlayer[var5 + 1];
                  this.ships[0] = this.createShip(var1.getAgent().getRace(), 0, Globals.getRandomEnemyFighter(var1.getAgent().getRace()), null);
                  ((PlayerFighter)this.ships[0])
                     .setPosition(
                        this.ego.shipGrandGroup_.getPosX() + -700 + GlobalStatus.random.nextInt(1400),
                        this.ego.shipGrandGroup_.getPosY() + -700 + GlobalStatus.random.nextInt(1400),
                        this.ego.shipGrandGroup_.getPosZ() + 1000
                     );
                  ((PlayerFighter)this.ships[0]).setSpeed(3);
                  ((PlayerFighter)this.ships[0]).setRotate(3);
                  this.ships[0].player.setHitPoints(9999999);
                  this.ships[0].setRoute(this.missionRoute.clone());
                  this.ships[0].player.setAlwaysFriend(true);
                  this.ships[0].name = var1.getAgent().getFullName();
                  this.ships[0].cargo = null;

                  for (int var6 = 1; var6 < this.ships.length; var6++) {
                     this.ships[var6] = this.createShip(
                        8, 0, Globals.getRandomEnemyFighter(8), this.missionRoute.getWaypoint(GlobalStatus.random.nextInt(this.missionRoute.length()))
                     );
                     this.ships[var6].setToSleep();
                  }

                  this.successObjective = new Objective(20, 1, var5 + 1, this);
                  this.failObjective_ = new Objective(21, 1, var5 + 1, this);
            }
         }
      }
   }

   private void createCampaignMission() {
      AEVector3D var1 = new AEVector3D();
      switch (Status.getCurrentCampaignMission()) {
         case StoryStage.INTRO:
            this.ships = new KIPlayer[3];

            for (int var18 = 0; var18 < this.ships.length; var18++) {
               this.ships[var18] = this.createShip(8, 0, ShipIds.PHANTOM, null);
               this.ships[var18].setToSleep();
               this.ships[var18].player.setAlwaysEnemy(true);
               var1 = this.asteroids[this.asteroids.length - 1 - var18].getPosition(var1);
               this.ships[var18].setPosition(var1.x, var1.y, var1.z + 2000);
               this.ships[var18].hasCargo = false;
               this.ships[var18].cargo = null;
               this.ships[var18].player.setHitPoints(150);
               if (var18 < 3) {
                  ((PlayerFighter)this.ships[var18]).setExhaustVisible(false);
               }
            }

            this.ships[2].setPosition(0, 0, -40000);
            this.enemyRoute_ = new Route(new int[]{0, 0, -30000, 0, 0, 0});
            this.ships[2].setRoute(this.enemyRoute_);
            this.ego.player.setHitPoints(9999999);
            break;
         case StoryStage.DOCK_VAR_HASTRA:
            this.ships = new KIPlayer[1];
            this.ships[0] = this.createShip(3, 0, ShipIds.TENETA, null);
            this.ships[0].setPosition(300, 50, -8000);
            this.enemyRoute_ = new Route(new int[]{0, 0, -5000, 0, 0, 0});
            this.ships[0].setRoute(this.enemyRoute_);
            this.ships[0].setSpeed(0);
         case StoryStage.MINE_FIRST_LOAD:
         case StoryStage.DELIVER_FIRST_LOAD:
         case StoryStage.RETURN_TO_VAR_HASTRA:
         case StoryStage.EQUIP_SHIP:
         case StoryStage.DOCK_AFTER_DEFENSE:
         case StoryStage.FINISH_TUTORIAL:
         case StoryStage.TRAVEL_TO_KERNSTAL:
         case StoryStage.VISIT_YRDAL_GEDAL:
         case StoryStage.RETURN_TO_KERNSTAL:
         case StoryStage.TAKE_FREELANCE_JOBS:
         case StoryStage.TRAVEL_TO_ALIOTH:
         case StoryStage.DOCK_AT_ALIOTH:
         case StoryStage.REACH_SUTTNAR:
         case StoryStage.REACH_KAPPA:
         case StoryStage.EQUIP_EMP_BOMB:
         case StoryStage.DOCK_AT_KAPPA:
         case StoryStage.TRAVEL_TO_THYNOME:
         case StoryStage.DELIVER_REMAINS:
         case StoryStage.RETURN_TO_DIMA:
         case StoryStage.REPORT_TO_ALIOTH:
         case StoryStage.RETURN_TO_THYNOME:
         case StoryStage.COLLECT_VOID_ESSENCE:
         case StoryStage.MEET_BRENT_AT_NEHMA:
         case StoryStage.TRAVEL_TO_GAKKRR:
         case StoryStage.LEAVE_BAKKA:
         case StoryStage.RETURN_TO_NEHMA:
         default:
            break;
         case StoryStage.FILL_CARGO_HOLD:
            this.ships = new KIPlayer[1];
            this.ships[0] = this.createShip(8, 0, ShipIds.TENETA, null);
            this.ships[0].setInitActive(false);
            this.ships[0].player.setAlwaysEnemy(true);
            this.ships[0].setPosition(0, 0, -200000);
            this.ships[0].setToSleep();
            break;
         case StoryStage.DEFEND_VAR_HASTRA:
            this.missionRoute = new Route(new int[]{20000, 7000, 120000});
            this.ships = new KIPlayer[4];

            for (int var16 = 0; var16 < 3; var16++) {
               this.ships[var16] = this.createShip(8, 0, ShipIds.HIRO, this.missionRoute.getDockingTarget_());
               this.ships[var16].setToSleep();
            }

            this.ships[3] = this.createShip(3, 0, ShipIds.TENETA, null);
            this.ships[3].player.setAlwaysFriend(true);
            this.ships[3]
               .setPosition(this.ego.shipGrandGroup_.getPosX() + 700, this.ego.shipGrandGroup_.getPosY() + 50, this.ego.shipGrandGroup_.getPosZ() + 1000);
            this.ships[3].setRoute(this.missionRoute.clone());
            this.ships[3].player.setHitPoints(9999999);
            this.ships[3].name = GlobalStatus.gameText.getText(821);
            ((PlayerFighter)this.ships[3]).setBoostProb(0);
            this.successObjective = new Objective(18, 0, 3, this);
            break;
         case StoryStage.MEET_TERRAN_CONVOY:
            this.enemyRoute_ = new Route(new int[]{0, 0, 50000});
            this.ships = new KIPlayer[7];

            for (int var13 = 0; var13 < 3; var13++) {
               this.ships[var13] = this.createShip(8, 0, ShipIds.BETTY, this.enemyRoute_.getDockingTarget_());
            }

            for (int var14 = 3; var14 < 5; var14++) {
               this.ships[var14] = this.createShip(0, 0, ShipIds.TENETA, this.enemyRoute_.getDockingTarget_());
            }

            for (int var15 = 5; var15 < 7; var15++) {
               this.ships[var15] = this.createShip(0, 1, ShipIds.TERRAN_BATTLESHIP, this.enemyRoute_.getDockingTarget_());
            }

            this.successObjective = new Objective(22, 0, this);
            break;
         case StoryStage.DEFEND_ALIOTH:
            this.enemyRoute_ = new Route(new int[]{0, 0, 130000});
            this.ships = new KIPlayer[7];

            for (int var11 = 0; var11 < 4; var11++) {
               this.ships[var11] = this.createShip(9, 0, ShipIds.VOIDX, this.enemyRoute_.getDockingTarget_());
            }

            for (int var12 = 4; var12 < 7; var12++) {
               this.ships[var12] = this.createShip(0, 0, ShipIds.TENETA, null);
               this.ships[var12].player.setAlwaysFriend(true);
               this.ships[var12].player.setHitPoints(600);
               ((PlayerFighter)this.ships[var12])
                  .setPosition(
                     this.ego.shipGrandGroup_.getPosX() + -2000 + GlobalStatus.random.nextInt(4000),
                     this.ego.shipGrandGroup_.getPosY() + -1700 + GlobalStatus.random.nextInt(3400),
                     this.ego.shipGrandGroup_.getPosZ() + 2000 + -2000 + GlobalStatus.random.nextInt(4000)
                  );
            }

            this.successObjective = new Objective(18, 0, 4, this);
            break;
         case StoryStage.RESCUE_BOYLE:
            this.enemyRoute_ = new Route(new int[]{40000, -40000, 120000});
            this.missionRoute = this.enemyRoute_.clone();
            this.enemyRoute_.setLoop(true);
            this.ships = new KIPlayer[3];
            this.ships[1] = this.createShip(0, 0, ShipIds.BETTY, this.enemyRoute_.getDockingTarget_());
            this.ships[2] = this.createShip(0, 0, ShipIds.BETTY, this.enemyRoute_.getDockingTarget_());
            this.ships[0] = this.createShip(0, 0, ShipIds.TENETA, this.enemyRoute_.getDockingTarget_());
            this.ships[0].name = GlobalStatus.gameText.getText(833);

            for (int var10 = 0; var10 < this.ships.length; var10++) {
               this.ships[var10].setToSleep();
               this.ships[var10].setRoute(this.enemyRoute_.clone());
               this.ships[var10].geometry.setRotation(0, 2048, 0);
            }

            this.successObjective = new Objective(22, 0, this);
            this.failObjective_ = new Objective(7, 1, this);
            break;
         case StoryStage.SALVAGE_AT_SAHI:
            this.enemyRoute_ = new Route(new int[]{100000, 0, 0, 100000, 0, -30000});
            this.ships = new KIPlayer[3];

            for (int var9 = 0; var9 < 3; var9++) {
               this.ships[var9] = this.createShip(9, 0, ShipIds.VOIDX, this.enemyRoute_.getDockingTarget_());
               this.ships[var9].setRoute(this.enemyRoute_.clone());
            }

            this.stationaries[3].setVisible(false);
            this.successObjective = new Objective(22, 0, this);
            break;
         case StoryStage.WAIT_IN_VOID:
         case StoryStage.SURVIVE_VOID_SCAN:
            this.ships = new KIPlayer[3];

            for (int var8 = 0; var8 < 3; var8++) {
               this.ships[var8] = this.createShip(9, 0, ShipIds.VOIDX, null);
               int var17 = (GlobalStatus.random.nextInt(2) == 0 ? 1 : -1) * (20000 + GlobalStatus.random.nextInt(80000));
               int var21 = (GlobalStatus.random.nextInt(2) == 0 ? 1 : -1) * (20000 + GlobalStatus.random.nextInt(80000));
               int var24 = (GlobalStatus.random.nextInt(2) == 0 ? 1 : -1) * (20000 + GlobalStatus.random.nextInt(80000));
               this.ships[var8].setPosition(var17, var21, var24);
            }
            break;
         case StoryStage.RETURN_TO_SAHI:
            this.ships = new KIPlayer[2];

            for (int var7 = 0; var7 < 2; var7++) {
               this.ships[var7] = this.createShip(9, 0, ShipIds.VOIDX, null);
               ((PlayerFighter)this.ships[var7]).geometry.setTransform(this.ego.shipGrandGroup_.getToParentTransform());
               ((PlayerFighter)this.ships[var7])
                  .setPosition(
                     this.ego.shipGrandGroup_.getPosX() + -700 + GlobalStatus.random.nextInt(1400),
                     this.ego.shipGrandGroup_.getPosY() + -700 + GlobalStatus.random.nextInt(1400),
                     this.ego.shipGrandGroup_.getPosZ() + 2000
                  );
            }

            this.successObjective = new Objective(7, 2, this);
            break;
         case StoryStage.ENTER_DIMA_WORMHOLE:
            this.tempVec = this.stationaries[3].getPosition(this.tempVec);
            this.enemyRoute_ = new Route(new int[]{this.tempVec.x, this.tempVec.y, this.tempVec.z});
            this.ships = new KIPlayer[5];

            for (int var6 = 0; var6 < 5; var6++) {
               this.ships[var6] = this.createShip(9, 0, ShipIds.VOIDX, this.enemyRoute_.getDockingTarget_());
            }
            break;
         case StoryStage.BAKKA_KILL_CONTEST:
            Status.getMission().setAgent(new Agent(-1, GlobalStatus.gameText.getText(826), 29, 5, 1, true, -1, -1, -1));
            this.createMission();
            break;
         case StoryStage.INTERCEPT_CONVOY:
            this.enemyRoute_ = new Route(new int[]{0, 10000, 50000});
            this.ships = new KIPlayer[7];

            for (int var19 = 0; var19 < 2; var19++) {
               this.ships[var19] = this.createShip(2, 1, ShipIds.TERRAN_TRANSPORT, this.enemyRoute_.getDockingTarget_());
               this.ships[var19].player.setAlwaysFriend(true);
               ((PlayerFixedObject)this.ships[var19]).setMoving(false);
               ((PlayerFixedObject)this.ships[var19])
                  .setPosition(
                     this.enemyRoute_.getDockingTarget_().x + -10000 + GlobalStatus.random.nextInt(20000),
                     this.enemyRoute_.getDockingTarget_().y + -10000 + GlobalStatus.random.nextInt(20000),
                     this.enemyRoute_.getDockingTarget_().z + -10000 + GlobalStatus.random.nextInt(20000)
                  );
            }

            for (int var20 = 2; var20 < this.ships.length; var20++) {
               this.ships[var20] = this.createShip(3, 0, Globals.getRandomEnemyFighter(3), this.enemyRoute_.getDockingTarget_());
               this.ships[var20].setToSleep();
               this.ships[var20].player.setAlwaysEnemy(true);
            }

            this.successObjective = new Objective(18, 2, 7, this);
            this.failObjective_ = new Objective(7, 2, this);
            break;
         case StoryStage.FIND_WORMHOLE:
            this.enemyRoute_ = new Route(new int[]{-20000, -3000, 200000});
            this.kamikazePath = new Route(new int[]{-20000, -3000, 65000, -20000, -3000, 200000});
            this.ships = new KIPlayer[9];
            this.ships[0] = this.createShip(0, 1, ShipIds.VOSSK_TRANSPORT, null);
            this.ships[0].player.setAlwaysFriend(true);
            this.ships[0].name = GlobalStatus.gameText.getText(826);
            this.ships[0].player.setMaxHP(1200 + 5 * Status.getLevel());
            ((PlayerFixedObject)this.ships[0]).setMoving(true);
            ((PlayerFixedObject)this.ships[0])
               .setPosition(this.kamikazePath.getWaypoint(0).x, this.kamikazePath.getWaypoint(0).y, this.kamikazePath.getWaypoint(0).z);

            for (int var22 = 1; var22 < 5; var22++) {
               this.ships[var22] = this.createShip(0, 0, Globals.getRandomEnemyFighter(0), null);
               this.ships[var22].setRoute(this.kamikazePath.clone());
               this.ships[var22].player.setAlwaysFriend(true);
               if (var22 == 2) {
                  this.ships[2].name = GlobalStatus.gameText.getText(827);
               }
            }

            for (int var23 = 5; var23 < 9; var23++) {
               this.ships[var23] = this.createShip(9, 0, ShipIds.VOIDX, this.enemyRoute_.getDockingTarget_());
               this.ships[var23].player.setAlwaysEnemy(true);
            }

            this.stationaries[3].setPosition(-20000, -3000, 200000);
            if (initStreamOutPosition) {
               this.ego.setPosition_(-65000, 0, 80000);
               this.ego.shipGrandGroup_.setRotation(0, 1024, 0);
            }

            this.failObjective_ = new Objective(7, 1, this);
            break;
         case StoryStage.ATTACK_MOTHERSHIP:
            this.ships = new KIPlayer[5];
            this.ships[0] = this.createShip(1, 1, ShipIds.VOSSK_TRANSPORT, null);
            this.ships[0].player.setAlwaysFriend(true);
            this.ships[0].name = GlobalStatus.gameText.getText(826);
            this.ships[0].player.setHitPoints(lastMissionFreighterHitpoints);
            ((PlayerFixedObject)this.ships[0]).setMoving(true);
            ((PlayerFixedObject)this.ships[0]).setPosition(0, 0, -200000);

            for (int var4 = 1; var4 < 5; var4++) {
               this.ships[var4] = this.createShip(9, 0, ShipIds.VOIDX, null);
               this.ships[var4].player.setAlwaysEnemy(true);
               int var5 = (GlobalStatus.random.nextInt(2) == 0 ? 1 : -1) * (20000 + GlobalStatus.random.nextInt(80000));
               int var2 = (GlobalStatus.random.nextInt(2) == 0 ? 1 : -1) * (20000 + GlobalStatus.random.nextInt(80000));
               int var3 = (GlobalStatus.random.nextInt(2) == 0 ? 1 : -1) * (20000 + GlobalStatus.random.nextInt(80000));
               this.ships[var4].setPosition(var5, var2, var3);
            }

            this.ego.setPosition_(3000, 2000, -220000);
            this.ego.shipGrandGroup_.setRotation(0, 0, 0);
            this.successObjective = new Objective(25, 0, this);
            this.failObjective_ = new Objective(7, 1, this);
      }

      this.radioMessages = this.createRadioMessages(Status.getCurrentCampaignMission());
   }

   private void createScene() {
      switch (this.currentMod) {
         case 4:
            int var13;
            int var9 = (var13 = Status.getSystem().getRace() == 1 ? 2 : (Status.getSystem().getRace() == 0 ? 0 : 1)) == 0 ? 20 : 6;
            Agent[] var10;
            int var12 = (var10 = Status.getStation().getBarAgents()).length;
            this.ships = new KIPlayer[var12 + var9];
            boolean[] var5 = new boolean[this.barFigurePositions.length / 3];

            for (int var6 = 0; var6 < var5.length; var6++) {
               var5[var6] = false;
            }

            for (int var14 = 0; var14 < var12; var14++) {
               short var7 = Globals.BAR_FIGURES[var10[var14].getRace()];
               if (var10[var14].getRace() == 0 && !var10[var14].isMale()) {
                  var7 = 14224;
               }

               int var8 = 0;

               do {
                  var8 = GlobalStatus.random.nextInt(var5.length);
               } while (var5[var8]);

               var5[var8] = true;
               this.ships[var14] = new PlayerStatic(
                  -1,
                  AEResourceManager.getGeometryResource(var7),
                  this.barFigurePositions[var8 * 3],
                  this.barFigurePositions[var8 * 3 + 1],
                  this.barFigurePositions[var8 * 3 + 2]
               );
               this.ships[var14].mainMesh_.setRenderLayer(2);
               this.ships[var14].mainMesh_.disableAnimation();
            }

            if (var9 <= 0) {
               return;
            }

            GlobalStatus.random.setSeed(Status.getStation().getId() + 1000);
            int var15 = 4096 / var9;

            for (int var16 = var12; var16 < this.ships.length; var16++) {
               short var18 = Globals.BAR_MESHES[var13][GlobalStatus.random.nextInt(Globals.BAR_MESHES[var13].length)];
               this.ships[var16] = new PlayerStatic(-1, AEResourceManager.getGeometryResource(var18), 0, 0, 0);
               this.ships[var16].mainMesh_.setRenderLayer(2);
               this.ships[var16].mainMesh_.setRotation(0, var16 * var15, 0);
            }
            break;
         case 23:
            int var1 = Status.getSystem().getRace() == 1 ? 2 : (Status.getSystem().getRace() == 0 ? 0 : 1);
            this.ships = new KIPlayer[7];
            this.ships[0] = this.createShip(Status.getShip().getRace(), 0, Status.getShip().getIndex(), null);
            this.ships[0].setPosition(0, 1200, 10240 - Ship.SHIP_HANGAR_OFFSETS[Status.getShip().getIndex()] + 100);
            this.ships[0].geometry.setRotation(0, 2048, 0);
            this.ships[0].setRoute(new Route(new int[]{0, 500, -100000}));
            ((PlayerFighter)this.ships[0]).removeTrail();
            ((PlayerFighter)this.ships[0]).setExhaustVisible(false);
            this.ships[0].setToSleep();
            this.ships[0].player.setAlwaysFriend(true);
            GlobalStatus.random.setSeed(Status.getStation().getId());
            int var2 = 0;

            for (int var3 = 1; var3 < 6; var3++) {
               short var4 = Globals.HANGAR_MESHES[var1][GlobalStatus.random.nextInt(Globals.HANGAR_MESHES[var1].length - 3)];
               if (var3 == 5) {
                  var4 = Globals.HANGAR_MESHES[var1][Globals.HANGAR_MESHES[var1].length - 2];
               } else if (var3 == 1) {
                  var4 = Globals.HANGAR_MESHES[var1][Globals.HANGAR_MESHES[var1].length - 1];
               }

               this.ships[var3] = new PlayerStaticFar(-1, AEResourceManager.getGeometryResource(var4), 0, 0, var2 << 12);
               this.ships[var3].mainMesh_.setRenderLayer(1);
               this.ships[var3].mainMesh_.setRotation(0, 2048, 0);
               var2++;
            }

            short var11 = Globals.HANGAR_MESHES[var1][Globals.HANGAR_MESHES[var1].length - 3];
            this.ships[this.ships.length - 1] = new PlayerStaticFar(-1, AEResourceManager.getGeometryResource(var11), 0, 0, 8192);
            this.ships[this.ships.length - 1].mainMesh_.setRenderLayer(2);
            this.ships[this.ships.length - 1].mainMesh_.setRotation(0, 2048, 0);
            break;
         default:
            return;
      }

      GlobalStatus.random.setSeed(System.currentTimeMillis());
   }

   private void assignGuns() {
      this.enemyGuns = null;
      int var1 = (int)(AEMath.min(Status.getLevel(), 20) / 1.8F) + (int)(Status.getCurrentCampaignMission() / 5.0F);
      int var2 = 0;
      if (this.ships != null) {
         for (int var3 = 0; var3 < this.ships.length; var3++) {
            if (this.ships[var3] != null && this.ships[var3].armed) {
               var2++;
               if (this.ships[var3].isWingman()) {
                  var2++;
               }
            }
         }

         this.enemyGuns = new AbstractMesh[var2];
         int var7 = 0;

         for (int var6 = 0; var6 < this.ships.length; var6++) {
            if (this.ships[var6] != null && this.ships[var6].armed) {
               int var4 = var1 + 2;
               if (Status.getMission().getType() == 12 && this.ships[var6].player.isAlwaysFriend()) {
                  var4 = Status.getShip().getFirePower() + 2;
               } else if (Status.getCurrentCampaignMission() == StoryStage.FILL_CARGO_HOLD) {
                  var4 = 1;
               }

               Gun var8;
               (var8 = new Gun(0, var4, 4, -1, 3000, 600 - (Status.getCurrentCampaignMission() << 1), 16.0F, null, null)).setFriendGun(true);
               var8.setLevel(this);
               var8.setSparks(this.gunSparks);
               int var5 = this.ships[var6].race == 9 ? 7 : (this.ships[var6].race == 0 ? 1 : (this.ships[var6].race == 1 ? 3 : 4));
               this.enemyGuns[var7] = new ObjectGun(var8, AEResourceManager.getGeometryResource(Globals.TYPE_WEAPONS[var5]));
               this.enemyGuns[var7].setRenderLayer(2);
               var7++;
               this.ships[var6].addGun(var8, 0);
            }

            if (this.ships[var6].isWingman() && this.ships[var6].armed) {
               Gun var9;
               (var9 = new Gun(18, 0, 4, -1, 3000, 400, 16.0F, null, null)).setFriendGun(true);
               var9.setLevel(this);
               var9.setSparks(this.gunSparks);
               var9.index = 18;
               var9.subType = ItemType.BLASTER;
               this.enemyGuns[var7] = new ObjectGun(var9, AEResourceManager.getGeometryResource(Globals.TYPE_WEAPONS[18]));
               this.enemyGuns[var7].setRenderLayer(2);
               var7++;
               this.ships[var6].addGun(var9, 1);
            }
         }
      }
   }

   private void connectPlayers() {
      if (GlobalStatus.applicationManager.GetCurrentApplicationModule() != GlobalStatus.scenes[1]) {
         if (this.ships != null && this.ego != null) {
            Player[] var1 = new Player[this.ships.length];

            for (int var2 = 0; var2 < var1.length; var2++) {
               var1[var2] = this.ships[var2].player;
            }

            this.ego.player.setEnemies(var1);
         }

         if (this.asteroids != null && this.ego != null) {
            Player[] var7 = new Player[this.asteroids.length];

            for (int var9 = 0; var9 < var7.length; var9++) {
               var7[var9] = this.asteroids[var9].player;
            }

            this.ego.player.addEnemies(var7);
         }

         if (this.ships != null) {
            for (int var8 = 0; var8 < this.ships.length; var8++) {
               int var10 = this.ships[var8].race;
               boolean var3 = this.ships[var8].isWingman();
               int var4 = 0;

               for (int var5 = 0; var5 < this.ships.length; var5++) {
                  if (this.ships[var5] != this.ships[var8] && (this.ships[var5].race != var10 || var3)) {
                     var4++;
                  }
               }

               Player[] var14 = new Player[(this.ego == null ? 0 : 1) + var4];
               Mission var11;
               if ((var11 = Status.getMission()).getType() == 12 && var8 % 2 == 1
                  || var11.getType() == 2
                  || var11.getType() == 9
                  || var11.isCampaignMission() && Status.getCurrentCampaignMission() == StoryStage.FIND_WORMHOLE
                  || var11.isCampaignMission() && Status.getCurrentCampaignMission() == StoryStage.ATTACK_MOTHERSHIP) {
                  if (this.ships[var8].player.isAlwaysFriend()) {
                     var14 = new Player[1];
                  } else {
                     int var13 = 0;

                     for (int var15 = 0; var15 < this.ships.length; var15++) {
                        if (this.ships[var15] != this.ships[var8] && (this.ships[var15].race != var10 || var3)) {
                           var14[var13++] = this.ships[var15].player;
                        }
                     }
                  }

                  var14[var14.length - 1] = this.ego.player;
               } else {
                  int var12 = 0;
                  if (this.ego != null) {
                     var14[0] = this.ego.player;
                     var12 = 1;
                  }

                  for (int var6 = 0; var6 < this.ships.length; var6++) {
                     if (this.ships[var6] != this.ships[var8] && (this.ships[var6].race != var10 || var3)) {
                        var14[var12++] = this.ships[var6].player;
                     }
                  }
               }

               this.ships[var8].player.addEnemies(var14);
            }
         }
      }
   }

   private KIPlayer createJunk(Waypoint var1, int var2) {
      var2 = var1 != null ? var1.x : 0;
      int var3 = var1 != null ? var1.y : 0;
      int var6 = var1 != null ? var1.z : 0;
      var2 = var2 + GlobalStatus.random.nextInt(20000) - 10000;
      var3 = var3 + GlobalStatus.random.nextInt(20000) - 10000;
      int var7 = var6 + GlobalStatus.random.nextInt(20000) - 10000;
      AbstractMesh var4;
      (var4 = AEResourceManager.getGeometryResource(9996)).setRenderLayer(2);
      Object var5 = null;
      var5 = null;
      var5 = new Player(1000.0F, 1, 0, 0, 0);
      PlayerJunk var13;
      (var13 = new PlayerJunk(9996, (Player)var5, var4, var2, var3, var7)).setExplosion(new Explosion(1));
      var13.mainMesh_.rotateEuler(var2, var3, var7);
      var13.setLevel(this);
      return var13;
   }

   private KIPlayer createShip(int var1, int var2, int var3, Waypoint var4) {
      int var5 = var4 != null ? var4.x : 0;
      int var6 = var4 != null ? var4.y : 0;
      int var12 = var4 != null ? var4.z : 0;
      int var7 = GlobalStatus.random.nextInt(40000) - 20000;
      int var8 = GlobalStatus.random.nextInt(40000) - 20000;
      int var9 = GlobalStatus.random.nextInt(40000) - 20000;
      int var14 = var5 + var7;
      int var15 = var6 + var8;
      int var13 = var12 + var9;
      Object var20 = null;
      Explosion var21 = null;
      Object var16 = null;
      int var17 = 20 + AEMath.min(Status.getLevel(), 20) * 15 + (Status.getCurrentCampaignMission() << 2);
      int var10 = 40 + AEMath.min(Status.getLevel(), 20) * 5;
      int var11 = 15000;
      if (var2 == 1) {
         var17 <<= 2;
         var10 *= 3;
         var11 = 15000 * 3;
         if (var3 == ShipIds.TERRAN_BATTLESHIP) {
            var17 *= 5;
         }
      }

      Player var18;
      (var18 = new Player(2000.0F, var17, 1, 1, 0)).setEmpData(var10, var11);
      switch (var2) {
         case 0:
            var20 = new PlayerFighter(var3, var1, var18, null, var14, var15, var13);
            var21 = new Explosion(1);
            ((KIPlayer)var20).setGroup(Globals.getShipGroup(var3, var1), var3);
            break;
         case 1:
            var20 = new PlayerFixedObject(var3, var1, var18, null, var14, var15, var13);
            BoundingVolume[] var19;
            (var19 = new BoundingVolume[1])[0] = new BoundingAAB(var14, var15, var13, 0, 300, 0, 4000, 4000, 15000);
            ((PlayerFixedObject)var20).setBounds(var19);
            (var21 = new Explosion(1)).setBig();
            ((KIPlayer)var20).setGroup(Globals.getShipGroup(var3, var1), var3);
      }

      ((KIPlayer)var20).setLevel(this);
      ((KIPlayer)var20).setExplosion(var21);
      return (KIPlayer)var20;
   }

   private static Route createRoute(int var0) {
      int[] var3 = new int[var0 * 3];

      for (int var1 = 0; var1 < var3.length; var1 += 3) {
         int var2 = GlobalStatus.random.nextInt(2) == 0 ? 1 : -1;
         var3[var1] = 50000 + GlobalStatus.random.nextInt(30000);
         var3[var1] *= var2;
         var3[var1 + 1] = -10000 + GlobalStatus.random.nextInt(20000);
         if (var1 != 0) {
            var3[var1 + 2] = var3[var1 - 3 + 2] + 50000 + GlobalStatus.random.nextInt(30000);
         } else {
            var3[var1 + 2] = 50000 + GlobalStatus.random.nextInt(30000);
         }
      }

      return new Route(var3);
   }

   private RadioMessage[] createRadioMessages(int var1) {
      this.radioMessages = null;
      switch (var1) {
         case StoryStage.INTRO:
            this.radioMessages = new RadioMessage[22];
            this.radioMessages[0] = new RadioMessage(844, 17, 5, 15000);
            this.radioMessages[1] = new RadioMessage(845, 0, 6, 0);
            this.radioMessages[2] = new RadioMessage(846, 0, 6, 1);
            this.radioMessages[3] = new RadioMessage(847, 10, 6, 2);
            this.radioMessages[4] = new RadioMessage(848, 9, 6, 3);
            this.radioMessages[5] = new RadioMessage(849, 9, 6, 4);
            this.radioMessages[6] = new RadioMessage(850, 11, 6, 5);
            this.radioMessages[7] = new RadioMessage(851, 9, 6, 6);
            this.radioMessages[8] = new RadioMessage(852, 0, 6, 7);
            this.radioMessages[9] = new RadioMessage(854, 0, 9, new int[]{0, 1, 2});
            this.radioMessages[10] = new RadioMessage(855, 0, 6, 9);
            this.radioMessages[11] = new RadioMessage(856, 0, 6, 10);
            this.radioMessages[12] = new RadioMessage(857, 15, 6, 11);
            this.radioMessages[13] = new RadioMessage(858, 0, 6, 12);
            this.radioMessages[14] = new RadioMessage(859, 0, 6, 13);
            this.radioMessages[15] = new RadioMessage(860, 15, 6, 14);
            this.radioMessages[16] = new RadioMessage(861, 0, 6, 15);
            this.radioMessages[17] = new RadioMessage(862, 15, 6, 16);
            this.radioMessages[18] = new RadioMessage(863, 0, 6, 17);
            this.radioMessages[19] = new RadioMessage(864, 0, 6, 18);
            this.radioMessages[20] = new RadioMessage(865, 15, 6, 19);
            this.radioMessages[21] = new RadioMessage(866, 0, 6, 20);
            break;
         case StoryStage.DOCK_VAR_HASTRA:
            this.radioMessages = new RadioMessage[3];
            this.radioMessages[0] = new RadioMessage(867, 2, 5, 10000);
            this.radioMessages[1] = new RadioMessage(868, 2, 6, 0);
            this.radioMessages[2] = new RadioMessage(869, 2, 6, 1);
         case StoryStage.MINE_FIRST_LOAD:
         case StoryStage.DELIVER_FIRST_LOAD:
         case StoryStage.FILL_CARGO_HOLD:
         case StoryStage.RETURN_TO_VAR_HASTRA:
         case StoryStage.EQUIP_SHIP:
         case StoryStage.DOCK_AFTER_DEFENSE:
         case StoryStage.FINISH_TUTORIAL:
         case StoryStage.TRAVEL_TO_KERNSTAL:
         case StoryStage.VISIT_YRDAL_GEDAL:
         case StoryStage.RETURN_TO_KERNSTAL:
         case StoryStage.TAKE_FREELANCE_JOBS:
         case StoryStage.TRAVEL_TO_ALIOTH:
         case StoryStage.DOCK_AT_ALIOTH:
         case StoryStage.REACH_SUTTNAR:
         case StoryStage.REACH_KAPPA:
         case StoryStage.EQUIP_EMP_BOMB:
         case StoryStage.DOCK_AT_KAPPA:
         case StoryStage.TRAVEL_TO_THYNOME:
         case StoryStage.WAIT_IN_VOID:
         case StoryStage.RETURN_TO_SAHI:
         case StoryStage.DELIVER_REMAINS:
         case StoryStage.ENTER_DIMA_WORMHOLE:
         case StoryStage.RETURN_TO_DIMA:
         case StoryStage.REPORT_TO_ALIOTH:
         case StoryStage.RETURN_TO_THYNOME:
         case StoryStage.COLLECT_VOID_ESSENCE:
         case StoryStage.MEET_BRENT_AT_NEHMA:
         case StoryStage.TRAVEL_TO_GAKKRR:
         case StoryStage.BAKKA_KILL_CONTEST:
         case StoryStage.LEAVE_BAKKA:
         case StoryStage.RETURN_TO_NEHMA:
         default:
            break;
         case StoryStage.DEFEND_VAR_HASTRA:
            this.radioMessages = new RadioMessage[2];
            this.radioMessages[0] = new RadioMessage(909, 2, 16, 0);
            this.radioMessages[1] = new RadioMessage(910, 0, 6, 0);
            break;
         case StoryStage.MEET_TERRAN_CONVOY:
            this.radioMessages = new RadioMessage[4];
            this.radioMessages[0] = new RadioMessage(968, 18, 5, 6000);
            this.radioMessages[1] = new RadioMessage(969, 0, 20, 2);
            this.radioMessages[2] = new RadioMessage(970, 0, 6, 1);
            this.radioMessages[3] = new RadioMessage(971, 18, 6, 2);
            break;
         case StoryStage.DEFEND_ALIOTH:
            this.radioMessages = new RadioMessage[2];
            this.radioMessages[0] = new RadioMessage(983, 19, 5, 6000);
            this.radioMessages[1] = new RadioMessage(984, 0, 6, 0);
            break;
         case StoryStage.RESCUE_BOYLE:
            this.radioMessages = new RadioMessage[3];
            this.radioMessages[0] = new RadioMessage(1018, 14, 8, 0);
            this.radioMessages[1] = new RadioMessage(1019, 0, 6, 0);
            this.radioMessages[2] = new RadioMessage(1020, 14, 21, 0);
            break;
         case StoryStage.SALVAGE_AT_SAHI:
            this.radioMessages = new RadioMessage[2];
            this.radioMessages[0] = new RadioMessage(1047, 6, 22, 3);
            this.radioMessages[1] = new RadioMessage(1048, 6, 6, 0);
            break;
         case StoryStage.SURVIVE_VOID_SCAN:
            this.radioMessages = new RadioMessage[5];
            this.radioMessages[0] = new RadioMessage(1073, 0, 23, 0);
            this.radioMessages[1] = new RadioMessage(1074, 0, 6, 0);
            this.radioMessages[2] = new RadioMessage(1075, 0, 6, 1);
            this.radioMessages[3] = new RadioMessage(1076, 19, 5, 120000);
            this.radioMessages[4] = new RadioMessage(1077, 0, 6, 3);
            break;
         case StoryStage.INTERCEPT_CONVOY:
            this.radioMessages = new RadioMessage[1];
            this.radioMessages[0] = new RadioMessage(1146, 21, 5, 5000);
            break;
         case StoryStage.FIND_WORMHOLE:
            this.radioMessages = new RadioMessage[2];
            this.radioMessages[0] = new RadioMessage(1163, 7, 12, 0);
            this.radioMessages[1] = new RadioMessage(1164, 0, 24, 0);
            break;
         case StoryStage.ATTACK_MOTHERSHIP:
            this.radioMessages = new RadioMessage[1];
            this.radioMessages[0] = new RadioMessage(1163, 7, 12, 0);
      }

      return this.radioMessages;
   }

   public final PlayerEgo getPlayer() {
      return this.ego;
   }

   public final KIPlayer[] getEnemies() {
      return this.ships;
   }

   public final KIPlayer[] getLandmarks() {
      return this.stationaries;
   }

   public final KIPlayer[] getAsteroids() {
      return this.asteroids;
   }

   public final Waypoint getAsteroidWaypoint() {
      return this.asteroidsWaypoint;
   }

   public final Route getPlayerRoute() {
      return this.missionRoute;
   }

   public final void setPlayerRoute(Route var1) {
      this.missionRoute = null;
   }

   public final void flashScreen(int var1) {
      if (this.flashType < 3 || this.flashIntensity <= this.lastFlashDuration >> 1) {
         this.exploding_ = true;
         this.flashType = var1;
         this.lastFlashDuration = var1 >= 3 ? 10000 : (var1 == 1 ? 7000 : 2000);
         this.flashIntensity = this.lastFlashDuration;
         if (var1 == 3) {
            this.explosionR = 255.0F;
            this.explosionG = 255.0F;
            this.explosionB = 255.0F;
            this.ego.hit();
         } else if (var1 == 2) {
            this.explosionR = bgR * 1.5F;
            this.explosionG = bgG * 1.5F;
            this.explosionB = bgB * 1.5F;
         } else if (var1 == 4) {
            this.explosionR = 0.0F;
            this.explosionG = 0.0F;
            this.explosionB = 255.0F;
         } else {
            float var2 = var1 == 1 ? 8.0F : 5.0F;
            this.explosionR = AEMath.max(10, AEMath.min(255, (int)(bgR * var2)));
            this.explosionG = AEMath.max(10, AEMath.min(255, (int)(bgG * var2)));
            this.explosionB = AEMath.max(10, AEMath.min(255, (int)(bgB * var2)));
         }
      }
   }

   public final void enemyDied(boolean var1) {
      this.enemiesIntact--;
      this.enemiesDestroyed++;
      if (!var1) {
         Status.incKills();
         this.egoScore++;
      } else {
         this.challengerScore++;
      }

      this.flashScreen(1);
   }

   public final void junkDied() {
      Status.destroyedJunk++;
      this.enemiesIntact--;
   }

   public final void friendDied() {
      this.friendsAlive--;
   }

   public static void wingmanDied(int var0) {
      if (Status.wingmenNames.length > 1) {
         Status.wingmenNames[var0] = null;
         String[] var3 = new String[Status.wingmenNames.length - 1];
         int var1 = 0;

         for (int var2 = 0; var2 < Status.wingmenNames.length; var2++) {
            if (Status.wingmenNames[var2] != null) {
               var3[var1++] = Status.wingmenNames[var2];
            }
         }

         Status.wingmenNames = var3;
      } else {
         Status.wingmenNames = null;
         Status.wingmanFace = null;
      }
   }

   public final void asteroidDied() {
      this.asteroidsIntact--;
   }

   public final int unknown7f9_() {
      return 0;
   }

   public final int getEnemiesLeft() {
      return this.enemiesIntact;
   }

   public final int getFriendsLeft() {
      return this.friendsAlive;
   }

   public final RadioMessage[] getMessages() {
      return this.radioMessages;
   }

   public final int getTimeLimit() {
      return this.timeLimit;
   }

   public final StarSystem getStarSystem() {
      return this.starSystem;
   }

   public final boolean isInAsteroidCenterRange(AEVector3D var1) {
      return this.asteroidField.outerCollide_(var1.x, var1.y, var1.z);
   }

   public final boolean collideStream(AEVector3D var1) {
      return this.stationaries[1] != null ? this.stationaries[1].outerCollide(var1.x, var1.y, var1.z) : false;
   }

   public final boolean collideStation(AEVector3D var1) {
      return this.stationaries != null && this.stationaries[0] != null && !Status.inEmptyOrbit()
         ? this.stationaries[0].outerCollide(var1.x, var1.y, var1.z)
         : false;
   }

   public final void render(long var1) {
      if (this.exploding_) {
         GlobalStatus.graphics.setColor((int)this.explosionR, (int)this.explosionG, (int)this.explosionB);
      } else {
         GlobalStatus.graphics.setColor(bgR, bgG, bgB);
      }

      GlobalStatus.graphics.fillRect(0, 0, GlobalStatus.screenWidth, GlobalStatus.screenHeight);
      this.starSystem.render_();
      GlobalStatus.renderer.drawNodeInVF(this.skybox);
      if (this.egoGuns != null) {
         for (int var3 = 0; var3 < this.egoGuns.length; var3++) {
            this.egoGuns[var3].render();
         }
      }

      if (this.enemyGuns != null) {
         for (int var4 = 0; var4 < this.enemyGuns.length; var4++) {
            this.enemyGuns[var4].render();
         }
      }

      if (this.ships != null) {
         for (int var5 = 0; var5 < this.ships.length; var5++) {
            this.ships[var5].update(var1);
            this.ships[var5].appendToRender();
         }
      }

      if (this.asteroids != null) {
         for (int var6 = 0; var6 < this.asteroids.length; var6++) {
            this.asteroids[var6].update(var1);
            this.asteroids[var6].appendToRender();
         }
      }

      if (this.stationaries != null) {
         for (int var7 = 0; var7 < this.stationaries.length; var7++) {
            if (this.stationaries[var7] != null) {
               this.stationaries[var7].update(var1);
               this.stationaries[var7].appendToRender();
            }
         }
      }

      this.starSystem.renderSunStreak__();
   }

   public final void renderRockets_() {
      this.starSystem.render2D();
      if (this.egoGuns != null) {
         for (int var1 = 0; var1 < this.egoGuns.length; var1++) {
            if (this.egoGuns[var1] instanceof RocketGun) {
               ((RocketGun)this.egoGuns[var1]).renderRocket_();
            }
         }
      }
   }

   public final void render2(long var1) {
      GlobalStatus.graphics.setColor(bgR, bgG, bgB);
      GlobalStatus.graphics.fillRect(0, 0, GlobalStatus.screenWidth, GlobalStatus.screenHeight);
      this.starSystem.render_();
      GlobalStatus.renderer.drawNodeInVF(this.skybox);
      if (this.egoGuns != null) {
         for (int var3 = 0; var3 < this.egoGuns.length; var3++) {
            this.egoGuns[var3].render();
         }
      }

      if (this.enemyGuns != null) {
         for (int var4 = 0; var4 < this.enemyGuns.length; var4++) {
            this.enemyGuns[var4].render();
         }
      }

      if (this.ships != null) {
         for (int var5 = 0; var5 < this.ships.length; var5++) {
            this.ships[var5].appendToRender();
         }
      }

      if (this.asteroids != null) {
         for (int var6 = 0; var6 < this.asteroids.length; var6++) {
            this.asteroids[var6].appendToRender();
         }
      }

      if (this.stationaries != null) {
         for (int var7 = 0; var7 < this.stationaries.length; var7++) {
            if (this.stationaries[var7] != null) {
               this.stationaries[var7].appendToRender();
            }
         }
      }

      this.starSystem.renderSunStreak__();
   }

   public final void updateOrbit_(long var1) {
      if (Status.inAlienOrbit() && GlobalStatus.random.nextInt(25) == 0) {
         this.flashScreen(2);
      }

      if (this.exploding_) {
         this.flashIntensity = (int)(this.flashIntensity - var1);
         if (this.flashIntensity < 0) {
            this.exploding_ = false;
         }

         float var3 = (float)this.flashIntensity / this.lastFlashDuration;
         this.explosionR = AEMath.max((float)bgR, this.explosionR * var3);
         this.explosionG = AEMath.max((float)bgG, this.explosionG * var3);
         this.explosionB = AEMath.max((float)bgB, this.explosionB * var3);
      }

      if (Status.getMission() == null || Status.getMission().isEmpty()) {
         int var4 = (int)var1;
         Level var8 = this;
         this.commonRespawnTick += var4;
         this.jumperRespawnTick += var4;
         if (this.jumperRespawnTick > 20000) {
            this.jumperRespawnTick = 0;
            if (this.ships != null) {
               for (int var12 = 0; var12 < var8.ships.length; var12++) {
                  KIPlayer var5;
                  if ((var5 = var8.ships[var12]).isJumper() && var5.isDead() && !var5.player.isActive()) {
                     var5.revive();
                     if (var12 < var8.localFightersCnt + var8.jumperCnt) {
                        ((PlayerFighter)var5).setPosition(0, 0, 0);
                     } else {
                        ((PlayerFixedObject)var5).setPosition(10000, 0, -70000);
                     }
                     break;
                  }
               }
            }
         }

         if (var8.commonRespawnTick > 40000) {
            var8.commonRespawnTick = 0;
            int var13 = 0;
            if (var8.raidersCnt > 0 && var8.ships != null) {
               for (int var16 = 0; var16 < var8.ships.length; var16++) {
                  if (var16 >= var8.ships.length - var8.raidersCnt
                     && !var8.ships[var16].isWingman()
                     && var8.ships[var16].isDead()
                     && !var8.ships[var16].player.isActive()) {
                     var13++;
                  }
               }
            }

            if (var8.ships != null) {
               boolean var17 = false;

               for (int var6 = 0; var6 < var8.ships.length; var6++) {
                  KIPlayer var7 = var8.ships[var6];
                  if ((
                        var8.localFightersCnt > 0 && var6 < var8.localFightersCnt
                           || var8.jumperCnt > 0 && var6 < var8.localFightersCnt + var8.jumperCnt && var6 > var8.localFightersCnt
                     )
                     && var7.isDead()
                     && !var7.player.isActive()) {
                     var7.revive();
                     ((PlayerFighter)var7).setPosition(0, 0, 0);
                  }

                  if (var13 >= 2
                     && var8.raidWavesCounter < 2
                     && var8.raidersCnt > 0
                     && var6 >= var8.ships.length - var8.raidersCnt
                     && var7.isDead()
                     && !var7.player.isActive()) {
                     var17 = true;
                     var7.revive();
                     ((PlayerFighter)var7).setPosition(var7.targetX, var7.targetY, var8.ego.getPosition().z + 40000);
                  }
               }

               if (var17) {
                  var8.raidWavesCounter++;
               }
            }
         }
      }

      if (Status.getStation().isAttackedByAliens() || Status.inAlienOrbit()) {
         int var14 = (int)var1;
         Level var9 = this;
         this.alienRespawnTick += var14;
         if (this.alienRespawnTick > 40000) {
            this.alienRespawnTick = 0;
            if (this.ships != null) {
               for (int var15 = 0; var15 < var9.ships.length; var15++) {
                  KIPlayer var18;
                  if ((var18 = var9.ships[var15]).race == 9 && var18.isDead() && !var18.player.isActive()) {
                     var18.revive();
                     PlayerFighter var10000;
                     int var10001;
                     int var10002;
                     int var10003;
                     if (!Status.inAlienOrbit() && Status.getStation().isAttackedByAliens()) {
                        var10000 = (PlayerFighter)var18;
                        var10001 = var9.stationaries[3].getPosition(var9.tempVec).x - 10000 + GlobalStatus.random.nextInt(20000);
                        var10002 = var9.stationaries[3].getPosition(var9.tempVec).y - 10000 + GlobalStatus.random.nextInt(20000);
                        var10003 = var9.stationaries[3].getPosition(var9.tempVec).z - 10000 + GlobalStatus.random.nextInt(20000);
                     } else {
                        var10000 = (PlayerFighter)var18;
                        var10001 = var9.ego.getPosition().x - 30000 + GlobalStatus.random.nextInt(60000);
                        var10002 = var9.ego.getPosition().y - 30000 + GlobalStatus.random.nextInt(60000);
                        var10003 = var9.ego.getPosition().z + GlobalStatus.random.nextInt(2) == 0 ? 30000 : -30000;
                     }

                     var10000.setPosition(var10001, var10002, var10003);
                  }
               }
            }
         }
      }

      if (this.egoGuns != null) {
         for (int var10 = 0; var10 < this.egoGuns.length; var10++) {
            ((AbstractGun)this.egoGuns[var10]).update(var1);
         }
      }

      if (this.enemyGuns != null) {
         for (int var11 = 0; var11 < this.enemyGuns.length; var11++) {
            ((AbstractGun)this.enemyGuns[var11]).update(var1);
         }
      }
   }

   public final boolean checkObjective(int var1) {
      return this.successObjective != null ? this.successObjective.achieved(var1) : false;
   }

   public final void stealFriendCargo() {
      this.stolenFromFriend = true;
   }

   public final boolean friendCargoWasStolen() {
      return this.stolenFromFriend;
   }

   public final void removeObjectives() {
      this.successObjective = null;
      this.failObjective_ = null;
   }

   public final AbstractMesh[] getPlayerGuns_() {
      return this.egoGuns;
   }

   public final boolean checkGameOver(int var1) {
      return this.failObjective_ != null ? this.failObjective_.achieved(var1) : false;
   }

   private void createRadioMessage(boolean var1, int var2) {
      if (this.ego != null && this.ego.radio != null && Status.getMission().isEmpty()) {
         this.radioMessages = new RadioMessage[1];
         var2 = var2 == 2 ? 24 : (var2 == 0 ? 23 : (var2 == 3 ? 21 : 22));
         int firstMessage = var1 ? 250 : 247;
         short messageId = (short)(firstMessage + GlobalStatus.random.nextInt(3));
         this.radioMessages[0] = new RadioMessage(messageId, var2, 5, 0);
         this.ego.radio.setMessages(this.radioMessages);
         this.ego.radio.showMessage();
      }
   }

   public final void alarmAllFriends(int var1, boolean var2) {
      if (this.ships != null) {
         for (int var3 = 0; var3 < this.ships.length; var3++) {
            if (this.ships[var3].race == var1) {
               this.ships[var3].player.setAlwaysEnemy(true);
            }
         }
      }

      if (!this.localsAlarmed && var2) {
         this.localsAlarmed = true;
         this.createRadioMessage(true, var1);
      }
   }

   public final void friendTurnedEnemy(int var1) {
      if (!this.friendlyFireAlerted) {
         this.friendlyFireAlerted = true;
         this.createRadioMessage(false, var1);
      }
   }

   public final void onRelease() {
      AEResourceManager.initGeometryTranforms();
      AEResourceManager.releaseGeometry();
      if (this.stationaries != null) {
         for (int var1 = 0; var1 < this.stationaries.length; var1++) {
            if (this.stationaries[var1] != null) {
               this.stationaries[var1].OnRelease();
               this.stationaries[var1] = null;
            }
         }
      }

      this.stationaries = null;
      if (this.gunSparks != null) {
         this.gunSparks.OnRelease();
      }

      this.gunSparks = null;
      if (this.missilesSparks != null) {
         this.missilesSparks.OnRelease();
      }

      this.missilesSparks = null;
      if (this.egoGuns != null) {
         for (int var2 = 0; var2 < this.egoGuns.length; var2++) {
            this.egoGuns[var2].OnRelease();
         }
      }

      this.egoGuns = null;
      if (this.enemyGuns != null) {
         for (int var3 = 0; var3 < this.enemyGuns.length; var3++) {
            this.enemyGuns[var3].OnRelease();
         }
      }

      this.enemyGuns = null;
      if (this.ego != null) {
         this.ego.OnRelease();
      }

      this.ego = null;
      if (this.ships != null) {
         for (int var4 = 0; var4 < this.ships.length; var4++) {
            this.ships[var4].OnRelease();
         }
      }

      this.ships = null;
      if (this.missionRoute != null) {
         this.missionRoute.onRelease();
      }

      this.missionRoute = null;
      if (this.kamikazePath != null) {
         this.kamikazePath.onRelease();
      }

      this.kamikazePath = null;
      if (this.enemyRoute_ != null) {
         this.enemyRoute_.onRelease();
      }

      this.enemyRoute_ = null;
      this.radioMessages = null;
      this.successObjective = null;
      this.failObjective_ = null;
      this.spaceCreationStep__ = 0;
      System.gc();
   }
}
