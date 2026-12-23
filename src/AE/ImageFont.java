package AE;

import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

public final class ImageFont {
   private Image fontTexture;
   private short[] posX;
   private short[] posY;
   private byte[] widths;
   private byte spacingY;
   private byte tileHeight;
   private byte tileWidth;
   private static Graphics graphics;
   private byte spacingX;
   private byte offsetY = 0;

   public ImageFont(String var1, Graphics var2, int var3, int var4, int var5) {
      graphics = var2;

      try {
         this.fontTexture = Image.createImage(var1);
         this.posX = new short[var4 * var5];
         this.posY = new short[this.posX.length];
         this.widths = new byte[this.posX.length];
         this.tileHeight = this.spacingY = (byte)(this.fontTexture.getHeight() / var4);
         this.tileWidth = (byte)(this.fontTexture.getWidth() / var5);
         int[] var7 = new int[this.fontTexture.getWidth() * this.fontTexture.getHeight()];
         this.fontTexture.getRGB(var7, 0, this.fontTexture.getWidth(), 0, 0, this.fontTexture.getWidth(), this.fontTexture.getHeight());

         for (int var8 = 0; var8 < var5; var8++) {
            for (int var9 = 0; var9 < var4; var9++) {
               this.posX[var8 + var5 * var9] = (short)(var8 * this.tileWidth);
               this.posY[var8 + var5 * var9] = (short)(var9 * this.spacingY);
               this.widths[var8 + var5 * var9] = this.getSymbolWidth(var8 * this.tileWidth, var9 * this.spacingY, var7);
            }
         }

         this.widths[charToSymbolIdx('1')] = this.widths[charToSymbolIdx('0')];
         this.spacingX = 1;
         this.widths[0] = 4;
      } catch (Exception var6) {
         this.fontTexture = null;
      }

      System.gc();
   }

   public static void setGraphics(Graphics var0) {
      graphics = var0;
   }

   public final void setSpacingX(int var1) {
      this.spacingX = (byte)var1;
   }

   private byte getSymbolWidth(int var1, int var2, int[] var3) {
      byte var4 = (byte)(this.tileWidth - 1);

      for (byte var5 = 0; var5 < this.tileWidth; var5++) {
         for (byte var6 = 0; var6 < this.spacingY; var6++) {
            if (var3[var5 + var1 + (var6 + var2) * this.fontTexture.getWidth()] >>> 24 > 0) {
               var4 = var5;
               break;
            }
         }
      }

      return (byte)(var4 + 1);
   }

   public final int stringWidth(String var1) {
      int var2 = 0;
      int var3 = 0;

      for (int var4 = 0; var4 < var1.length(); var4++) {
         if ((var3 = charToSymbolIdx(var1.charAt(var4))) == -1) {
            var3 = charToSymbolIdx('.');

            for (int var5 = 0; var5 < 3; var5++) {
               var2 += this.widths[var3] + this.spacingX;
            }
         } else {
            var2 += this.widths[var3] + this.spacingX;
         }
      }

      return var2;
   }

   public final int subStringWidth(String var1, int var2, int var3) {
      int var4 = 0;
      int var5 = 0;
      var2 = var2 >= 0 ? var2 : 0;
      var3 = var3 <= var1.length() ? var3 : var1.length();

      for (int var8 = var2; var8 < var3; var8++) {
         if ((var5 = charToSymbolIdx(var1.charAt(var8))) == -1) {
            var5 = charToSymbolIdx('.');

            for (int var6 = 0; var6 < 3; var6++) {
               var4 += this.widths[var5] + this.spacingX;
            }
         } else {
            var4 += this.widths[var5] + this.spacingX;
         }
      }

      return var4;
   }

