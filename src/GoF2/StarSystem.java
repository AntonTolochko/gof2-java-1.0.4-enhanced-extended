package GoF2;

import AE.AEFile;
import AE.AEResourceManager;
import AE.AbstractMesh;
import AE.CameraControllerGroup;
import AE.GlobalStatus;
import AE.LensFlareFX;
import AE.V3Mesh;
import AE.Math.AEMath;
import AE.Math.AEVector3D;
import com.mascotcapsule.micro3d.v3.Vector3D;
import javax.microedition.lcdui.Image;
import javax.microedition.lcdui.game.Sprite;

public final class StarSystem {
   private final int[] astronomicalObjPlacings = new int[]{
      -4616,
      -10639,
      -13667,
      -2949,
      -17362,
      7030,
      -398,
      -7882,
      15401,
      7177,
      3255,
      -16472,
      12676,
      6461,
      -10634,
      -10046,
      12526,
      -7558,
      -10697,
      -13537,
      -5158,
      18625,
      4517,
      -684,
      -10685,
      -11195,
      8126,
      5693,
      -4063,
      16472,
      3209,
      11007,
      13435,
      9044,
      -11172,
      10999,
      1211,
      -19330,
      1470,
      -9770,
      4503,
      16022,
      -7591,
      6356,
      -16362,
      5962,
      16281,
      -9492,
      11976,
      -9221,
      -8374,
      11035,
      9992,
      9033,
      -16959,
      -5712,
      -3570,
      -12936,
      12109,
      3078
   };
   private final int[] planetSmallImages = new int[]{5, 1, 2, 3, 0, 2, 4, 5, 4, 4, 1, 5, 2, 3, 2, 3, 2, 2, 2, 5};
   private AbstractMesh[] starAndPlanets;
   private CameraControllerGroup cameraControler = new CameraControllerGroup();
   private AEVector3D tempVec;
   private LensFlareFX lensFlare;
   private Sprite sun;
   private Sprite planet;
   private Image[] localPlanetsImgs;
   private KIPlayer[] localPlanets;
   private AbstractMesh[] nebulaPivots;
   private Image[] nebulaImgs;
   private boolean[] occupiedNebulaPos;
   private boolean[] occupiedAstroObjPos;
   public static int currentPlanetEnumIndex;
   private boolean inAlienSpace = Status.getSystem() == null;

   // V3 places distant planets in sectors 7..17. The sun can block five of
   // these sectors, so larger systems may need the rest of the sky.
   private static int distantPlanetSector(boolean[] occupied, int sun) {
      int first = 7;
      int count = 11;
      int sector = first;
      while (sector < first + count && (occupied[sector] || AEMath.abs(sector - sun) <= 2)) {
         sector++;
      }
      if (sector == first + count) {
         first = 0;
         count = occupied.length;
      }
      // Keep the original sequence of random draws whenever the band has room.
      do {
         sector = first + GlobalStatus.random.nextInt(count);
      } while (occupied[sector] || AEMath.abs(sector - sun) <= 2);
      return sector;
   }

