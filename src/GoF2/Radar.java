package GoF2;

import AE.AEFile;
import AE.AbstractMesh;
import AE.Camera;
import AE.GlobalStatus;
import AE.TargetFollowCamera;
import AE.Vec3f;
import AE.Math.AEMath;
import AE.Math.AEVector3D;
import AE.Math.Matrix;
import AE.PaintCanvas.Font;
import AE.PaintCanvas.ImageFactory;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import javax.microedition.lcdui.game.Sprite;

public final class Radar {
   private int[] asteroidsInFront;
   private Image lockonEnemy;
   private Image radarIconEnemy;
   private Image hudLockOnFriend;
   private Image hudRadarIconFriend;
   private Image lockonWaypoint;
   private Image lockonNeutral;
   private Image radarIconNeutral2;
   private Image bracketEnemyFar;
   private Image bracketFriendFar;
   private Image lockonWaypoint2;
   private Image radarIconNeutral;
   private Image radarIconEnemyLock;
   private Image radarIconFriendLock;
   private Image radarIconNeutralLock;
   private Image bracketBox;
   private Image crate;
   private Image asteroid;
   private Image spacejunk;
   private Image crateVoid;
   private Image vortex;
   private Image waypoint;
   private Image mapJumpgate;
   private Image sideMission;
   private Image mainMission;
   private Sprite logosSmall;
   private Sprite scanProcessAnim;
   private Sprite meteorClass;
   private Sprite bars;
   private int screenProjectionX;
   private int screenProjectionY;
   private int elipsoidCenterX;
   private int elipsoidCenterY;
   private int elipsoidWidth;
   private int elipsoidHeight;
   private boolean inViewFrustum;
   private KIPlayer[] enemies;
   private KIPlayer[] landmarks;
   private KIPlayer[] asteroids;
   private AbstractMesh[] planets;
   private Route playerRoute;
   private Level level;
   private Matrix camInvMatrix = new Matrix();
   private AEVector3D tempCameraSpacePos = new AEVector3D();
   private AEVector3D tempPos = new AEVector3D();
   private AEVector3D playerPos = new AEVector3D();
   private AEVector3D tempContextPosition = new AEVector3D();
   private Vec3f floatVector = new Vec3f();
   private int enemyArmorBarHeight;
   private String[] stationaryPlayersNames = new String[4];
   private String closestStatPlayerDistanceVisible;
   private int enemyScanPassedTime;
   private int asteroidScanPassedTime;
   private int planetScanPassedTime;
   private int landmarkScanPassedTime;
   public KIPlayer contextShip;
   private KIPlayer targetedPlayer;
   private KIPlayer contextAsteroid;
   private KIPlayer targetedAsteroid;
   private AbstractMesh contextPlanet;
   public AbstractMesh targetedPlanet;
   public KIPlayer tractorBeamTarget;
   public KIPlayer contextLandmark;
   public KIPlayer targetedLandmark;
   public boolean draw;
   private boolean onPlanetCourse_;
   private int targetedPlanetLocalIndex;
   private boolean showCargo;
   private boolean showAasteroids;
   private boolean scanerPresent;
   private boolean drillPresent;
   private boolean tractorBeamPresent;
   private boolean tractorBeamAutomatic;
   private boolean pastIntro;
   private int tractorBeamScanTime;
   private int scanTime;
   private int activeEnemyEnemiesCount;