   private static int charToSymbolIdx(char var0) {
      switch (var0) {
         case ' ':
            return 0;
         case '!':
            return 1;
         case '"':
            return 2;
         case '#':
            return 3;
         case '$':
            return 4;
         case '%':
            return 5;
         case '&':
            return 6;
         case '\'':
         case '`':
         case '\u2019':
            return 7;
         case '(':
            return 8;
         case ')':
            return 9;
         case '*':
            return 10;
         case '+':
            return 11;
         case ',':
            return 12;
         case '-':
            return 13;
         case '.':
            return 14;
         case '/':
            return 15;
         case '0':
            return 16;
         case '1':
            return 17;
         case '2':
            return 18;
         case '3':
            return 19;
         case '4':
            return 20;
         case '5':
            return 21;
         case '6':
            return 22;
         case '7':
            return 23;
         case '8':
            return 24;
         case '9':
            return 25;
         case ':':
            return 26;
         case ';':
            return 27;
         case '<':
            return 28;
         case '=':
            return 29;
         case '>':
            return 30;
         case '?':
            return 31;
         case '@':
            return 32;
         case 'A':
         case '\u0410':
            return 33;
         case 'B':
         case '\u0412':
            return 34;
         case 'C':
         case '\u0421':
            return 35;
         case 'D':
            return 36;
         case 'E':
         case '\u0415':
            return 37;
         case 'F':
            return 38;
         case 'G':
            return 39;
         case 'H':
         case '\u041d':
            return 40;
         case 'I':
            return 41;
         case 'J':
            return 42;
         case 'K':
         case '\u041a':
            return 43;
         case 'L':
            return 44;
         case 'M':
         case '\u041c':
            return 45;
         case 'N':
            return 46;
         case 'O':
         case '\u041e':
            return 47;
         case 'P':
         case '\u0420':
            return 48;
         case 'Q':
            return 49;
         case 'R':
            return 50;
         case 'S':
            return 51;
         case 'T':
         case '\u0422':
            return 52;
         case 'U':
            return 53;
         case 'V':
            return 54;
         case 'W':
            return 55;
         case 'X':
         case '\u0425':
            return 56;
         case 'Y':
            return 57;
         case 'Z':
            return 58;
         case '[':
            return 59;
         case '\\':
            return 60;
         case ']':
            return 61;
         case '^':
            return 62;
         case '_':
            return 63;
         case 'a':
         case '\u00aa':
         case '\u0430':
            return 64;
         case 'b':
            return 65;
         case 'c':
         case '\u0441':
            return 66;
         case 'd':
            return 67;
         case 'e':
         case '\u0435':
            return 68;
         case 'f':
            return 69;
         case 'g':
            return 70;
         case 'h':
            return 71;
         case 'i':
            return 72;
         case 'j':
            return 73;
         case 'k':
            return 74;
         case 'l':
            return 75;
         case 'm':
            return 76;
         case 'n':
            return 77;
         case 'o':
         case '\u00ba':
         case '\u043e':
            return 78;
         case 'p':
         case '\u0440':
            return 79;
         case 'q':
            return 80;
         case 'r':
            return 81;
         case 's':
            return 82;
         case 't':
            return 83;
         case 'u':
            return 84;
         case 'v':
            return 85;
         case 'w':
            return 86;
         case 'x':
         case '\u0445':
            return 87;
         case 'y':
            return 88;
         case 'z':
            return 89;
         case '{':
            return 90;
         case '|':
            return 91;
         case '}':
            return 92;
         case '~':
            return 93;
         case '\u0099':
            return 96;
         case '\u00a1':
            return 97;
         case '\u00a9':
            return 95;
         case '\u00ab':
            return 98;
         case '\u00ae':
            return 94;
         case '\u00bb':
            return 99;
         case '\u00bf':
            return 100;
         case '\u00c0':
            return 101;
         case '\u00c1':
            return 102;
         case '\u00c2':
            return 103;
         case '\u00c3':
            return 104;
         case '\u00c4':
            return 105;
         case '\u00c6':
            return 106;
         case '\u00c7':
            return 107;
         case '\u00c8':
            return 108;
         case '\u00c9':
            return 109;
         case '\u00ca':
            return 110;
         case '\u00cb':
            return 111;
         case '\u00cc':
            return 112;
         case '\u00cd':
            return 113;
         case '\u00ce':
            return 114;
         case '\u00cf':
            return 115;
         case '\u00d1':
            return 116;
         case '\u00d2':
            return 117;
         case '\u00d3':
            return 118;
         case '\u00d4':
            return 119;
         case '\u00d5':
            return 120;
         case '\u00d6':
            return 121;
         case '\u00d9':
            return 122;
         case '\u00da':
            return 123;
         case '\u00db':
            return 124;
         case '\u00dc':
            return 125;
         case '\u00dd':
            return 203;
         case '\u00df':
            return 126;
         case '\u00e0':
            return 128;
         case '\u00e1':
            return 129;
         case '\u00e2':
            return 130;
         case '\u00e3':
            return 131;
         case '\u00e4':
            return 132;
         case '\u00e6':
            return 133;
         case '\u00e7':
            return 134;
         case '\u00e8':
            return 135;
         case '\u00e9':
            return 136;
         case '\u00ea':
            return 137;
         case '\u00eb':
            return 138;
         case '\u00ec':
            return 139;
         case '\u00ed':
            return 140;
         case '\u00ee':
            return 141;
         case '\u00ef':
            return 142;
         case '\u00f1':
            return 143;
         case '\u00f2':
            return 144;
         case '\u00f3':
            return 145;
         case '\u00f4':
            return 146;
         case '\u00f5':
            return 147;
         case '\u00f6':
            return 148;
         case '\u00f9':
            return 149;
         case '\u00fa':
            return 150;
         case '\u00fb':
            return 151;
         case '\u00fc':
            return 152;
         case '\u00fd':
            return 213;
         case '\u00ff':
            return 153;
         case '\u0104':
            return 223;
         case '\u0105':
            return 231;
         case '\u0106':
            return 224;
         case '\u0107':
            return 232;
         case '\u010c':
            return 204;
         case '\u010d':
            return 214;
         case '\u010e':
            return 205;
         case '\u010f':
            return 215;
         case '\u0118':
            return 225;
         case '\u0119':
            return 233;
         case '\u011a':
            return 206;
         case '\u011b':
            return 216;
         case '\u0141':
            return 226;
         case '\u0142':
            return 234;
         case '\u0143':
            return 227;
         case '\u0144':
            return 235;
         case '\u0147':
            return 207;
         case '\u0148':
            return 217;
         case '\u0152':
            return 154;
         case '\u0153':
            return 155;
         case '\u0158':
            return 208;
         case '\u0159':
            return 218;
         case '\u015a':
            return 228;
         case '\u015b':
            return 236;
         case '\u0160':
            return 209;
         case '\u0161':
            return 219;
         case '\u0164':
            return 210;
         case '\u0165':
            return 220;
         case '\u016e':
            return 211;
         case '\u016f':
            return 221;
         case '\u0178':
            return 127;
         case '\u0179':
            return 229;
         case '\u017a':
            return 237;
         case '\u017b':
            return 230;
         case '\u017c':
            return 238;
         case '\u017d':
            return 212;
         case '\u017e':
            return 222;
         case '\u0411':
            return 156;
         case '\u0413':
            return 157;
         case '\u0414':
            return 158;
         case '\u0416':
            return 159;
         case '\u0417':
            return 160;
         case '\u0418':
            return 161;
         case '\u0419':
            return 162;
         case '\u041b':
            return 163;
         case '\u041f':
            return 164;
         case '\u0423':
            return 165;
         case '\u0424':
            return 166;
         case '\u0426':
            return 167;
         case '\u0427':
            return 168;
         case '\u0428':
            return 169;
         case '\u0429':
            return 170;
         case '\u042a':
            return 171;
         case '\u042b':
            return 172;
         case '\u042c':
            return 173;
         case '\u042d':
            return 174;
         case '\u042e':
            return 175;
         case '\u042f':
            return 176;
         case '\u0431':
            return 177;
         case '\u0432':
            return 178;
         case '\u0433':
            return 179;
         case '\u0434':
            return 180;
         case '\u0436':
            return 181;
         case '\u0437':
            return 182;
         case '\u0438':
            return 183;
         case '\u0439':
            return 184;
         case '\u043a':
            return 185;
         case '\u043b':
            return 186;
         case '\u043c':
            return 187;
         case '\u043d':
            return 188;
         case '\u043f':
            return 189;
         case '\u0442':
            return 190;
         case '\u0443':
            return 191;
         case '\u0444':
            return 192;
         case '\u0446':
            return 193;
         case '\u0447':
            return 194;
         case '\u0448':
            return 195;
         case '\u0449':
            return 196;
         case '\u044a':
            return 197;
         case '\u044b':
            return 198;
         case '\u044c':
            return 199;
         case '\u044d':
            return 200;
         case '\u044e':
            return 201;
         case '\u044f':
            return 202;
         default:
            return 0;
      }
   }

