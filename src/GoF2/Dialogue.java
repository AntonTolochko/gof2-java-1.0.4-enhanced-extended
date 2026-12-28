package GoF2;

import AE.GlobalStatus;

public final class Dialogue {
   private byte[] face;
   private String message;
   private String name;
   private TextBox textBox;
   private int type;
   private int page;
   private Mission mission;
   private Popup popup = new Popup();
   private boolean popupOpen;
   private Level level;

   public Dialogue(Mission var1, Level var2, int var3) {
      this();
      this.level = var2;
      this.set(var1, var3);
   }

   public Dialogue() {
      this.popup.set(GlobalStatus.gameText.getText(216), true);
      this.popupOpen = false;
   }

   public Dialogue(String var1, String var2, byte[] var3) {
      this();
      if (this.textBox == null) {
         this.textBox = new TextBox(15, 25, GlobalStatus.screenWidth - 10 - 20, GlobalStatus.screenHeight - 22 - 8 - 40 + 13, null);
      }

      this.textBox.set(var3, var2, true);
      this.textBox.setText(var1);
      this.name = var2;
      TextBox var4 = this.textBox;
      this.textBox.topPadding = 0;
   }

   public Dialogue(String var1) {
      this(var1, GlobalStatus.gameText.getText(835), Globals.CHAR_COMPUTER);
   }

   public static boolean hasBriefingDialogue(int var0) {
      return var0 >= 0 && var0 < StoryData.BRIEFINGS.length && StoryData.BRIEFINGS[var0][1] != 0;
   }

   public static boolean hasSuccessDialogue(int var0) {
      return var0 >= 0 && var0 < StoryData.SUCCESSES.length && StoryData.SUCCESSES[var0][1] != 0;
   }

   public final void set(Mission var1, int var2) {
      this.mission = var1;
      this.type = var2;
      if (var2 == 2) {
         Agent var4;
         if ((var4 = var1.getAgent()) != null && !var4.isGenericAgent_()) {
            var4.setOfferAccepted(false);
         }

         var1.setFailed(true);
      } else if (var2 == 1) {
         Object var5 = null;
         var1.setWon(true);
      }

      this.page = 0;
      if (this.textBox == null) {
         this.textBox = new TextBox(15, 25, GlobalStatus.screenWidth - 10 - 20, GlobalStatus.screenHeight - 22 - 8 - 40 + 13, null);
      }

      try {
         this.loadContent_();
      } catch (Exception var3) {
         var3.printStackTrace();
      }

      GlobalStatus.soundManager.playSfx(3);
   }

   public final void OnRelease() {
      this.face = null;
      this.textBox = null;
   }

   public final boolean OnKeyPress_(int var1) {
      if (!this.popupOpen) {
         if (var1 == 16384) {
            boolean var10000;
            if (this.page < this.length() - 1) {
               this.page++;
               this.loadContent_();
               var10000 = true;
            } else {
               var10000 = false;
            }

            if (!var10000) {
               return false;
            }
         }

         if (var1 == 8192) {
            if (this.page > 0) {
               this.page--;
               this.loadContent_();
               boolean var3 = true;
            } else {
               boolean var4 = false;
            }
         }
      }

      if (var1 == 256 && (!this.lastPageOn() || !this.firstPageOn())) {
         this.popupOpen = !this.popupOpen;
         if (!this.popupOpen && this.popup.getChoice()) {
            return false;
         }
      }

      if (var1 == 4 && this.popupOpen) {
         this.popup.left();
      }

      if (var1 == 32 && this.popupOpen) {
         this.popup.right();
      }

      return true;
   }

   public final boolean handleScrollPress_(int var1, int var2) {
      if ((var1 & 64) != 0) {
         this.textBox.scrollUp(var2);
      }

      if ((var1 & 2) != 0) {
         this.textBox.scrollDown(var2);
      }

      return true;
   }

   private int length() {
      return this.mission.isCampaignMission() && this.type < 2 ? pages().length / 2 : 1;
   }

   private short[] pages() {
      int id = Status.getCurrentCampaignMission();
      if (id < 0 || id >= StoryData.BRIEFINGS.length) return new short[]{0, 0};
      return this.type == 0 ? StoryData.BRIEFINGS[id] : StoryData.SUCCESSES[id];
   }

   private boolean firstPageOn() {
      return this.page == 0;
   }

   private boolean lastPageOn() {
      return this.page == this.length() - 1;
   }