   public StarSystem() {
      if (!this.inAlienSpace) {
         int[] stationIds = Status.getSystem().getStations();
         this.starAndPlanets = new AbstractMesh[stationIds.length + 1];
         this.localPlanets = new KIPlayer[stationIds.length];
         Image var3 = AEFile.loadImage("/data/interface/planet_" + Status.getStation().getPlanetTextureId() + ".png", true);
         this.planet = new Sprite(var3);
         this.planet.defineReferencePixel(this.planet.getWidth() / 2, this.planet.getHeight() / 2);
         GlobalStatus.random.setSeed(Status.getStation().getId() * 300);
         boolean[] var13 = new boolean[24];
         int var4 = 0;
         int var5 = 0;
         int var6 = 0;

         for (int var18 = 0; var18 < this.starAndPlanets.length; var18++) {
            this.starAndPlanets[var18] = AEResourceManager.getGeometryResource(6781);
            this.starAndPlanets[var18].setRenderLayer(1);
            if (var18 == 0) {
               this.starAndPlanets[var18].setAnimationMode((byte)1);
               this.starAndPlanets[var18].setScale(64, 64, 64);
               var5 = var4 = GlobalStatus.random.nextInt(24);
            } else if (stationIds[var18 - 1] == Status.getStation().getId()) {
               this.starAndPlanets[var18].setDraw(false);
               boolean var21 = false;
               int var2;
               if ((var2 = Status.getStation().getPlanetTextureId()) != 17 && var2 != 18) {
                  while (!var21) {
                     var21 = AEMath.abs((var4 = GlobalStatus.random.nextInt(24)) - var5) > 3 && !var13[var4];
                  }

                  if (AEMath.abs(var4 - var5) < 12) {
                     this.planet.setTransform(2);
                  }
               } else {
                  var4 = var5;
               }

               currentPlanetEnumIndex = var18;
            } else {
               this.localPlanets[var18 - 1] = new PlayerStatic(0, this.starAndPlanets[var18], 0, 0, 0);
               this.starAndPlanets[var18].setDraw(false);
               var4 = distantPlanetSector(var13, var5);
            }

            var13[var4] = true;
            if (var4 == var5 && var18 != 0) {
               this.starAndPlanets[var18].setRotation(0, var4 * 170 + 128, 0);
            } else if (var18 > 0 && stationIds[var18 - 1] == Status.getStation().getId()) {
               this.starAndPlanets[var18].setRotation(0, var4 * 170, 0);
            } else {
               this.starAndPlanets[var18].setRotation(-128 + GlobalStatus.random.nextInt(256), var4 * 170, 0);
            }

            this.starAndPlanets[var18].moveForward(-20000);
            this.starAndPlanets[var18].updateTransform(true);
            this.starAndPlanets[var18].update(1L);
            this.cameraControler.uniqueAppend_(this.starAndPlanets[var18]);
         }

         if ((var6 = GlobalStatus.random.nextInt(8)) > 0) {
            this.nebulaPivots = new AbstractMesh[var6];
            this.occupiedNebulaPos = new boolean[8];
            this.occupiedAstroObjPos = new boolean[this.astronomicalObjPlacings.length / 3];
            this.nebulaImgs = new Image[this.nebulaPivots.length];

            for (int var22 = 0; var22 < this.nebulaPivots.length; var22++) {
               this.nebulaPivots[var22] = AEResourceManager.getGeometryResource(6781);
               this.nebulaPivots[var22].setRenderLayer(1);
               this.nebulaPivots[var22].setDraw(false);
               boolean var11 = false;
               int var9 = 0;

               while (!var11) {
                  var9 = GlobalStatus.random.nextInt(this.astronomicalObjPlacings.length / 3);
                  if (var11 = !this.occupiedAstroObjPos[var9]) {
                     this.occupiedAstroObjPos[var9] = true;
                  }
               }

               this.nebulaPivots[var22]
                  .moveTo(this.astronomicalObjPlacings[var9], this.astronomicalObjPlacings[var9 + 1], this.astronomicalObjPlacings[var9 + 2]);
               var11 = false;
               int var10 = 0;

               while (!var11) {
                  var10 = GlobalStatus.random.nextInt(8);
                  if (var11 = !this.occupiedNebulaPos[var10]) {
                     this.occupiedNebulaPos[var10] = true;
                  }
               }

               this.nebulaImgs[var22] = AEFile.loadImage("/data/interface/nebula" + var10 + ".png", true);
               this.cameraControler.uniqueAppend_(this.nebulaPivots[var22]);
            }
         }
      }

      GlobalStatus.random.setSeed(System.currentTimeMillis());
      this.tempVec = new AEVector3D();
      this.lensFlare = new LensFlareFX();
      Image var14 = AEFile.loadImage("/data/interface/sun_" + (this.inAlienSpace ? 0 : Status.getSystem().getStarTextureIndex()) + ".png", true);
      this.sun = new Sprite(var14);
      this.sun.defineReferencePixel(this.sun.getWidth(), this.sun.getHeight());
      if (!this.inAlienSpace) {
         Image[] var15 = new Image[6];
         int[] var16 = Status.getPlanetTextures();
         this.localPlanetsImgs = new Image[var16.length];

         for (int var17 = 0; var17 < var16.length; var17++) {
            int var20 = this.planetSmallImages[var16[var17]];
            if (var15[var20] == null) {
               var15[var20] = AEFile.loadImage("/data/interface/star_" + var20 + ".png", true);
            }

            this.localPlanetsImgs[var17] = var15[var20];
         }
      }
   }

   public final AbstractMesh[] getPlanets() {
      return this.starAndPlanets;
   }

   public final KIPlayer[] getPlanetTargets() {
      return this.localPlanets;
   }

