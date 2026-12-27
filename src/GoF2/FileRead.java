package GoF2;

import AE.GlobalStatus;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

public final class FileRead {
   private static Class varClass;
   // Station part groups are one-based. Vossk stations share the group after the station slots.
   private static final int VOSSK_MODEL_SLOT = ModConfig.STOCK_STATION_COUNT;

   public final Station loadStation(int var1) {
      return loadStationsBinary(new short[]{(short)var1})[0];
   }

   private static Station[] loadStationsBinary(short[] var0) {
      Station[] var1 = null;

      try {
         InputStream var2 = (varClass == null ? (varClass = getClassForName("java.lang.Class")) : varClass).getResourceAsStream("/data/txt/stations.bin");
         DataInputStream var12 = new DataInputStream(var2);
         var1 = new Station[var0.length];
         int var3 = 0;

         for (int var4 = 0; var4 < ModConfig.STATION_COUNT; var4++) {
            String var5 = var12.readUTF();
            int var6 = var12.readInt();
            int var7 = var12.readInt();
            int var8 = var12.readInt();
            int var9 = var12.readInt();

            for (int var10 = 0; var10 < var0.length; var10++) {
               if (var0[var10] == var4) {
                  var1[var3++] = new Station(var5, var6, var7, var8, var9);
               }
            }
         }

         var12.close();
      } catch (IOException var11) {
         var11.printStackTrace();
      }

      return var1;
   }

   public static int[] loadShipParts(int var0) {
      var0 = ModConfig.SHIP_MODEL[var0];
      int[] var1 = null;

      try {
         InputStream var2 = (varClass == null ? (varClass = getClassForName("java.lang.Class")) : varClass).getResourceAsStream("/data/txt/shipparts.bin");
         DataInputStream var7 = new DataInputStream(var2);

         while (var7.available() > 0) {
            byte var4 = var7.readByte();
            var1 = new int[var7.readByte() * 10];

            for (int var5 = 0; var5 < var1.length; var5 += 10) {
               var1[var5] = var7.readShort();
               var1[var5 + 1] = var7.readInt();
               var1[var5 + 2] = var7.readInt();
               var1[var5 + 3] = var7.readInt();
               var1[var5 + 4] = var7.readShort();
               var1[var5 + 5] = var7.readShort();
               var1[var5 + 6] = var7.readShort();
               var1[var5 + 7] = var7.readShort();
               var1[var5 + 8] = var7.readShort();
               var1[var5 + 9] = var7.readShort();
            }

            if (var4 == var0 + 1) {
               var7.close();
               return var1;
            }
         }

         var7.close();
         return null;
      } catch (IOException var6) {
         var6.printStackTrace();
      }

      return var1;
   }

   public static int[] loadStationParts(int var0, int var1) {
      int[] var2 = null;
      if (var1 == 1) var0 = VOSSK_MODEL_SLOT;
      else if (var0 >= 0 && var0 < ModConfig.STATION_MODEL.length) var0 = ModConfig.STATION_MODEL[var0];

      try {
         InputStream var9 = (varClass == null ? (varClass = getClassForName("java.lang.Class")) : varClass).getResourceAsStream("/data/txt/stationparts.bin");
         DataInputStream var10 = new DataInputStream(var9);

         while (var10.available() > 0) {
            byte var4 = var10.readByte();
            short var5 = var10.readShort();
            (var2 = new int[(var10.readByte() + 1) * 7])[0] = var5;
            var2[1] = 0;
            var2[2] = 0;
            var2[3] = 0;
            var2[4] = 0;
            var2[5] = 2048;
            var2[6] = 0;

            for (int var11 = 7; var11 < var2.length; var11 += 7) {
               var2[var11] = var10.readShort();
               var2[var11 + 1] = var10.readInt();
               var2[var11 + 2] = var10.readInt();
               var2[var11 + 3] = var10.readInt();
               var2[var11 + 4] = var10.readShort();
               var2[var11 + 5] = var10.readShort();
               var2[var11 + 6] = var10.readShort();
            }

            if (var4 == var0 + 1) {
               var10.close();
               return var2;
            }
         }

         var10.close();
         return null;
      } catch (IOException var7) {
         var7.printStackTrace();
      }

      return var2;
   }