   public Radar(Level var1) {
      this.level = var1;
      this.elipsoidCenterX = GlobalStatus.screenWidth / 2;
      this.elipsoidCenterY = GlobalStatus.screenHeight / 2;
      this.elipsoidWidth = (this.elipsoidCenterX - 5) * (this.elipsoidCenterX - 5);
      this.elipsoidHeight = (this.elipsoidCenterY - 20) * (this.elipsoidCenterY - 20);
      this.stationaryPlayersNames[0] = (Status.inAlienOrbit() ? GlobalStatus.gameText.getText(238) : Status.getStation().getName())
         + " "
         + GlobalStatus.gameText.getText(40);
      this.stationaryPlayersNames[1] = GlobalStatus.gameText.getText(271);
      this.stationaryPlayersNames[2] = "";
      this.stationaryPlayersNames[3] = GlobalStatus.gameText.getText(269);
      AbstractMesh[] var5;
      if ((var5 = var1.getPlayerGuns_()) != null) {
         for (int var2 = 0; var2 < var5.length; var2++) {
            if (var5[var2] instanceof RocketGun) {
               ((RocketGun)var5[var2]).setRadar(this);
            }
         }
      }

      try {
         String var6 = "/data/interface/hud_lockon_neutral.png";
         this.lockonNeutral = AEFile.loadImage("/data/interface/hud_lockon_neutral.png", true);
         String var7 = "/data/interface/hud_radaricon_neutral.png";
         this.radarIconNeutral2 = AEFile.loadImage("/data/interface/hud_radaricon_neutral.png", true);
         String var8 = "/data/interface/hud_radaricon_neutral_lock.png";
         this.radarIconNeutralLock = AEFile.loadImage("/data/interface/hud_radaricon_neutral_lock.png", true);
         String var9 = "/data/interface/hud_lockon_enemy.png";
         this.lockonEnemy = AEFile.loadImage("/data/interface/hud_lockon_enemy.png", true);
         String var10 = "/data/interface/hud_radaricon_enemy.png";
         this.radarIconEnemy = AEFile.loadImage("/data/interface/hud_radaricon_enemy.png", true);
         String var11 = "/data/interface/hud_radaricon_enemy_lock.png";
         this.radarIconEnemyLock = AEFile.loadImage("/data/interface/hud_radaricon_enemy_lock.png", true);
         String var12 = "/data/interface/hud_lockon_friend.png";
         this.hudLockOnFriend = AEFile.loadImage("/data/interface/hud_lockon_friend.png", true);
         String var13 = "/data/interface/hud_radaricon_friend.png";
         this.hudRadarIconFriend = AEFile.loadImage("/data/interface/hud_radaricon_friend.png", true);
         String var14 = "/data/interface/hud_radaricon_friend_lock.png";
         this.radarIconFriendLock = AEFile.loadImage("/data/interface/hud_radaricon_friend_lock.png", true);
         String var15 = "/data/interface/hud_lockon_waypoint.png";
         this.lockonWaypoint = AEFile.loadImage("/data/interface/hud_lockon_waypoint.png", true);
         String var16 = "/data/interface/hud_lockon_waypoint.png";
         this.lockonWaypoint2 = AEFile.loadImage("/data/interface/hud_lockon_waypoint.png", true);
         String var17 = "/data/interface/hud_radaricon_neutral.png";
         this.radarIconNeutral = AEFile.loadImage("/data/interface/hud_radaricon_neutral.png", true);
         String var18 = "/data/interface/hud_bars.png";
         Image var37 = AEFile.loadImage("/data/interface/hud_bars.png", true);
         this.bars = new Sprite(var37, 2, var37.getHeight());
         String var19 = "/data/interface/logos_small.png";
         Image var20 = AEFile.loadImage("/data/interface/logos_small.png", true);
         this.logosSmall = new Sprite(var20, var20.getHeight(), var20.getHeight());
         this.logosSmall.defineReferencePixel(var20.getHeight(), var20.getHeight());
         String var21 = "/data/interface/bracket_enemy_far.png";
         this.bracketEnemyFar = AEFile.loadImage("/data/interface/bracket_enemy_far.png", true);
         String var22 = "/data/interface/bracket_friend_far.png";
         this.bracketFriendFar = AEFile.loadImage("/data/interface/bracket_friend_far.png", true);
         String var23 = "/data/interface/bracket_box.png";
         this.bracketBox = AEFile.loadImage("/data/interface/bracket_box.png", true);
         String var24 = "/data/interface/hud_crate.png";
         this.crate = AEFile.loadImage("/data/interface/hud_crate.png", true);
         String var25 = "/data/interface/hud_spacejunk.png";
         this.spacejunk = AEFile.loadImage("/data/interface/hud_spacejunk.png", true);
         String var26 = "/data/interface/hud_asteroid.png";
         this.asteroid = AEFile.loadImage("/data/interface/hud_asteroid.png", true);
         String var27 = "/data/interface/hud_crate_void.png";
         this.crateVoid = AEFile.loadImage("/data/interface/hud_crate_void.png", true);
         String var28 = "/data/interface/hud_vortex.png";
         this.vortex = AEFile.loadImage("/data/interface/hud_vortex.png", true);
         String var29 = "/data/interface/hud_waypoint.png";
         this.waypoint = AEFile.loadImage("/data/interface/hud_waypoint.png", true);
         String var30 = "/data/interface/menu_map_jumpgate.png";
         this.mapJumpgate = AEFile.loadImage("/data/interface/menu_map_jumpgate.png", true);
         String var31 = "/data/interface/hud_scanprocess_anim_png24.png";
         Image var32 = AEFile.loadImage("/data/interface/hud_scanprocess_anim_png24.png", true);
         this.scanProcessAnim = new Sprite(var32, var32.getHeight(), var32.getHeight());
         this.scanProcessAnim.defineReferencePixel(var32.getHeight() / 2, var32.getHeight() / 2);
         String var33 = "/data/interface/hud_meteor_class.png";
         Image var34 = AEFile.loadImage("/data/interface/hud_meteor_class.png", true);
         this.meteorClass = new Sprite(var34, 11, 11);
         this.meteorClass.defineReferencePixel(11, 11);
         Item var35 = Status.getShip().getFirstEquipmentOfSort(ItemType.MINING_DRILL);
         Item var38 = Status.getShip().getFirstEquipmentOfSort(ItemType.SCANNER);
         Item var3 = Status.getShip().getFirstEquipmentOfSort(ItemType.TRACTOR_BEAM);
         this.drillPresent = var35 != null;
         if (var38 != null) {
            this.scanerPresent = true;
            this.showCargo = var38.getAttribute(Item.ATTR_SHOW_CARGO) == 1;
            this.showAasteroids = var38.getAttribute(Item.ATTR_SHOW_CLASS_A) == 1;
            this.scanTime = var38.getAttribute(Item.ATTR_SCANNER_SCAN_MS);
         } else {
            this.scanerPresent = false;
            this.showCargo = false;
            this.showAasteroids = false;
            this.scanTime = 8000;
         }

         if (var3 != null) {
            this.tractorBeamPresent = true;
            this.tractorBeamAutomatic = var3.getAttribute(Item.ATTR_BEAM_AUTOMATIC) == 1;
            this.tractorBeamScanTime = var3.getAttribute(Item.ATTR_BEAM_SCAN_MS);
         } else {
            this.tractorBeamPresent = false;
            this.tractorBeamScanTime = 0;
            this.tractorBeamAutomatic = false;
         }

         this.pastIntro = Status.getCurrentCampaignMission() > StoryStage.INTRO;
         this.activeEnemyEnemiesCount = 0;
         this.draw = true;
         this.asteroidsInFront = new int[5];

         for (int var36 = 0; var36 < this.asteroidsInFront.length; var36++) {
            this.asteroidsInFront[var36] = -1;
         }
      } catch (Exception var4) {
         var4.printStackTrace();
      }
   }

   public final void OnRelease() {
      this.enemies = null;
      this.landmarks = null;
      this.playerRoute = null;
      this.level = null;
      this.playerPos = null;
      this.tempContextPosition = null;
      this.tempCameraSpacePos = null;
   }

