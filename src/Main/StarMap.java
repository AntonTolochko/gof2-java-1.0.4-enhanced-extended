package Main;

import AE.AEFile;
import AE.AEResourceManager;
import AE.AbstractMesh;
import AE.Camera;
import AE.CameraControllerGroup;
import AE.EaseInOut;
import AE.GlobalStatus;
import AE.Group;
import AE.ParticlesMesh;
import AE.V3Mesh;
import AE.Math.AEMath;
import AE.Math.AEVector3D;
import AE.Math.Matrix;
import AE.PaintCanvas.Font;
import GoF2.StoryStage;
import GoF2.Achievements;
import GoF2.FileRead;
import GoF2.Galaxy;
import GoF2.Layout;
import GoF2.Level;
import GoF2.Mission;
import GoF2.Popup;
import GoF2.ProducedGood;
import GoF2.SolarSystem;
import GoF2.Station;
import GoF2.Status;
import GoF2.SystemPathFinder;
import com.mascotcapsule.micro3d.v3.Effect3D;
import com.mascotcapsule.micro3d.v3.Light;
import com.mascotcapsule.micro3d.v3.Vector3D;
import javax.microedition.lcdui.Image;
import javax.microedition.lcdui.game.Sprite;

public final class StarMap {
   private final int[] planetSizes = new int[]{320, 192, 256, 256, 192, 256, 192, 192, 320, 256, 192, 192, 320, 256, 320, 256, 256, 256, 320, 192};
   private int tmpMapInnerHeight;
   private int windowFrameWidth;
   private int windowFrameHeight;
   private int mapInnerWidth;
   private int mapInnerHeight;
   private int state;
   private float curScreenPosX;
   private float curScreenPosY;
   private float scrollX;
   private float scrollY;
   private int backGroundTileX;
   private int backGroundTileY;
   private int frameTime;
   private boolean curPushLeft;
   private boolean curPushRight;
   private boolean curPushUp;
   private boolean curPushDown;
   private float curSpeedX;
   private float curSpeedY;
   private float curDirX;
   private float curDirY;
   private Image fog;
   private Image bluePrintIcon;
   private Image mainMissionIcon;
   private Image sideMissionIcon;
   private Image jumpGateIcon;
   private Image checkMark;
   private Image raceLogoBig;
   private Sprite cursorLine;
   private Sprite systemStar;
   private Sprite logos;
   private SolarSystem[] systems;
   private Station[] selectedSystemStations;
   private Popup popup;
   private int selectedSystem;
   private int selectedPlanet;
   private AbstractMesh backgroundStars;
   private AbstractMesh[] stars;
   private CameraControllerGroup galaxyMapGroup;
   private Camera starNetCamera_;
   private Camera lastCamera;
   private AEVector3D tmpStarScreenPos2;
   private AEVector3D tmpStarScreenPos1;
   private Matrix matrix;
   private AbstractMesh[] localStarAndPlanetsMeshes;
   private AbstractMesh[] localOrbits;
   private int[] planetRevolutAngs;
   private int[] distsToStar;
   private int[] pathToDestination_;
   private Group localSystem;
   private boolean galaxyMapView;
   private boolean overviewOnly_;
   private boolean destinationConfirmPopupOpen;
   private boolean fromJumpGate;
   private boolean fromStation;
   private EaseInOut smoothCamTransitionX;
   private EaseInOut smoothCamTransitionY;
   private EaseInOut smoothCamTransitionZ;
   private boolean scopingOut;
   private Image sunGlow;
   private int newSysAnimTimer;
   private int pathDisplayDelay;
   private int highlightedPathDot;
   private float curSqrSize;
   private boolean galaxyMapUnlocked;
   public boolean destSelected;
   private AbstractMesh wormhole;
   private AbstractMesh arrow;
   private Image[] legendItemIcons = new Image[5];
   private boolean[] occupiedOrbits_ = new boolean[10];
   private int destinationOrMissionSystem_;
   private boolean legendOpen;
   private int legendWindowWidth;
   private int discoveredSystemId;
   private boolean discoverSystemCutscene;
   private int newSystemAnimTime;
   private boolean jumpToAlienWorldPopupOpen;

   public StarMap(boolean var1, Mission var2, boolean var3, int var4) {
      this.tmpMapInnerHeight = GlobalStatus.screenHeight - 14;
      this.state = 0;
      this.selectedSystem = -1;
      this.windowFrameWidth = 2;
      this.windowFrameHeight = 15;
      this.mapInnerWidth = GlobalStatus.screenWidth - 4;
      this.mapInnerHeight = this.tmpMapInnerHeight - this.windowFrameHeight;
      String var5 = "/data/interface/fog.png";
      this.fog = AEFile.loadImage("/data/interface/fog.png", true);
      var5 = "/data/interface/menu_map_jumpgate.png";
      this.jumpGateIcon = AEFile.loadImage("/data/interface/menu_map_jumpgate.png", true);
      var5 = "/data/interface/menu_map_mainmission.png";
      this.mainMissionIcon = AEFile.loadImage("/data/interface/menu_map_mainmission.png", true);
      var5 = "/data/interface/menu_map_sidemission.png";
      this.sideMissionIcon = AEFile.loadImage("/data/interface/menu_map_sidemission.png", true);
      var5 = "/data/interface/map_blueprint.png";
      this.bluePrintIcon = AEFile.loadImage("/data/interface/map_blueprint.png", true);
      var5 = "/data/interface/menu_map_visited.png";
      this.checkMark = AEFile.loadImage("/data/interface/menu_map_visited.png", true);
      var5 = "/data/interface/menu_map_direction.png";
      Image var13 = AEFile.loadImage("/data/interface/menu_map_direction.png", true);
      this.cursorLine = new Sprite(var13);
      var5 = "/data/interface/logos_small.png";
      Image var15 = AEFile.loadImage("/data/interface/logos_small.png", true);
      this.logos = new Sprite(var15, var15.getHeight(), var15.getHeight());
      this.backGroundTileX = this.fog.getWidth() << 1;
      this.backGroundTileY = this.fog.getHeight() << 1;
      this.systems = Galaxy.getSystems();
      this.backgroundStars = AbstractMesh.newParticlesMesh(0, 48, 14, 62, 200, 200, (byte)2);
      this.backgroundStars.setTexture(AEResourceManager.getTextureResource(0));
      int[] var16 = ((ParticlesMesh)this.backgroundStars).getPositions();
      GlobalStatus.random.setSeed(10000L);

      for (int var6 = 0; var6 < var16.length; var6 += 3) {
         var16[var6] = 5000 - GlobalStatus.random.nextInt(20000);
         var16[var6 + 1] = 5000 - GlobalStatus.random.nextInt(20000);
         var16[var6 + 2] = 2000 + GlobalStatus.random.nextInt(5000);
      }

      this.backgroundStars.setRenderLayer(2);
      var5 = "/data/interface/map_sun_glow.png";
      this.sunGlow = AEFile.loadImage("/data/interface/map_sun_glow.png", true);
      this.galaxyMapGroup = new CameraControllerGroup();
      this.stars = new AbstractMesh[this.systems.length];

      for (int var19 = 0; var19 < this.stars.length; var19++) {
         int var18 = this.systems[var19].getStarTextureIndex();
         this.stars[var19] = AEResourceManager.getGeometryResource(6781);
         this.stars[var19].setAnimationRangeInTime(var18, var18);
         this.stars[var19].setAnimationMode((byte)1);
         this.stars[var19].setRenderLayer(2);
         this.stars[var19].setRadius(5000);
         this.stars[var19].rotateEuler(0, 2048, 0);
         this.stars[var19].setScale(1024, 1024, 1024);
         this.stars[var19]
            .moveTo(
               -8000 + (int)((100 - this.systems[var19].getPosX()) / 100.0F * 10000.0F),
               -7000 + (int)((100 - this.systems[var19].getPosY()) / 100.0F * 9000.0F),
               2000 + (int)((100 - this.systems[var19].getPosZ()) / 100.0F * 2500.0F)
            );
         this.galaxyMapGroup.uniqueAppend_(this.stars[var19]);
      }

      if (Status.getStoryProgress() >= StoryStage.RETURN_TO_THYNOME && Status.wormholeSystem >= 0) {
         this.wormhole = AEResourceManager.getGeometryResource(6805);
         this.wormhole.setDraw(true);
         this.wormhole.setAnimationSpeed(30);
         this.wormhole.setScale(512, 512, 512);
         this.wormhole.setAnimationMode((byte)2);
         this.wormhole.moveTo(this.stars[Status.wormholeSystem].getPostition());
         this.galaxyMapGroup.uniqueAppend_(this.wormhole);
      }

      this.galaxyMapGroup.updateTransform(true);
      this.tmpStarScreenPos2 = new AEVector3D();
      this.tmpStarScreenPos1 = new AEVector3D();
      new AEVector3D();
      this.matrix = new Matrix();
      GlobalStatus.random.setSeed(System.currentTimeMillis());
      this.init(var1, var2, var3, var4);
   }

