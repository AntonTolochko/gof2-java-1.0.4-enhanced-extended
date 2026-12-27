package AE.PaintCanvas;

import GoF2.ModConfig;
import java.io.IOException;
import javax.microedition.lcdui.Image;

/** Shared by station and flight screens. Only requested icons are decoded. */
public final class ItemIcons {
   private static final Image[] cache = new Image[ModConfig.ITEM_COUNT];

   private ItemIcons() {}

   public static Image get(int itemId) {
      Image icon = cache[itemId];
      if (icon == null) {
         String path = ModConfig.itemIconPath(itemId);
         try {
            icon = Image.createImage(path);
         } catch (IOException e) {
            throw new IllegalStateException(path);
         }
         cache[itemId] = icon;
      }
      return icon;
   }
}