   private void elipsoidIntersect(Camera var1, AEVector3D var2) {
      this.tempPos.set(var2);
      this.tempCameraSpacePos = var1.getInverseTransform(this.camInvMatrix).transformVector2(this.tempPos, this.tempCameraSpacePos);
      this.tempCameraSpacePos.y = -this.tempCameraSpacePos.y;
      this.tempCameraSpacePos.z = -this.tempCameraSpacePos.z;
      var1.getScreenPosition(this.tempPos);
      this.screenProjectionX = this.tempPos.x;
      this.screenProjectionY = this.tempPos.y;
      this.inViewFrustum = this.screenProjectionX <= GlobalStatus.screenWidth
         && this.screenProjectionX >= 0
         && this.screenProjectionY <= GlobalStatus.screenHeight
         && this.screenProjectionY >= 0;
      if (this.tempCameraSpacePos.z < 0 || !this.inViewFrustum) {
         AEVector3D var3 = this.tempCameraSpacePos;
         int var4 = this.screenProjectionY;
         int var10 = this.screenProjectionX;
         float var5 = this.elipsoidCenterX - var10;
         float var6 = this.elipsoidCenterY + -10 - var4;
         float var8;
         if ((var8 = var5 * var5 / this.elipsoidWidth + var6 * var6 / this.elipsoidHeight) >= 0.0F) {
            float var7 = AEMath.sqrt((long)(var8 * 4096.0F)) / 4096.0F;
            float var9 = (var8 - var7) / var8;
            if (0.0F <= var9 && var9 <= 1.0F) {
               var3.x = (int)(var10 + var5 * var9);
               var3.y = (int)(var4 + var6 * var9);
            }
         }

         this.tempCameraSpacePos = var3;
         this.screenProjectionX = this.tempCameraSpacePos.x;
         this.screenProjectionY = this.tempCameraSpacePos.y;
      }
   }

   private void elipsoidIntersect(Camera var1, KIPlayer var2) {
      this.elipsoidIntersect(var1, var2.getPosition(this.tempPos));
   }