   public final void init(boolean var1, Mission var2, boolean var3, int var4) {
      this.overviewOnly_ = var1;
      this.discoverSystemCutscene = var3;
      this.discoveredSystemId = var4;
      this.curScreenPosX = GlobalStatus.screenWidth >> 1;
      this.curScreenPosY = this.windowFrameHeight + (this.mapInnerHeight >> 1);
      this.scrollX = 0.0F;
      this.scrollY = 0.0F;
      this.lastCamera = GlobalStatus.renderer.getCamera();
      if (this.starNetCamera_ == null) {
         this.starNetCamera_ = Camera.create(this.mapInnerWidth, this.mapInnerHeight + 20, 1000, 10, 31768);
         this.starNetCamera_.translate(0, 0, -2500);
         this.starNetCamera_.rotateEuler(0, 2048, 0);
         this.starNetCamera_.moveTo((int)this.scrollX * 20, (int)this.scrollY * 20, 0);
         this.starNetCamera_.updateTransform(true);
      }

      GlobalStatus.renderer.setActiveCamera(this.starNetCamera_);
      this.galaxyMapUnlocked = Status.getStoryProgress() >= StoryStage.DEFEND_ALIOTH;
      this.state = this.galaxyMapUnlocked ? 0 : 3;
      this.selectedSystem = Status.getSystem().getId();
      if (this.state == 3) {
         this.initStarSysMap();
         this.starNetCamera_.setFoV(500);
         this.galaxyMapView = false;
         this.selectedPlanet = 0;

         while (this.selectedSystemStations[this.selectedPlanet].getId() != Status.getStation().getId()) {
            this.handleKeystate(32);
         }

         this.updateCameraTrack();
      } else {
         this.galaxyMapView = true;
         if (var3) {
            this.tmpStarScreenPos2.set(this.stars[var4].getPostition());
         } else {
            this.tmpStarScreenPos2.set(this.stars[Status.getSystem().getId()].getPostition());
         }

         this.starNetCamera_.moveTo(this.tmpStarScreenPos2.x, this.tmpStarScreenPos2.y, 0);
         this.scrollX = this.tmpStarScreenPos2.x / 20;
         this.scrollY = this.tmpStarScreenPos2.y / 20;
         this.navigateMap(0.0F, 0.0F);
         this.starNetCamera_.updateTransform(true);
         this.starNetCamera_.getScreenPosition(this.tmpStarScreenPos2);
         this.navigateMap(this.tmpStarScreenPos2.x - this.curScreenPosX, this.tmpStarScreenPos2.y - this.curScreenPosY);
         this.scopingOut = false;
      }

      this.legendOpen = false;
      this.fromJumpGate = false;
      this.fromStation = false;
      this.destSelected = false;

      for (int var10 = 0; var10 < this.stars.length; var10++) {
         this.stars[var10].setDraw(Status.getVisibleSystems()[var10]);
      }

      this.pathToDestination_ = null;
      this.destinationOrMissionSystem_ = -1;
      if (var1) {
         Mission var11 = var2;
         if (!var2.isEmpty() && var2.isVisible() && Status.getSystem().getNeighbourSystems() != null) {
            for (int var5 = 0; var5 < this.systems.length; var5++) {
               if (this.systems[var5].getStations() != null) {
                  for (int var8 = 0; var8 < this.systems[var5].getStations().length; var8++) {
                     if (var11.getTargetStation() == this.systems[var5].getStations()[var8]) {
                        this.destinationOrMissionSystem_ = var5;
                        break;
                     }
                  }
               }
            }

            if (this.destinationOrMissionSystem_ >= 0) {
               SystemPathFinder var6 = new SystemPathFinder();
               this.pathToDestination_ = var6.getSystemPath(this.systems, Status.getSystem().getId(), this.destinationOrMissionSystem_);
            }
         }
      }

      this.legendWindowWidth = 0;
      short[] var12 = new short[]{223, 224, 271, 279, 278, 132};

      for (int var7 = 0; var7 < var12.length; var7++) {
         int var9;
         if ((var9 = Font.getTextWidth(GlobalStatus.gameText.getText(var12[var7]), 1)) > this.legendWindowWidth) {
            this.legendWindowWidth = var9;
         }
      }

      this.legendWindowWidth += 32;
      this.newSystemAnimTime = 0;
   }

   public final void OnRelease() {
      if (this.backgroundStars != null) {
         this.backgroundStars.OnRelease();
         this.backgroundStars = null;
      }

      this.starNetCamera_ = null;
      this.wormhole = null;
      this.arrow = null;
   }

