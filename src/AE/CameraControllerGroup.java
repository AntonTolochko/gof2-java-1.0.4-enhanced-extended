package AE;

public final class CameraControllerGroup extends Group {
   private CameraController_[] controllers = null;

   public final void addController(CameraController_ var1) {
      if (this.controllers == null) {
         this.controllers = new CameraController_[1];
         this.controllers[0] = var1;
      } else {
         CameraController_[] var2 = new CameraController_[this.controllers.length + 1];
         System.arraycopy(this.controllers, 0, var2, 0, this.controllers.length);
         var2[this.controllers.length] = var1;
         this.controllers = var2;
      }
   }

   public final void updateTransform(boolean var1) {
      if (this.controllers != null) {
         if (this.boundsDirty_ || var1) {
            if (this.transformDirty_ || var1) {
               if (this.group != null) {
                  this.tempTransform = this.group.tempTransform.multiplyTo(this.globalTransform, this.tempTransform);
               } else {
                  this.tempTransform.set(this.globalTransform);
               }
            }

            for (GraphNode var2 = this.head; var2 != null; var2 = var2.parent) {
               var2.updateTransform(this.transformDirty_ || var1);
            }

            this.boundingSphere.setXYZR(this.tempTransform.getPositionX(), this.tempTransform.getPositionY(), this.tempTransform.getPositionZ(), 0);

            for (GraphNode var3 = this.head; var3 != null; var3 = var3.parent) {
               this.boundingSphere.merge(var3.boundingSphere);
            }

            this.boundsDirty_ = false;
            this.transformDirty_ = false;
         }

         for (int var4 = this.controllers.length - 1; var4 >= 0; var4--) {
            if (this.controllers[var4].isInLookAtMode()) {
               this.controllers[var4].update();
            }
         }
      }

      if (this.boundsDirty_ || var1) {
         if (this.transformDirty_ || var1) {
            if (this.group != null) {
               this.tempTransform = this.group.tempTransform.multiplyTo(this.globalTransform, this.tempTransform);
            } else {
               this.tempTransform.set(this.globalTransform);
            }
         }

         for (GraphNode var5 = this.head; var5 != null; var5 = var5.parent) {
            var5.updateTransform(this.transformDirty_ || var1);
         }

         this.boundingSphere.setXYZR(this.tempTransform.getPositionX(), this.tempTransform.getPositionY(), this.tempTransform.getPositionZ(), 0);

         for (GraphNode var6 = this.head; var6 != null; var6 = var6.parent) {
            this.boundingSphere.merge(var6.boundingSphere);
         }

         this.boundsDirty_ = false;
         this.transformDirty_ = false;
      }
   }
}
