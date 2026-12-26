package GoF2;

import AE.AEResourceManager;
import AE.AbstractMesh;
import AE.GlobalStatus;
import AE.GraphNode;
import AE.Group;

public final class Globals {
   public static String PATH_MESHES = "/data/v3d/";
   private static String PATH_TEXTURES = "/data/textures/";
   public static final short[][] BAR_MESHES = new short[][]{{14025}, {14027, 14028}, {14029}};
   public static final short[] BAR_FIGURES = new short[]{14223, 14225, 14226, 14223, 14227, 14223, 14228, 14229};
   public static final short[][] HANGAR_MESHES = new short[][]{
      {14007, 14008, 14009, 14010, 14011, 14012, 14013}, {14014, 14015, 14016, 14017, 14018, 14019}, {14020, 14021, 14022, 14023, 14024}
   };
   public static final short[] TYPE_WEAPONS = new short[]{
      6754,
      6755,
      6756,
      6760,
      6761,
      6762,
      6763,
      6764,
      6765,
      -1,
      -1,
      -1,
      6788,
      6789,
      6790,
      6791,
      6792,
      6793,
      6794,
      6795,
      6796,
      6797,
      6798,
      6799,
      6800,
      6801,
      6802,
      6803,
      6781,
      6781,
      6781,
      6791,
      6789,
      6788,
      6790,
      6792,
      6797,
      6794,
      6791,
      6796,
      6788,
      -1,
      -1,
      -1,
      -1,
      -1,
      -1,
      6784,
      6785,
      6786
   };
   public static final byte[] CHAR_KEITH = new byte[]{0, 7, 7, 7, 7};
   private static byte[] CHAR_BRENT = new byte[]{0, 2, 2, 2, 2};
   private static byte[] CHAR_GUNANT = new byte[]{2, 1, 1, 1, 1};
   private static byte[] CHAR_NORRIS = new byte[]{0, 3, 3, 3, 3};
   private static byte[] CHAR_MKKT_BKKT = new byte[]{4, 0, 0, 0, 0};
   private static byte[] CHAR_TOMMY = new byte[]{0, 4, 4, 4, 4};
   private static byte[] CHAR_CARLA = new byte[]{10, 0, 0, 0, 0};
   private static byte[] CHAR_ERRKT = new byte[]{1, 0, 0, 0, 0};
   private static byte[] CHAR_JEAN = new byte[]{0, 3, 2, 3, 1};
   private static byte[] CHAR_PIRATE_CHIEF = new byte[]{0, 1, 2, 3, 4};
   private static byte[] CHAR_PIRATE_1 = new byte[]{0, 2, 3, 3, 5};
   private static byte[] CHAR_PIRATE_2 = new byte[]{0, 3, 4, 3, 6};
   private static byte[] CHAR_SECURITY_GUY = new byte[]{0, 6, 0, 5, 1};
   private static byte[] CHAR_SECURITY_GIRL = new byte[]{10, 1, 2, 3, 4};
   private static byte[] CHAR_KIDNAPPER = new byte[]{2, 1, 2, 1, 2};
   private static byte[] CHAR_STORY = new byte[]{11, 1, 0, 0, 0};
   public static final byte[] CHAR_COMPUTER = new byte[]{11, 1, 0, 0, 0};
   private static byte[] CHAR_INFO_PIC = new byte[]{11, 0, 0, 0, 0};
   private static byte[] CHAR_TERRAN_OFFICER = new byte[]{0, 2, 4, 4, 4};
   private static byte[] CHAR_VOID = new byte[]{9, 0, 0, 0, 0};
   private static byte[] CHAR_KHADOR = new byte[]{7, 0, 0, 0, 0};
   private static byte[] CHAR_NIVELIAN_SECURITY = new byte[]{2, 0, 0, 0, 0};
   public static final byte[][] CHAR_IMAGES = new byte[][]{
      CHAR_KEITH,
      CHAR_BRENT,
      CHAR_GUNANT,
      CHAR_NORRIS,
      CHAR_MKKT_BKKT,
      CHAR_TOMMY,
      CHAR_CARLA,
      CHAR_ERRKT,
      CHAR_JEAN,
      CHAR_PIRATE_CHIEF,
      CHAR_PIRATE_1,
      CHAR_PIRATE_2,
      CHAR_SECURITY_GUY,
      CHAR_SECURITY_GIRL,
      CHAR_KIDNAPPER,
      CHAR_STORY,
      CHAR_COMPUTER,
      CHAR_INFO_PIC,
      CHAR_TERRAN_OFFICER,
      CHAR_VOID,
      CHAR_KHADOR,
      CHAR_NIVELIAN_SECURITY
   };
   private static Ship[] ships;
   private static Item[] items;