   public final boolean handleKeystate(int var1) {
      if (var1 == 256) {
         if (this.state == 0 && this.selectedSystem >= 0 && !this.overviewOnly_ && !this.discoverSystemCutscene) {
            if (this.destinationConfirmPopupOpen) {
               this.destinationConfirmPopupOpen = false;
               if (this.jumpToAlienWorldPopupOpen && this.popup.getChoice()) {
                  Level.programmedStation = Status.voidStation;
                  this.destSelected = true;
                  GlobalStatus.renderer.setActiveCamera(this.lastCamera);
                  V3Mesh.globalEffect3D.setLight(V3Mesh.light);
               }

               this.jumpToAlienWorldPopupOpen = false;
               return true;
            }

            if (!this.fromStation && !Status.getSystem().inJumpageRange(this.systems[this.selectedSystem].getId())) {
               if (this.popup == null) {
                  this.popup = new Popup();
               }

               this.popup.set(GlobalStatus.gameText.getText(241), false);
               this.destinationConfirmPopupOpen = true;
            } else {
               this.state = 1;
            }
         } else if (this.state == 3) {
            if (this.destinationConfirmPopupOpen) {
               if (this.popup.getChoice()) {
                  if (!this.overviewOnly_) {
                     if (this.fromJumpGate) {
                        Level.programmedStation = this.selectedSystemStations[this.selectedPlanet];
                        this.destSelected = true;
                        GlobalStatus.renderer.setActiveCamera(this.lastCamera);
                        V3Mesh.globalEffect3D.setLight(V3Mesh.light);
                        return true;
                     }

                     if (this.fromJumpGate) {
                        Status.departStation(this.selectedSystemStations[this.selectedPlanet]);
                        Level.programmedStation = null;
                        Level.setInitStreamOut();
                        Status.jumpgateUsed();
                     } else if (Status.getCurrentCampaignMission() != StoryStage.DELIVER_FIRST_LOAD) {
                        Status.baseArmour = -1;
                        Status.shield = -1;
                        Status.additionalArmour = -1;
                        Status.departStation(Status.getStation());
                        if (!this.selectedSystemStations[this.selectedPlanet].equals(Status.getStation())) {
                           Level.programmedStation = this.selectedSystemStations[this.selectedPlanet];
                        }

                        if (this.fromStation) {
                           Level.driveJumping = true;
                        }

                        Achievements.resetNewMedals();
                     }

                     GlobalStatus.applicationManager.SetCurrentApplicationModule(GlobalStatus.scenes[2]);
                  }

                  return true;
               }

               this.destinationConfirmPopupOpen = false;
               return true;
            }

            if (!this.overviewOnly_ && this.selectedSystemStations[this.selectedPlanet].getId() != Status.getStation().getId()) {
               if (this.popup == null) {
                  this.popup = new Popup();
               }

               this.popup
                  .set(
                     GlobalStatus.gameText.getText(295)
                        + ": "
                        + this.selectedSystemStations[this.selectedPlanet].getName()
                        + "\n"
                        + GlobalStatus.gameText.getText(242),
                     true
                  );
               this.destinationConfirmPopupOpen = true;
            }
         }
      }

      if (var1 == 16384 && !this.destinationConfirmPopupOpen && !this.discoverSystemCutscene) {
         this.legendOpen = !this.legendOpen;
      }

      if (var1 == 8192) {
         if (this.state == 0) {
            GlobalStatus.renderer.setActiveCamera(this.lastCamera);
            V3Mesh.globalEffect3D.setLight(V3Mesh.light);
            return false;
         }

         if (this.state == 3) {
            if (!this.galaxyMapUnlocked) {
               GlobalStatus.renderer.setActiveCamera(this.lastCamera);
               V3Mesh.globalEffect3D.setLight(V3Mesh.light);
               return false;
            }

            this.scopingOut = true;
            this.selectedPlanet = 0;
            this.updateCameraTrack();
         }
      }

      if (this.destinationConfirmPopupOpen) {
         if (var1 == 4) {
            this.popup.left();
         } else if (var1 == 32) {
            this.popup.right();
         }
      } else if (this.state == 3) {
         if (var1 == 64 || var1 == 32) {
            this.selectedPlanet++;
            if (this.selectedPlanet >= this.selectedSystemStations.length) {
               this.selectedPlanet = 0;
            }

            this.updateCameraTrack();
         } else if (var1 == 2 || var1 == 4) {
            this.selectedPlanet--;
            if (this.selectedPlanet < 0) {
               this.selectedPlanet = this.selectedSystemStations.length - 1;
            }

            this.updateCameraTrack();
         }
      }

      return true;
   }

   private void updateCameraTrack() {
      int var1 = this.scopingOut ? 0 : this.selectedPlanet + 2;
      int var2 = this.scopingOut ? -6000 : -4000;
      this.tmpStarScreenPos2 = this.localStarAndPlanetsMeshes[var1].getLocalPos(this.tmpStarScreenPos2);
      this.smoothCamTransitionX.SetRange(this.starNetCamera_.getPosX(), this.tmpStarScreenPos2.x);
      this.smoothCamTransitionY.SetRange(this.starNetCamera_.getPosY(), this.tmpStarScreenPos2.y);
      this.smoothCamTransitionZ.SetRange(this.starNetCamera_.getPosZ(), this.tmpStarScreenPos2.z + var2);
   }