   public static Station[] loadStationsBinary(SolarSystem var0) {
      Station[] var1 = null;

      try {
         int[] var12 = var0.getStations();
         InputStream var2 = (varClass == null ? (varClass = getClassForName("java.lang.Class")) : varClass).getResourceAsStream("/data/txt/stations.bin");
         DataInputStream var13 = new DataInputStream(var2);
         var1 = new Station[var12.length];
         int var3 = 0;

         for (int var4 = 0; var4 < ModConfig.STATION_COUNT; var4++) {
            String var5 = var13.readUTF();
            int var6 = var13.readInt();
            int var7 = var13.readInt();
            int var8 = var13.readInt();
            int var9 = var13.readInt();

            for (int var10 = 0; var10 < var12.length; var10++) {
               if (var12[var10] == var4) {
                  // Preserve V3's file order (including K'ontrr). New systems use their orbit list.
                  int orbit = var0.getId() < ModConfig.STOCK_SYSTEM_COUNT ? var3 : var10;
                  var1[orbit] = new Station(var5, var6, var7, var8, var9);
                  var3++;
               }

               if (var3 == var12.length) {
                  var13.close();
                  return var1;
               }
            }
         }

         var13.close();
      } catch (IOException var11) {
         var11.printStackTrace();
      }

      return var1;
   }

   public static Agent[] loadAgents() {
      Agent[] var0 = null;

      try {
         InputStream var1 = (varClass == null ? (varClass = getClassForName("java.lang.Class")) : varClass).getResourceAsStream("/data/txt/agents.bin");
         DataInputStream var14 = new DataInputStream(var1);
         var0 = new Agent[ModConfig.AGENT_COUNT];
         int var2 = 0;

         for (int var3 = 0; var3 < var0.length; var3++) {
            String var4 = var14.readUTF();
            int var5 = var14.readInt();
            int var6 = var14.readInt();
            int var7 = var14.readInt();
            int var8 = var14.readInt();
            boolean var9 = var14.readInt() == 1;
            int var10 = var14.readInt();
            int var11 = var14.readInt();
            int var12 = var14.readInt();
            var0[var2++] = new Agent(var5, var4, var6, var7, var8, var9, var10, var11, var12);
            int var15;
            if ((var15 = var14.readInt()) > 0) {
               byte[] var16 = new byte[var15];

               for (int var17 = 0; var17 < var16.length; var17++) {
                  var16[var17] = var14.readByte();
               }

               var0[var2 - 1].setImageParts(var16);
            }
         }

         var14.close();
      } catch (IOException var13) {
         var13.printStackTrace();
      }

      return var0;
   }

   public static SolarSystem[] loadSystemsBinary() {
      SolarSystem[] var0 = null;

      try {
         InputStream var1 = (varClass == null ? (varClass = getClassForName("java.lang.Class")) : varClass).getResourceAsStream("/data/txt/systems.bin");
         DataInputStream var18 = new DataInputStream(var1);
         var0 = new SolarSystem[ModConfig.SYSTEM_COUNT];

         for (int var2 = 0; var2 < var0.length; var2++) {
            String var3 = var18.readUTF();
            int var4 = var18.readInt();
            boolean var5 = var18.readInt() == 1;
            int var6 = var18.readInt();
            int var7 = var18.readInt();
            int var8 = var18.readInt();
            int var9 = var18.readInt();
            int var10 = var18.readInt();
            int var11 = var18.readInt();
            int[] var12 = new int[var18.readInt()];

            for (int var13 = 0; var13 < var12.length; var13++) {
               var12[var13] = var18.readInt();
            }

            int[] var19 = new int[var18.readInt()];

            for (int var14 = 0; var14 < var19.length; var14++) {
               var19[var14] = var18.readInt();
            }

            int var20 = var18.readInt();
            int[] var15 = null;
            if (var20 > 0) {
               var15 = new int[var20];

               for (int var21 = 0; var21 < var15.length; var21++) {
                  var15[var21] = var18.readInt();
               }
            }

            var20 = var18.readInt();
            int[] var16 = null;
            if (var20 > 0) {
               var16 = new int[var20];

               for (int var23 = 0; var23 < var16.length; var23++) {
                  var16[var23] = var18.readInt();
               }
            }

            var0[var2] = new SolarSystem(var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var19, var15, var16);
         }

         var18.close();
      } catch (IOException var17) {
         var17.printStackTrace();
      }

      return var0;
   }