   private Globals() {
   }

   public static void OnInitialize() {
      new FileRead();
      ships = FileRead.loadShipsBinary();
      items = FileRead.loadItemsBinary();
   }

   public static Ship[] getShips() {
      return ships;
   }

   public static Item[] getItems() {
      return items;
   }

   public static String getItemName(int var0) {
      return GlobalStatus.gameText.particleItemName(var0 + 569);
   }

   public static int[] getRaceUVkeyframeId_(int var0) {
      switch (var0) {
         case 2:
            return new int[]{2, 2};
         case 3:
            return new int[]{3, 3};
         case 8:
            return new int[]{0, 0};
         default:
            return new int[]{1, 1};
      }
   }

   public static String getRandomName(int var0, boolean var1) {
      new FileRead();
      String[] var2 = FileRead.loadNamesBinary(var0, var1, true);
      String[] var3 = FileRead.loadNamesBinary(var0, var1, false);
      String var5 = var2 == null ? "" : var2[GlobalStatus.random.nextInt(var2.length)];
      String var4 = var3 == null ? "" : var3[GlobalStatus.random.nextInt(var3.length)];
      return var5 + " " + var4;
   }

   public static String getRandomPlanetName() {
      return new FileRead().loadStation(GlobalStatus.random.nextInt(100)).getName();
   }

   public static int getRandomEnemyFighter(int var0) {
      int var1 = 0;
      if (var0 == 9) {
         var1 = 8;
      } else if (var0 == 1) {
         var1 = 9;
      } else {
         do {
            while ((var1 = GlobalStatus.random.nextInt(37)) == 0) {
            }
         } while (var1 == 9 || var1 == 8 || var1 == 10 || var1 == 13 || var1 == 14 || var1 == 15);
      }

      return var1;
   }

   public static Group getShipGroup(int var0, int var1) {
      Group var2 = new Group();
      new FileRead();
      int[] var3 = FileRead.loadShipParts(var0);
      int[] var6 = getRaceUVkeyframeId_(var1);

      for (int var4 = 0; var4 < var3.length; var4 += 10) {
         AbstractMesh var5;
         if ((var5 = AEResourceManager.getGeometryResource(var3[var4])).getID() >= 13064 && var5.getID() <= 13071) {
            var5.setAnimationMode((byte)2);
         } else {
            var5.setAnimationRangeInTime(var6[0], var6[1]);
            var5.disableAnimation();
         }

         if (var0 == 28 && var5.getID() == 13041 && var3[var4 + 4] == 0 && var3[var4 + 5] == 638 && var3[var4 + 6] == 1023) {
            var3[var4 + 5] = -1024;
            var3[var4 + 6] = -1024;
         } else if (var0 == 16 && var5.getID() == 13021 && var3[var4 + 4] == 2048 && var3[var4 + 5] == 552 && var3[var4 + 6] == -2048) {
            var3[var4 + 4] = 0;
            var3[var4 + 5] = 1024;
            var3[var4 + 6] = 0;
         } else if (var0 == 16 && var5.getID() == 13019 && var3[var4 + 4] == 2048 && var3[var4 + 5] == -552 && var3[var4 + 6] == -2048) {
            var3[var4 + 4] = 0;
            var3[var4 + 5] = -1024;
            var3[var4 + 6] = 0;
         }

         var5.moveTo(var3[var4 + 1], var3[var4 + 2], var3[var4 + 3]);
         var5.setRotation(var3[var4 + 4], var3[var4 + 5], var3[var4 + 6]);
         var5.setScale(var3[var4 + 7], var3[var4 + 8], var3[var4 + 9]);
         var5.setRenderLayer(2);
         var5.setDraw(true);
         var2.uniqueAppend_(var5);
      }

      return var2;
   }