   public final void update(int var1, int var2) {
      if (this.discoverSystemCutscene) {
         var1 = 0;
         this.newSystemAnimTime += var2;
      }

      this.frameTime = var2;
      if (this.state == 0) {
         this.curPushLeft = false;
         this.curPushRight = false;
         this.curPushUp = false;
         this.curPushDown = false;
         float var9 = 0.0F;
         float var3 = 0.0F;
         if ((var1 & 4) != 0) {
            var9 = -this.curSpeedX;
            this.curPushLeft = true;
         }

         if ((var1 & 32) != 0) {
            var9 = this.curSpeedX;
            this.curPushRight = true;
         }

         if ((var1 & 2) != 0) {
            var3 = -this.curSpeedY;
            this.curPushUp = true;
         }

         if ((var1 & 64) != 0) {
            var3 = this.curSpeedY;
            this.curPushDown = true;
         }

         if (!this.curPushLeft && !this.curPushRight) {
            this.curSpeedX *= 0.8F;
            var9 = this.curDirX < 0.0F ? -this.curSpeedX : this.curSpeedX;
         } else {
            this.curDirX = var9;
            if (this.curSpeedX < 0.8F) {
               this.curSpeedX = 0.8F;
            }

            this.curSpeedX *= 1.5F;
            if (this.curSpeedX > 5.5F) {
               this.curSpeedX = 5.5F;
            }
         }

         if (!this.curPushUp && !this.curPushDown) {
            this.curSpeedY *= 0.8F;
            var3 = this.curDirY < 0.0F ? -this.curSpeedY : this.curSpeedY;
         } else {
            this.curDirY = var3;
            if (this.curSpeedY < 0.8F) {
               this.curSpeedY = 0.8F;
            }

            this.curSpeedY *= 1.5F;
            if (this.curSpeedY > 5.5F) {
               this.curSpeedY = 5.5F;
            }
         }

         this.navigateMap(var9, var3);
         this.curSqrSize = -1.0F;

         for (int var7 = 0; var7 < this.systems.length; var7++) {
            if (Status.getVisibleSystems()[var7]) {
               this.starNetCamera_.getScreenPosition(this.stars[var7].getLocalPos(this.tmpStarScreenPos2));
               if (this.tmpStarScreenPos2.z < 0
                  && this.curScreenPosX > this.tmpStarScreenPos2.x - 20
                  && this.curScreenPosX < this.tmpStarScreenPos2.x + 20
                  && this.curScreenPosY > this.tmpStarScreenPos2.y - 20
                  && this.curScreenPosY < this.tmpStarScreenPos2.y + 20) {
                  float var8 = (this.tmpStarScreenPos2.x - this.curScreenPosX) / 4.0F;
                  float var4 = (this.tmpStarScreenPos2.y - this.curScreenPosY) / 4.0F;
                  float var5 = (var8 < 0.0F ? -var8 : var8) * 4.0F;
                  float var6 = (var4 < 0.0F ? -var4 : var4) * 4.0F;
                  this.curSqrSize = var5 > var6 ? var5 : var6;
                  this.curSqrSize = 10.0F - this.curSqrSize;
                  if (this.tmpStarScreenPos2.x < this.curScreenPosX) {
                     var9 = var8;
                  } else if (this.tmpStarScreenPos2.x > this.curScreenPosX) {
                     var9 = var8;
                  }

                  if (this.tmpStarScreenPos2.y > this.curScreenPosY) {
                     var3 = var4;
                  } else if (this.tmpStarScreenPos2.y < this.curScreenPosY) {
                     var3 = var4;
                  }

                  if (AEMath.abs((int)var9) > AEMath.abs((int)(this.tmpStarScreenPos2.x - this.curScreenPosX))) {
                     var9 *= 0.5F;
                  }

                  if (AEMath.abs((int)var3) > AEMath.abs((int)(this.tmpStarScreenPos2.y - this.curScreenPosY))) {
                     var3 *= 0.5F;
                  }

                  if (!this.curPushLeft && !this.curPushRight && !this.curPushUp && !this.curPushDown) {
                     this.navigateMap(var9, var3);
                  }
                  break;
               }
            }
         }
      } else if (this.state == 1) {
         this.tmpStarScreenPos2 = this.starNetCamera_.getLocalPos(this.tmpStarScreenPos2);
         if (this.tmpStarScreenPos2.z < this.stars[this.selectedSystem].getLocalPosZ() - 150) {
            this.tmpStarScreenPos2.subtract(this.stars[this.selectedSystem].getLocalPos());
            this.tmpStarScreenPos2.scale(-1024);
            this.starNetCamera_.translate(this.tmpStarScreenPos2);
         } else {
            if (this.galaxyMapView) {
               this.initStarSysMap();
               this.starNetCamera_.setFoV(500);
            } else {
               for (int var10 = 0; var10 < this.localStarAndPlanetsMeshes.length; var10++) {
                  this.localStarAndPlanetsMeshes[var10] = null;
               }

               this.localStarAndPlanetsMeshes = null;
               if (this.wormhole != null && this.localSystem != null) {
                  this.localSystem.removeNode(this.wormhole);
               }

               this.localSystem = null;

               for (int var11 = 0; var11 < this.localOrbits.length; var11++) {
                  this.localOrbits[var11] = null;
               }

               this.localOrbits = null;
               this.starNetCamera_.setFoV(1000);
               this.starNetCamera_.setRotation(0, 2048, 0);
               this.starNetCamera_.moveTo((int)this.scrollX * 20, (int)this.scrollY * 20, this.starNetCamera_.getPosZ());
               if (this.wormhole != null && this.galaxyMapGroup != null) {
                  this.galaxyMapGroup.uniqueAppend_(this.wormhole);
                  this.wormhole.getToParentTransform().identity();
                  this.wormhole.setScale(512, 512, 512);
                  this.wormhole.moveTo(this.stars[Status.wormholeSystem].getPostition());
               }
            }

            this.state = 2;
         }
      } else if (this.state == 2) {
         this.tmpStarScreenPos2 = this.starNetCamera_.getPosition(this.tmpStarScreenPos2);
         if (this.galaxyMapView) {
            if (this.tmpStarScreenPos2.z > this.stars[this.selectedSystem].getPosZ() - 6000) {
               this.tmpStarScreenPos1.set(this.stars[this.selectedSystem].getPosition(this.tmpStarScreenPos1));
               this.tmpStarScreenPos1.z -= 6000;
               this.tmpStarScreenPos2.subtract(this.tmpStarScreenPos1);
               this.tmpStarScreenPos2.scale(-1024);
               this.starNetCamera_.translate(this.tmpStarScreenPos2);
            } else {
               this.galaxyMapView = false;
               this.state = 3;
               this.updateCameraTrack();
            }
         } else if (this.tmpStarScreenPos2.z > 0) {
            this.tmpStarScreenPos1.set(this.stars[this.selectedSystem].getPosition(this.tmpStarScreenPos1));
            this.tmpStarScreenPos1.z = 0;
            this.tmpStarScreenPos2.subtract(this.tmpStarScreenPos1);
            this.tmpStarScreenPos2.scale(-1024);
            this.starNetCamera_.translate(0, 0, this.tmpStarScreenPos2.z);
         } else {
            this.galaxyMapView = true;
            this.state = 0;
         }
      } else if (this.state == 3) {
         this.smoothCamTransitionX.Increase(var2 << 1);
         this.smoothCamTransitionY.Increase(var2 << 1);
         this.smoothCamTransitionZ.Increase(var2 << 1);
         this.starNetCamera_.moveTo(this.smoothCamTransitionX.GetValue(), this.smoothCamTransitionY.GetValue(), this.smoothCamTransitionZ.GetValue());
         if (this.scopingOut
            && this.smoothCamTransitionX.IsAtMaxPhase(true)
            && this.smoothCamTransitionY.IsAtMaxPhase(true)
            && this.smoothCamTransitionZ.IsAtMaxPhase(true)) {
            this.state = 1;
            this.scopingOut = false;
         }
      }

      if (this.localSystem != null) {
         for (int var12 = 2; var12 < this.localStarAndPlanetsMeshes.length; var12++) {
            this.matrix.identity();
            int var13 = this.planetRevolutAngs[var12 - 2];
            this.matrix.addEulerAngles(0, var13, 0);
            this.tmpStarScreenPos2.set(0, 0, this.distsToStar[var12 - 2]);
            this.tmpStarScreenPos1.set(0, 0, 0);
            this.tmpStarScreenPos1 = this.matrix.transformVector(this.tmpStarScreenPos2, this.tmpStarScreenPos1);
            this.localStarAndPlanetsMeshes[var12].moveTo(this.tmpStarScreenPos1);
            this.tmpStarScreenPos2.set(this.localStarAndPlanetsMeshes[var12].getPosition(this.tmpStarScreenPos1));
            this.tmpStarScreenPos2.normalize();
            ((V3Mesh)this.localStarAndPlanetsMeshes[var12])
               .localEffect3D
               .getLight()
               .setDirection(new Vector3D(-this.tmpStarScreenPos2.x, -this.tmpStarScreenPos2.y, this.tmpStarScreenPos2.z));
         }
      }

      this.draw();
      this.render();
      this.drawKey();
   }

   // Base maps display stations in file order, which can differ from the route list.
   private AbstractMesh planetForStation(int stationId) {
      for (int orbit = 0; orbit < this.selectedSystemStations.length; orbit++) {
         if (this.selectedSystemStations[orbit].getId() == stationId) {
            // The first two meshes form the star.
            return this.localStarAndPlanetsMeshes[orbit + 2];
         }
      }
      return null;
   }

