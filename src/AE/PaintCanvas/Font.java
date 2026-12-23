package AE.PaintCanvas;

import AE.ImageFont;
import javax.microedition.lcdui.Graphics;

public final class Font {
   private static ImageFont[] symbolMaps;
   private static Graphics graphics;

   public static void OnRelease() {
      if (symbolMaps != null) {
         for (int var0 = 0; var0 < symbolMaps.length; var0++) {
            symbolMaps[var0] = null;
         }

         symbolMaps = null;
      }

      System.gc();
   }

   public static void setGraphics(Graphics var0) {
      graphics = var0;
      if (symbolMaps != null) {
         for (int var1 = 0; var1 < symbolMaps.length; var1++) {
            ImageFont.setGraphics(graphics);
         }
      }
   }

   public static void addCharMap(String var0, int var1, int var2, int var3) {
      if (graphics != null) {
         if (symbolMaps == null) {
            (symbolMaps = new ImageFont[1])[0] = new ImageFont(var0, graphics, var1, 15, 16);
            return;
         }

         ImageFont[] var4 = new ImageFont[symbolMaps.length + 1];
         System.arraycopy(symbolMaps, 0, var4, 0, symbolMaps.length);
         var4[symbolMaps.length] = new ImageFont(var0, graphics, var1, 15, 16);
         symbolMaps = var4;
      }
   }

   public static void setSymMapSetOffsetY(int var0, int var1) {
      if (var1 >= 0 && var1 < symbolMaps.length) {
         symbolMaps[var1].setOffsetY(-2);
      }
   }

   public static void drawString(String var0, int var1, int var2, int var3) {
      if (var3 >= 0 && var3 < symbolMaps.length) {
         symbolMaps[var3].drawString(var0, var1, var2);
      }
   }

   public static void drawString(String var0, int var1, int var2, int var3, int var4) {
      if ((var4 & 8) != 0) {
         var1 -= symbolMaps[var3].stringWidth(var0) >> 1;
      }

      if ((var4 & 4) != 0) {
         var2 -= symbolMaps[var3].getSpacingY() >> 1;
      } else if ((var4 & 32) != 0) {
         var2 -= symbolMaps[var3].getSpacingY();
      }

      if ((var4 & 2) != 0) {
         symbolMaps[var3].drawStringRightAlligned(var0, var1, var2);
      } else {
         symbolMaps[var3].drawString(var0, var1, var2);
      }
   }

   public static void drawLines(String[] var0, int var1, int var2, int var3) {
      if (var3 >= 0 && var3 < symbolMaps.length) {
         for (int var4 = 0; var4 < var0.length; var4++) {
            symbolMaps[var3].drawString(var0[var4], var1, var2 + var4 * getFontSpacingY());
         }
      }
   }

   public static void drawLinesWithIndent(String[] var0, int var1, int var2, int var3, int var4, int var5) {
      if (var3 >= 0 && var3 < symbolMaps.length) {
         int var8 = var5 > 0 ? var5 / getFontSpacingY() + 1 : 0;

         for (int var6 = 0; var6 < var0.length; var6++) {
            int var7 = var6 < var8 ? var1 + var4 : var1;
            symbolMaps[var3].drawString(var0[var6], var7, var2 + var6 * getFontSpacingY());
         }
      }
   }

   public static void drawLinesAligned(String[] var0, int var1, int var2, int var3, int var4) {
      int var5 = getFontSpacingY();
      if (var3 >= 0 && var3 < symbolMaps.length) {
         int var6 = 0;

         for (int var7 = 0; var7 < var0.length; var7++) {
            if ((var4 & 8) != 0) {
               var6 = -(symbolMaps[var3].stringWidth(var0[var7]) >> 1);
            }

            if ((var4 & 2) != 0) {
               symbolMaps[var3].drawStringRightAlligned(var0[var7], var1, var2 + var7 * var5);
            } else {
               symbolMaps[var3].drawString(var0[var7], var1 + var6, var2 + var7 * var5);
            }
         }
      }
   }

