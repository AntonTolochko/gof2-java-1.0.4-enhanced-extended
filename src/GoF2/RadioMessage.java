package GoF2;

public final class RadioMessage {
   private Radio radio;
   private int textId;
   private int imageId;
   private int triggerCondition;
   private int triggerType;
   private int[] conditionsGroup;
   private boolean triggered;
   private boolean finished;
   private int lastWaypoint_;

   public RadioMessage(int var1, int var2, int var3, int var4) {
      this.textId = var1;
      this.imageId = var2;
      this.triggerCondition = var3;
      this.triggerType = var4;
      this.conditionsGroup = new int[]{var4};
      this.triggered = false;
      this.finished = false;
   }

   public RadioMessage(int var1, int var2, int var3, int[] var4) {
      this.textId = 854;
      this.imageId = 0;
      this.triggerCondition = 9;
      this.triggerType = var4[0];
      this.conditionsGroup = var4;
      this.triggered = false;
   }

   public final int getTextID() {
      return this.textId;
   }

   public final int getImageID() {
      return this.imageId;
   }

   public final void setRadio(Radio var1) {
      this.radio = var1;
   }

   public final boolean isTriggered() {
      return this.triggered;
   }

   public final boolean isOver() {
      return this.finished;
   }

   public final void finish() {
      this.finished = true;
   }