   private void initStarSysMap() {
      this.selectedSystemStations = FileRead.loadStationsBinary(this.systems[this.selectedSystem]);
      int var1 = this.selectedSystemStations.length;
      this.planetRevolutAngs = new int[var1];
      this.distsToStar = new int[var1];
      GlobalStatus.random.setSeed(this.systems[this.selectedSystem].getId() * 1000);
      this.localStarAndPlanetsMeshes = new AbstractMesh[var1 + 2];
      this.localSystem = new Group();

      for (int var2 = 0; var2 < this.occupiedOrbits_.length; var2++) {
         this.occupiedOrbits_[var2] = false;
      }

      for (int var7 = 0; var7 < this.localStarAndPlanetsMeshes.length; var7++) {
         if (var7 > 1) {
            this.localStarAndPlanetsMeshes[var7] = AEResourceManager.getGeometryResource(6778);
         } else {
            int var3 = this.systems[this.selectedSystem].getStarTextureIndex();
            this.localStarAndPlanetsMeshes[var7] = AEResourceManager.getGeometryResource(6781);
            this.localStarAndPlanetsMeshes[var7].setAnimationRangeInTime(var3, var3);
         }

         this.localStarAndPlanetsMeshes[var7].setAnimationMode((byte)1);
         this.localStarAndPlanetsMeshes[var7].setRadius(5000);
         if (var7 > 1) {
            Matrix var10 = new Matrix();
            int var4 = 0;
            boolean var5 = false;

            while (!var5) {
               int var6 = GlobalStatus.random.nextInt(this.occupiedOrbits_.length);
               if (!this.occupiedOrbits_[var6]) {
                  this.occupiedOrbits_[var6] = true;
                  var4 = 4096 / this.occupiedOrbits_.length * var6;
                  var5 = true;
               }
            }

            this.planetRevolutAngs[var7 - 2] = var4;
            var10.addEulerAngles(0, var4, 0);
            int var19 = var7 == 2 ? 512 : this.distsToStar[var7 - 3];
            this.distsToStar[var7 - 2] = var19 + 128 + GlobalStatus.random.nextInt(376);
            AEVector3D var14 = new AEVector3D(0, 0, this.distsToStar[var7 - 2]);
            AEVector3D var17 = new AEVector3D();
            AEVector3D var18 = var10.transformVector(var14, var17);
            this.localStarAndPlanetsMeshes[var7].translate(var18);
            int var11 = this.selectedSystemStations[var7 - 2].getPlanetTextureId();
            var4 = this.planetSizes[var11];
            this.localStarAndPlanetsMeshes[var7].setScale(var4, var4, var4);
            AEVector3D var16;
            (var16 = new AEVector3D(this.localStarAndPlanetsMeshes[var7].getPostition())).normalize();
            this.localStarAndPlanetsMeshes[var7].setAnimationRangeInTime(var11, var11);
            Light var12 = new Light(new Vector3D(-var16.x, -var16.y, var16.z), 4096, 1024);
            ((V3Mesh)this.localStarAndPlanetsMeshes[var7]).localEffect3D = new Effect3D(var12, 0, true, V3Mesh.specTexture);
            ((V3Mesh)this.localStarAndPlanetsMeshes[var7]).localEffect3D.setTransparency(false);
            ((V3Mesh)this.localStarAndPlanetsMeshes[var7]).localEffect3D.setSemiTransparentEnabled(false);
         } else {
            ((V3Mesh)this.localStarAndPlanetsMeshes[var7]).localEffect3D = new Effect3D(null, 0, true, V3Mesh.specTexture);
            ((V3Mesh)this.localStarAndPlanetsMeshes[var7]).localEffect3D.setTransparency(true);
            ((V3Mesh)this.localStarAndPlanetsMeshes[var7]).localEffect3D.setSemiTransparentEnabled(true);
            this.localStarAndPlanetsMeshes[var7].translate(0, 0, var7 * 32);
            this.localStarAndPlanetsMeshes[var7].rotateEuler(0, 2048, 256);
            this.localStarAndPlanetsMeshes[var7].setScale(256, 256, 256);
         }

         this.localStarAndPlanetsMeshes[var7].setRenderLayer(2);
         this.localSystem.uniqueAppend_(this.localStarAndPlanetsMeshes[var7]);
      }

      this.localStarAndPlanetsMeshes[1].setDraw(false);
      this.localOrbits = new AbstractMesh[var1];

      for (int var8 = 0; var8 < this.localOrbits.length; var8++) {
         this.localOrbits[var8] = AEResourceManager.getGeometryResource(6779);
         this.localOrbits[var8].setRenderLayer(2);
         this.localOrbits[var8].rotateEuler(-1024, 0, 0);
         this.localSystem.uniqueAppend_(this.localOrbits[var8]);
         int var13 = this.distsToStar[var8];
         this.localOrbits[var8].setScale(var13 << 1, var13 << 1, var13 << 1);
         ((V3Mesh)this.localOrbits[var8]).localEffect3D = new Effect3D(null, 0, true, null);
         ((V3Mesh)this.localOrbits[var8]).localEffect3D.setTransparency(true);
         ((V3Mesh)this.localOrbits[var8]).localEffect3D.setSemiTransparentEnabled(true);
      }

      this.localSystem.moveTo(this.starNetCamera_.getPosition(this.tmpStarScreenPos2));
      this.localSystem.setRotation(-256, 0, 256);
      this.smoothCamTransitionX = new EaseInOut(0, 0);
      this.smoothCamTransitionY = new EaseInOut(0, 0);
      this.smoothCamTransitionZ = new EaseInOut(0, 0);
      this.localSystem.updateTransform(true);
      Image var9 = AEFile.loadImage("/data/interface/sun_" + this.systems[this.selectedSystem].getStarTextureIndex() + ".png", true);
      this.systemStar = new Sprite(var9);
      this.systemStar.defineReferencePixel(this.systemStar.getWidth(), this.systemStar.getHeight());
      if (this.wormhole != null && this.selectedSystem == Status.wormholeSystem) {
         if (this.galaxyMapGroup != null) {
            this.galaxyMapGroup.removeNode(this.wormhole);
         }

         AbstractMesh planet = planetForStation(Status.wormholeStation);
         if (planet != null) {
            this.wormhole.setScale(256, 256, 256);
            this.wormhole.moveTo(planet.getPostition());
            this.localSystem.uniqueAppend_(this.wormhole);
         }
      }

      if (this.arrow == null) {
         this.arrow = AEResourceManager.getGeometryResource(13999);
      }

      if (this.systems[this.selectedSystem].getId() == Status.getSystem().getId()) {
         AbstractMesh planet = planetForStation(Status.getStation().getId());
         if (planet != null) {
            this.arrow.setTransform(planet.getToParentTransform());
            this.arrow.setRotation(512, 0, -1024);
            this.localSystem.uniqueAppend_(this.arrow);
         }
      }

      GlobalStatus.random.setSeed(System.currentTimeMillis());
   }

   private void navigateMap(float var1, float var2) {
      if (!this.destinationConfirmPopupOpen) {
         if (this.curScreenPosX >= GlobalStatus.screenWidth >> 1 && var1 > 0.0F || this.curScreenPosX <= GlobalStatus.screenWidth >> 1 && var1 < 0.0F) {
            this.scrollX -= var1;
         }

         if (this.curScreenPosY >= this.windowFrameHeight + (this.mapInnerHeight >> 1) && var2 > 0.0F
            || this.curScreenPosY <= this.windowFrameHeight + (this.mapInnerHeight >> 1) && var2 < 0.0F) {
            this.scrollY -= var2;
         }

         if (this.scrollX >= 0.0F) {
            this.scrollX = 0.0F;
            this.curScreenPosX += var1;
            if (this.curScreenPosX > GlobalStatus.screenWidth >> 1) {
               this.curScreenPosX = GlobalStatus.screenWidth >> 1;
            }

            if (this.curScreenPosX <= this.windowFrameWidth + 5) {
               this.curScreenPosX = this.windowFrameWidth + 5;
            }
         }

         if (this.scrollY >= 0.0F) {
            this.scrollY = 0.0F;
            this.curScreenPosY += var2;
            if (this.curScreenPosY > this.windowFrameHeight + (this.mapInnerHeight >> 1)) {
               this.curScreenPosY = this.windowFrameHeight + (this.mapInnerHeight >> 1);
            }

            if (this.curScreenPosY <= this.windowFrameHeight + 5) {
               this.curScreenPosY = this.windowFrameHeight + 5;
            }
         }

         if (this.scrollX <= -this.backGroundTileX + this.mapInnerWidth) {
            this.scrollX = -this.backGroundTileX + this.mapInnerWidth;
            this.curScreenPosX += var1;
            if (this.curScreenPosX < GlobalStatus.screenWidth >> 1) {
               this.curScreenPosX = GlobalStatus.screenWidth >> 1;
            }

            if (this.curScreenPosX >= this.windowFrameWidth + this.mapInnerWidth - 5) {
               this.curScreenPosX = this.windowFrameWidth + this.mapInnerWidth - 5;
            }
         }

         if (this.scrollY <= -this.backGroundTileY + this.mapInnerHeight) {
            this.scrollY = -this.backGroundTileY + this.mapInnerHeight;
            this.curScreenPosY += var2;
            if (this.curScreenPosY < this.windowFrameHeight + (this.mapInnerHeight >> 1)) {
               this.curScreenPosY = this.windowFrameHeight + (this.mapInnerHeight >> 1);
            }

            if (this.curScreenPosY >= this.windowFrameHeight + this.mapInnerHeight - 5) {
               this.curScreenPosY = this.windowFrameHeight + this.mapInnerHeight - 5;
            }
         }

         this.starNetCamera_.moveTo((int)this.scrollX * 20, (int)this.scrollY * 20, 0);
      }
   }

