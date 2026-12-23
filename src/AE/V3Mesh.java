package AE;

import AE.Math.Matrix;
import AE.PaintCanvas.AEGraphics3D;
import com.mascotcapsule.micro3d.v3.ActionTable;
import com.mascotcapsule.micro3d.v3.AffineTrans;
import com.mascotcapsule.micro3d.v3.Effect3D;
import com.mascotcapsule.micro3d.v3.Figure;
import com.mascotcapsule.micro3d.v3.FigureLayout;
import com.mascotcapsule.micro3d.v3.Light;
import com.mascotcapsule.micro3d.v3.Texture;
import com.mascotcapsule.micro3d.v3.Vector3D;
import java.io.IOException;

public final class V3Mesh extends AbstractMesh {
   public static Texture specTexture;
   public static Light light = new Light(new Vector3D(1134, 3929, 0), 4096, 1700);
   public static Effect3D globalEffect3D = null;
   public Effect3D localEffect3D = null;
   private static AffineTrans toCameraTransform = new AffineTrans();
   private static int[] tempMatrixFlat = new int[12];
   private Figure mesh;
   private ActionTable act;
   private int animLength;
   private int animStartFrame;
   private int animEndFrame;
   private int animCurrentFrame;
   private long sysTime;
   private boolean hasAnimation;
   private byte animationMode;
   private FigureLayout v3layout;

   public V3Mesh(int var1, String var2, int var3) {
      if (globalEffect3D == null) {
         try {
            specTexture = new Texture("/data/textures/spec.bmp", false);
            globalEffect3D = new Effect3D(light, 0, true, specTexture);
         } catch (IOException var7) {
            var7.printStackTrace();
         }
      }

      this.resourceId = var1;
      this.radius = var3;

      try {
         this.mesh = new Figure(var2 + ".mbac");
      } catch (Exception var6) {
         this.mesh = null;
      }

      try {
         this.act = new ActionTable(var2 + ".mtra");
         this.hasAnimation = true;
         this.animationMode = 2;
         this.animLength = this.act.getNumFrames(0) >> 16;
         this.animStartFrame = this.animCurrentFrame = 0;
         this.animEndFrame = this.animLength;
         this.sysTime = -1L;
      } catch (Exception var5) {
         this.act = null;
         this.hasAnimation = false;
      }

      this.v3layout = null;
   }

   public final void loadAnimation(String var1) {
      try {
         this.act = new ActionTable(var1);
         this.hasAnimation = true;
         this.animationMode = 2;
         this.animLength = this.act.getNumFrames(0) >> 16;
         this.animStartFrame = this.animCurrentFrame = 0;
         this.animEndFrame = this.animLength;
         this.sysTime = -1L;
      } catch (Exception var2) {
         this.act = null;
         this.hasAnimation = false;
      }
   }

   private V3Mesh(V3Mesh var1) {
      this.radius = var1.radius;
      this.mesh = var1.mesh;
      this.act = var1.act;
      this.renderLayer = var1.renderLayer;
      this.draw = var1.draw;
      this.v3layout = null;
      this.hasAnimation = var1.hasAnimation;
      this.animationMode = var1.animationMode;
      this.animLength = var1.animLength;
      this.animStartFrame = var1.animStartFrame;
      this.animEndFrame = var1.animEndFrame;
      this.sysTime = var1.sysTime;
      this.resourceId = var1.resourceId;
   }

   public final GraphNode clone() {
      return new V3Mesh(this);
   }

   public final void appendToRender(Camera var1, Renderer var2) {
      if (this.draw && var1.isInViewFrustum(this.boundingSphere) != 0) {
         this.matrix = var1.tempTransform.getInverse(this.matrix);
         this.matrix.multiply(this.tempTransform);
         var2.drawNode(this.renderLayer, this);
         this.v3layout = ((V3Camera)var1).getFigureLayout();
      }
   }

   public final void forceAppendToRender(Camera var1, Renderer var2) {
      if (this.draw) {
         this.matrix = var1.tempTransform.getInverse(this.matrix);
         this.matrix.multiply(this.tempTransform);
         var2.drawNode(this.renderLayer, this);
         this.v3layout = ((V3Camera)var1).getFigureLayout();
      }
   }

   public final void render() {
      this.matrix.toQArray(tempMatrixFlat);
      toCameraTransform.set(tempMatrixFlat);
      this.v3layout.setAffineTrans(toCameraTransform);
      if (this.act != null) {
         if (this.animationMode == 3) {
            this.mesh.setPosture(this.act, 0, this.animEndFrame - this.animCurrentFrame << 16);
         } else {
            this.mesh.setPosture(this.act, 0, this.animCurrentFrame << 16);
         }
      }

      AEGraphics3D.graphics3D.renderFigure(this.mesh, 0, 0, this.v3layout, this.localEffect3D == null ? globalEffect3D : this.localEffect3D);
   }

   public final void update(long var1) {
      if (this.hasAnimation) {
         if (this.sysTime == -1L) {
            this.sysTime = var1;
         }

         this.animCurrentFrame = this.animStartFrame + (int)((var1 - this.sysTime) / this.animationFrameTime);
         if (this.animCurrentFrame > this.animEndFrame) {
            if (this.animationMode == 2) {
               this.animCurrentFrame = this.animStartFrame;
               this.sysTime = var1 - (this.animCurrentFrame - this.animStartFrame) * this.animationFrameTime;
               return;
            }

            this.hasAnimation = false;
            this.animCurrentFrame = this.animEndFrame;
            this.sysTime = -1L;
         }
      }
   }

   public final void setAnimationSpeed(int var1) {
      this.animationFrameTime = var1 > 0 ? var1 : 1;
   }

   public final int getCurrentAnimFrame() {
      return this.animCurrentFrame;
   }

   public final void setAnimationRangeInTime(int var1, int var2) {
      this.animStartFrame = var1 >= 0 && var1 <= this.animLength ? var1 : 0;
      this.animEndFrame = var2 >= 0 && var2 <= this.animLength ? var2 : this.animLength;
      this.animCurrentFrame = this.animCurrentFrame < var1 ? var1 : (this.animCurrentFrame > var2 ? var2 : this.animCurrentFrame);
      this.sysTime = -1L;
   }

   public final void setAnimationMode(byte var1) {
      this.animationMode = var1;
      this.sysTime = -1L;
      this.hasAnimation = this.animLength > 0;
   }

   public final void disableAnimation() {
      this.hasAnimation = false;
   }

   public final boolean hasAnimation() {
      return this.hasAnimation;
   }

   public final void setTexture(ITexture var1) {
      V3Texture var2;
      this.mesh.setTexture((var2 = (V3Texture)var1).textures);
   }

   public final void OnRelease() {
      if (this.mesh != null) {
         this.mesh.dispose();
      }

      this.mesh = null;
   }

   static {
      new Matrix();
      new Matrix();
   }
}