   public final void renderSunStreak__() {
      if (this.inAlienSpace) {
         this.tempVec.x = 0;
         this.tempVec.y = 0;
         this.tempVec.z = -4096;
      } else {
         this.tempVec = this.starAndPlanets[0].getLocalDirection(this.tempVec);
      }

      this.tempVec.x = -this.tempVec.x;
      this.tempVec.y = -this.tempVec.y;
      this.tempVec.z = -this.tempVec.z;
      this.tempVec.normalize();
      this.tempVec = GlobalStatus.renderer.getCamera().getLocalTransform().transformVectorNoScale(this.tempVec);
      this.tempVec.x = -this.tempVec.x;
      V3Mesh.light.setDirection(new Vector3D(this.tempVec.x, this.tempVec.y, this.tempVec.z));
      this.tempVec = GlobalStatus.renderer.getCamera().getLocalPos(this.tempVec);
      this.cameraControler.moveTo(this.tempVec);
      this.cameraControler.updateTransform(true);
      if (this.inAlienSpace) {
         this.tempVec.x = 0;
         this.tempVec.y = 0;
         this.tempVec.z = 20000;
      } else {
         this.tempVec = this.starAndPlanets[0].getLocalPos(this.tempVec);
      }

      this.tempVec.subtract(GlobalStatus.renderer.getCamera().getLocalPos());
      this.tempVec.normalize();
      AEVector3D var1;
      (var1 = new AEVector3D(GlobalStatus.renderer.getCamera().getLocalDirection())).normalize();
      this.tempVec.subtract(var1);
      float var2 = this.tempVec.getLength() / 8192.0F;
      Level.bgR = 0;
      Level.bgG = 0;
      Level.bgB = 0;
      Level.bgR = AEMath.max(Level.spaceR, (int)(Level.starR * var2));
      Level.bgG = AEMath.max(Level.spaceG, (int)(Level.starG * var2));
      Level.bgB = AEMath.max(Level.spaceB, (int)(Level.starB * var2));
   }

   public final void render_() {
      this.cameraControler.moveTo(GlobalStatus.renderer.getCamera().getLocalPos(this.tempVec));
      this.cameraControler.updateTransform(true);
      if (this.nebulaPivots != null) {
         for (int var1 = 0; var1 < this.nebulaPivots.length; var1++) {
            GlobalStatus.renderer.getCamera().getScreenPosition(this.nebulaPivots[var1].getLocalPos(this.tempVec));
            if (this.tempVec.z < 0) {
               GlobalStatus.graphics.drawImage(this.nebulaImgs[var1], this.tempVec.x, this.tempVec.y, 3);
            }
         }
      }

      for (int var2 = 0; var2 < (this.inAlienSpace ? 1 : this.starAndPlanets.length); var2++) {
         if (this.inAlienSpace) {
            this.tempVec.x = 0;
            this.tempVec.y = 0;
            this.tempVec.z = 0;
            GlobalStatus.renderer.getCamera().getScreenPosition(this.tempVec);
         } else {
            GlobalStatus.renderer.getCamera().getScreenPosition(this.starAndPlanets[var2].getLocalPos(this.tempVec));
         }

         if (this.tempVec.z < 0) {
            if (var2 == 0) {
               this.sun.setTransform(0);
               this.sun.setRefPixelPosition(this.tempVec.x, this.tempVec.y);
               this.sun.paint(GlobalStatus.graphics);
               this.sun.setTransform(5);
               this.sun.setRefPixelPosition(this.tempVec.x - 1, this.tempVec.y);
               this.sun.paint(GlobalStatus.graphics);
               this.sun.setTransform(3);
               this.sun.setRefPixelPosition(this.tempVec.x - 1, this.tempVec.y - 1);
               this.sun.paint(GlobalStatus.graphics);
               this.sun.setTransform(6);
               this.sun.setRefPixelPosition(this.tempVec.x, this.tempVec.y - 1);
               this.sun.paint(GlobalStatus.graphics);
            } else if (var2 == currentPlanetEnumIndex) {
               this.planet.setRefPixelPosition(this.tempVec.x, this.tempVec.y);
               this.planet.paint(GlobalStatus.graphics);
            } else {
               GlobalStatus.graphics.drawImage(this.localPlanetsImgs[var2 - 1], this.tempVec.x, this.tempVec.y, 3);
            }
         }
      }
   }

   public final void render2D() {
      if (this.inAlienSpace) {
         this.tempVec.x = 0;
         this.tempVec.y = 0;
         this.tempVec.z = 0;
         GlobalStatus.renderer.getCamera().getScreenPosition(this.tempVec);
         this.sun.setTransform(0);
         this.sun.setRefPixelPosition(this.tempVec.x, this.tempVec.y);
         this.sun.paint(GlobalStatus.graphics);
         this.sun.setTransform(5);
         this.sun.setRefPixelPosition(this.tempVec.x - 1, this.tempVec.y);
         this.sun.paint(GlobalStatus.graphics);
         this.sun.setTransform(3);
         this.sun.setRefPixelPosition(this.tempVec.x - 1, this.tempVec.y - 1);
         this.sun.paint(GlobalStatus.graphics);
         this.sun.setTransform(6);
         this.sun.setRefPixelPosition(this.tempVec.x, this.tempVec.y - 1);
         this.sun.paint(GlobalStatus.graphics);
      } else {
         GlobalStatus.renderer.getCamera().getScreenPosition(this.starAndPlanets[0].getLocalPos(this.tempVec));
      }

      this.lensFlare.render2D(this.tempVec);
   }
}
