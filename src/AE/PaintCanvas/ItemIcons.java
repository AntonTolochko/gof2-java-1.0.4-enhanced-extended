package AE.PaintCanvas;

import GoF2.ModConfig;
import java.io.IOException;
import javax.microedition.lcdui.Image;

/** Shared by station and flight screens. Only requested icons are decoded. */
public final class ItemIcons {
   private static final Image[] cache = new Image[ModConfig.ITEM_COUNT];

   private static final Image[] ships = new Image[ModConfig.SHIP_COUNT];

   private ItemIcons() {}

   public static Image get(int itemId) {
      return load(cache, itemId, ModConfig.itemIconPath(itemId));
   }

   public static Image ship(int id) {
      return load(ships, id, ModConfig.shipIconPath(id));
   }

   private static Image load(Image[] images, int id, String path) {
      Image icon = images[id];
      if (icon == null) {
         try {
            icon = Image.createImage(path);
         } catch (IOException e) {
            throw new IllegalStateException(path);
         }
         images[id] = icon;
      }
      return icon;
   }
}