   public static int getStringWidth(String var0) {
      return getTextWidth(var0, 0);
   }

   public static int getTextWidth(String var0, int var1) {
      return var1 >= 0 && var1 < symbolMaps.length ? symbolMaps[var1].stringWidth(var0) : 0;
   }

   public static void setPrimarySymMapSpacing(int var0) {
      symbolMaps[0].setSpacingX(0);
   }

   public static void setSymMapSpacing(int var0, int var1) {
      if (var1 >= 0 && var1 < symbolMaps.length) {
         symbolMaps[var1].setSpacingX(0);
      }
   }

   public static int getFontSpacingY() {
      return symbolMaps[0].getSpacingY();
   }

   public static int getTotalSpacingY(String[] var0) {
      return var0.length * symbolMaps[0].getSpacingY();
   }

   public static void setMainFontSpacingY(int var0) {
      symbolMaps[0].setSpacingY(11);
   }

   public static void setSpacingY(int var0, int var1) {
      if (var1 >= 0 && var1 < symbolMaps.length) {
         symbolMaps[var1].setSpacingY(11);
      }
   }

   public static String[] splitToLines(String var0, int var1, int var2, int var3, int var4) {
      int var5 = 0;
      int var6 = 0;
      String var7 = null;
      String var12 = var0 + "\n";
      int var13 = var4 > 0 ? var4 / getFontSpacingY() + 1 : 0;

      while (var6 < var12.length()) {
         int var15 = var5 < var13 ? var1 - var3 : var1;
         var7 = truncateStringLine(var12.substring(var6, var12.length()), var15, var2, false);
         var5++;
         var6 += var7.length();
      }

      String[] var17 = new String[var5];
      int var14 = 0;

      for (int var11 = 0; var11 < var5; var11++) {
         int var10 = var11 < var13 ? var1 - var3 : var1;
         var17[var11] = truncateStringLine(var12.substring(var14, var12.length()), var10, var2, false);
         var14 += var17[var11].length();
         var17[var11].trim();
      }

      return var17;
   }

   public static String[] splitToLines(String var0, int var1) {
      byte var2 = 0;
      int var11 = var1;
      int var3 = 0;
      int var4 = 0;
      String var5 = null;
      String var10 = var0 + "\n";

      while (var4 < var10.length()) {
         var5 = truncateStringLine(var10.substring(var4, var10.length()), var11, var2, false);
         var3++;
         var4 += var5.length();
      }

      String[] var14 = new String[var3];
      int var12 = 0;

      for (int var9 = 0; var9 < var3; var9++) {
         var14[var9] = truncateStringLine(var10.substring(var12, var10.length()), var11, var2, false);
         var12 += var14[var9].length();
         var14[var9].trim();
      }

      return var14;
   }

   public static String truncateStringLine(String var0, int var1, int var2, boolean var3) {
      int var4 = 0;
      int var5 = (var2 >= 0 && var2 < symbolMaps.length ? symbolMaps[var2].getTileHeight() : 0) >> 1;

      for (int var6 = 0; var6 < var0.length(); var6++) {
         if (var3 || var0.charAt(var6) == ' ' || var0.charAt(var6) == '\n' || var0.charAt(var6) == '\r') {
            var4 = var6;
         }

         int var8 = var6 + 1;
         if ((var5 += symbolMaps[var2].subStringWidth(var0, var6, var8)) >= var1) {
            if (0 < var4) {
               return var0.substring(0, var4 + 1);
            }

            return var0.substring(0, var6 + 1);
         }

         if (var0.charAt(var6) == '\n' || var0.charAt(var6) == '\r') {
            return var0.charAt(var6) == '\n' ? var0.substring(0, var6 + 1).replace('\n', ' ') : var0.substring(0, var6 + 1).replace('\r', ' ');
         }
      }

      return 0 < var0.length() - 1 ? var0.substring(0, var0.length()) : "";
   }
}