   public final boolean scopedOnSystem() {
      return this.state == 3;
   }

   public final void setJumpMapMode(boolean var1, boolean var2) {
      this.fromJumpGate = var1;
      this.fromStation = var2;
   }

   private void render() {
      try {
         GlobalStatus.graphics3D.bindTarget(GlobalStatus.graphics);
         GlobalStatus.renderer.drawNodeInVF(this.backgroundStars);
         if (this.localSystem != null) {
            GlobalStatus.renderer.drawNodeInVF(this.localSystem);
         } else {
            this.newSysAnimTimer = this.newSysAnimTimer + this.frameTime;

            for (int var1 = 0; var1 < this.stars.length; var1++) {
               int var2 = 0;
               if (var1 == this.selectedSystem && this.discoverSystemCutscene && this.newSystemAnimTime < 4000) {
                  var2 = (int)(this.newSystemAnimTime / 4000.0F * (1024 + (AEMath.sin(this.newSysAnimTimer + (var1 << 8)) >> 5)));
               } else {
                  var2 = 1024 + (AEMath.sin(this.newSysAnimTimer + (var1 << 8)) >> 5);
               }

               this.stars[var1].setScale(var2, var2, var2);
            }

            GlobalStatus.renderer.drawNodeInVF(this.galaxyMapGroup);
         }

         GlobalStatus.renderer.renderFrame(System.currentTimeMillis());
         GlobalStatus.graphics3D.clear();
         GlobalStatus.graphics3D.releaseTarget(GlobalStatus.graphics);
      } catch (Exception var3) {
         GlobalStatus.graphics3D.releaseTarget(GlobalStatus.graphics);
         var3.printStackTrace();
      }
   }

   private void drawKey() {
      switch (this.state) {
         case 0:
            GlobalStatus.graphics.setColor(Layout.uiOuterTopRightOutlineColor);
            this.starNetCamera_.getScreenPosition(this.stars[Status.getSystem().getId()].getLocalPos(this.tmpStarScreenPos1));
            int var1 = this.selectedSystem;
            this.selectedSystem = -1;
            int[] var2 = Status.getSystem().getNeighbourSystems();

            for (int var15 = 0; var15 < this.systems.length; var15++) {
               if (Status.getVisibleSystems()[var15]) {
                  this.starNetCamera_.getScreenPosition(this.stars[var15].getLocalPos(this.tmpStarScreenPos2));
                  if (this.tmpStarScreenPos2.z < 0) {
                     if (this.curScreenPosX > this.tmpStarScreenPos2.x - 10
                        && this.curScreenPosX < this.tmpStarScreenPos2.x + 10
                        && this.curScreenPosY > this.tmpStarScreenPos2.y - 10
                        && this.curScreenPosY < this.tmpStarScreenPos2.y + 10) {
                        this.selectedSystem = var15;
                     }

                     if (var2 != null && !this.fromStation) {
                        boolean var4 = false;

                        for (int var5 = 0; var5 < var2.length; var5++) {
                           if (var2[var5] == var15) {
                              var4 = true;
                              break;
                           }
                        }

                        if (var4) {
                           float var19 = (this.tmpStarScreenPos2.x - this.tmpStarScreenPos1.x) / 10.0F;
                           float var6 = (this.tmpStarScreenPos2.y - this.tmpStarScreenPos1.y) / 10.0F;
                           float var7 = var19 * 2.0F;
                           float var8 = var6 * 2.0F;

                           for (int var17 = 0; var17 < 8; var17++) {
                              GlobalStatus.graphics.setColor(var17 == this.highlightedPathDot ? -4138775 : -12950906);
                              GlobalStatus.graphics
                                 .fillArc((int)(this.tmpStarScreenPos1.x + var7) - 2, (int)(this.tmpStarScreenPos1.y + var8) - 2, 4, 4, 0, 360);
                              var7 += var19;
                              var8 += var6;
                           }
                        }
                     }
                  }

                  if (var1 < 0) {
                     this.drawOnScreenInfo(var15, false);
                  }
               }
            }

            if (this.pathToDestination_ != null) {
               for (int var16 = 0; var16 < this.pathToDestination_.length - 1; var16++) {
                  this.starNetCamera_.getScreenPosition(this.stars[this.pathToDestination_[var16]].getLocalPos(this.tmpStarScreenPos1));
                  this.starNetCamera_.getScreenPosition(this.stars[this.pathToDestination_[var16 + 1]].getLocalPos(this.tmpStarScreenPos2));
                  float var18 = (this.tmpStarScreenPos2.x - this.tmpStarScreenPos1.x) / 10.0F;
                  float var20 = (this.tmpStarScreenPos2.y - this.tmpStarScreenPos1.y) / 10.0F;
                  float var21 = var18 * 2.0F;
                  float var22 = var20 * 2.0F;

                  for (int var23 = 0; var23 < 8; var23++) {
                     GlobalStatus.graphics.setColor((var16 << 3) + var23 == this.highlightedPathDot ? -1 : -4740812);
                     GlobalStatus.graphics.fillArc((int)(this.tmpStarScreenPos1.x + var21) - 2, (int)(this.tmpStarScreenPos1.y + var22) - 2, 4, 4, 0, 360);
                     var21 += var18;
                     var22 += var20;
                  }
               }
            }

            if (this.selectedSystem >= 0 && (!this.discoverSystemCutscene || this.newSystemAnimTime >= 4000)) {
               this.drawOnScreenInfo(this.selectedSystem, false);
            }

            if (!this.fromStation) {
               this.pathDisplayDelay = this.pathDisplayDelay + this.frameTime;
               if (this.pathDisplayDelay > 400) {
                  this.highlightedPathDot++;
                  if (this.highlightedPathDot > (this.pathToDestination_ == null ? 20 : this.pathToDestination_.length << 3)) {
                     this.highlightedPathDot = 0;
                  }
               }
            }
            break;
         case 3:
            this.raceLogoBig = AEFile.loadImage("/data/interface/logo_" + this.systems[this.selectedSystem].getRace() + ".png", true);
            GlobalStatus.graphics.drawImage(this.raceLogoBig, 5, 18, 20);

            for (int var3 = 0; var3 < this.selectedSystemStations.length; var3++) {
               if (var3 != this.selectedPlanet) {
                  this.drawOnScreenInfo(var3, true);
               }
            }

            this.drawOnScreenInfo(this.selectedPlanet, true);
            break;
         default:
            Layout.drawFooter("", "");
      }

      if (this.localSystem == null && !this.discoverSystemCutscene) {
         int var9;
         if ((var9 = (int)(this.curSqrSize * 1.5F)) > 0) {
            GlobalStatus.graphics.setColor(-8086094);
            GlobalStatus.graphics.drawLine((int)this.curScreenPosX, (int)this.curScreenPosY + var9, (int)this.curScreenPosX - var9, (int)this.curScreenPosY);
            GlobalStatus.graphics.drawLine((int)this.curScreenPosX - var9, (int)this.curScreenPosY, (int)this.curScreenPosX, (int)this.curScreenPosY - var9);
            GlobalStatus.graphics.drawLine((int)this.curScreenPosX, (int)this.curScreenPosY - var9, (int)this.curScreenPosX + var9, (int)this.curScreenPosY);
            GlobalStatus.graphics.drawLine((int)this.curScreenPosX + var9, (int)this.curScreenPosY, (int)this.curScreenPosX, (int)this.curScreenPosY + var9);
         }

         this.cursorLine.setTransform(0);
         this.cursorLine.setRefPixelPosition((int)this.curScreenPosX, (int)this.curScreenPosY + var9);
         this.cursorLine.paint(GlobalStatus.graphics);
         this.cursorLine.setTransform(3);
         this.cursorLine.setRefPixelPosition((int)this.curScreenPosX, (int)this.curScreenPosY - var9);
         this.cursorLine.paint(GlobalStatus.graphics);
         this.cursorLine.setTransform(5);
         this.cursorLine.setRefPixelPosition((int)this.curScreenPosX - var9, (int)this.curScreenPosY);
         this.cursorLine.paint(GlobalStatus.graphics);
         this.cursorLine.setTransform(6);
         this.cursorLine.setRefPixelPosition((int)this.curScreenPosX + var9, (int)this.curScreenPosY);
         this.cursorLine.paint(GlobalStatus.graphics);
      }

      if (this.state == 3) {
         Layout.drawNonFullScreenWindow(
            GlobalStatus.gameText.getText(72) + ": " + this.systems[this.selectedSystem].getName() + " " + GlobalStatus.gameText.getText(41), false
         );
         Layout.drawFooter(GlobalStatus.gameText.getText(223), GlobalStatus.gameText.getText(65));
         Font.drawString(
            !this.overviewOnly_
                  && Status.getSystem().inJumpageRange(this.systems[this.selectedSystem].getId())
                  && this.selectedSystemStations[this.selectedPlanet].getId() != Status.getStation().getId()
               ? GlobalStatus.gameText.getText(222)
               : "",
            GlobalStatus.screenWidth >> 1,
            GlobalStatus.screenHeight - 4,
            1,
            40
         );
      } else {
         Layout.drawNonFullScreenWindow(GlobalStatus.gameText.getText(72), false);
         if (this.discoverSystemCutscene) {
            Layout.drawFooter("", GlobalStatus.gameText.getText(65));
         } else {
            Layout.drawFooter(GlobalStatus.gameText.getText(223), GlobalStatus.gameText.getText(65));
            Font.drawString(this.overviewOnly_ ? "" : GlobalStatus.gameText.getText(221), GlobalStatus.screenWidth >> 1, GlobalStatus.screenHeight - 4, 1, 40);
         }
      }

      if (this.legendOpen && (this.state == 0 || this.state == 3)) {
         Layout.drawFilledTitleBarWindow(GlobalStatus.gameText.getText(223), 1, GlobalStatus.screenHeight - 16 - 90 - 4, this.legendWindowWidth, 94);
         int var10 = GlobalStatus.screenHeight - 3 - 16 - 13;
         GlobalStatus.graphics.drawImage(this.bluePrintIcon, 10, var10, 20);
         Font.drawString(GlobalStatus.gameText.getText(132), 25, var10, 1, 17);
         var10 -= 15;
         GlobalStatus.graphics.drawImage(this.checkMark, 10, var10, 20);
         Font.drawString(GlobalStatus.gameText.getText(224), 25, var10, 1, 17);
         var10 -= 15;
         GlobalStatus.graphics.drawImage(this.jumpGateIcon, 10, var10, 20);
         Font.drawString(GlobalStatus.gameText.getText(271), 25, var10, 1, 17);
         var10 -= 15;
         GlobalStatus.graphics.drawImage(this.sideMissionIcon, 10, var10, 20);
         Font.drawString(GlobalStatus.gameText.getText(279), 25, var10, 1, 17);
         var10 -= 15;
         GlobalStatus.graphics.drawImage(this.mainMissionIcon, 10, var10, 20);
         Font.drawString(GlobalStatus.gameText.getText(278), 25, var10, 1, 17);
      }

      if (this.destinationConfirmPopupOpen) {
         this.popup.draw();
      }
   }