   private static int[] readItemArray(DataInputStream input) throws IOException {
      int count = input.readInt();
      if (count <= 0) {
         return null;
      }
      int[] values = new int[count];
      for (int i = 0; i < count; i++) {
         values[i] = input.readInt();
      }
      return values;
   }

   public static Item[] loadItemsBinary() {
      Item[] items = new Item[ModConfig.ITEM_COUNT];
      try {
         if (varClass == null) {
            varClass = getClassForName("java.lang.Class");
         }
         DataInputStream input = new DataInputStream(varClass.getResourceAsStream("/data/txt/items.bin"));
         try {
            for (int id = 0; id < items.length; id++) {
               int[] ingredients = readItemArray(input);
               int[] quantities = readItemArray(input);
               items[id] = new Item(ingredients, quantities, readItemArray(input));
            }
         } finally {
            input.close();
         }
      } catch (IOException error) {
         error.printStackTrace();
      }
      return items;
   }

   public static Ship[] loadShipsBinary() {
      Ship[] var0 = null;

      try {
         InputStream var1 = (varClass == null ? (varClass = getClassForName("java.lang.Class")) : varClass).getResourceAsStream("/data/txt/ships.bin");
         DataInputStream var4 = new DataInputStream(var1);
         var0 = new Ship[ModConfig.SHIP_COUNT];

         for (int var2 = 0; var2 < var0.length; var2++) {
            var0[var2] = new Ship(
               var4.readInt(), var4.readInt(), var4.readInt(), var4.readInt(), var4.readInt(), var4.readInt(), var4.readInt(), var4.readInt(), var4.readInt()
            );
         }

         var4.close();
      } catch (IOException var3) {
         var3.printStackTrace();
      }

      return var0;
   }

   public static String[] loadNamesBinary(int var0, boolean var1, boolean var2) {
      String[] var3 = null;
      Object var4 = null;
      switch (var0) {
         case 0:
            var4 = var2 ? (var1 ? "names_terran_0_m.bin" : "names_terran_0_w.bin") : "names_terran_1.bin";
            break;
         case 1:
            var4 = var2 ? "names_vossk_0.bin" : "names_vossk_1.bin";
            break;
         case 2:
            var4 = var2 ? "names_nivelian_0.bin" : "names_nivelian_1.bin";
            break;
         case 3:
            if (var2) {
               var4 = GlobalStatus.random.nextInt(2) == 0 ? "names_terran_0_m.bin" : "names_nivelian_0.bin";
            } else {
               var4 = GlobalStatus.random.nextInt(2) == 0 ? "names_terran_1.bin" : "names_nivelian_1.bin";
            }
            break;
         case 4:
            var4 = var2 ? "names_multipod_0.bin" : "names_multipod_1.bin";
            break;
         case 5:
            if (!var2) {
               return null;
            }

            var4 = "names_cyborg_0.bin";
            break;
         case 6:
            var4 = var2 ? "names_bobolan_0.bin" : "names_bobolan_1.bin";
            break;
         case 7:
            if (!var2) {
               return null;
            }

            var4 = "names_grey_0.bin";
            break;
         case 8:
            if (var2) {
               var4 = GlobalStatus.random.nextInt(2) == 0 ? "names_terran_0_m.bin" : "names_nivelian_0.bin";
            } else {
               var4 = GlobalStatus.random.nextInt(2) == 0 ? "names_terran_1.bin" : "names_nivelian_1.bin";
            }
            break;
         default:
            return null;
      }

      try {
         var4 = "/data/txt/" + var4;
         InputStream var6 = (varClass == null ? (varClass = getClassForName("java.lang.Class")) : varClass).getResourceAsStream((String)var4);
         DataInputStream var7 = new DataInputStream(var6);
         var3 = new String[var7.readInt()];

         for (int var9 = 0; var9 < var3.length; var9++) {
            var3[var9] = var7.readUTF();
         }

         var7.close();
      } catch (IOException var5) {
         var5.printStackTrace();
      }

      return var3;
   }

   private static Class getClassForName(String var0) {
      try {
         return Class.forName(var0);
      } catch (ClassNotFoundException var1) {
         throw new NoClassDefFoundError(var1.getMessage());
      }
   }
}