   public final void setOffsetY(int var1) {
      this.offsetY = (byte)var1;
   }

   public final void drawString(String var1, int var2, int var3) {
      int var4 = 0;
      int var5 = 0;

      for (int var6 = 0; var6 < var1.length(); var6++) {
         if ((var5 = charToSymbolIdx(var1.charAt(var6))) == -1) {
            var5 = charToSymbolIdx('.');

            for (int var7 = 0; var7 < 3; var7++) {
               graphics.drawRegion(
                  this.fontTexture, this.posX[var5], this.posY[var5], this.widths[var5], this.tileHeight, 0, var2 + var4, var3 + this.offsetY, 0
               );
               var4 += this.widths[var5] + this.spacingX;
            }
         } else {
            graphics.drawRegion(this.fontTexture, this.posX[var5], this.posY[var5], this.widths[var5], this.tileHeight, 0, var2 + var4, var3 + this.offsetY, 0);
            var4 += this.widths[var5] + this.spacingX;
         }
      }
   }

   public final void drawStringRightAlligned(String var1, int var2, int var3) {
      int var4 = 0;
      int var5 = 0;

      for (int var6 = var1.length() - 1; var6 >= 0; var6--) {
         if ((var5 = charToSymbolIdx(var1.charAt(var6))) == -1) {
            var5 = charToSymbolIdx('.');

            for (int var7 = 0; var7 < 3; var7++) {
               var4 += this.widths[var5];
               graphics.drawRegion(
                  this.fontTexture, this.posX[var5], this.posY[var5], this.widths[var5], this.tileHeight, 0, var2 - var4, var3 + this.offsetY, 0
               );
               var4 += this.spacingX;
            }
         } else {
            var4 += this.widths[var5];
            graphics.drawRegion(this.fontTexture, this.posX[var5], this.posY[var5], this.widths[var5], this.tileHeight, 0, var2 - var4, var3 + this.offsetY, 0);
            var4 += this.spacingX;
         }
      }
   }

   public final int getSpacingY() {
      return this.spacingY;
   }

   public final int getTileHeight() {
      return this.tileHeight;
   }

   public final void setSpacingY(int var1) {
      this.spacingY = (byte)var1;
   }
}