   private void drawOnScreenInfo(int var1, boolean var2) {
      for (int var3 = 0; var3 < this.legendItemIcons.length; var3++) {
         this.legendItemIcons[var3] = null;
      }

      if (var2 && this.selectedSystemStations[var1].isDiscovered() || !var2 && this.systems[var1].isFullyDiscovered()) {
         this.legendItemIcons[0] = this.checkMark;
      }

      Mission var7 = Status.getCampaignMission();
      Mission var4 = Status.getFreelanceMission();
      if (var7 != null
         && !var7.isEmpty()
         && (
            var2 && this.selectedSystemStations[var1].getId() == var7.getTargetStation()
               || !var2 && this.systems[var1].getStationEnumIndex(var7.getTargetStation()) >= 0
               || Status.getStoryProgress() > StoryStage.RETURN_TO_THYNOME
                  && (
                     var2 && this.selectedSystemStations[var1].getId() == Status.wormholeStation && var7.getTargetStation() == -1
                        || !var2 && this.systems[var1].getStationEnumIndex(Status.wormholeStation) >= 0 && var7.getTargetStation() == -1
                  )
         )) {
         this.legendItemIcons[1] = this.mainMissionIcon;
      }

      if (var4 != null
         && !var4.isEmpty()
         && (
            var2 && this.selectedSystemStations[var1].getId() == var4.getTargetStation()
               || !var2 && this.systems[var1].getStationEnumIndex(var4.getTargetStation()) >= 0
         )) {
         this.legendItemIcons[2] = this.sideMissionIcon;
      }

      if (var2 && this.systems[this.selectedSystem].getJumpgateStationIndex() == this.selectedSystemStations[var1].getId()) {
         this.legendItemIcons[3] = this.jumpGateIcon;
      }

      ProducedGood[] var8;
      if ((var8 = Status.getWaitingGoods()) != null) {
         for (int var11 = 0; var11 < var8.length; var11++) {
            if (var8[var11] != null
               && (
                  var2 && var8[var11].stationId == this.selectedSystemStations[var1].getId()
                     || !var2 && this.systems[var1].getStationEnumIndex(var8[var11].stationId) >= 0
               )) {
               this.legendItemIcons[4] = this.bluePrintIcon;
               break;
            }
         }
      }

      if (var2) {
         this.starNetCamera_.getScreenPosition(this.localStarAndPlanetsMeshes[var1 + 2].getLocalPos(this.tmpStarScreenPos2));
      } else {
         this.starNetCamera_.getScreenPosition(this.stars[var1].getLocalPos(this.tmpStarScreenPos2));
      }

      boolean var12 = false;
      boolean var9 = false;
      int var10;
      int var13;
      if (var2) {
         var13 = this.tmpStarScreenPos2.y - 4;
         var10 = this.tmpStarScreenPos2.x + 10 + Font.getTextWidth(this.selectedSystemStations[var1].getName(), 0) + 7;
         Font.drawString(
            this.selectedSystemStations[var1].getName(),
            this.tmpStarScreenPos2.x + 10,
            var13,
            this.selectedPlanet == var1 ? 2 : (this.selectedSystemStations[var1].isDiscovered() ? 0 : 1),
            17
         );
         if (var1 == this.selectedPlanet) {
            Font.drawString(
               GlobalStatus.gameText.getText(37) + ": " + this.selectedSystemStations[var1].getTecLevel(),
               this.tmpStarScreenPos2.x + 10,
               var13 + Font.getFontSpacingY(),
               this.selectedSystemStations[var1].isDiscovered() ? 0 : 1
            );
         }
      } else {
         var13 = this.tmpStarScreenPos2.y - Font.getFontSpacingY() - 4;
         byte var5 = 10;
         if (this.selectedSystem == var1) {
            this.logos.setFrame(this.systems[var1].getRace());
            this.logos.setPosition(this.tmpStarScreenPos2.x + 10, var13 - 4);
            this.logos.paint(GlobalStatus.graphics);
            var5 = 27;
         }

         var10 = this.tmpStarScreenPos2.x + var5 + Font.getTextWidth(this.systems[var1].getName(), 0) + 7;
         boolean var6 = true;
         if (this.overviewOnly_ && !var2 && this.destinationOrMissionSystem_ == this.systems[var1].getId()) {
            var6 = Layout.quickClockHigh_();
         }

         if (var6) {
            Font.drawString(
               this.systems[var1].getName(),
               this.tmpStarScreenPos2.x + var5,
               var13 - 2,
               this.selectedSystem != var1 && this.selectedSystem != Status.getSystem().getId() ? 1 : 2,
               17
            );
         }

         if (var1 == this.selectedSystem) {
            Font.drawString(GlobalStatus.gameText.getText(219) + ": ", this.tmpStarScreenPos2.x + 10, var13 + 2 * Font.getFontSpacingY(), 0);
            Font.drawString(
               GlobalStatus.gameText.getText(229 + this.systems[this.selectedSystem].getRace()),
               this.tmpStarScreenPos2.x + 10,
               var13 + 3 * Font.getFontSpacingY(),
               1
            );
            Font.drawString(GlobalStatus.gameText.getText(220) + ": ", this.tmpStarScreenPos2.x + 10, var13 + 4 * Font.getFontSpacingY(), 0);
            Font.drawString(
               GlobalStatus.gameText.getText(225 + this.systems[this.selectedSystem].getSafety()),
               this.tmpStarScreenPos2.x + 10,
               var13 + 5 * Font.getFontSpacingY(),
               1
            );
         }
      }

      for (int var14 = 0; var14 < this.legendItemIcons.length; var14++) {
         if (this.legendItemIcons[var14] != null) {
            GlobalStatus.graphics.drawImage(this.legendItemIcons[var14], var10, var13 - 1, 20);
            var10 += this.legendItemIcons[var14].getWidth() + 2;
         }
      }
   }

