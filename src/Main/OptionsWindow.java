package Main;

import AE.GlobalStatus;
import AE.SoundManager;
import AE.TextInput;
import AE.Time;
import AE.Math.AEMath;
import AE.PaintCanvas.Font;
import GoF2.GameRecord;
import GoF2.GameText;
import GoF2.Layout;
import GoF2.LoadingScreen;
import GoF2.Popup;
import GoF2.RecordHandler;
import GoF2.SaveSummary;
import GoF2.Status;
import GoF2.TextBox;
import javax.microedition.lcdui.Image;

public final class OptionsWindow {
   private static int posX;
   private static int headerHeight;
   private static int windowWidth;
   private static int[] menuItemCounts = new int[]{6, 4, 3, 4, 3, 3, 11, 0, 0, 2, 12, 0, 3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
   private Image gameLogo;
   private int fontSpacingY;
   private int saveGameItemHeight;
   private int selectedRow;
   private int subMenu;
   private String saveInfo;
   private Popup confirmPopup;
   private boolean confirmPopupOpen;
   private boolean forcePauseMenu_;
   private SaveSummary[] saves;
   private boolean notice;
   private ListWindow_ manualWindow;
   private TextBox credits;
   private TextBox instructions;
   private TextBox controls;
   private TextBox hidden__;
   private TextInput nameInput;
   private int frameTime;
   private int musicLevel;
   private int soundLevel;
   private int recordWindowWidth;
   private boolean webAccessAvailable = false;
   private String operatorURL = null;
   private String operatorsPrompt = null;
   private String operatorMenuEntry = null;
   private int wapMode = -1;
   private boolean unused_b06 = false;
   private Image unused_b34 = null;
   private int optionsListPosY;

   public OptionsWindow() {
      this.initWapItem();
      if (this.webAccessAvailable) {
         menuItemCounts[0] = 7;
      }

      this.gameLogo = LoadingScreen.getGameLogo();
      headerHeight = this.gameLogo.getHeight() + 25;
      this.optionsListPosY = headerHeight + 16;
      windowWidth = 117;
      posX = GlobalStatus.screenWidth - windowWidth >> 1;
      this.fontSpacingY = Font.getFontSpacingY();
      this.selectedRow = 0;
      this.subMenu = 0;
      this.confirmPopup = new Popup(20, GlobalStatus.screenHeight / 2, GlobalStatus.screenWidth - 40);
      this.notice = this.confirmPopupOpen = false;
      this.forcePauseMenu_ = false;
      this.credits = new TextBox(
         posX / 2 + 8,
         this.optionsListPosY,
         windowWidth + posX - 16,
         GlobalStatus.screenHeight - headerHeight - 48,
         GlobalStatus.gameText.getText(23) + "\n\n" + GlobalStatus.gameText.getText(25)
      );
      this.instructions = new TextBox(posX / 2 + 8, this.optionsListPosY, windowWidth + posX - 16, GlobalStatus.screenHeight - headerHeight - 48, "");
      this.controls = new TextBox(
         posX / 2 + 8, this.optionsListPosY, windowWidth + posX - 16, GlobalStatus.screenHeight - headerHeight - 48, GlobalStatus.gameText.getText(22)
      );
      this.hidden__ = new TextBox(posX + 8, this.optionsListPosY, windowWidth - 16, GlobalStatus.screenHeight - headerHeight - 48, "");
      String[] var1 = new String[GameText.helpFull.length];

      for (int var2 = 0; var2 < var1.length; var2++) {
         var1[var2] = GlobalStatus.gameText.getText(GameText.helpTitles[var2]);
      }

      this.manualWindow = new ListWindow_(posX, headerHeight + 2, windowWidth, GlobalStatus.screenHeight - headerHeight - 16 - 10, null);
      this.manualWindow.setRowHeight(12);
      this.manualWindow.setEntries(0, var1);
      this.manualWindow.setSelectionHighlight(true);
      this.manualWindow.setBackGroundDraw(false);
      this.manualWindow.decFontIndex_();
      this.nameInput = new TextInput(10);
      this.musicLevel = GlobalStatus.musicVolume;
      this.soundLevel = GlobalStatus.sfxVolume;
      menuItemCounts[12] = 2;
   }

   private static String unescape(String var0) {
      int var1 = 0;
      int var2 = var0.length();
      StringBuffer var3 = new StringBuffer();

      while (var1 < var2) {
         char var4;
         if ((var4 = var0.charAt(var1)) == '\\' && var1 + 6 <= var2 && var0.charAt(var1 + 1) == 'u') {
            var4 = (char)Integer.parseInt(var0.substring(var1 + 2, var1 + 6), 16);
            var3.append(var4);
            var1 += 6;
         } else {
            var3.append(var4);
            var1++;
         }
      }

      return var3.toString();
   }

   private void initWapItem() {
      try {
         try {
            this.operatorURL = GlobalStatus.midlet.getAppProperty("Operator-URL-ru");
            this.operatorMenuEntry = GlobalStatus.midlet.getAppProperty("Operator-Menu-ru");
         } catch (Exception var10) {
            this.webAccessAvailable = false;
            this.operatorURL = null;
            this.operatorsPrompt = null;
            this.operatorMenuEntry = null;

            try {
               this.operatorURL = GlobalStatus.midlet.getAppProperty("Operator-URL-gn");
               this.operatorMenuEntry = GlobalStatus.midlet.getAppProperty("Operator-Menu-gn");
            } catch (Exception var9) {
               this.webAccessAvailable = false;
               return;
            }

            if (this.operatorURL == null || this.operatorMenuEntry == null) {
               this.webAccessAvailable = false;
               return;
            }
         }

         if (this.operatorURL == null || this.operatorMenuEntry == null) {
            try {
               this.operatorURL = GlobalStatus.midlet.getAppProperty("Operator-URL-gn");
               this.operatorMenuEntry = GlobalStatus.midlet.getAppProperty("Operator-Menu-gn");
            } catch (Exception var8) {
               this.webAccessAvailable = false;
               return;
            }
         }

         try {
            this.operatorsPrompt = GlobalStatus.midlet.getAppProperty("Operator-Prompt-ru");
         } catch (Exception var7) {
            this.operatorsPrompt = null;

            try {
               this.operatorsPrompt = GlobalStatus.midlet.getAppProperty("Operator-Prompt-gn");
            } catch (Exception var6) {
            }
         }

         if (this.operatorsPrompt == null) {
            try {
               this.operatorsPrompt = GlobalStatus.midlet.getAppProperty("Operator-Prompt-gn");
            } catch (Exception var5) {
            }
         }

         if (this.operatorsPrompt != null) {
            this.operatorsPrompt = unescape(this.operatorsPrompt);
         }

         if (this.operatorMenuEntry != null) {
            this.operatorMenuEntry = unescape(this.operatorMenuEntry);
         }

         System.out.println("wap_url: " + this.operatorURL);
         System.out.println("wap_menu: " + this.operatorMenuEntry);
         System.out.println("wap_prompt: " + this.operatorsPrompt);
         String var1 = GlobalStatus.midlet.getAppProperty("Operator-Mode");
         if (this.operatorURL != null && var1 != null) {
            char[] var2 = new char[]{'1', '2'};

            for (int var3 = 0; var3 < var2.length; var3++) {
               int var4;
               if ((var4 = var1.indexOf(String.valueOf(var2[var3]))) >= 0) {
                  this.wapMode = Integer.valueOf(String.valueOf(var1.charAt(var4))).intValue();
               }
            }

            System.out.println("wap_mode: " + this.wapMode);
            if (this.wapMode < 1 || this.wapMode > 2) {
               this.wapMode = 2;
            }

            this.webAccessAvailable = true;
         } else {
            throw new Exception();
         }
      } catch (Exception var11) {
         this.webAccessAvailable = false;
      }
   }

   private String slotLabel(int slot) {
      String prefix = (slot + 1) + ".  ";
      SaveSummary entry = this.saves[slot];
      if (entry == null) return prefix + GlobalStatus.gameText.getText(26);
      if (entry == SaveSummary.UNREADABLE) return prefix + "Unreadable";
      return prefix + Time.timeToHM(entry.playTime) + (slot == 3 ? " AUTOSAVE" : " " + entry.stationName);
   }

   private void refreshSlots() {
      this.saves = new RecordHandler().readSummaries();
      this.recordWindowWidth = 0;
      for (int i = 0; i < this.saves.length; i++) {
         this.recordWindowWidth = Math.max(this.recordWindowWidth, Font.getTextWidth(slotLabel(i), 1));
      }
      this.recordWindowWidth += 24;
   }

   private void notifyPlayer(String message) {
      this.confirmPopup.set(message, false);
      this.notice = this.confirmPopupOpen = true;
   }

   public final void OnRelease() {
      this.saves = null;
      this.confirmPopup = null;
      this.gameLogo = null;
   }

   public final void scrollAndTick_(int var1, int var2) {
      this.frameTime = var2;
      Layout.addTicks(var2);
      if ((var1 & 64) != 0) {
         if (this.subMenu >= 15) {
            this.instructions.scrollUp(var2);
            return;
         }

         if (this.subMenu == 8) {
            this.credits.scrollUp(var2);
            return;
         }

         if (this.subMenu == 7) {
            this.controls.scrollUp(var2);
            return;
         }
      } else if ((var1 & 2) != 0) {
         if (this.subMenu >= 15) {
            this.instructions.scrollDown(var2);
            return;
         }

         if (this.subMenu == 8) {
            this.credits.scrollDown(var2);
            return;
         }

         if (this.subMenu == 7) {
            this.controls.scrollDown(var2);
         }
      }
   }

   public final boolean update() {
      if (this.notice) {
         this.notice = this.confirmPopupOpen = false;
         return false;
      }
      switch (this.subMenu) {
         case 0:
            if (this.confirmPopupOpen && this.selectedRow == 5) {
               if (this.confirmPopup.getChoice()) {
                  GlobalStatus.applicationManager.Quit();
                  return true;
               }

               this.confirmPopupOpen = false;
               return false;
            }

            switch (this.selectedRow) {
               case 0:
                  if (Status.getPlayingTime() <= 0L) {
                     Status.startNewGame();
                     GlobalStatus.applicationManager.SetCurrentApplicationModule(GlobalStatus.scenes[2]);
                     SoundManager.stopMusic__();
                     return true;
                  }

                  if (!this.confirmPopupOpen) {
                     this.confirmPopup.set(GlobalStatus.gameText.getText(30), true);
                     this.confirmPopupOpen = true;
                     return false;
                  }

                  if (this.confirmPopup.getChoice()) {
                     Status.startNewGame();
                     GlobalStatus.applicationManager.SetCurrentApplicationModule(GlobalStatus.scenes[2]);
                     SoundManager.stopMusic__();
                     return true;
                  }

                  this.confirmPopupOpen = false;
                  return false;
               case 1:
               case 2:
                  this.subMenu = this.selectedRow;
                  this.refreshSlots();
                  this.selectedRow = 0;
                  return false;
               case 3:
                  this.subMenu = 3;
                  this.selectedRow = 0;
                  return false;
               case 4:
                  this.subMenu = 4;
                  this.selectedRow = 0;
                  return false;
               case 5:
                  if (!this.confirmPopupOpen) {
                     this.confirmPopup.set(GlobalStatus.gameText.getText(31), true);
                     this.confirmPopupOpen = true;
                  }

                  return false;
               case 6:
                  if (this.webAccessAvailable) {
                     switch (this.wapMode) {
                        case 1:
                           try {
                              if (!this.confirmPopupOpen && this.operatorsPrompt != null) {
                                 this.confirmPopup.set(this.operatorsPrompt, true);
                              } else if (this.operatorsPrompt == null || this.confirmPopup.getChoice()) {
                                 GlobalStatus.midlet.platformRequest(this.operatorURL);
                                 GlobalStatus.applicationManager.Quit();
                                 return true;
                              }

                              if (this.operatorsPrompt != null) {
                                 this.confirmPopupOpen = !this.confirmPopupOpen;
                              }
                           } catch (Exception var3) {
                           }

                           return false;
                        default:
                           try {
                              if (!this.confirmPopupOpen && this.operatorsPrompt != null) {
                                 this.confirmPopup.set(this.operatorsPrompt, true);
                              } else if (this.operatorsPrompt == null || this.confirmPopup.getChoice()) {
                                 GlobalStatus.midlet.platformRequest(this.operatorURL);
                              }

                              if (this.operatorsPrompt != null) {
                                 this.confirmPopupOpen = !this.confirmPopupOpen;
                              }
                           } catch (Exception var2) {
                           }

                           return false;
                     }
                  }

                  return false;
               default:
                  return false;
            }
         case 1:
            if (this.saves[this.selectedRow] == null) break;
            if (this.saves[this.selectedRow] == SaveSummary.UNREADABLE) {
               notifyPlayer("Cannot read this save.");
               break;
            }
            if (!this.confirmPopupOpen && Status.getPlayingTime() > 0L) {
               this.confirmPopup.set(GlobalStatus.gameText.getText(29), true);
               this.confirmPopupOpen = true;
               break;
            }
            boolean load = !this.confirmPopupOpen || this.confirmPopup.getChoice();
            this.confirmPopupOpen = false;
            if (load && this.loadGameRecord()) return true;
            break;
         case 2:
            if (!this.confirmPopupOpen && this.saves[this.selectedRow] != null) {
               this.confirmPopup.set(GlobalStatus.gameText.getText(27), true);
               this.confirmPopupOpen = true;
               break;
            }
            boolean save = !this.confirmPopupOpen || this.confirmPopup.getChoice();
            this.confirmPopupOpen = false;
            if (save) {
               GlobalStatus.loadingScreen.startLoading_(false);
               boolean saved = new RecordHandler().saveGame(this.selectedRow);
               this.refreshSlots();
               GlobalStatus.loadingScreen.close();
               notifyPlayer(saved ? GlobalStatus.gameText.getText(28) : "Save failed.");
            }
            break;
         case 3:
            this.optionsRight();
            break;
         case 4:
            switch (this.selectedRow) {
               case 0:
                  this.subMenu = 6;
                  this.selectedRow = 0;
                  this.manualWindow.selectedEntry = 0;
                  return false;
               case 1:
                  this.subMenu = 7;
                  return false;
               case 2:
                  this.subMenu = 8;
                  return false;
               default:
                  return false;
            }
         case 5:
            if (this.confirmPopupOpen) {
               if (this.confirmPopup.getChoice()) {
                  GlobalStatus.applicationManager.SetCurrentApplicationModule(GlobalStatus.scenes[0]);
                  GlobalStatus.soundManager.playMusic(0);
                  return true;
               }

               this.confirmPopupOpen = false;
            } else {
               switch (this.selectedRow) {
                  case 0:
                     this.subMenu = 3;
                     this.selectedRow = 0;
                     return false;
                  case 1:
                     this.subMenu = 4;
                     this.selectedRow = 0;
                     return false;
                  case 2:
                     if (!this.confirmPopupOpen) {
                        this.confirmPopup.set(GlobalStatus.gameText.getText(31), true);
                        this.confirmPopupOpen = true;
                     }
               }
            }
            break;
         case 6:
            this.instructions.zeroTopPadding();
            this.instructions.setText(GlobalStatus.gameText.getText(GameText.helpFull[this.selectedRow]));
            this.subMenu = 15 + this.selectedRow;
            System.out.println(this.selectedRow + "  " + this.subMenu);
         case 7:
         case 8:
         case 10:
         default:
            break;
         case 9:
            switch (this.selectedRow) {
               case 0:
                  if (Status.getPlayingTime() > 0L) {
                     if (!this.confirmPopupOpen) {
                        this.confirmPopup.set(GlobalStatus.gameText.getText(30), true);
                        this.confirmPopupOpen = true;
                        return false;
                     }

                     if (this.confirmPopup.getChoice()) {
                        this.subMenu = 11;
                        this.selectedRow = 0;
                     }

                     this.confirmPopupOpen = false;
                  } else {
                     this.subMenu = 11;
                     this.selectedRow = 0;
                  }
                  break;
               case 1:
                  this.subMenu = 10;
                  this.selectedRow = 0;
            }
      }

      return false;
   }

   private boolean loadGameRecord() {
      GameRecord record = new RecordHandler().loadGame(this.selectedRow);
      if (record == null) {
         notifyPlayer("Cannot load this save.");
         return false;
      }
      record.restore();
      ((ModStation)GlobalStatus.scenes[1]).fromGameSave();
      GlobalStatus.applicationManager.SetCurrentApplicationModule(GlobalStatus.scenes[1]);
      return true;
   }

   public final void scrollUp(int var1) {
      if (!this.confirmPopupOpen) {
         if (this.subMenu != 7 && this.subMenu != 8 && this.subMenu != 13 && this.subMenu != 14 && this.subMenu < 15) {
            if (this.selectedRow > 0) {
               this.selectedRow--;
            } else {
               this.selectedRow = menuItemCounts[this.subMenu] - 1;
            }

            if (this.selectedRow == 2 && this.subMenu == 0 && Status.getPlayingTime() == 0L) {
               this.selectedRow--;
            }

            if (this.subMenu == 6) {
               this.manualWindow.scrollUp();
               return;
            }
         } else if (this.subMenu == 13) {
            this.hidden__.scrollDown(var1);
         }
      }
   }

   public final void scrollDown(int var1) {
      if (!this.confirmPopupOpen) {
         if (this.subMenu != 7 && this.subMenu != 8 && this.subMenu != 13 && this.subMenu != 14 && this.subMenu < 15) {
            if (this.selectedRow < menuItemCounts[this.subMenu] - 1) {
               this.selectedRow++;
            } else {
               this.selectedRow = 0;
            }

            if (this.selectedRow == 2 && this.subMenu == 0 && Status.getPlayingTime() == 0L) {
               this.selectedRow++;
            }

            if (this.subMenu == 6) {
               this.manualWindow.scrollDown();
               return;
            }
         } else if (this.subMenu == 13) {
            this.hidden__.scrollUp(var1);
         }
      }
   }

   public final void optionsLeft() {
      if (this.confirmPopupOpen) {
         this.confirmPopup.left();
      } else {
         if (this.subMenu == 3) {
            switch (this.selectedRow) {
               case 0:
                  this.musicLevel--;
                  this.updateMusicLevel();
                  return;
               case 1:
                  this.soundLevel--;
                  this.updateSoundLevel();
                  return;
               case 2:
                  this.optionsRight();
                  return;
               case 3:
                  this.optionsRight();
            }
         }
      }
   }

   private void updateSoundLevel() {
      if (this.soundLevel < 0) {
         this.soundLevel = 3;
      }

      if (this.soundLevel > 3) {
         this.soundLevel = 0;
      }

      switch (this.soundLevel) {
         case 0:
            GlobalStatus.sfxOn = true;
            GlobalStatus.soundManager.setSfxVolume(60);
            break;
         case 1:
            GlobalStatus.sfxOn = true;
            GlobalStatus.soundManager.setSfxVolume(80);
            break;
         case 2:
            GlobalStatus.sfxOn = true;
            GlobalStatus.soundManager.setSfxVolume(100);
            break;
         case 3:
            GlobalStatus.sfxOn = false;
      }

      GlobalStatus.sfxVolume = this.soundLevel;
   }

   private void updateMusicLevel() {
      if (this.musicLevel < 0) {
         this.musicLevel = 3;
      }

      if (this.musicLevel > 3) {
         this.musicLevel = 0;
      }

      switch (this.musicLevel) {
         case 0:
            GlobalStatus.musicOn = true;
            GlobalStatus.soundManager.setMusicVolume(60);
            if (GlobalStatus.applicationManager.GetCurrentApplicationModule() != GlobalStatus.scenes[2] && !SoundManager.isMusicPlaying()) {
               GlobalStatus.soundManager.playMusic(0);
            }
            break;
         case 1:
            GlobalStatus.musicOn = true;
            GlobalStatus.soundManager.setMusicVolume(80);
            break;
         case 2:
            GlobalStatus.musicOn = true;
            GlobalStatus.soundManager.setMusicVolume(100);
            if (GlobalStatus.applicationManager.GetCurrentApplicationModule() != GlobalStatus.scenes[2] && !SoundManager.isMusicPlaying()) {
               GlobalStatus.soundManager.playMusic(0);
            }
            break;
         case 3:
            SoundManager.stopMusic__();
            GlobalStatus.musicOn = false;
      }

      GlobalStatus.musicVolume = this.musicLevel;
   }

   public final void optionsRight() {
      if (this.confirmPopupOpen) {
         this.confirmPopup.right();
      } else {
         if (this.subMenu == 3) {
            switch (this.selectedRow) {
               case 0:
                  this.musicLevel++;
                  this.updateMusicLevel();
                  return;
               case 1:
                  this.soundLevel++;
                  this.updateSoundLevel();
                  return;
               case 2:
                  if (GlobalStatus.vibrationOn = !GlobalStatus.vibrationOn) {
                     GlobalStatus.vibrate(150);
                     return;
                  }
                  break;
               case 3:
                  GlobalStatus.invertedControlsOn = !GlobalStatus.invertedControlsOn;
            }
         }
      }
   }

   public final boolean goBack() {
      if (this.confirmPopupOpen) {
         return false;
      } else if (this.subMenu != 0 && this.subMenu != 5) {
         boolean settingsFailed = this.subMenu == 3 && !new RecordHandler().writeOptions();

         if (this.subMenu == 7) {
            this.selectedRow = 1;
            this.subMenu = 4;
            return false;
         } else if (this.subMenu == 6) {
            this.selectedRow = 0;
            this.subMenu = 4;
            return false;
         } else if (this.subMenu >= 15) {
            this.subMenu = 6;
            return false;
         } else if (this.subMenu == 10) {
            this.selectedRow = 1;
            this.subMenu = 9;
            return false;
         } else if (this.subMenu == 8) {
            this.selectedRow = 2;
            this.subMenu = 4;
            return false;
         } else if (this.subMenu == 12) {
            this.subMenu = 11;
            return false;
         } else if (this.subMenu == 11) {
            return false;
         } else {
            if (this.subMenu > 0 || this.subMenu == 9) {
               if (this.subMenu == 9) {
                  this.selectedRow = 0;
               } else {
                  this.selectedRow = this.subMenu;
               }

               this.subMenu = 0;
               if (this.forcePauseMenu_) {
                  this.resetPauseMenu();
               }
            }
            if (settingsFailed) notifyPlayer("Could not save settings.");
            return false;
         }
      } else {
         return true;
      }
   }

   public final boolean update1_() {
      this.update();
      return false;
   }

   public final void reset_(int var1) {
      this.selectedRow = var1;
      this.subMenu = 0;
   }

   public final void resetPauseMenu() {
      this.subMenu = 5;
      this.selectedRow = 0;
      this.notice = this.confirmPopupOpen = false;
      this.forcePauseMenu_ = true;
   }

   public final void draw() {
      GlobalStatus.graphics.drawImage(this.gameLogo, GlobalStatus.screenWidth / 2, 10, 17);
      switch (this.subMenu) {
         case 0:
            this.saveGameItemHeight = Status.getPlayingTime() > 0L ? this.fontSpacingY : 0;
            Layout.drawFilledTitleBarWindow(
               GlobalStatus.gameText.getText(67),
               posX,
               headerHeight,
               windowWidth,
               ((Status.getPlayingTime() > 0L ? menuItemCounts[this.subMenu] : menuItemCounts[this.subMenu] - 1) + 2) * this.fontSpacingY
            );
            Layout.drawTextItem(GlobalStatus.gameText.getText(0), posX, this.optionsListPosY, windowWidth, this.selectedRow == 0);
            Layout.drawTextItem(GlobalStatus.gameText.getText(1), posX, this.optionsListPosY + this.fontSpacingY, windowWidth, this.selectedRow == 1);
            if (Status.getPlayingTime() > 0L) {
               Layout.drawTextItem(GlobalStatus.gameText.getText(2), posX, this.optionsListPosY + 2 * this.fontSpacingY, windowWidth, this.selectedRow == 2);
            }

            Layout.drawTextItem(
               GlobalStatus.gameText.getText(3),
               posX,
               this.optionsListPosY + 2 * this.fontSpacingY + this.saveGameItemHeight,
               windowWidth,
               this.selectedRow == 3
            );
            Layout.drawTextItem(
               GlobalStatus.gameText.getText(4),
               posX,
               this.optionsListPosY + 3 * this.fontSpacingY + this.saveGameItemHeight,
               windowWidth,
               this.selectedRow == 4
            );
            Layout.drawTextItem(
               GlobalStatus.gameText.getText(5),
               posX,
               this.optionsListPosY + 4 * this.fontSpacingY + this.saveGameItemHeight,
               windowWidth,
               this.selectedRow == 5
            );
            if (this.webAccessAvailable) {
               Layout.drawTextItem(
                  this.operatorMenuEntry, posX, this.optionsListPosY + 5 * this.fontSpacingY + this.saveGameItemHeight, windowWidth, this.selectedRow == 6
               );
            }
            break;
         case 1:
         case 2:
            int var1 = 6 * this.fontSpacingY;
            if (this.subMenu == 2) {
               Layout.drawFilledTitleBarWindow(
                  GlobalStatus.gameText.getText(2), GlobalStatus.screenWidth - this.recordWindowWidth >> 1, headerHeight, this.recordWindowWidth, var1
               );
            } else {
               Layout.drawFilledTitleBarWindow(
                  GlobalStatus.gameText.getText(1), GlobalStatus.screenWidth - this.recordWindowWidth >> 1, headerHeight, this.recordWindowWidth, var1
               );
            }

            for (int var2 = 0; var2 < this.saves.length; var2++) {
               this.saveInfo = slotLabel(var2);

               Layout.drawTextItem(
                  this.saveInfo,
                  GlobalStatus.screenWidth - this.recordWindowWidth >> 1,
                  this.optionsListPosY + var2 * this.fontSpacingY,
                  this.recordWindowWidth,
                  this.selectedRow == var2
               );
            }
            break;
         case 3:
            Layout.drawFilledTitleBarWindow(
               GlobalStatus.gameText.getText(3), posX, headerHeight, windowWidth, (menuItemCounts[this.subMenu] + 2) * this.fontSpacingY
            );
            Layout.drawTextItem(
               GlobalStatus.gameText.getText(6) + "  " + GlobalStatus.gameText.getText(GameText.soundLevels[this.musicLevel]),
               posX,
               this.optionsListPosY,
               windowWidth,
               this.selectedRow == 0
            );
            Layout.drawTextItem(
               GlobalStatus.gameText.getText(7) + "  " + GlobalStatus.gameText.getText(GameText.soundLevels[this.soundLevel]),
               posX,
               this.optionsListPosY + this.fontSpacingY,
               windowWidth,
               this.selectedRow == 1
            );
            Layout.drawTextItem(
               GlobalStatus.gameText.getText(11) + "  " + GlobalStatus.gameText.getText(GlobalStatus.vibrationOn ? 15 : 16),
               posX,
               this.optionsListPosY + 2 * this.fontSpacingY,
               windowWidth,
               this.selectedRow == 2
            );
            Layout.drawTextItem(
               GlobalStatus.gameText.getText(14) + "  " + GlobalStatus.gameText.getText(GlobalStatus.invertedControlsOn ? 15 : 16),
               posX,
               this.optionsListPosY + 3 * this.fontSpacingY,
               windowWidth,
               this.selectedRow == 3
            );
            break;
         case 4:
            Layout.drawFilledTitleBarWindow(
               GlobalStatus.gameText.getText(4), posX, headerHeight, windowWidth, (menuItemCounts[this.subMenu] + 2) * this.fontSpacingY
            );
            Layout.drawTextItem(GlobalStatus.gameText.getText(19), posX, this.optionsListPosY, windowWidth, this.selectedRow == 0);
            Layout.drawTextItem(GlobalStatus.gameText.getText(20), posX, this.optionsListPosY + this.fontSpacingY, windowWidth, this.selectedRow == 1);
            Layout.drawTextItem(GlobalStatus.gameText.getText(21), posX, this.optionsListPosY + 2 * this.fontSpacingY, windowWidth, this.selectedRow == 2);
            break;
         case 5:
            Layout.drawFilledTitleBarWindow(
               GlobalStatus.gameText.getText(17), posX, headerHeight, windowWidth, (menuItemCounts[this.subMenu] + 2) * this.fontSpacingY
            );
            Layout.drawTextItem(GlobalStatus.gameText.getText(3), posX, this.optionsListPosY, windowWidth, this.selectedRow == 0);
            Layout.drawTextItem(GlobalStatus.gameText.getText(4), posX, this.optionsListPosY + this.fontSpacingY, windowWidth, this.selectedRow == 1);
            Layout.drawTextItem(GlobalStatus.gameText.getText(5), posX, this.optionsListPosY + 2 * this.fontSpacingY, windowWidth, this.selectedRow == 2);
            break;
         case 6:
            Layout.drawFilledTitleBarWindow(
               GlobalStatus.gameText.getText(19),
               posX,
               headerHeight,
               windowWidth,
               AEMath.min(this.manualWindow.getFirstListLen_() * Font.getFontSpacingY() + 30, GlobalStatus.screenHeight - headerHeight - 16 - 10)
            );
            this.manualWindow.drawItems();
            this.manualWindow.drawScroll();
            break;
         case 7:
            Layout.drawFilledTitleBarWindow(
               GlobalStatus.gameText.getText(20),
               posX / 2,
               headerHeight,
               windowWidth + posX,
               AEMath.min(GlobalStatus.screenHeight - headerHeight - 16 - 10, this.controls.getHeight_())
            );
            this.controls.draw();
            break;
         case 8:
            Layout.drawFilledTitleBarWindow(
               GlobalStatus.gameText.getText(21), posX / 2, headerHeight, windowWidth + posX, GlobalStatus.screenHeight - headerHeight - 16 - 10
            );
            Font.drawString(
               GlobalStatus.gameVersion,
               (GlobalStatus.screenWidth >> 1) - (Font.getStringWidth(GlobalStatus.gameVersion) >> 1),
               10 + this.gameLogo.getHeight() + 2,
               1
            );
            this.credits.draw();
         case 9:
         case 10:
         case 12:
         case 13:
         case 14:
         default:
            break;
         case 11:
            Layout.drawTitleBarWindow(GlobalStatus.gameText.getText(34), posX, headerHeight, windowWidth, 4 * this.fontSpacingY, true);
            this.nameInput.update(this.frameTime);
            Font.drawString(this.nameInput.getText() + this.nameInput.getNextChar(), posX + 10, this.optionsListPosY + this.fontSpacingY, 0);
            if (Layout.quickClockHigh_()) {
               Font.drawString("_", posX + 10 + Font.getStringWidth(this.nameInput.getText()), this.optionsListPosY + 2 + this.fontSpacingY, 0);
            }
            break;
         case 15:
         case 16:
         case 17:
         case 18:
         case 19:
         case 20:
         case 21:
         case 22:
         case 23:
         case 24:
         case 25:
            Layout.drawFilledTitleBarWindow(
               GlobalStatus.gameText.getText(GameText.helpTitles[this.selectedRow]),
               posX / 2,
               headerHeight,
               windowWidth + posX,
               GlobalStatus.screenHeight - headerHeight - 16 - 10
            );
            this.instructions.draw();
      }

      if (this.confirmPopupOpen) {
         this.confirmPopup.draw();
         Layout.drawFooter1("", "", false);
      } else if (this.subMenu == 0) {
         Layout.drawFooter1(GlobalStatus.gameText.getText(253), Status.getPlayingTime() == 0L ? "" : GlobalStatus.gameText.getText(65), false);
      } else if (this.subMenu == 5) {
         Layout.drawFooter1(GlobalStatus.gameText.getText(253), GlobalStatus.gameText.getText(18), false);
      } else {
         if (this.subMenu != 11) {
            if (this.subMenu != 7 && this.subMenu != 8 && this.subMenu != 14 && this.subMenu != 13 && (this.subMenu < 15 || this.subMenu > 24)) {
               Layout.drawFooter1(GlobalStatus.gameText.getText(35), GlobalStatus.gameText.getText(65), false);
               return;
            }

            Layout.drawFooter1("", GlobalStatus.gameText.getText(65), false);
         }
      }
   }

   public final boolean handleKeystate(int var1) {
      if (this.subMenu == 11) {
         if (var1 == 8192 && this.nameInput.getText().length() == 0) {
            this.selectedRow = 0;
            this.subMenu = 9;
         }

         if (var1 != 0 && var1 != -1) {
            this.nameInput.handleKeystate(var1);
         }
      }

      return true;
   }
}