   public final void draw(Player var1, Camera var2, TargetFollowCamera var3, Hud var4, int var5) {
      if (this.draw) {
         Mission var6;
         boolean var22 = !(var6 = Status.getMission()).isEmpty() && var6.getType() != 11 && var6.getType() != 0;
         boolean var7 = this.level.getPlayer().isLookingBack();
         boolean var8 = Status.inAlienOrbit();
         this.enemies = this.level.getEnemies();
         this.landmarks = this.level.getLandmarks();
         this.playerRoute = this.level.getPlayerRoute();
         this.asteroids = this.level.getAsteroids();
         this.planets = this.level.getStarSystem().getPlanets();
         if (!var8) {
            this.onPlanetCourse_ = this.level.getPlayer().goingToPlanet()
               && !this.level.getPlayer().isDockingToPlanet()
               && this.level.getPlayer().getAutoPilotTarget()
                  == this.level.getStarSystem().getPlanetTargets()[Status.getSystem()
                     .getStationEnumIndex(Status.getSystem().getStations()[this.targetedPlanetLocalIndex])];
         } else {
            this.onPlanetCourse_ = this.level.getPlayer().goingToPlanet() && !this.level.getPlayer().isDockingToPlanet();
         }

         if (this.playerRoute != null && this.playerRoute.getDockingTarget_() != null) {
            this.elipsoidIntersect(var2, this.playerRoute.getDockingTarget_());
            this.closestStatPlayerDistanceVisible = this.calcDistance(
               this.playerRoute.getDockingTarget_().x, this.playerRoute.getDockingTarget_().y, this.playerRoute.getDockingTarget_().z, var1
            );
            if (this.inViewFrustum) {
               GlobalStatus.graphics.drawImage(this.lockonWaypoint, this.screenProjectionX, this.screenProjectionY, 3);
               Font.drawString(this.closestStatPlayerDistanceVisible, this.screenProjectionX - 8, this.screenProjectionY + 8, 1);
            } else if (this.scanerPresent) {
               GlobalStatus.graphics.drawImage(this.waypoint, this.screenProjectionX, this.screenProjectionY, 3);
            }
         }

         boolean var9 = this.targetedAsteroid != null || this.tractorBeamTarget != null || this.targetedPlanet != null;
         boolean var10 = false;
         if (this.landmarks != null) {
            for (int var11 = 0; var11 < this.landmarks.length; var11++) {
               if (var11 != 2 && this.landmarks[var11] != null && this.landmarks[var11].isVisible()) {
                  this.elipsoidIntersect(var2, this.landmarks[var11]);
                  if (this.inViewFrustum) {
                     if (!var9 && !var10 && !var7 && var11 != 3) {
                        int var12 = Crosshair.screenPos.x - 30;
                        int var13 = Crosshair.screenPos.y - 30;
                        if (this.screenProjectionX > var12
                           && this.screenProjectionX < var12 + 60
                           && this.screenProjectionY > var13
                           && this.screenProjectionY < var13 + 60) {
                           if (this.contextLandmark != this.landmarks[var11]) {
                              this.landmarkScanPassedTime = 0;
                           }

                           this.contextLandmark = this.landmarks[var11];
                           var10 = true;
                        }
                     }

                     this.playerPos = var1.getPosition(this.playerPos);
                     this.tempContextPosition = this.landmarks[var11].player.getPosition(this.tempContextPosition);
                     if (var11 != 3) {
                        GlobalStatus.graphics.drawImage(this.lockonWaypoint2, this.screenProjectionX, this.screenProjectionY, 3);
                     }

                     Font.drawString(
                        this.stationaryPlayersNames[var11], var11 == 0 ? this.screenProjectionX + 25 : this.screenProjectionX + 5, this.screenProjectionY, 0
                     );
                     if (var11 < 2) {
                        if (var11 == 0 && !var8) {
                           Font.drawString(
                              GlobalStatus.gameText.getText(37) + ": " + Status.getStation().getTecLevel(),
                              var11 == 0 ? this.screenProjectionX + 25 : this.screenProjectionX + 5,
                              this.screenProjectionY + 10,
                              1
                           );
                           this.closestStatPlayerDistanceVisible = this.calcDistance(
                              this.landmarks[var11].targetX, this.landmarks[var11].targetY, this.landmarks[var11].targetZ, var1
                           );
                           Font.drawString(
                              this.closestStatPlayerDistanceVisible,
                              var11 == 0 ? this.screenProjectionX + 25 : this.screenProjectionX + 5,
                              this.screenProjectionY + 20,
                              1
                           );
                        } else {
                           this.closestStatPlayerDistanceVisible = this.calcDistance(
                              this.landmarks[var11].targetX, this.landmarks[var11].targetY, this.landmarks[var11].targetZ, var1
                           );
                           Font.drawString(
                              this.closestStatPlayerDistanceVisible,
                              var11 == 0 ? this.screenProjectionX + 25 : this.screenProjectionX + 5,
                              this.screenProjectionY + 10,
                              1
                           );
                        }
                     }
                  } else if (var11 == 3) {
                     GlobalStatus.graphics.drawImage(this.vortex, this.screenProjectionX, this.screenProjectionY, 3);
                  }
               }
            }

            if (!var7) {
               if (this.targetedLandmark != null) {
                  if (this.targetedLandmark.isDead()) {
                     this.targetedLandmark = null;
                  }

                  this.targetedLandmark = null;
               }

               if (var10 && !this.level.getPlayer().isDockingToAsteroid() && !this.level.getPlayer().isAutoPilot()) {
                  this.landmarkScanPassedTime += var5;
                  if (this.landmarkScanPassedTime > this.scanTime) {
                     this.targetedLandmark = this.contextLandmark;
                  }

                  if (this.landmarkScanPassedTime > 0) {
                     if (this.contextLandmark != null && !this.contextLandmark.equals(this.targetedLandmark)) {
                        this.scanProcessAnim
                           .setFrame((int)((this.scanProcessAnim.getRawFrameCount() - 2) * ((float)this.landmarkScanPassedTime / this.scanTime)));
                        this.scanProcessAnim.setRefPixelPosition(Crosshair.screenPos.x, Crosshair.screenPos.y);
                        this.scanProcessAnim.paint(GlobalStatus.graphics);
                     } else if (Layout.quickClockHigh_()) {
                        this.scanProcessAnim.setFrame(this.scanProcessAnim.getRawFrameCount() - 2);
                        this.scanProcessAnim.setRefPixelPosition(Crosshair.screenPos.x, Crosshair.screenPos.y);
                        this.scanProcessAnim.paint(GlobalStatus.graphics);
                     }
                  }
               } else {
                  if (this.targetedLandmark == null) {
                     this.contextLandmark = null;
                  }

                  this.landmarkScanPassedTime = 0;
               }
            }
         }

         boolean var28 = this.targetedAsteroid != null || this.tractorBeamTarget != null || this.targetedLandmark != null;
         boolean var30 = false;
         if (this.planets != null) {
            for (int var31 = 1; var31 < this.planets.length; var31++) {
               this.elipsoidIntersect(var2, this.planets[var31].getLocalPos(this.tempPos));
               if (this.inViewFrustum) {
                  int[] var33;
                  var8 = (var33 = Status.getSystem().getStations())[var31 - 1] == Status.getStation().getId();
                  boolean var14 = false;
                  if (Status.getSystem().getJumpGateEnumIndex() == var31 - 1 && !var8) {
                     GlobalStatus.graphics.drawImage(this.mapJumpgate, this.screenProjectionX + 10, this.screenProjectionY - 10, 0);
                     var14 = true;
                  }

                  boolean var15 = false;
                  Mission var16 = Status.getCampaignMission();
                  Mission var17 = Status.getFreelanceMission();
                  if (var16 != null && !var16.isEmpty() && var33[var31 - 1] == var16.getTargetStation() && !var8) {
                     if (this.mainMission == null) {
                        this.mainMission = AEFile.loadCryptedImage("/data/interface/menu_map_mainmission.png");
                     }

                     GlobalStatus.graphics.drawImage(this.mainMission, this.screenProjectionX + 10 + (var14 ? 14 : 0), this.screenProjectionY - 10, 0);
                     var15 = true;
                  }

                  if (var17 != null && !var17.isEmpty() && var33[var31 - 1] == var17.getTargetStation() && !var8) {
                     if (this.sideMission == null) {
                        this.sideMission = AEFile.loadCryptedImage("/data/interface/menu_map_sidemission.png");
                     }

                     GlobalStatus.graphics.drawImage(this.sideMission, this.screenProjectionX + 10 + (var14 ? 14 : 0), this.screenProjectionY - 10, 0);
                     var15 = true;
                  }

                  if (!var28 && !var30 && !var7) {
                     int var18 = StarSystem.currentPlanetEnumIndex == var31 ? 100 : 30;
                     int var19 = Crosshair.screenPos.x - (var18 >> 1);
                     int var20 = Crosshair.screenPos.y - (var18 >> 1);
                     if (this.screenProjectionX > var19
                        && this.screenProjectionX < var19 + var18
                        && this.screenProjectionY > var20
                        && this.screenProjectionY < var20 + var18) {
                        if (var31 != StarSystem.currentPlanetEnumIndex) {
                           if (this.contextPlanet != this.planets[var31]) {
                              this.planetScanPassedTime = 0;
                           }

                           this.targetedPlanetLocalIndex = var31 - 1;
                           this.contextPlanet = this.planets[var31];
                           var30 = true;
                        }

                        Font.drawString(
                           Status.getPlanetNames()[var31 - 1],
                           this.screenProjectionX + 10 + (var14 ? 14 : 0) + (var15 ? 14 : 0),
                           this.screenProjectionY - 10,
                           0
                        );
                     }
                  }
               }
            }

            if (!var10 && !var7) {
               if (this.targetedPlanet != null) {
                  this.targetedPlanet = null;
               }

               if (var30 && !this.level.getPlayer().isDockingToAsteroid()) {
                  this.planetScanPassedTime += var5;
                  if (this.planetScanPassedTime > this.scanTime) {
                     if (var22) {
                        var4.hudEvent(21, this.level.getPlayer());
                     } else {
                        this.targetedPlanet = this.contextPlanet;
                        if (this.onPlanetCourse_) {
                           this.level.getPlayer().stopPlanetDock_(var3);
                        }
                     }
                  }

                  if (this.planetScanPassedTime > 0 && !var22) {
                     if (this.contextPlanet != null && !this.contextPlanet.equals(this.targetedPlanet)) {
                        this.scanProcessAnim
                           .setFrame((int)((this.scanProcessAnim.getRawFrameCount() - 2) * ((float)this.planetScanPassedTime / this.scanTime)));
                        this.scanProcessAnim.setRefPixelPosition(Crosshair.screenPos.x, Crosshair.screenPos.y);
                        this.scanProcessAnim.paint(GlobalStatus.graphics);
                     } else if (!this.level.getPlayer().isDockingToPlanet() && Layout.quickClockHigh_()) {
                        this.scanProcessAnim.setFrame(this.scanProcessAnim.getRawFrameCount() - 2);
                        this.scanProcessAnim.setRefPixelPosition(Crosshair.screenPos.x, Crosshair.screenPos.y);
                        this.scanProcessAnim.paint(GlobalStatus.graphics);
                     }
                  }
               } else {
                  if (this.targetedPlanet == null) {
                     this.contextPlanet = null;
                  }

                  this.planetScanPassedTime = 0;
               }
            }
         }

         if (this.targetedPlayer != null && (this.targetedPlayer.isDying() || this.targetedPlayer.isDead())) {
            this.targetedPlayer = null;
            var28 = false;
            this.contextShip = null;
         }

         boolean var32 = false;
         if (this.scanerPresent && this.enemies != null) {
            for (int var34 = 0; var34 < this.enemies.length; var34++) {
               KIPlayer var24;
               if ((var24 = this.enemies[var34]).player.isActive() && (!var24.isDying() || var24.hasCargo)) {
                  this.elipsoidIntersect(var2, var24);
                  boolean var37 = var24.hasCargo && (var24.isDead() || var24.isDying());
                  if (!var24.isDead() && !var24.isDying() || var24.hasCargo) {
                     boolean var40 = var24.equals(this.targetedPlayer);
                     Gun[] var43;
                     if (!var24.isDead() && this.level.getPlayer().player.hasGunOfType(ItemGroup.SECONDARY) && (var43 = this.level.getPlayer().player.guns[ItemGroup.SECONDARY]) != null) {
                        GlobalStatus.graphics.setStrokeStyle(1);

                        for (int var50 = 0; var50 < var43.length; var50++) {
                           Gun var55;
                           if ((var55 = var43[var50]) != null && (var55.subType == ItemType.NUKE || var55.subType == ItemType.EMP_BOMB) && var55.inAir) {
                              this.playerPos.set(var55.projectilesPos[0]);
                              this.tempContextPosition = var24.getPosition(this.tempContextPosition);
                              this.tempContextPosition.subtract(this.playerPos);
                              int var60;
                              if ((var60 = this.tempContextPosition.getLength()) < var55.getMagnitude()) {
                                 float var63;
                                 if ((var63 = (float)var60 / var55.getMagnitude()) > 1.0F) {
                                    var63 = 1.0F;
                                 }

                                 int var21 = 0xFF000000 | (int)(var63 * 255.0F) << 16 | (int)((1.0F - var63) * 255.0F) << 8;
                                 GlobalStatus.graphics.setColor(var21);
                                 GlobalStatus.renderer.getCamera().getScreenPosition(this.playerPos);
                                 this.tempContextPosition.x = this.screenProjectionX;
                                 this.tempContextPosition.y = this.screenProjectionY;
                                 this.tempContextPosition.z = 0;
                                 this.tempContextPosition.subtract(this.playerPos);
                                 this.tempContextPosition.z = 0;
                                 this.tempContextPosition.x <<= 12;
                                 this.tempContextPosition.y <<= 12;
                                 this.tempContextPosition.normalize();
                                 this.tempContextPosition.scale(16);
                                 this.playerPos.add(this.tempContextPosition);
                                 GlobalStatus.graphics.drawLine(this.screenProjectionX, this.screenProjectionY, this.playerPos.x, this.playerPos.y);
                              }
                           }
                        }

                        GlobalStatus.graphics.setStrokeStyle(0);
                     }

                     if (!var24.isAsteroid && !var24.junk && !var37 && var24.player.enemy) {
                        this.activeEnemyEnemiesCount++;
                     }

                     if (!this.inViewFrustum) {
                        if (var37) {
                           GlobalStatus.graphics.drawImage(this.radarIconNeutral, this.screenProjectionX, this.screenProjectionY, 3);
                           GlobalStatus.graphics
                              .drawImage(
                                 this.enemies[var34].junk ? this.spacejunk : (this.enemies[var34].race == 9 ? this.crateVoid : this.crate),
                                 this.screenProjectionX,
                                 this.screenProjectionY,
                                 3
                              );
                        } else {
                           Image var47 = var24.player.enemy
                              ? (var40 ? this.radarIconEnemyLock : this.radarIconEnemy)
                              : (
                                 var24.player.friend
                                    ? (var40 ? this.radarIconFriendLock : this.hudRadarIconFriend)
                                    : (var40 ? this.radarIconNeutralLock : this.radarIconNeutral2)
                              );
                           GlobalStatus.graphics.drawImage(var47, this.screenProjectionX, this.screenProjectionY, 3);
                        }
                     } else {
                        label1125: {
                           this.playerPos = var1.getPosition(this.playerPos);
                           this.tempContextPosition = var24.player.getPosition(this.tempContextPosition);
                           Graphics var10000;
                           Image var10001;
                           if (this.playerPos.x - this.tempContextPosition.x > 24000
                              || this.playerPos.x - this.tempContextPosition.x < -24000
                              || this.playerPos.y - this.tempContextPosition.y > 24000
                              || this.playerPos.y - this.tempContextPosition.y < -24000
                              || this.playerPos.z - this.tempContextPosition.z > 24000
                              || this.playerPos.z - this.tempContextPosition.z < -24000
                              || var24.getMeshId() == 9996) {
                              Image var45 = var37
                                 ? this.bracketBox
                                 : (
                                    var40
                                       ? (var24.player.enemy ? this.bracketEnemyFar : (var24.player.friend ? this.bracketFriendFar : this.lockonNeutral))
                                       : (var24.player.enemy ? this.radarIconEnemy : (var24.player.friend ? this.hudRadarIconFriend : this.radarIconNeutral2))
                                 );
                              var10000 = GlobalStatus.graphics;
                              var10001 = var45;
                           } else if (var37) {
                              var10000 = GlobalStatus.graphics;
                              var10001 = this.bracketBox;
                           } else {
                              int var44 = var24.player.enemy ? 0 : (var24.player.friend ? 6 : 4);
                              this.enemyArmorBarHeight = (int)(var24.player.getDamageRate() / 100.0F * 16.0F);
                              this.bars.setFrame(var44 + 1);
                              this.bars.setPosition(this.screenProjectionX + 8 + 2, this.screenProjectionY - 8);
                              this.bars.paint(GlobalStatus.graphics);
                              this.bars.setFrame(var44);
                              GlobalStatus.graphics
                                 .setClip(0, this.screenProjectionY - 8 + 16 - this.enemyArmorBarHeight, GlobalStatus.screenWidth, this.enemyArmorBarHeight);
                              this.bars.paint(GlobalStatus.graphics);
                              GlobalStatus.graphics.setClip(0, 0, GlobalStatus.screenWidth, GlobalStatus.screenHeight);
                              this.enemyArmorBarHeight = (int)(var24.player.getEmpDamageRate() / 100.0F * 16.0F);
                              this.bars.setFrame(3);
                              this.bars.setPosition(this.screenProjectionX + 8 + 7, this.screenProjectionY - 8);
                              this.bars.paint(GlobalStatus.graphics);
                              this.bars.setFrame(2);
                              GlobalStatus.graphics
                                 .setClip(0, this.screenProjectionY - 8 + 16 - this.enemyArmorBarHeight, GlobalStatus.screenWidth, this.enemyArmorBarHeight);
                              this.bars.paint(GlobalStatus.graphics);
                              GlobalStatus.graphics.setClip(0, 0, GlobalStatus.screenWidth, GlobalStatus.screenHeight);
                              if (!var40) {
                                 break label1125;
                              }

                              var10000 = GlobalStatus.graphics;
                              var10001 = var24.player.enemy ? this.lockonEnemy : (var24.player.friend ? this.hudLockOnFriend : this.lockonNeutral);
                           }

                           var10000.drawImage(var10001, this.screenProjectionX, this.screenProjectionY, 3);
                        }

                        if (!this.level.getPlayer().isAutoPilot() && (!var24.junk || var37) && (!var32 || var24.stunned) && (var37 && var24.isDead() || !var37)
                           )
                         {
                           if (var37 && this.tractorBeamTarget == null && this.tractorBeamAutomatic) {
                              this.tractorBeamTarget = var24;
                              var32 = true;
                              this.contextShip = var24;
                           } else {
                              int var46 = Crosshair.screenPos.x - 30;
                              int var51 = Crosshair.screenPos.y - 30;
                              if (this.screenProjectionX > var46
                                 && this.screenProjectionX < var46 + 60
                                 && this.screenProjectionY > var51
                                 && this.screenProjectionY < var51 + 60
                                 && (var37 && this.tractorBeamPresent || this.pastIntro && !this.onPlanetCourse_)) {
                                 if (this.contextShip != var24) {
                                    this.enemyScanPassedTime = 0;
                                 }

                                 this.contextShip = var24;
                                 var32 = true;
                              }
                           }
                        }
                     }
                  }
               }
            }

            if (!this.level.getPlayer().isDockingToAsteroid() && !var7 && !var28) {
               boolean var35 = this.contextShip != null && this.contextShip.hasCargo && (this.contextShip.isDead() || this.contextShip.isDying());
               if (this.targetedPlayer != null && (this.targetedPlayer.isDying() || this.targetedPlayer.isDead())) {
                  this.targetedPlayer = null;
               }

               if (var32) {
                  this.enemyScanPassedTime += var5;
                  if (this.enemyScanPassedTime > (!var35 && !this.contextShip.stunned ? this.scanTime : this.tractorBeamScanTime)) {
                     if (var35 || this.contextShip.stunned) {
                        this.tractorBeamTarget = this.contextShip;
                        if (!this.tractorBeamPresent) {
                           var4.hudEvent(9, this.level.getPlayer());
                           this.tractorBeamTarget = null;
                        }
                     } else if (this.targetedPlayer != this.contextShip) {
                        this.targetedPlayer = this.contextShip;
                        if (this.showCargo) {
                           this.playerPos = var1.getPosition(this.playerPos);
                           this.tempContextPosition = this.targetedPlayer.player.getPosition(this.tempContextPosition);
                           if (this.playerPos.x - this.tempContextPosition.x < 24000
                              || this.playerPos.x - this.tempContextPosition.x > -24000
                              || this.playerPos.y - this.tempContextPosition.y < 24000
                              || this.playerPos.y - this.tempContextPosition.y > -24000
                              || this.playerPos.z - this.tempContextPosition.z < 24000
                              || this.playerPos.z - this.tempContextPosition.z > -24000) {
                              int[] var25 = this.targetedPlayer.cargo;
                              if (this.targetedPlayer.cargo != null) {
                                 for (int var38 = 0; var38 < var25.length; var38 += 2) {
                                    if (var25[var38 + 1] > 0) {
                                       var4.catchCargo(var25[0], 1, false, false, false, true);
                                       break;
                                    }
                                 }
                              } else {
                                 var4.hudEvent(22, this.level.getPlayer());
                              }
                           }
                        }
                     }

                     this.enemyScanPassedTime = 0;
                  }

                  if (this.enemyScanPassedTime > (!var35 && !this.contextShip.stunned ? 0 : 500)
                     && this.contextShip != null
                     && !this.contextShip.equals(!var35 && !this.contextShip.stunned ? this.targetedPlayer : this.tractorBeamTarget)) {
                     this.scanProcessAnim
                        .setFrame(
                           (int)(
                              (this.scanProcessAnim.getRawFrameCount() - 2)
                                 * (
                                    (float)(this.enemyScanPassedTime - (!var35 && !this.contextShip.stunned ? 0 : 500))
                                       / (!var35 && !this.contextShip.stunned ? this.scanTime : this.tractorBeamScanTime - 500)
                                 )
                           )
                        );
                     this.scanProcessAnim.setRefPixelPosition(Crosshair.screenPos.x, Crosshair.screenPos.y);
                     this.scanProcessAnim.paint(GlobalStatus.graphics);
                  }
               } else {
                  if (var35 && this.tractorBeamTarget == null || !var35 && this.targetedPlayer == null) {
                     this.contextShip = null;
                  }

                  this.enemyScanPassedTime = 0;
               }
            }
         }

         int var36 = 0;

         for (int var26 = 0; var26 < this.asteroidsInFront.length; var26++) {
            this.asteroidsInFront[var26] = -1;
         }

         var9 = this.contextShip != null && this.targetedPlayer == null
            || this.tractorBeamTarget != null
            || this.targetedLandmark != null
            || this.targetedPlanet != null;
         boolean var27 = false;
         if (!this.level.getPlayer().isLockedOnAsteroid_() && this.asteroids != null) {
            boolean var39 = false;
            if (this.showAasteroids) {
               var39 = this.level.isInAsteroidCenterRange(this.level.getPlayer().getPosition());
            }

            for (int var41 = 0; var41 < this.asteroids.length; var41++) {
               KIPlayer var48;
               if ((var48 = this.asteroids[var41]).hasCargo && (var48.isDead() || var48.isDying()) || !var48.isDead() && !var48.isDying()) {
                  this.elipsoidIntersect(var2, var48);
                  boolean var52 = var48.hasCargo && (var48.isDead() || var48.isDying());
                  if (this.inViewFrustum) {
                     if (!var9 && !var32 && !var27 && !var7 && ((PlayerAsteroid)var48).getMass_SizeCoef__() > 15 && !this.onPlanetCourse_) {
                        if (var52 && this.tractorBeamTarget == null && this.tractorBeamAutomatic) {
                           this.tractorBeamTarget = var48;
                           var27 = true;
                           this.contextShip = var48;
                        } else {
                           int var56 = Crosshair.screenPos.x - 20;
                           int var61 = Crosshair.screenPos.y - 20;
                           if (this.screenProjectionX > var56
                              && this.screenProjectionX < var56 + 40
                              && this.screenProjectionY > var61
                              && this.screenProjectionY < var61 + 40
                              && !((PlayerAsteroid)var48).clampedByDistance
                              && this.pastIntro
                              && var36 < 4) {
                              this.asteroidsInFront[var36] = var41;
                              var36++;
                           }
                        }
                     }

                     int var57;
                     if (var39 && (var57 = ((PlayerAsteroid)var48).getQualityFrameIndex()) == 0) {
                        this.meteorClass.setFrame(var57);
                        this.meteorClass.setRefPixelPosition(this.screenProjectionX, this.screenProjectionY);
                        this.meteorClass.paint(GlobalStatus.graphics);
                     }

                     if (var52) {
                        GlobalStatus.graphics.drawImage(this.bracketBox, this.screenProjectionX, this.screenProjectionY, 3);
                     }
                  } else if (var52) {
                     GlobalStatus.graphics.drawImage(this.radarIconNeutral, this.screenProjectionX, this.screenProjectionY, 3);
                     GlobalStatus.graphics.drawImage(this.asteroid, this.screenProjectionX, this.screenProjectionY, 3);
                  }
               }
            }

            int var42 = 999999;
            int var49 = -1;

            for (int var53 = 0; var53 < 5; var53++) {
               int var58;
               if ((var58 = this.asteroidsInFront[var53]) >= 0) {
                  this.tempCameraSpacePos = this.asteroids[var58].getPosition(this.tempCameraSpacePos);
                  this.tempPos = var1.getPosition(this.tempPos);
                  this.tempCameraSpacePos.subtract(this.tempPos);
                  int var62;
                  if ((var62 = this.tempCameraSpacePos.getLength()) < var42) {
                     var42 = var62;
                     var49 = var58;
                  }
               }
            }

            if (var49 >= 0) {
               if (this.contextAsteroid != this.asteroids[var49]) {
                  this.asteroidScanPassedTime = 0;
               }

               this.contextAsteroid = this.asteroids[var49];
               var27 = true;
            }

            if (!var32 && !var7) {
               if (this.targetedAsteroid != null) {
                  if (this.targetedAsteroid.isDead()) {
                     this.targetedAsteroid = null;
                  }

                  this.targetedAsteroid = null;
               }

               boolean var54 = this.contextAsteroid != null
                  && this.contextAsteroid.hasCargo
                  && (this.contextAsteroid.isDead() || this.contextAsteroid.isDying());
               if (var27 && !this.level.getPlayer().isDockingToAsteroid()) {
                  this.asteroidScanPassedTime += var5;
                  if (this.asteroidScanPassedTime > this.scanTime - 200) {
                     if (var54) {
                        if (!this.tractorBeamPresent) {
                           var4.hudEvent(9, this.level.getPlayer());
                        } else {
                           this.tractorBeamTarget = this.contextAsteroid;
                        }
                     } else if (!this.drillPresent) {
                        var4.hudEvent(20, this.level.getPlayer());
                     } else {
                        this.targetedAsteroid = this.contextAsteroid;
                     }
                  }

                  if (this.asteroidScanPassedTime > 500) {
                     if (this.contextAsteroid != null && !this.contextAsteroid.equals(var54 ? this.tractorBeamTarget : this.targetedAsteroid)) {
                        int var59;
                        if ((
                              var59 = (int)(
                                 (this.scanProcessAnim.getRawFrameCount() - 1) * ((float)(this.asteroidScanPassedTime - 500) / (this.scanTime - 500))
                              )
                           )
                           < this.scanProcessAnim.getRawFrameCount() - 1) {
                           this.scanProcessAnim.setFrame(var59);
                           this.scanProcessAnim.setRefPixelPosition(Crosshair.screenPos.x, Crosshair.screenPos.y);
                           this.scanProcessAnim.paint(GlobalStatus.graphics);
                        }
                     } else if (Layout.quickClockHigh_()) {
                        this.scanProcessAnim.setFrame(this.scanProcessAnim.getRawFrameCount() - 2);
                        this.scanProcessAnim.setRefPixelPosition(Crosshair.screenPos.x, Crosshair.screenPos.y);
                        this.scanProcessAnim.paint(GlobalStatus.graphics);
                     }
                  }
               } else {
                  if (var54 && this.tractorBeamTarget == null || !var54 && this.targetedAsteroid == null) {
                     this.contextAsteroid = null;
                  }

                  this.asteroidScanPassedTime = 0;
               }
            }
         }

         if (this.activeEnemyEnemiesCount > 0) {
            if (GlobalStatus.currentMusic != 3) {
               GlobalStatus.soundManager.playMusic(3);
            }
         } else if (GlobalStatus.currentMusic != 4 && GlobalStatus.currentMusic != 0) {
            GlobalStatus.soundManager.playMusic(4);
         }

         this.activeEnemyEnemiesCount = 0;
      }
   }