   private void draw() {
      GlobalStatus.graphics.setColor(0);
      GlobalStatus.graphics.fillRect(0, 0, GlobalStatus.screenWidth, GlobalStatus.screenHeight);
      if (this.state == 3) {
         Layout.drawWindowFrame(
            GlobalStatus.gameText.getText(72) + ": " + this.systems[this.selectedSystem].getName() + " " + GlobalStatus.gameText.getText(41)
         );
      } else {
         Layout.drawWindowFrame(GlobalStatus.gameText.getText(72));
      }

      if (this.localSystem != null) {
         SolarSystem var4 = this.systems[this.selectedSystem];
         GlobalStatus.graphics.setColor(var4.starR, var4.starG, var4.starB);
         GlobalStatus.graphics.fillRect(this.windowFrameWidth, this.windowFrameHeight, this.mapInnerWidth, this.mapInnerHeight);
         this.tmpStarScreenPos2 = this.localStarAndPlanetsMeshes[0].getLocalPos(this.tmpStarScreenPos2);
         this.starNetCamera_.getScreenPosition(this.tmpStarScreenPos2);
         int var5 = this.tmpStarScreenPos2.x;
         int var6 = this.tmpStarScreenPos2.y;
         this.systemStar.setTransform(0);
         this.systemStar.setRefPixelPosition(var5, var6);
         this.systemStar.paint(GlobalStatus.graphics);
         this.systemStar.setTransform(5);
         this.systemStar.setRefPixelPosition(var5 - 1, var6);
         this.systemStar.paint(GlobalStatus.graphics);
         this.systemStar.setTransform(3);
         this.systemStar.setRefPixelPosition(var5 - 1, var6 - 1);
         this.systemStar.paint(GlobalStatus.graphics);
         this.systemStar.setTransform(6);
         this.systemStar.setRefPixelPosition(var5, var6 - 1);
         this.systemStar.paint(GlobalStatus.graphics);
      } else {
         GlobalStatus.graphics.drawImage(this.fog, (int)(this.windowFrameWidth + this.scrollX), (int)(this.windowFrameHeight + this.scrollY), 0);
         GlobalStatus.graphics
            .drawImage(this.fog, (int)(this.windowFrameWidth + this.scrollX) + (this.backGroundTileX >> 1), (int)(this.windowFrameHeight + this.scrollY), 0);
         GlobalStatus.graphics
            .drawImage(this.fog, (int)(this.windowFrameWidth + this.scrollX), (int)(this.windowFrameHeight + this.scrollY) + (this.backGroundTileY >> 1), 0);
         GlobalStatus.graphics
            .drawImage(
               this.fog,
               (int)(this.windowFrameWidth + this.scrollX) + (this.backGroundTileX >> 1),
               (int)(this.windowFrameHeight + this.scrollY) + (this.backGroundTileY >> 1),
               0
            );

         for (int var1 = 0; var1 < this.stars.length; var1++) {
            if (this.stars[var1].isVisible() && (!this.discoverSystemCutscene || this.discoveredSystemId != var1 || this.newSystemAnimTime >= 4000)) {
               int[] var2;
               if ((var2 = this.systems[var1].getNeighbourSystems()) != null) {
                  this.starNetCamera_.getScreenPosition(this.stars[var1].getLocalPos(this.tmpStarScreenPos2));
                  GlobalStatus.graphics.setColor(Layout.uiOuterTopRightOutlineColor);

                  for (int var3 = 0; var3 < var2.length; var3++) {
                     if (this.stars[var2[var3]].isVisible()
                        && (!this.discoverSystemCutscene || this.discoveredSystemId != var3 || this.newSystemAnimTime >= 4000)) {
                        this.starNetCamera_.getScreenPosition(this.stars[var2[var3]].getLocalPos(this.tmpStarScreenPos1));
                        GlobalStatus.graphics.drawLine(this.tmpStarScreenPos2.x, this.tmpStarScreenPos2.y, this.tmpStarScreenPos1.x, this.tmpStarScreenPos1.y);
                     }
                  }
               }

               GlobalStatus.renderer.getCamera().getScreenPosition(this.stars[var1].getLocalPos(this.tmpStarScreenPos2));
               if (this.tmpStarScreenPos2.z < 0) {
                  GlobalStatus.graphics.drawImage(this.sunGlow, this.tmpStarScreenPos2.x, this.tmpStarScreenPos2.y, 3);
               }
            }
         }
      }
   }

   public final void askForJumpIntoAlienWorld() {
      this.jumpToAlienWorldPopupOpen = true;
      if (this.popup == null) {
         this.popup = new Popup();
      }

      this.popup.set(GlobalStatus.gameText.getText(243), true);
      this.destinationConfirmPopupOpen = true;
   }
}
