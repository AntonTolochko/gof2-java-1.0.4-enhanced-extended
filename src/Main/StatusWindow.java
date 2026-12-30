package Main;

import AE.AEFile;
import AE.GlobalStatus;
import AE.PaintCanvas.Font;
import GoF2.Achievements;
import GoF2.Layout;
import GoF2.ListItem;
import GoF2.MedalIds;
import javax.microedition.lcdui.game.Sprite;

public final class StatusWindow extends HangarList {
   static final int PROFILE = 0;
   static final int MEDALS = 1;
   static final int STATISTICS = 2;
   private static final int[] TABS = {PROFILE, MEDALS, STATISTICS};
   private final Sprite sprite;
   private String medalCount;

   public StatusWindow(String[] tabs, String title) {
      super(tabs, title);
      this.sprite = new Sprite(AEFile.loadImage("/data/interface/medals.png", true), 31, 15);
      this.setRowHeight(17);
      ListItem[] entries = new ListItem[MedalIds.names.length];
      for (int id = 0; id < entries.length; id++) {
         entries[id] = new ListItem(MedalIds.names[id], true, -1);
      }
      this.setEntries(MEDALS, entries);
   }

   protected boolean showsTradeColumns() {
      return false;
   }

   protected void drawTabs() {
      drawTabRow(TABS);
   }

   void refreshMedalCount() {
      boolean[] medals = Achievements.getMedals();
      int earned = 0;
      for (int id = 0; id < medals.length; id++) {
         if (medals[id]) earned++;
      }
      this.medalCount = GlobalStatus.gameText.getText(63) + ": " + earned + "/" + medals.length;
   }

   public final void draw() {
      super.draw();
      if (this.selectedTab == MEDALS) {
         this.drawFrame();
      }
   }

   public final void drawFrame() {
      GlobalStatus.graphics.setColor(Layout.uiOuterDownLeftOutlineInnerLabalBgColor);
      GlobalStatus.graphics.fillRect(this.posX + 2, this.posY + this.height - 14, this.width - 4, 12);
      GlobalStatus.graphics.setColor(0);
      GlobalStatus.graphics.drawLine(this.posX + 3, this.posY + this.height - 15, this.width - 3, this.posY + this.height - 15);
      GlobalStatus.graphics.drawLine(this.posX + 3, this.posY + this.height - 1, this.width - 3, this.posY + this.height - 1);
      GlobalStatus.graphics.drawRect(this.posX + 3, this.posY + this.height - 13, this.width - 6, 10);
      GlobalStatus.graphics.setColor(Layout.uiInnerOutlineColor);
      GlobalStatus.graphics.drawRect(this.posX + 2, this.posY + this.height - 14, this.width - 4, 12);
      Font.drawString(this.medalCount, this.posX + this.width - 3, this.posY + this.height - 13, 1, 18);
   }

   public final void drawItem(Object entry, int id) {
      this.sprite.setFrame(Achievements.getMedals()[id] ? 1 : 0);
      int y = this.itemListPosY + (id - this.scrollPos) * this.rowHeight;
      this.sprite.setPosition(this.innerLeftMargin + 4, y + 1);
      this.sprite.paint(GlobalStatus.graphics);
      Layout.drawStringWidthLimited(
         ((ListItem)entry).label,
         this.innerLeftMargin + 4 + 31 + 5,
         y + 2,
         this.width - this.innerLeftMargin - 31 - 4 - 5 - this.listRightPadding - 2,
         this.selectedEntry == id ? 2 : 1
      );
   }
}
