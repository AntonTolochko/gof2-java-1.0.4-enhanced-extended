package GoF2;

public final class Objective {
   private int type;
   private int indexA_;
   private int indexB_;
   private Level level;

   public Objective(int var1, int var2, Level var3) {
      this.type = var1;
      this.indexA_ = var2;
      this.level = var3;
   }

   public Objective(int var1, int var2, int var3, Level var4) {
      this(var1, var2, var4);
      this.indexB_ = var3;
   }

   public final boolean achieved(int var1) {
      switch (this.type) {
         case 0:
            if (this.level.getEnemiesLeft() == 0) {
               return true;
            }

            return false;
         case 1:
            if (this.level.getEnemies()[this.indexA_].isDead()) {
               return true;
            }

            return false;
         case 2:
            if (this.level.getPlayerRoute().getLastWaypoint().reached_) {
               return true;
            }

            return false;
         case 3:
            if (var1 > this.indexA_) {
               return true;
            }

            return false;
         case 4:
            if (this.level.getMessages()[this.indexA_].isOver()) {
               return true;
            }

            return false;
         case 5:
            if (this.level.getFriendsLeft() == 0) {
               return true;
            }

            return false;
         case 6:
            if (this.level.getEnemies()[this.indexA_].isDead()) {
               return true;
            }

            return false;
         case 7:
            KIPlayer[] var18 = this.level.getEnemies();
            int var11 = 0;

            for (int var21 = 0; var21 < this.indexA_; var21++) {
               if (var18[var21].isDead()) {
                  var11++;
               }
            }

            if (var11 == this.indexA_) {
               return true;
            }

            return false;
         case 8:
            KIPlayer[] var20 = this.level.getAsteroids();
            int var10 = 0;

            for (int var17 = 0; var17 < var20.length; var17++) {
               if (var20[var17].isDead()) {
                  var10++;
               }
            }

            if (var10 > this.indexA_) {
               return true;
            }

            return false;
         case 9:
            KIPlayer[] var16 = this.level.getAsteroids();

            for (int var9 = 0; var9 < var16.length; var9++) {
               if (var9 >= this.indexA_) {
                  if (0 >= this.indexA_) {
                     return true;
                  }

                  return false;
               }
            }
            break;
         case 10:
            KIPlayer[] var8 = this.level.getAsteroids();

            for (int var15 = 0; var15 < var8.length; var15++) {
               if (var15 >= this.indexA_) {
                  return false;
               }
            }
            break;
         case 11:
            return ((PlayerFighter)this.level.getEnemies()[this.indexA_]).lostMissionCrateToEgo();
         case 12:
            return ((PlayerFighter)this.level.getEnemies()[this.indexA_]).diedWithMissionCrate();
         case 13:
            return false;
         case 14:
            if (this.level.unknown7f9_() >= this.indexA_) {
               return true;
            }

            return false;
         case 15:
            return this.level.getEnemies()[this.indexA_].player.isActive();
         case 16:
            KIPlayer[] var14 = this.level.getEnemies();

            for (int var7 = 0; var7 < var14.length; var7++) {
               if (!((PlayerFighter)var14[var7]).lostMissionCrateToEgo()) {
                  return false;
               }
            }

            return true;
         case 17:
            KIPlayer[] var6 = this.level.getEnemies();

            for (int var13 = 0; var13 < var6.length; var13++) {
               if (((PlayerFighter)var6[var13]).diedWithMissionCrate()) {
                  return true;
               }
            }

            return false;
         case 18:
            KIPlayer[] var19 = this.level.getEnemies();
            int var5 = 0;

            for (int var12 = this.indexA_; var12 < this.indexB_; var12++) {
               if (var19[var12].isDead()) {
                  var5++;
               }
            }

            if (var5 == this.indexB_ - this.indexA_) {
               return true;
            }

            return false;
         case 19:
            return this.level.friendCargoWasStolen();
         case 20:
         case 21:
            KIPlayer[] var4 = this.level.getEnemies();
            int var2 = 0;

            for (int var3 = this.indexA_; var3 < this.indexB_; var3++) {
               if (var4[var3].isDead() && var4[var3].race == 8) {
                  var2++;
               }
            }

            if (this.type == 20) {
               if (var2 == this.indexB_ - this.indexA_ && this.level.egoScore > this.level.challengerScore) {
                  return true;
               }

               return false;
            }

            if (var2 == this.indexB_ - this.indexA_ && this.level.egoScore <= this.level.challengerScore) {
               return true;
            }

            return false;
         case 22:
            if (this.level.getMessages()[this.level.getMessages().length - 1].isOver()) {
               return true;
            }

            return false;
         case 23:
            return this.level.getEnemies()[this.indexA_].stunned;
         case 24:
         default:
            break;
         case 25:
            if (this.level.getEnemies()[this.indexA_].speed == 0) {
               return true;
            }

            return false;
      }

      return false;
   }

   public final boolean isSurvivalObjective() {
      return this.type == 3;
   }
}