   public final boolean triggered(long var1, PlayerEgo var3) {
      if (this.triggered) {
         return false;
      } else {
         boolean var4;
         label251: {
            var4 = false;
            boolean var10000;
            switch (this.triggerCondition) {
               case 0:
                  if (var3.getRoute() != null) {
                     var4 = var3.getRoute().getCurrent() > this.lastWaypoint_ && this.lastWaypoint_ == this.triggerType;
                     this.lastWaypoint_ = var3.getRoute().getCurrent();
                  }
                  break label251;
               case 1:
                  Player[] var27 = var3.player.getEnemies();
                  int var15 = 0;

                  while (true) {
                     if (var15 >= this.conditionsGroup.length) {
                        break label251;
                     }

                     if (var27[this.conditionsGroup[var15]].isDead()) {
                        var4 = true;
                        break label251;
                     }

                     var15++;
                  }
               case 2:
                  Player[] var26 = var3.player.getEnemies();
                  int var14 = 0;

                  while (true) {
                     if (var14 >= this.conditionsGroup.length) {
                        break label251;
                     }

                     if (var26[this.conditionsGroup[var14]].friend && var26[this.conditionsGroup[var14]].isDead()) {
                        var4 = true;
                        break label251;
                     }

                     var14++;
                  }
               case 3:
                  var4 = var3.level.getEnemiesLeft() <= 0;
                  break label251;
               case 4:
                  var4 = var3.level.getFriendsLeft() <= 0;
                  break label251;
               case 5:
                  var4 = var1 >= this.triggerType;
                  break label251;
               case 6:
                  var10000 = this.radio.getMessageFromQueue(this.triggerType).triggered;
                  break;
               case 7:
               case 13:
               default:
                  break label251;
               case 8:
                  Player[] var13 = var3.player.getEnemies();
                  int var21 = 0;

                  while (true) {
                     if (var21 >= this.conditionsGroup.length) {
                        break label251;
                     }

                     if (!var13[var21].isAsteroid() && var13[this.conditionsGroup[var21]].isActive()) {
                        var4 = true;
                        break label251;
                     }

                     var21++;
                  }
               case 9:
                  var4 = true;
                  Player[] var20 = var3.player.getEnemies();
                  int var25 = 0;

                  while (true) {
                     if (var25 >= this.conditionsGroup.length) {
                        break label251;
                     }

                     if (!var20[this.conditionsGroup[var25]].isDead()) {
                        var4 = false;
                        break label251;
                     }

                     var25++;
                  }
               case 10:
                  Player[] var19 = var3.player.getEnemies();
                  int var12 = 0;

                  while (true) {
                     if (var12 >= this.conditionsGroup.length) {
                        break label251;
                     }

                     if (var19[this.conditionsGroup[var12]].friend && var19[this.conditionsGroup[var12]].isActive()) {
                        var4 = true;
                        break label251;
                     }

                     var12++;
                  }
               case 11:
                  // V3 1.0.4 explicitly pushes null before invoking Objective.achieved.
                  var10000 = ((Objective)null).achieved((int)var1);
                  break;
               case 12:
                  Player[] var11 = var3.player.getEnemies();
                  int var24 = 0;

                  while (true) {
                     if (var24 >= this.conditionsGroup.length) {
                        break label251;
                     }

                     if (var11[this.conditionsGroup[var24]].getHitpoints() < var11[this.conditionsGroup[var24]].getMaxHitpoints() / 2) {
                        var4 = true;
                        break label251;
                     }

                     var24++;
                  }
               case 14:
                  var10000 = ((PlayerFighter)var3.player.getEnemies()[this.triggerType].getKIPlayer()).lostMissionCrateToEgo();
                  break;
               case 15:
                  var4 = false;
                  Player[] var18 = var3.player.getEnemies();
                  int var10 = 0;

                  while (true) {
                     if (var10 >= var18.length) {
                        break label251;
                     }

                     if (var18[var10].isDead() && !var18[var10].isAsteroid()) {
                        var4 = true;
                        break label251;
                     }

                     var10++;
                  }
               case 16:
                  Player[] var9 = var3.player.getEnemies();
                  int var17 = 0;

                  while (true) {
                     if (var17 >= var9.length) {
                        break label251;
                     }

                     if (!var9[var17].isAsteroid() && var9[var17].isActive() && !var9[var17].isAlwaysFriend()) {
                        var4 = true;
                        break label251;
                     }

                     var17++;
                  }
               case 17:
                  Player[] var16 = var3.player.getEnemies();
                  var4 = true;
                  int var8 = 0;

                  while (true) {
                     if (var8 >= var16.length) {
                        break label251;
                     }

                     if (var8 != this.triggerType && !var16[var8].isAsteroid() && !var16[var8].isDead()) {
                        var4 = false;
                        break label251;
                     }

                     var8++;
                  }
               case 18:
                  var4 = ((PlayerFighter)var3.player.getEnemies()[this.triggerType].getKIPlayer()).lostCargo()
                     || ((PlayerFighter)var3.player.getEnemies()[this.triggerType].getKIPlayer()).unk151_();
                  break label251;
               case 19:
                  Player[] var7 = var3.player.getEnemies();
                  int var23 = 0;

                  while (true) {
                     if (var23 >= this.conditionsGroup.length) {
                        break label251;
                     }

                     if (var7[this.conditionsGroup[var23]].getHitpoints() < var7[this.conditionsGroup[var23]].getMaxHitpoints() / 4 * 3) {
                        var4 = true;
                        break label251;
                     }

                     var23++;
                  }
               case 20:
                  var4 = false;
                  int var6 = 0;
                  Player[] var2 = var3.player.getEnemies();
                  int var22 = 0;

                  while (true) {
                     if (var22 >= var2.length) {
                        break label251;
                     }

                     if (var2[var22].isDead()) {
                        var6++;
                     }

                     if (var6 >= this.triggerType) {
                        var4 = true;
                        break label251;
                     }

                     var22++;
                  }
               case 21:
                  if (!var3.player.getEnemies()[this.triggerType].getKIPlayer().stunned) {
                     break label251;
                  }

                  var10000 = true;
                  break;
               case 22:
                  var4 = var3.level.capturedCargoCount >= this.triggerType;
                  break label251;
               case 23:
                  Radar var5 = var3.radar;
                  var4 = var3.radar.targetedLandmark != null && var5.targetedLandmark instanceof PlayerStation;
                  break label251;
               case 24:
                  var10000 = !var3.player.getEnemies()[this.triggerType].isActive() && !var3.player.getEnemies()[this.triggerType].isDead();
            }

            var4 = var10000;
         }

         this.triggered = var4;
         if (this.triggered) {
            this.radio.setCurrentMessage(this);
         }

         return var4;
      }
   }
}