   public static void buildShip(Group var0, int var1) {
      new FileRead();
      int[] var4;
      int var2 = (var4 = FileRead.loadShipParts(var1)).length - 10;

      for (GraphNode var3 = var0.getEndNode(); var3 != null; var3 = var3.getParent()) {
         var3.moveTo(var4[var2 + 1], var4[var2 + 2], var4[var2 + 3]);
         var3.setRotation(var4[var2 + 4], var4[var2 + 5], var4[var2 + 6]);
         var3.setScale(var4[var2 + 7], var4[var2 + 8], var4[var2 + 9]);
         var2 -= 10;
      }
   }

   public static void buildResourceList() {
      AEResourceManager.addTextureResource(0, PATH_TEXTURES + "space");
      AEResourceManager.addSkyboxResource(9991, PATH_MESHES + "skybox", 0);
      AEResourceManager.addGeometryResource(18, PATH_MESHES + "nuke", 2000, 0);
      AEResourceManager.addGeometryResource(16, PATH_MESHES + "emp", 2000, 0);
      AEResourceManager.addGeometryResource(17, PATH_MESHES + "box", 2000, 0);
      AEResourceManager.addGeometryResource(15, PATH_MESHES + "jumpgate", 5000, 0);
      AEResourceManager.addGeometryResource(3301, PATH_MESHES + "stat_arm0", 15000, 0);
      AEResourceManager.addGeometryResource(3302, PATH_MESHES + "stat_arm1", 15000, 0);
      AEResourceManager.addGeometryResource(3303, PATH_MESHES + "stat_bottom0", 15000, 0);
      AEResourceManager.addGeometryResource(3304, PATH_MESHES + "stat_bottom1", 15000, 0);
      AEResourceManager.addGeometryResource(3305, PATH_MESHES + "stat_bottom2", 15000, 0);
      AEResourceManager.addGeometryResource(3306, PATH_MESHES + "stat_bottom3", 15000, 0);
      AEResourceManager.addGeometryResource(3307, PATH_MESHES + "stat_bottom4", 15000, 0);
      AEResourceManager.addGeometryResource(3308, PATH_MESHES + "stat_bottom5", 15000, 0);
      AEResourceManager.addGeometryResource(3309, PATH_MESHES + "stat_bridge0", 15000, 0);
      AEResourceManager.addGeometryResource(3310, PATH_MESHES + "stat_bridge1", 15000, 0);
      AEResourceManager.addGeometryResource(3311, PATH_MESHES + "stat_bridge2", 15000, 0);
      AEResourceManager.addGeometryResource(3312, PATH_MESHES + "stat_connector0", 15000, 0);
      AEResourceManager.addGeometryResource(3313, PATH_MESHES + "stat_hangar0", 15000, 0);
      AEResourceManager.addGeometryResource(3314, PATH_MESHES + "stat_hangar1", 15000, 0);
      AEResourceManager.addGeometryResource(3315, PATH_MESHES + "stat_hangar2", 15000, 0);
      AEResourceManager.addGeometryResource(3316, PATH_MESHES + "stat_hangar3", 15000, 0);
      AEResourceManager.addGeometryResource(3317, PATH_MESHES + "stat_hangar4", 15000, 0);
      AEResourceManager.addGeometryResource(3318, PATH_MESHES + "stat_middle0", 15000, 0);
      AEResourceManager.addGeometryResource(3319, PATH_MESHES + "stat_middle1", 15000, 0);
      AEResourceManager.addGeometryResource(3320, PATH_MESHES + "stat_middle2", 15000, 0);
      AEResourceManager.addGeometryResource(3321, PATH_MESHES + "stat_middle3", 15000, 0);
      AEResourceManager.addGeometryResource(3322, PATH_MESHES + "stat_top0", 15000, 0);
      AEResourceManager.addGeometryResource(3323, PATH_MESHES + "stat_top1", 15000, 0);
      AEResourceManager.addGeometryResource(3325, PATH_MESHES + "stat_top2", 15000, 0);
      AEResourceManager.addGeometryResource(3326, PATH_MESHES + "stat_top3", 15000, 0);
      AEResourceManager.addGeometryResource(3327, PATH_MESHES + "stat_top4", 15000, 0);
      AEResourceManager.addGeometryResource(3328, PATH_MESHES + "stat_top5", 15000, 0);
      AEResourceManager.addGeometryResource(3329, PATH_MESHES + "stat_top6", 15000, 0);
      AEResourceManager.addGeometryResource(3330, PATH_MESHES + "stat_top7", 15000, 0);
      AEResourceManager.addGeometryResource(3331, PATH_MESHES + "stat_top8", 15000, 0);
      AEResourceManager.addGeometryResource(3332, PATH_MESHES + "stat_top9", 15000, 0);
      AEResourceManager.addGeometryResource(3324, PATH_MESHES + "stat_top10", 15000, 0);
      AEResourceManager.addGeometryResource(3333, PATH_MESHES + "stat_bridge3", 15000, 0);
      AEResourceManager.addGeometryResource(3334, PATH_MESHES + "stat_light0", 15000, 0);
      AEResourceManager.addGeometryResource(3335, PATH_MESHES + "stat_light1", 15000, 0);
      AEResourceManager.addGeometryResource(3338, PATH_MESHES + "stat_vossk_arm1", 15000, 0);
      AEResourceManager.addGeometryResource(3340, PATH_MESHES + "stat_vossk_bottom1", 15000, 0);
      AEResourceManager.addGeometryResource(3339, PATH_MESHES + "stat_vossk_bottom2", 15000, 0);
      AEResourceManager.addGeometryResource(3341, PATH_MESHES + "stat_vossk_middle1", 15000, 0);
      AEResourceManager.addGeometryResource(3342, PATH_MESHES + "stat_vossk_middle2", 15000, 0);
      AEResourceManager.addGeometryResource(3343, PATH_MESHES + "stat_vossk_top1", 15000, 0);
      AEResourceManager.addGeometryResource(3337, PATH_MESHES + "void_station", 32000, 0);
      AEResourceManager.addGeometryResource(13001, PATH_MESHES + "ship_00_head", 2000, 0);
      AEResourceManager.addGeometryResource(13002, PATH_MESHES + "ship_00_body", 2000, 0);
      AEResourceManager.addGeometryResource(13003, PATH_MESHES + "ship_00_engine", 2000, 0);
      AEResourceManager.addGeometryResource(13004, PATH_MESHES + "ship_00_wing_r", 2000, 0);
      AEResourceManager.addGeometryResource(13005, PATH_MESHES + "ship_00_wing_l", 2000, 0);
      AEResourceManager.addGeometryResource(13006, PATH_MESHES + "ship_01_head", 2000, 0);
      AEResourceManager.addGeometryResource(13007, PATH_MESHES + "ship_01_body_01", 2000, 0);
      AEResourceManager.addGeometryResource(13008, PATH_MESHES + "ship_01_body_02", 2000, 0);
      AEResourceManager.addGeometryResource(13009, PATH_MESHES + "ship_01_engine", 2000, 0);
      AEResourceManager.addGeometryResource(13010, PATH_MESHES + "ship_01_wing_r_01", 2000, 0);
      AEResourceManager.addGeometryResource(13011, PATH_MESHES + "ship_01_wing_r_02", 2000, 0);
      AEResourceManager.addGeometryResource(13012, PATH_MESHES + "ship_01_wing_l_01", 2000, 0);
      AEResourceManager.addGeometryResource(13013, PATH_MESHES + "ship_01_wing_l_02", 2000, 0);
      AEResourceManager.addGeometryResource(13014, PATH_MESHES + "ship_02_head_01", 2000, 0);
      AEResourceManager.addGeometryResource(13015, PATH_MESHES + "ship_02_head_02", 2000, 0);
      AEResourceManager.addGeometryResource(13016, PATH_MESHES + "ship_02_body_01", 2000, 0);
      AEResourceManager.addGeometryResource(13017, PATH_MESHES + "ship_02_body_02", 2000, 0);
      AEResourceManager.addGeometryResource(13018, PATH_MESHES + "ship_02_engine", 2000, 0);
      AEResourceManager.addGeometryResource(13019, PATH_MESHES + "ship_02_wing_r_01", 2000, 0);
      AEResourceManager.addGeometryResource(13020, PATH_MESHES + "ship_02_wing_r_02", 2000, 0);
      AEResourceManager.addGeometryResource(13021, PATH_MESHES + "ship_02_wing_l_01", 2000, 0);
      AEResourceManager.addGeometryResource(13022, PATH_MESHES + "ship_02_wing_l_02", 2000, 0);
      AEResourceManager.addGeometryResource(13023, PATH_MESHES + "ship_03_head", 2000, 0);
      AEResourceManager.addGeometryResource(13024, PATH_MESHES + "ship_03_body_01", 2000, 0);
      AEResourceManager.addGeometryResource(13025, PATH_MESHES + "ship_03_body_02", 2000, 0);
      AEResourceManager.addGeometryResource(13026, PATH_MESHES + "ship_03_engine", 2000, 0);
      AEResourceManager.addGeometryResource(13027, PATH_MESHES + "ship_03_wing_m", 2000, 0);
      AEResourceManager.addGeometryResource(13028, PATH_MESHES + "ship_03_wing_r", 2000, 0);
      AEResourceManager.addGeometryResource(13029, PATH_MESHES + "ship_03_wing_l", 2000, 0);
      AEResourceManager.addGeometryResource(13030, PATH_MESHES + "ship_04_body_01", 2000, 0);
      AEResourceManager.addGeometryResource(13031, PATH_MESHES + "ship_04_body_02", 2000, 0);
      AEResourceManager.addGeometryResource(13032, PATH_MESHES + "ship_04_body_03", 2000, 0);
      AEResourceManager.addGeometryResource(13033, PATH_MESHES + "ship_04_engine", 2000, 0);
      AEResourceManager.addGeometryResource(13034, PATH_MESHES + "ship_04_head_01", 2000, 0);
      AEResourceManager.addGeometryResource(13035, PATH_MESHES + "ship_04_head_02", 2000, 0);
      AEResourceManager.addGeometryResource(13036, PATH_MESHES + "ship_04_wing_r_01", 2000, 0);
      AEResourceManager.addGeometryResource(13037, PATH_MESHES + "ship_04_wing_r_02", 2000, 0);
      AEResourceManager.addGeometryResource(13038, PATH_MESHES + "ship_04_wing_l_01", 2000, 0);
      AEResourceManager.addGeometryResource(13039, PATH_MESHES + "ship_04_wing_l_02", 2000, 0);
      AEResourceManager.addGeometryResource(13040, PATH_MESHES + "ship_05_head", 2000, 0);
      AEResourceManager.addGeometryResource(13041, PATH_MESHES + "ship_05_body", 2000, 0);
      AEResourceManager.addGeometryResource(13042, PATH_MESHES + "ship_05_engine", 2000, 0);
      AEResourceManager.addGeometryResource(13043, PATH_MESHES + "ship_05_wing_m", 2000, 0);
      AEResourceManager.addGeometryResource(13044, PATH_MESHES + "ship_05_wing_r", 2000, 0);
      AEResourceManager.addGeometryResource(13045, PATH_MESHES + "ship_05_wing_l", 2000, 0);
      AEResourceManager.addGeometryResource(13046, PATH_MESHES + "ship_06_head", 2000, 0);
      AEResourceManager.addGeometryResource(13047, PATH_MESHES + "ship_06_body", 2000, 0);
      AEResourceManager.addGeometryResource(13048, PATH_MESHES + "ship_06_engine", 2000, 0);
      AEResourceManager.addGeometryResource(13049, PATH_MESHES + "ship_06_wing_r", 2000, 0);
      AEResourceManager.addGeometryResource(13050, PATH_MESHES + "ship_06_wing_l", 2000, 0);
      AEResourceManager.addGeometryResource(13051, PATH_MESHES + "ship_07_head", 2000, 0);
      AEResourceManager.addGeometryResource(13052, PATH_MESHES + "ship_07_body_01", 2000, 0);
      AEResourceManager.addGeometryResource(13053, PATH_MESHES + "ship_07_body_02", 2000, 0);
      AEResourceManager.addGeometryResource(13054, PATH_MESHES + "ship_07_engine", 2000, 0);
      AEResourceManager.addGeometryResource(13055, PATH_MESHES + "ship_07_wing_r_01", 2000, 0);
      AEResourceManager.addGeometryResource(13056, PATH_MESHES + "ship_07_wing_r_02", 2000, 0);
      AEResourceManager.addGeometryResource(13057, PATH_MESHES + "ship_07_wing_r_03", 2000, 0);
      AEResourceManager.addGeometryResource(13058, PATH_MESHES + "ship_07_wing_l_01", 2000, 0);
      AEResourceManager.addGeometryResource(13059, PATH_MESHES + "ship_07_wing_l_02", 2000, 0);
      AEResourceManager.addGeometryResource(13060, PATH_MESHES + "ship_07_wing_l_03", 2000, 0);
      AEResourceManager.addGeometryResource(13061, PATH_MESHES + "ship_void_body", 2000, 0);
      AEResourceManager.addGeometryResource(13062, PATH_MESHES + "ship_hsoc_body", 2000, 0);
      AEResourceManager.addGeometryResource(13063, PATH_MESHES + "ship_phantom_body", 2000, 0);
      AEResourceManager.addGeometryResource(13064, PATH_MESHES + "boost_red", 2000, 0);
      AEResourceManager.addGeometryResource(13065, PATH_MESHES + "boost_violet", 2000, 0);
      AEResourceManager.addGeometryResource(13067, PATH_MESHES + "boost_cyan", 2000, 0);
      AEResourceManager.addGeometryResource(13068, PATH_MESHES + "boost_green", 2000, 0);
      AEResourceManager.addGeometryResource(13070, PATH_MESHES + "boost_orange", 2000, 0);
      AEResourceManager.addGeometryResource(13071, PATH_MESHES + "boost_white", 2000, 0);
      AEResourceManager.addGeometryResource(13072, PATH_MESHES + "ship_vt_00", 2000, 0);
      AEResourceManager.addGeometryResource(13073, PATH_MESHES + "ship_vt_01", 2000, 0);
      AEResourceManager.addGeometryResource(13074, PATH_MESHES + "ship_vt_02", 2000, 0);
      AEResourceManager.addGeometryResource(13075, PATH_MESHES + "ship_vt_03", 2000, 0);
      AEResourceManager.addGeometryResource(13076, PATH_MESHES + "ship_vt_04", 2000, 0);
      AEResourceManager.addGeometryResource(13077, PATH_MESHES + "ship_vt_05", 2000, 0);
      AEResourceManager.addGeometryResource(13078, PATH_MESHES + "ship_tb_00", 2000, 0);
      AEResourceManager.addGeometryResource(13079, PATH_MESHES + "ship_tb_01", 2000, 0);
      AEResourceManager.addGeometryResource(13080, PATH_MESHES + "ship_tb_02", 2000, 0);
      AEResourceManager.addGeometryResource(13081, PATH_MESHES + "ship_tb_03", 2000, 0);
      AEResourceManager.addGeometryResource(13082, PATH_MESHES + "ship_tb_04", 2000, 0);
      AEResourceManager.addGeometryResource(13083, PATH_MESHES + "ship_tb_05", 2000, 0);
      AEResourceManager.addGeometryResource(13084, PATH_MESHES + "ship_tb_06", 2000, 0);
      AEResourceManager.addGeometryResource(13085, PATH_MESHES + "ship_tb_07", 2000, 0);
      AEResourceManager.addGeometryResource(13086, PATH_MESHES + "ship_tb_08", 2000, 0);
      AEResourceManager.addGeometryResource(13087, PATH_MESHES + "ship_tb_09", 2000, 0);
      AEResourceManager.addGeometryResource(13088, PATH_MESHES + "ship_tb_10", 2000, 0);
      AEResourceManager.addGeometryResource(13089, PATH_MESHES + "ship_tb_11", 2000, 0);
      AEResourceManager.addGeometryResource(13090, PATH_MESHES + "ship_tb_12", 2000, 0);
      AEResourceManager.addGeometryResource(13091, PATH_MESHES + "ship_tb_13", 2000, 0);
      AEResourceManager.addGeometryResource(13092, PATH_MESHES + "ship_tb_14", 2000, 0);
      AEResourceManager.addGeometryResource(13093, PATH_MESHES + "ship_tb_15", 2000, 0);
      AEResourceManager.addGeometryResource(13094, PATH_MESHES + "ship_tb_16", 2000, 0);
      AEResourceManager.addGeometryResource(13095, PATH_MESHES + "ship_tt_00", 2000, 0);
      AEResourceManager.addGeometryResource(13096, PATH_MESHES + "ship_tt_01", 2000, 0);
      AEResourceManager.addGeometryResource(13097, PATH_MESHES + "ship_tt_02", 2000, 0);
      AEResourceManager.addGeometryResource(13098, PATH_MESHES + "ship_tt_03", 2000, 0);
      AEResourceManager.addGeometryResource(13999, PATH_MESHES + "arrow", 2000, 0);
      AEResourceManager.addGeometryResource(14007, PATH_MESHES + "h1s1_", 15000, 0);
      AEResourceManager.addGeometryResource(14008, PATH_MESHES + "h1s2_", 15000, 0);
      AEResourceManager.addGeometryResource(14009, PATH_MESHES + "h1s3_", 15000, 0);
      AEResourceManager.addGeometryResource(14010, PATH_MESHES + "h1s4_", 15000, 0);
      AEResourceManager.addGeometryResource(14011, PATH_MESHES + "h1s5_", 15000, 0);
      AEResourceManager.addGeometryResource(14012, PATH_MESHES + "h1s6_", 15000, 0);
      AEResourceManager.addGeometryResource(14013, PATH_MESHES + "h1s7_", 15000, 0);
      AEResourceManager.addGeometryResource(14014, PATH_MESHES + "h2s1_", 15000, 0);
      AEResourceManager.addGeometryResource(14015, PATH_MESHES + "h2s2_", 15000, 0);
      AEResourceManager.addGeometryResource(14016, PATH_MESHES + "h2s3_", 15000, 0);
      AEResourceManager.addGeometryResource(14017, PATH_MESHES + "h2s4_", 15000, 0);
      AEResourceManager.addGeometryResource(14018, PATH_MESHES + "h2s5_", 15000, 0);
      AEResourceManager.addGeometryResource(14019, PATH_MESHES + "h2s6_", 15000, 0);
      AEResourceManager.addGeometryResource(14020, PATH_MESHES + "h3s1_", 15000, 0);
      AEResourceManager.addGeometryResource(14021, PATH_MESHES + "h3s2_", 15000, 0);
      AEResourceManager.addGeometryResource(14022, PATH_MESHES + "h3s3_", 15000, 0);
      AEResourceManager.addGeometryResource(14023, PATH_MESHES + "h3s4_", 15000, 0);
      AEResourceManager.addGeometryResource(14024, PATH_MESHES + "h3s5_", 15000, 0);
      AEResourceManager.addGeometryResource(14025, PATH_MESHES + "b1s1_", 15000, 0);
      AEResourceManager.addGeometryResource(14027, PATH_MESHES + "b2s1_", 15000, 0);
      AEResourceManager.addGeometryResource(14028, PATH_MESHES + "b2s2_", 15000, 0);
      AEResourceManager.addGeometryResource(14029, PATH_MESHES + "b3s1_", 15000, 0);
      AEResourceManager.addGeometryResource(14223, PATH_MESHES + "fig_terran_m", 2000, 0);
      AEResourceManager.addGeometryResource(14224, PATH_MESHES + "fig_terran_f", 2000, 0);
      AEResourceManager.addGeometryResource(14225, PATH_MESHES + "fig_vossk", 2000, 0);
      AEResourceManager.addGeometryResource(14226, PATH_MESHES + "fig_nivelian", 2000, 0);
      AEResourceManager.addGeometryResource(14227, PATH_MESHES + "fig_multipod", 2000, 0);
      AEResourceManager.addGeometryResource(14228, PATH_MESHES + "fig_bobolan", 2000, 0);
      AEResourceManager.addGeometryResource(14229, PATH_MESHES + "fig_grey", 2000, 0);
      AEResourceManager.addGeometryResource(9992, PATH_MESHES + "explosion", 2000, 0);
      AEResourceManager.addGeometryResource(9996, PATH_MESHES + "spacejunk", 2000, 0);
      AEResourceManager.addGeometryResource(6767, PATH_MESHES + "void_waste", 2000, 0);
      AEResourceManager.addGeometryResource(6768, PATH_MESHES + "planet_sun", 2000, 0);
      AEResourceManager.addGeometryResource(6769, PATH_MESHES + "asteroid", 2000, 0);
      AEResourceManager.addGeometryResource(6804, PATH_MESHES + "asteroid_alien", 2000, 0);
      AEResourceManager.addGeometryResource(6770, PATH_MESHES + "gun_0", 2000, 0);
      AEResourceManager.addGeometryResource(6771, PATH_MESHES + "gun_1", 2000, 0);
      AEResourceManager.addGeometryResource(6772, PATH_MESHES + "gun_2", 2000, 0);
      AEResourceManager.addGeometryResource(6773, PATH_MESHES + "gun_3", 2000, 0);
      AEResourceManager.addGeometryResource(6774, PATH_MESHES + "gun_4", 2000, 0);
      AEResourceManager.addGeometryResource(6775, PATH_MESHES + "gun_5", 2000, 0);
      AEResourceManager.addGeometryResource(6778, PATH_MESHES + "3d_planet", 2000, 0);
      AEResourceManager.addGeometryResource(6779, PATH_MESHES + "orbit", 2000, 0);
      AEResourceManager.addGeometryResource(6781, PATH_MESHES + "map_3d_sun", 2000, 0);
      AEResourceManager.addGeometryResource(6782, PATH_MESHES + "asteroid_explo", 2000, 0);
      AEResourceManager.addGeometryResource(6783, PATH_MESHES + "jump", 2000, 0);
      AEResourceManager.addGeometryResource(6784, PATH_MESHES + "gunshot_0", 2000, 0);
      AEResourceManager.addGeometryResource(6785, PATH_MESHES + "gunshot_1", 2000, 0);
      AEResourceManager.addGeometryResource(6786, PATH_MESHES + "gunshot_2", 2000, 0);
      AEResourceManager.addGeometryResource(6805, PATH_MESHES + "vortex", 32000, 0);
      AEResourceManager.addGeometryResource(6806, PATH_MESHES + "vortex_dust", 32000, 0);
      AEResourceManager.addGeometryResource(6754, PATH_MESHES + "laser0", 2000, 0);
      AEResourceManager.addGeometryResource(6755, PATH_MESHES + "laser1", 2000, 0);
      AEResourceManager.addGeometryResource(6756, PATH_MESHES + "laser2", 2000, 0);
      AEResourceManager.addGeometryResource(6760, PATH_MESHES + "laser3", 2000, 0);
      AEResourceManager.addGeometryResource(6761, PATH_MESHES + "laser4", 2000, 0);
      AEResourceManager.addGeometryResource(6762, PATH_MESHES + "laser5", 2000, 0);
      AEResourceManager.addGeometryResource(6763, PATH_MESHES + "laser6", 2000, 0);
      AEResourceManager.addGeometryResource(6764, PATH_MESHES + "laser7", 2000, 0);
      AEResourceManager.addGeometryResource(6765, PATH_MESHES + "laser8", 2000, 0);
      AEResourceManager.addGeometryResource(6788, PATH_MESHES + "blaster0", 2000, 0);
      AEResourceManager.addGeometryResource(6789, PATH_MESHES + "blaster1", 2000, 0);
      AEResourceManager.addGeometryResource(6790, PATH_MESHES + "blaster2", 2000, 0);
      AEResourceManager.addGeometryResource(6791, PATH_MESHES + "blaster3", 2000, 0);
      AEResourceManager.addGeometryResource(6792, PATH_MESHES + "blaster4", 2000, 0);
      AEResourceManager.addGeometryResource(6793, PATH_MESHES + "blaster5", 2000, 0);
      AEResourceManager.addGeometryResource(6794, PATH_MESHES + "blaster6", 2000, 0);
      AEResourceManager.addGeometryResource(6795, PATH_MESHES + "blaster7", 2000, 0);
      AEResourceManager.addGeometryResource(6796, PATH_MESHES + "blaster8", 2000, 0);
      AEResourceManager.addGeometryResource(6797, PATH_MESHES + "blaster9", 2000, 0);
      AEResourceManager.addGeometryResource(6798, PATH_MESHES + "cannon0", 2000, 0);
      AEResourceManager.addGeometryResource(6799, PATH_MESHES + "cannon1", 2000, 0);
      AEResourceManager.addGeometryResource(6800, PATH_MESHES + "cannon2", 2000, 0);
      AEResourceManager.addGeometryResource(6801, PATH_MESHES + "cannon3", 2000, 0);
      AEResourceManager.addGeometryResource(6802, PATH_MESHES + "cannon4", 2000, 0);
      AEResourceManager.addGeometryResource(6803, PATH_MESHES + "cannon5", 2000, 0);
   }

   public static void OnRelease() {
      ships = null;
      items = null;
      AEResourceManager.releaseTextures();
   }

   static {
      short[][] var10000 = new short[][]{{11, 22, 28, 5, 7}, {4, 30}, {3, 14}, {9, 16}};
      var10000 = new short[][]{{11, 22, 28, 5, 7}, {4, 30}, {3, 14}, {9, 16}};
   }
}