   public final int getPlanetDockIndex() {
      return Status.getSystem().getStations()[this.targetedPlanetLocalIndex];
   }

   public final void drawCurrentLock(Hud var1) {
      if (this.draw) {
         boolean var2;
         if (var2 = this.targetedPlanet != null) {
            Font.drawString(
               Status.getPlanetNames()[this.targetedPlanetLocalIndex],
               GlobalStatus.screenWidth - 2,
               GlobalStatus.screenHeight - Font.getFontSpacingY() - 2,
               1,
               18
            );
         } else {
            KIPlayer var7;
            if ((
                  var7 = this.targetedAsteroid != null
                     ? this.targetedAsteroid
                     : (this.targetedPlayer != null ? this.targetedPlayer : (this.targetedLandmark != null ? this.targetedLandmark : null))
               )
               != null) {
               boolean var3 = var7.equals(this.targetedAsteroid);
               boolean var4 = var7.equals(this.targetedLandmark);
               String var5 = this.targetedLandmark == this.landmarks[0]
                  ? this.stationaryPlayersNames[0]
                  : (this.targetedLandmark == this.landmarks[3] ? this.stationaryPlayersNames[3] : this.stationaryPlayersNames[1]);
               if (var3) {
                  ImageFactory.drawItemFrameless(
                     ((PlayerAsteroid)var7).oreItemId, GlobalStatus.screenWidth - 2, GlobalStatus.screenHeight - Font.getFontSpacingY() - 2, 40
                  );
                  this.meteorClass.setFrame(((PlayerAsteroid)var7).getQualityFrameIndex());
                  this.meteorClass.setRefPixelPosition(GlobalStatus.screenWidth - 2, GlobalStatus.screenHeight - 2);
                  this.meteorClass.paint(GlobalStatus.graphics);
                  Font.drawString(
                     GlobalStatus.gameText.itemName(((PlayerAsteroid)var7).oreItemId),
                     GlobalStatus.screenWidth - 4 - this.meteorClass.getHeight(),
                     GlobalStatus.screenHeight - Font.getFontSpacingY() - 2,
                     1,
                     18
                  );
                  return;
               }

               if (!var4) {
                  this.logosSmall.setFrame(var7.race);
                  this.logosSmall.setRefPixelPosition(GlobalStatus.screenWidth - 2, GlobalStatus.screenHeight - Font.getFontSpacingY() - 2);
                  this.logosSmall.paint(GlobalStatus.graphics);
               }

               if (var7.name != null && var7.name.equals(GlobalStatus.gameText.getText(833))) {
                  if (Layout.quickClockHigh_()) {
                     Font.drawString(var7.name, GlobalStatus.screenWidth - 2, GlobalStatus.screenHeight - Font.getFontSpacingY() - 2, 2, 18);
                     return;
                  }
               } else {
                  String var6 = var4 ? var5 : (var7.name != null ? var7.name : GlobalStatus.gameText.getText(229 + var7.race));
                  if (!var4) {
                     var6 = var6 + " " + var7.player.getDamageRate() + "%";
                  } else {
                     if (Status.inAlienOrbit()) {
                        this.logosSmall.setFrame(9);
                     } else {
                        this.logosSmall.setFrame(Status.getSystem().getRace());
                     }

                     this.logosSmall.setRefPixelPosition(GlobalStatus.screenWidth - 2, GlobalStatus.screenHeight - Font.getFontSpacingY() - 2);
                     this.logosSmall.paint(GlobalStatus.graphics);
                  }

                  Font.drawString(var6, GlobalStatus.screenWidth - 2, GlobalStatus.screenHeight - Font.getFontSpacingY() - 2, 1, 18);
               }
            }
         }
      }
   }