   private void loadContent_() {
      short var1 = -1;
      if (this.mission.isCampaignMission() || this.type == 2 && Status.getCurrentCampaignMission() == StoryStage.ESCAPE_VOID) {
         short[] script = this.type < 2 ? pages() : null;
         var1 = script == null ? 16 : script[2 * this.page];
         this.face = Globals.CHAR_IMAGES[var1];
         this.name = GlobalStatus.gameText.getText(var1 + 819);
         if (script != null) {
            short text = script[2 * this.page + 1];
            this.message = text < 0 ? StoryData.DIALOGUE_TEXTS[-text - 1] : GlobalStatus.gameText.getText(text);
         } else {
            int var5;
            String var6 = (var5 = Status.getCurrentCampaignMission()) != StoryStage.INTERCEPT_CONVOY && var5 != StoryStage.FIND_WORMHOLE && var5 != StoryStage.ATTACK_MOTHERSHIP ? "" : GlobalStatus.gameText.getText(256);
            this.message = GlobalStatus.gameText.getText(213) + "\n" + var6 + "\n\n" + GlobalStatus.gameText.getText(156);
         }
      } else {
         if (this.page % 2 == 0) {
            this.face = this.mission.getClientImage();
            this.name = this.mission.getClientName();
         } else {
            this.face = Globals.CHAR_IMAGES[0];
            this.name = GlobalStatus.gameText.getText(819);
         }

         if (this.type == 0) {
            if (this.mission.getType() == 12) {
               this.message = GlobalStatus.gameText.getText(194);
            } else if (this.mission.getType() == 7) {
               this.message = GlobalStatus.gameText.getText(200);
            } else {
               this.message = GlobalStatus.gameText.getText(GameText.MISSION_START_MSG[GlobalStatus.random.nextInt(GameText.MISSION_START_MSG.length)]);
            }
         } else if (this.type == 1) {
            boolean var2 = this.mission.getAgent() != null ? this.mission.getAgent().isSpecialAgent() : false;
            if (this.mission.getType() == 12) {
               this.message = GlobalStatus.gameText.getText(192)
                  + (var2 ? "\n\n" + Status.replaceTokens(GlobalStatus.gameText.getText(211), this.mission.getAgent().getStationName(), "#S") : "");
               this.message = Status.replaceTokens(Status.replaceTokens(this.message, this.level.egoScore + "", "#Q1"), this.level.challengerScore + "", "#Q2");
            } else {
               this.message = GlobalStatus.gameText.getText(GameText.MISSION_SUCCESS_MSG[GlobalStatus.random.nextInt(GameText.MISSION_SUCCESS_MSG.length)])
                  + "\n\n"
                  + (
                     var2
                        ? Status.replaceTokens(GlobalStatus.gameText.getText(211), this.mission.getAgent().getStationName(), "#S")
                        : GlobalStatus.gameText.getText(97)
                  );
            }

            Status.getStanding().increase(this.mission.getClientRace());
         } else if (this.mission.getType() == 12) {
            this.message = Status.replaceTokens(
               Status.replaceTokens(GlobalStatus.gameText.getText(193), this.level.egoScore + "", "#Q1"), this.level.challengerScore + "", "#Q2"
            );
         } else {
            this.message = GlobalStatus.gameText.getText(GameText.MISSION_LOST_MSG[GlobalStatus.random.nextInt(GameText.MISSION_LOST_MSG.length)])
               + "\n\n"
               + GlobalStatus.gameText.getText(213);
         }
      }

      this.textBox.set(this.face, this.name, var1 == 16 ? true : this.page % 2 == 1);
      this.textBox.setText(this.message);
      TextBox var7 = this.textBox;
      this.textBox.topPadding = 0;
      if (var1 == 19) {
         byte var4 = 3;
         var7 = this.textBox;
         this.textBox.font = var4;
      } else {
         byte var3 = 1;
         var7 = this.textBox;
         this.textBox.font = var3;
      }
   }

   public final void draw() {
      Layout.drawMask(10, 10, GlobalStatus.screenWidth - 20, this.textBox.getHeight_());
      Layout.drawTitleBarWindow(this.name, 10, 10, GlobalStatus.screenWidth - 20, this.textBox.getHeight_(), false);
      this.textBox.draw();
      Layout.drawFooter(
         this.lastPageOn()
            ? (
               this.mission.isCampaignMission() && this.type == 2
                  ? GlobalStatus.gameText.getText(67)
                  : (this.type != 2 && this.type != 1 ? GlobalStatus.gameText.getText(76) : GlobalStatus.gameText.getText(253))
            )
            : GlobalStatus.gameText.getText(75),
         !this.firstPageOn() ? GlobalStatus.gameText.getText(74) : "",
         !this.lastPageOn() || !this.firstPageOn()
      );
      if (this.popupOpen) {
         this.popup.draw();
      }
   }

   public final void drawInterupring_() {
      Layout.fillClip();
      Layout.drawTitleBarWindow(this.name, 10, 10, GlobalStatus.screenWidth - 20, this.textBox.getHeight_() + 20, true);
      this.textBox.draw();
      Layout.drawTextItem(GlobalStatus.gameText.getText(35), 10, 10 + this.textBox.getHeight_(), GlobalStatus.screenWidth - 20, true, true);
   }
}