   private String calcDistance(int var1, int var2, int var3, Player var4) {
      this.playerPos = var4.getPosition(this.playerPos);
      this.floatVector.x = this.playerPos.x >> 1;
      this.floatVector.y = this.playerPos.y >> 1;
      this.floatVector.z = this.playerPos.z >> 1;
      var1 >>= 1;
      var2 >>= 1;
      var3 >>= 1;
      float var7 = (
            (this.floatVector.x - var1) * (this.floatVector.x - var1)
               + (this.floatVector.y - var2) * (this.floatVector.y - var2)
               + (this.floatVector.z - var3) * (this.floatVector.z - var3)
         )
         / 4096.0F;
      float var11 = 65536.0F;
      float var17 = 65536.0F;

      for (int var5 = 0; var5 < 20; var5++) {
         var11 *= 0.5F;
         float var18;
         if ((var18 = var7 - var17 * var17) > 0.0F) {
            var17 += var11;
         } else if (var18 < 0.0F) {
            var17 -= var11;
         }
      }

      int var9 = (var1 = (int)var17) * 12;
      String var12 = var9 + "m";
      if (var9 >= 1000) {
         String var14;
         if ((var2 = var9 % 1000) >= 100) {
            var14 = "" + var2;
         } else {
            var14 = "0";
         }

         String var15 = var14.substring(0, 1);
         var12 = var9 / 1000 + "." + var15 + "km";
      }

      return var12;
   }

   public final KIPlayer getLockedAsteroid() {
      return this.targetedAsteroid;
   }

   public final void unlockAsteroid() {
      this.targetedAsteroid = null;
   }

   public final KIPlayer getLockedEnemy() {
      return this.targetedPlayer;
   }
}
