package GoF2;

import AE.GlobalStatus;
import AE.PaintCanvas.Font;
import AE.SoundManager;
import Main.CutScene;
import Main.ModStation;
import Main.OptionsWindow;
import emulator.Emulator;
import emulator.graphics2D.awt.FontAWT;
import emulator.graphics2D.awt.ImageAWT;
import emulator.ui.IEmulatorFrontend;
import emulator.ui.ILogStream;
import emulator.ui.IProperty;
import java.io.*;
import java.lang.reflect.*;
import java.nio.ByteBuffer;
import java.nio.file.*;
import java.util.*;
import java.util.zip.CRC32;
import javax.microedition.lcdui.Image;
import javax.microedition.rms.RecordStore;

// Desktop-only test. Run in an isolated VM with CheckSaves.ps1.
// Use the emulator's real RecordStore, Connector and FileConnection.
public final class CheckSaves {
   private static void check(boolean ok, String reason) {
      if (!ok) throw new AssertionError(reason);
   }

   private static void init(Path dir) throws Exception {
      check(dir.getFileName().toString().startsWith("gof2-test-") &&
            Files.isSameFile(dir, Paths.get(Emulator.getUserPath())), "Refusing a shared emulator profile");
      Path rms = Files.createDirectory(dir.resolve("rms"));
      check(!Files.exists(dir.resolve("file")), "Use a fresh scratch directory");
      String folder = rms.toString() + File.separator;
      Properties props = new Properties();
      props.setProperty("MIDlet-Vendor", "www.fishlabs.net");
      props.setProperty("MIDlet-Name", "Galaxy on Fire 2");
      ILogStream log = proxy(ILogStream.class, (p, method, args) -> null);
      IProperty property = proxy(IProperty.class, (p, method, args) -> folder);
      IEmulatorFrontend frontend = proxy(IEmulatorFrontend.class, (p, method, args) -> {
         switch (method.getName()) {
            case "getLogStream": return log;
            case "getProperty": return property;
            case "getAppProperty": return props.getProperty((String)args[0]);
            case "getAppProperties": return props;
            case "newFont": return new FontAWT("Dialog", 0, 12, false);
            case "newImage":
               if (args.length == 1) return new ImageAWT((byte[])args[0]);
               return new ImageAWT((int)args[0], (int)args[1], (boolean)args[2], args.length == 4 ? (int)args[3] : 0);
            default: throw new AssertionError(method);
         }
      });
      for (Field f : Emulator.class.getDeclaredFields()) {
         if (f.getType() == IEmulatorFrontend.class) {
            f.setAccessible(true);
            f.set(null, frontend);
         }
      }
      Field resource = FileRead.class.getDeclaredField("varClass");
      resource.setAccessible(true);
      resource.set(null, FileRead.class);
      GlobalStatus.random = new Random(1);
      Globals.OnInitialize();
      Status.startNewGame();
   }

   private static <T> T proxy(Class<T> type, InvocationHandler methods) {
      return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class[]{type}, methods));
   }

   private static void putRms(String name, byte[] bytes) throws Exception {
      RecordStore rs = RecordStore.openRecordStore(name, true);
      try {
         rs.addRecord(bytes, 0, bytes.length);
      } finally {
         rs.closeRecordStore();
      }
   }

   private static byte[] seal(byte[] bytes) {
      ByteBuffer b = ByteBuffer.wrap(bytes);
      b.putInt(8, bytes.length);
      CRC32 crc = new CRC32();
      crc.update(bytes, 0, bytes.length - 4);
      b.putInt(bytes.length - 4, (int)crc.getValue());
      return bytes;
   }

   private static void reject(byte[] data, String reason) throws Exception {
      try {
         new SaveSerializer().decode(data);
         throw new AssertionError("Accepted " + reason);
      } catch (IOException expected) {}
   }

   private static void checkFormat(byte[] save) throws Exception {
      check(Arrays.equals(save, seal(save.clone())), "CRC32 mismatch");
      ByteBuffer buf = ByteBuffer.wrap(save);
      check(buf.getInt(4) == 3 && buf.getInt(12) == 0x4D455441, "keyed format");
      int player = 20 + buf.getInt(16);
      try (DataInputStream meta = new DataInputStream(new ByteArrayInputStream(save, 20, buf.getInt(16)))) {
         check(meta.readLong() == Status.getPlayingTime() &&
               meta.readUTF().equals(StationIds.keys[Status.getStation().getId()]) && meta.available() == 0, "metadata");
      }
      check(buf.getInt(player) == 0x504C5952 && buf.getInt(player + 8) == Status.getCredits(), "credits in PLYR");
      reject(Arrays.copyOf(save, save.length - 1), "truncated save");
      byte[] bad = save.clone();
      bad[player + 8] ^= 1;
      reject(bad, "bad checksum");
      bad = save.clone();
      bad[30] = (byte)'?';
      reject(seal(bad), "unknown station key");
      try {
         SaveSerializer.summary(bad);
         throw new AssertionError("Summary accepted unknown station");
      } catch (IOException expected) {}
      bad = save.clone();
      bad[7]++;
      reject(seal(bad), "new version");
      bad = save.clone();
      ByteBuffer.wrap(bad).putInt(player + 4, Integer.MAX_VALUE);
      reject(seal(bad), "invalid length");
      bad = save.clone();
      ByteBuffer.wrap(bad).putInt(player, 0x4D455441);
      reject(seal(bad), "duplicate metadata");
      bad = save.clone();
      ByteBuffer.wrap(bad).putInt(player, 0);
      reject(seal(bad), "missing player");
      byte[] longer = Arrays.copyOf(save, save.length + 9);
      ByteBuffer ext = ByteBuffer.wrap(longer);
      ext.position(save.length - 4);
      ext.putInt(0x584D4F44).putInt(1).put((byte)42);
      check(new SaveSerializer().decode(seal(longer)).credits == Status.getCredits(), "unknown optional block");
      System.out.println("PASS: header, independent CRC32, section bounds, versions, duplicate and unknown blocks");
   }

   // Simulate a second build by moving the keys to other runtime slots.
   private static void swapCatalogSlots() {
      Collections.swap(Arrays.asList(ItemIds.keys), ItemIds.NIRAI_IMPULSE_EX_1, ItemIds.NIRAI_IMPULSE_EX_2);
      Collections.swap(Arrays.asList(ItemIds.keys), ItemIds.NANOTECH, ItemIds.ENERGY_CELLS);
      Collections.swap(Arrays.asList(ShipIds.keys), ShipIds.HERNSTEIN, ShipIds.TENETA);
      Collections.swap(Arrays.asList(StationIds.keys), StationIds.THYNOME, StationIds.DIMA);
      Collections.swap(Arrays.asList(SystemIds.keys), SystemIds.WEYMIRE, SystemIds.PESCAL_INARTU);
      Collections.swap(Arrays.asList(StoryStage.keys), StoryStage.INTRO, StoryStage.COMPLETE);
   }

   private static void checkCatalogKeys() throws Exception {
      Status.startNewGame();
      SaveSerializer codec = new SaveSerializer();
      int laser = ItemIds.NIRAI_IMPULSE_EX_1;
      int other = ItemIds.NIRAI_IMPULSE_EX_2;
      Status.getShip().restoreCargo(new Item[]{Globals.getItems()[laser].makeItem(7)});
      Status.getStation().setShopShips(new Ship[]{Globals.getShips()[ShipIds.HERNSTEIN].cloneBase()});
      Galaxy.visitStation(StationIds.THYNOME);
      Status.systemsVisited[SystemIds.WEYMIRE] = true;
      Status.highestItemPrices[laser] = 900;
      Status.highestItemPriceSystems[laser] = SystemIds.WEYMIRE;
      Status.setCurrentCampaignMission(StoryStage.INTRO);
      Mission job = new Mission(3, "Agent", new byte[5], 2, 650, StationIds.THYNOME, 5);
      job.setCommodity(laser, 7);
      Status.setFreelanceMission(job);
      Mission equip = new Mission(Campaign.EQUIP_ITEM, 0, StationIds.THYNOME);
      equip.setCommodity(laser, 0);
      Status.startStoryMission(equip);
      BluePrint plan = Status.getBluePrints()[ModConfig.PLAN_PARTICLE_SHIELD];
      plan.unlock();
      plan.startProduction(Globals.getItems()[ItemIds.NANOTECH], 9, StationIds.THYNOME);
      byte[] save = codec.encode();
      swapCatalogSlots();
      try {
         GameRecord r = codec.decode(save);
         check(r.egoShip.getCargo()[0].getIndex() == other && r.egoShip.getCargo()[0].getAmount() == 7, "EX-1 moved");
         check(r.currentStation.getShopShips()[0].getIndex() == ShipIds.TENETA, "shop ship moved");
         check(r.visitedStations[StationIds.DIMA] && r.systemsVisited[SystemIds.PESCAL_INARTU], "discovery moved");
         check(r.highestItemPrices[other] == 900 && r.highestItemPriceSystems[other] == SystemIds.PESCAL_INARTU,
               "price history moved");
         check(r.currentCampaignMissionIndex == StoryStage.COMPLETE && r.storyMission.getCommodityIndex() == other &&
               r.freelanceMission.getCommodityIndex() == other &&
               r.freelanceMission.getTargetStation() == StationIds.DIMA, "mission moved");
         BluePrint loaded = r.blueprints[ModConfig.PLAN_PARTICLE_SHIELD];
         check(loaded.getCurrentAmount(ItemIds.ENERGY_CELLS) == 9 && loaded.getCurrentAmount(ItemIds.NANOTECH) == 0 &&
               loaded.productionStationId == StationIds.DIMA, "production station and supplied ingredients moved");
      } finally {
         swapCatalogSlots();
      }
      String original = ItemIds.keys[laser];
      try {
         ItemIds.keys[laser] = "removed-item";
         reject(save, "missing item replaced by its old slot");
         check(Status.getShip().getCargo()[0].getIndex() == laser, "failed load changed cargo");
      } finally {
         ItemIds.keys[laser] = original;
      }
      String system = SystemIds.keys[SystemIds.WEYMIRE];
      try {
         SystemIds.keys[SystemIds.WEYMIRE] = SystemIds.keys[SystemIds.PESCAL_INARTU];
         reject(codec.encode(), "duplicate system");
      } finally {
         SystemIds.keys[SystemIds.WEYMIRE] = system;
      }
      System.out.println("PASS: reordered catalog keys, missing item and duplicate system");
   }

   private static void expectFailure(RecordHandler handler, int slot, String reason) throws Exception {
      expectFailure(() -> check(!handler.saveGame(slot), "save succeeded despite " + reason), reason);
   }

   private static void expectFailure(Runnable action, String reason) {
      PrintStream err = System.err;
      ByteArrayOutputStream log = new ByteArrayOutputStream();
      try {
         System.setErr(new PrintStream(log));
         action.run();
      } finally {
         System.setErr(err);
      }
      check(log.toString().contains(reason), "unexpected error: " + log);
   }

   private static Field field(Object target, String name) throws Exception {
      Field f = target.getClass().getDeclaredField(name);
      f.setAccessible(true);
      return f;
   }

   private static Image screen() {
      Image screen = Image.createImage(GlobalStatus.screenWidth, GlobalStatus.screenHeight);
      GlobalStatus.graphics = screen.getGraphics();
      Font.setGraphics(GlobalStatus.graphics);
      return screen;
   }

   private static int[] pixels(Image image) {
      int w = image.getWidth(), h = image.getHeight();
      int[] pixels = new int[w * h];
      image.getRGB(pixels, 0, w, 0, 0, w, h);
      return pixels;
   }

   private static void checkManualSave(OptionsWindow menu, boolean blocked) throws Exception {
      menu.update();
      Field open = field(menu, "confirmPopupOpen");
      Popup popup = (Popup)field(menu, "confirmPopup").get(menu);
      check(open.getBoolean(menu) && popup.getChoice(), "overwrite prompt");
      if (blocked) expectFailure(menu::update, "FileConnectionImpl.delete");
      else menu.update();
      String[] rows = (String[])field(popup, "rows").get(popup);
      String message = blocked ? "Save failed." : GlobalStatus.gameText.getText(28);
      check(open.getBoolean(menu) && field(menu, "notice").getBoolean(menu) &&
            String.join("", rows).trim().equals(message), "manual save notice: " + message);
      menu.update();
      check(!open.getBoolean(menu), "dismiss notice");
   }

   private static void checkAutosave(ModStation station, boolean blocked) throws Exception {
      // Skip the 3D cutscene setup and rendering, keeping the real station arrival and banner.
      CutScene scene = new CutScene(23);
      field(scene, "loaded").setBoolean(scene, true);
      Field cutScene = field(station, "cutScene");
      cutScene.set(station, scene);
      if (blocked) expectFailure(station::OnInitialize, "FileConnectionImpl.delete");
      else station.OnInitialize();
      cutScene.set(station, null);
      Image actual = screen();
      station.renderScene(0);
      Image expected = screen();
      String message = blocked ? "Autosave failed." : GlobalStatus.gameText.getText(28);
      Font.drawString(message, 5, GlobalStatus.screenHeight - 16 - Font.getFontSpacingY(), 1);
      int[] banner = pixels(actual);
      check(Arrays.stream(banner).anyMatch(p -> p != banner[0]) &&
            Arrays.equals(banner, pixels(expected)), "station notice: " + message);
   }

   private static void checkSaveNotices(Path folder) throws Exception {
      GlobalStatus.screenWidth = 640;
      GlobalStatus.screenHeight = 320;
      GlobalStatus.gameText = new GameText();
      GlobalStatus.gameText.setLanguage(6);
      GlobalStatus.soundManager = new SoundManager();
      GlobalStatus.musicOn = GlobalStatus.sfxOn = false;
      GlobalStatus.paused = true; // Keep the loading thread off the test canvas.
      GlobalStatus.loadingScreen = new LoadingScreen();
      screen();
      Font.addCharMap("/data/interface/font_w.png", 0, 15, 16);
      Font.addCharMap("/data/interface/font_g.png", 1, 15, 16);
      Status.startNewGame();
      Status.setPlayingTime(900000);
      Status.setCredits(70000);
      Status.getShip().addCargo(Globals.getItems()[ItemIds.NANOTECH].makeItem(7));
      RecordHandler handler = new RecordHandler();
      check(handler.saveGame(0) && handler.saveGame(3), "prepare occupied slots");
      OptionsWindow menu = new OptionsWindow();
      menu.reset_(2);
      menu.update(); // Save menu, first occupied slot.
      ModStation station = new ModStation();
      Status.setCredits(81642);
      Status.getShip().getCargo()[0].changeAmount(2);
      for (int slot : new int[]{0, 3}) {
         Path target = folder.resolve(slot == 0 ? "slot_1.sav" : "autosave.sav");
         byte[] before = Files.readAllBytes(target);
         Path staging = Files.createDirectory(folder.resolve(target.getFileName() + ".tmp"));
         Path blocker = Files.createFile(staging.resolve("block"));
         for (boolean blocked : new boolean[]{true, false}) {
            if (slot == 0) checkManualSave(menu, blocked);
            else checkAutosave(station, blocked);
            GameRecord record = handler.loadGame(slot);
            if (blocked) {
               check(Arrays.equals(before, Files.readAllBytes(target)) && record.credits == 70000 &&
                     record.egoShip.getCargo()[0].getAmount() == 7, "failed save changed slot " + slot);
               Files.delete(blocker);
               Files.delete(staging);
            } else {
               check(record.credits == 81642 && record.egoShip.getCargo()[0].getAmount() == 9, "retry slot " + slot);
            }
         }
      }
      System.out.println("PASS: manual and station save notices, prior progress after write failure and successful retry");
   }

   private static void checkOptions(RecordHandler handler, SaveStorage storage) throws Exception {
      Field counts = OptionsWindow.class.getDeclaredField("menuItemCounts");
      counts.setAccessible(true);
      check(((int[])counts.get(null))[3] == 3, "options row count");
      try (DataInputStream in = new DataInputStream(FileRead.class.getResourceAsStream("/data/lang/ru/ru.lang"))) {
         for (int id = 0; id <= 14; id++) {
            String text = in.readUTF();
            if (id == 11) check(text.isEmpty(), "obsolete option label");
            if (id == 14) check(text.equals("Invert Y-axis"), "vertical control label");
         }
      }
      for (int flag = 0; flag <= 1; flag++) {
         byte[] legacy = ByteBuffer.allocate(12).put((byte)1).put((byte)(1 - flag))
               .put((byte)flag).putInt(2).putInt(1).put((byte)0).array();
         storage.write(SaveStorage.SETTINGS, legacy);
         GlobalStatus.invertedControlsOn = flag == 0;
         handler.readOptions();
         check(GlobalStatus.invertedControlsOn == (flag == 1) && GlobalStatus.musicOn &&
               !GlobalStatus.sfxOn && GlobalStatus.musicVolume == 2 && GlobalStatus.sfxVolume == 1, "old settings");
         check(handler.writeOptions(), "rewrite settings");
         byte[] expected = ByteBuffer.allocate(11).put((byte)1).put((byte)flag).putInt(2).putInt(1).put((byte)0).array();
         check(Arrays.equals(expected, storage.read(SaveStorage.SETTINGS)), "compact settings");
         GlobalStatus.invertedControlsOn = flag == 0;
         handler.readOptions();
         check(GlobalStatus.invertedControlsOn == (flag == 1), "reload inversion");
      }
      System.out.println("PASS: options labels, both legacy inversion values and 11-byte settings");
   }

   private static void checkInterruptedConversion(Path folder, RecordHandler handler) throws Exception {
      for (String name : new String[]{"slot_1.sav", "autosave.sav"}) {
         int slot = name.equals("autosave.sav") ? 3 : 0;
         Path main = folder.resolve(name), backup = folder.resolve(name + ".bak"), temp = folder.resolve(name + ".tmp");
         byte[] valid = Files.readAllBytes(main);
         Files.move(main, backup);
         Files.write(main, Arrays.copyOf(valid, 8)); // Only a valid v3 header survived.
         check(!handler.saveGame(slot) && Arrays.equals(valid, Files.readAllBytes(backup)), "lost recovery backup");
         Files.delete(main);
         Files.move(backup, temp);
         check(handler.readSummaries()[slot] == SaveSummary.UNREADABLE, "orphan staging file hidden");
         check(!handler.saveGame(slot) && Arrays.equals(valid, Files.readAllBytes(temp)), "lost only recovery file");
         Files.move(temp, main);
         check(handler.saveGame(slot), "unable to save after manual recovery");
      }
      System.out.println("PASS: preserved backup under damaged v3 and orphan staging file in manual and auto slots");
   }

   private static void checkTaygeteSeller() throws Exception {
      Status.startNewGame();
      Agent seller = Status.getSpecialAgents()[1];
      check(seller.getStationId() == StationIds.TAYGETE && seller.getSystemId() == SystemIds.PAN,
            "new game seller location");
      field(seller, "systemId").setInt(seller, SystemIds.BEHEN);
      seller.setOfferAccepted(true);
      seller.setEvent(2);
      Status.getBluePrints()[ModConfig.PLAN_HNOOKK].unlock();
      Status.setCredits(12345);
      Station station = Galaxy.getStation(StationIds.TAYGETE);
      station.setBarAgents(new Agent[]{seller});
      Status.setCurrentStation_andInitSystem_(station);
      Status.setLastVisitedStations(new Station[]{station, null, null});

      SaveSerializer codec = new SaveSerializer();
      byte[] old = codec.encode();
      byte[] rms = new LegacyWriter().recordStoreToByteArray();
      for (GameRecord game : new GameRecord[]{codec.decode(old), new LegacySaveReader().readRecordFromByteArray(rms)}) {
         for (Agent restored : new Agent[]{game.specialAgents[1], game.currentStation.getBarAgents()[0],
                                          game.lastVisitedStations[0].getBarAgents()[0]}) {
            check(restored.getStationId() == StationIds.TAYGETE && restored.getSystemId() == SystemIds.PAN &&
                  restored.getSellBlueprintIndex() == ItemIds.HNOOKK && restored.getSellItemPrice() == 10000 &&
                  restored.getEvent() == 2 && restored.hasAcceptedOffer(), "Taygete seller or cached offer");
         }
         check(game.credits == 12345 && game.blueprints[ModConfig.PLAN_HNOOKK].unlocked, "lost seller purchase");
      }
      check(seller.getSystemId() == SystemIds.BEHEN, "decoding changed the live seller");
      System.out.println("PASS: Taygete seller, purchases and cached offers migrate to Pan in v3 and RMS");
   }

   private static void checkMedalMigration() throws Exception {
      Status.startNewGame();
      Status.setCredits(15713);
      Arrays.fill(Status.minedCoreTypes, true);
      Arrays.fill(Status.systemsVisited, true);
      for (BluePrint plan : Status.getBluePrints()) plan.unlock();
      Status.getBluePrints()[0].timesProduced = 4;
      LegacyWriter writer = new LegacyWriter();
      byte[] converted = ImportSaves.convert(writer.recordStoreToByteArray());
      SaveSerializer codec = new SaveSerializer();
      GameRecord r = codec.decode(converted);
      check(SaveSerializer.fileVersion(converted) == 3 && r.credits == 15713 && r.blueprints[0].timesProduced == 4,
            "RMS progress lost");
      check(r.achievements[MedalIds.VETERAN] && r.achievements[MedalIds.GEOLOGIST] &&
            !r.achievements[MedalIds.EXPLORER] && !r.achievements[MedalIds.ENGINEER] &&
            !r.achievements[MedalIds.VOID_TERROR], "RMS grades overrode progress");
      check(Arrays.equals(converted, codec.encode()), "converted medal set unstable");

      List<String> keys = Arrays.asList(MedalIds.keys);
      Collections.swap(keys, MedalIds.GEOLOGIST, MedalIds.ENGINEER);
      try {
         boolean[] moved = codec.decode(converted).achievements;
         check(moved[MedalIds.ENGINEER] && !moved[MedalIds.GEOLOGIST], "medal key did not move");
      } finally {
         Collections.swap(keys, MedalIds.GEOLOGIST, MedalIds.ENGINEER);
      }
      String coreKey = MedalIds.keys[MedalIds.GEOLOGIST];
      try {
         MedalIds.keys[MedalIds.GEOLOGIST] = "removed-medal";
         reject(converted, "missing medal key");
         MedalIds.keys[MedalIds.GEOLOGIST] = MedalIds.keys[MedalIds.VETERAN];
         reject(codec.encode(), "duplicate medal key");
      } finally {
         MedalIds.keys[MedalIds.GEOLOGIST] = coreKey;
      }
      Arrays.fill(Galaxy.getVisitedStations(), true);
      for (BluePrint plan : Status.getBluePrints()) plan.timesProduced = 1;
      Status.setCurrentCampaignMission(StoryStage.COMPLETE);
      byte[] stock = writer.recordStoreToByteArray();
      check(!codec.decode(ImportSaves.convert(stock)).achievements[MedalIds.ENGINEER], "Stock has only 13 plans");
      GameRecord complete = codec.decode(ImportSaves.convert(LegacyWriter.particle(stock, 11)));
      for (int i = 0; i < MedalIds.keys.length; i++) {
         check(complete.achievements[i], "RMS progress did not unlock " + MedalIds.keys[i]);
      }
      System.out.println("PASS: medals from RMS progress, keyed v3 medals, reordered, missing and duplicate keys");
   }

   private static void checkConverter(Path dir, byte[] rms, byte[] current, RecordHandler handler, SaveStorage storage)
         throws Exception {
      Path source = dir.resolve("legacy.rms"), target = dir.resolve("converted.sav");
      String[] args = {"--file", source.toString(), target.toString()};
      Files.write(source, rms);
      ImportSaves.main(args);
      check(Arrays.equals(rms, Files.readAllBytes(source)), "converter modified input");
      byte[] converted = Files.readAllBytes(target);
      GameRecord imported = new SaveSerializer().decode(converted);
      check(SaveSerializer.fileVersion(converted) == 3 && imported.credits == 137421 &&
            imported.achievements[MedalIds.VETERAN] && !imported.achievements[MedalIds.ENGINEER] &&
            !imported.achievements[MedalIds.EXPLORER], "single RMS import with stale gold grades");
      byte[] particle = LegacyWriter.particle(rms, 11);
      for (int left : new int[]{15, 11, 4, 0}) {
         byte[] data = ImportSaves.convert(LegacyWriter.particle(rms, left));
         BluePrint plan = new SaveSerializer().decode(data).blueprints[ModConfig.PLAN_PARTICLE_SHIELD];
         check(plan.unlocked && plan.timesProduced == 3 && plan.investedCredits == 10000 &&
               plan.productionStationId == 55 && plan.getRemainingAmount(ItemIds.PURE_WUETERION) == Math.max(0, left - 5),
               "Particle release progress lost");
      }

      for (String suffix : new String[]{"", ".tmp", ".bak"}) {
         Path occupied = target.resolveSibling("converted.sav" + suffix);
         if (!suffix.isEmpty()) Files.move(target, occupied);
         try {
            ImportSaves.main(args);
            throw new AssertionError("Replaced " + occupied);
         } catch (FileAlreadyExistsException expected) {}
         check(Arrays.equals(converted, Files.readAllBytes(occupied)), "changed occupied output");
         if (!suffix.isEmpty()) Files.move(occupied, target);
      }

      byte[] previous = current.clone();
      ByteBuffer.wrap(previous).putInt(4, SaveSerializer.VERSION - 1);
      seal(previous);
      reject(previous, "incompatible version");
      reject(rms, "raw RMS");
      for (int slot : new int[]{0, 3}) {
         storage.write(slot, previous);
         check(handler.readSummaries()[slot] == SaveSummary.INCOMPATIBLE, "version not flagged");
         check(!handler.saveGame(slot) && Arrays.equals(previous, storage.read(slot)), "replaced older format");
         if (slot == 0) {
            for (int action : new int[]{1, 2}) { // Load and save menus.
               OptionsWindow menu = new OptionsWindow();
               menu.reset_(action);
               menu.update();
               menu.update();
               Object popup = field(menu, "confirmPopup").get(menu);
               String[] rows = (String[])field(popup, "rows").get(popup);
               check(field(menu, "notice").getBoolean(menu) &&
                     String.join("", rows).trim().equals("Unsupported save format."), "missing incompatibility notice");
               menu.update();
               check(!field(menu, "confirmPopupOpen").getBoolean(menu), "cannot dismiss incompatibility notice");
            }
         }
         storage.write(slot, rms);
         check(!handler.saveGame(slot) && Arrays.equals(rms, storage.read(slot)), "replaced RMS");
         storage.write(slot, current);
      }
      byte[] bad = current.clone();
      bad[bad.length - 1] ^= 1;
      for (byte[] bytes : new byte[][]{current, previous, bad, Arrays.copyOf(rms, 16), new byte[]{1, 2},
            Arrays.copyOf(rms, rms.length - 1), Arrays.copyOf(particle, particle.length - 1),
            Arrays.copyOf(particle, particle.length + 12), LegacyWriter.particle(rms, 16)}) {
         try {
            ImportSaves.convert(bytes);
            throw new AssertionError("Converted invalid data");
         } catch (IOException expected) {}
      }
      System.out.println("PASS: file conversion, existing targets, invalid records, menu notices and protected manual/auto slots");
   }

   public static void main(String[] args) throws Exception {
      Path dir = Paths.get("").toRealPath();
      init(dir);
      System.clearProperty("fileconn.dir.private");
      check(new RecordHandler().readSummaries()[0] == SaveSummary.UNREADABLE, "missing private directory");
      System.setProperty("fileconn.dir.private", "file://root/private_Main_GOF2MIDlet/");
      SaveStorage backend = new FileStorage();
      RecordHandler handler = new RecordHandler();
      Status.setPlayingTime(900000);
      Status.setCredits(137421);
      Status.setCurrentCampaignMission(22);
      Status.getShip().addCargo(Globals.getItems()[154].makeItem(7));
      Status.getStanding().getStanding()[0] = 18;
      Status.minedOreTypes[2] = true;
      Status.getStation().setShopItems(new Item[]{Globals.getItems()[70].makeItem(2)});
      Status.getStation().setShopShips(new Ship[]{Globals.getShips()[10].cloneBase()});
      Status.getStation().setBarAgents(new Agent[]{Status.specialAgents[0]});
      Status.setLastVisitedStations(new Station[]{Status.getStation(), null, null});
      Status.setFreelanceMission(new Mission(3, "Agent", new byte[5], 2, 650, 41, 5));
      Status.getFreelanceMission().setAgent(Status.specialAgents[0]);
      Status.specialAgents[0].setMission(Status.getFreelanceMission());
      Status.wingmenNames = new String[]{"Wingman"};
      Status.wingmanFace = new byte[5];
      Status.waitingGoods = new ProducedGood[]{new ProducedGood(ItemIds.RHODA_BLACKHOLE, "Kappa", 55, 1)};

      // Only a legacy Khador objective changes. A different 50-crystal delivery is valid.
      int beforeStage = Status.getCurrentCampaignMission();
      Mission beforeMission = Status.getCampaignMission();
      Mission delivery = new Mission(8, 0, StationIds.THYNOME);
      delivery.setCommodity(ItemIds.VOID_CRYSTALS, 50);
      Status.startStoryMission(delivery);
      LegacyWriter fixture = new LegacyWriter();
      Mission otherDelivery = fixture.readRecordFromByteArray(fixture.recordStoreToByteArray()).storyMission;
      check(otherDelivery.getCommodityIndex() == ItemIds.VOID_CRYSTALS && otherDelivery.getCommodityAmount_() == 50,
            "unrelated delivery converted");
      Status.setCurrentCampaignMission(StoryStage.COLLECT_VOID_ESSENCE);
      Mission migrated = fixture.readRecordFromByteArray(fixture.recordStoreToByteArray()).storyMission;
      check(migrated.getCommodityIndex() == ItemIds.VOID_ESSENCE && migrated.getCommodityAmount_() == 5,
            "legacy Khador objective");
      Status.setCurrentCampaignMission(beforeStage);
      Status.startStoryMission(beforeMission);
      System.out.println("PASS: scoped legacy Khador migration");

      byte[] legacy = fixture.recordStoreToByteArray();
      putRms("GOF2_Options", ByteBuffer.allocate(12).put(2, (byte)1).putInt(3, 35).array());
      putRms("GOF2_0", legacy);
      putRms("GOF2_Preview_1", new byte[]{1,2});
      putRms("G2_Save_2", new SaveSerializer().encode());
      check(handler.readSummaries()[0] == null && handler.loadGame(0) == null, "automatic RMS fallback");
      GlobalStatus.musicVolume = 20;
      handler.readOptions();
      check(GlobalStatus.musicVolume == 20, "settings read from RMS");
      check(!GlobalStatus.invertedControlsOn, "inversion must default to off");
      String[] migration = {dir.toString(), dir.resolve("rms").toString()};
      ImportSaves.main(migration);
      handler.readOptions();
      check(GlobalStatus.musicVolume == 35 && GlobalStatus.invertedControlsOn &&
            backend.read(SaveStorage.SETTINGS).length == 11, "import settings");
      checkOptions(handler, backend);
      check(handler.loadGame(2) == null, "imported a non-release store");
      Status.highestItemPrices[ItemIds.PARTICLE_SHIELD] = 301200;
      Status.getBluePrints()[ModConfig.PLAN_PARTICLE_SHIELD].unlocked = true;
      Status.setCredits(5);
      Status.maxFreeCargo = 0;
      Status.standing.getStanding()[0] = 1;
      SaveSummary[] menu = handler.readSummaries();
      check(menu[0] != null && menu[0].playTime == 900000 && menu[0].stationName.equals(Status.getStation().getName()), "missing preview");
      check(menu[1] == null && menu[2] == null && menu[3] == null, "orphan preview or unexpected slot");
      GameRecord old = handler.loadGame(0);
      check(old.credits == 137421 && old.standing.getStanding()[0] == 18, "legacy progress");
      check(Status.getCredits() == 5 && Status.maxFreeCargo == 0 && Status.standing.getStanding()[0] == 1, "read mutated state");
      System.out.println("PASS: missing/orphan previews, legacy slot import, no changes to live state");

      for (int slot = 0; slot < 4; slot++) {
         for (int pass = 0; pass < 3; pass++) {
            Status.setCredits(70000 + slot + pass * 100);
            check(handler.saveGame(slot), "save " + slot);
            GameRecord r = new RecordHandler().loadGame(slot);
            check(r != null && r.credits == Status.getCredits() && r.playTime == 900000, "slot " + slot);
            check(r.currentStation.getShopItems()[0].getAmount() == 2 && r.currentStation.getShopShips()[0].getIndex() == 10 &&
                  r.lastVisitedStations[0].getBarAgents().length == 1, "station");
            check(r.egoShip.getCargo()[0].getAmount() == 7 && r.specialAgents.length == 16 &&
                  r.freelanceMission.getTargetStation() == 41 && r.currentCampaignMissionIndex == 22, "cargo and missions");
            check(r.freelanceMission.getAgent() != null && r.specialAgents[0].getMission() != null &&
                  r.currentStation.getBarAgents()[0].getMission() != null, "shared agent and mission");
            check(r.minedOreTypes[2] && r.highestItemPrices[ItemIds.PARTICLE_SHIELD] == 301200 &&
                  r.blueprints[ModConfig.PLAN_PARTICLE_SHIELD].unlocked &&
                  r.waitingGoods[0].stationId == 55 && r.wingmenNames[0].equals("Wingman"), "progress");
         }
      }
      ImportSaves.main(migration);
      check(handler.loadGame(0).credits == 70200, "import replaced newer save");
      byte[] first = backend.read(0);
      byte[] second = backend.read(1);
      int metaEnd = 20 + ByteBuffer.wrap(first).getInt(16);
      check(Arrays.equals(Arrays.copyOfRange(first, 12, metaEnd), Arrays.copyOfRange(second, 12, metaEnd)),
            "changing credits changed metadata");
      Status.setCredits(1);
      check(handler.readSummaries()[0].playTime == 900000 && Status.getCredits() == 1, "menu applied a save");
      handler.loadGame(3).restore();
      check(Status.getCredits() == 70203 && Status.getFreelanceMission().getTargetStation() == 41 &&
            Status.getShip().getCargo()[0].getAmount() == 7, "restore live game");
      check(Arrays.equals(backend.read(3), new SaveSerializer().encode()), "unstable restored state");
      GlobalStatus.musicVolume = 65;
      check(handler.writeOptions(), "write settings");
      GlobalStatus.musicVolume = 10;
      handler.readOptions();
      check(GlobalStatus.musicVolume == 65, "read settings");
      checkFormat(backend.read(3));
      System.out.println("PASS: all four slots, overwrites, one-time import, settings, inventory and missions");

      for (int slot : new int[]{0,3}) {
         byte[] before = backend.read(slot);
         Agent[] agents = Status.specialAgents;
         Status.specialAgents = null;
         try {
            expectFailure(handler, slot, "Invalid save data");
         } finally {
            Status.specialAgents = agents;
         }
         check(Arrays.equals(before, backend.read(slot)), "failed serialization damaged slot");
         RecordHandler faulty = new RecordHandler(new SaveStorage() {
            byte[] read(int id) throws IOException { return backend.read(id); }
            void write(int id, byte[] data) throws IOException { throw new IOException("injected write failure"); }
         });
         expectFailure(faulty, slot, "injected write failure");
         check(Arrays.equals(before, backend.read(slot)), "failure not propagated");
      }
      Path base = dir.resolve("file/root/private_Main_GOF2MIDlet");
      Path folder = base.resolve("saves");
      check(Files.isRegularFile(base.resolve("settings.dat")) && folder.toFile().list().length == 4, "file layout");
      Path slot = folder.resolve("slot_1.sav"), backup = folder.resolve("slot_1.sav.bak");
      byte[] before = Files.readAllBytes(slot);
      Files.move(slot, backup);
      Files.write(folder.resolve("slot_1.sav.tmp"), new byte[]{1, 2, 3});
      check(Arrays.equals(backend.read(0), before), "interrupted rename");
      check(handler.saveGame(0) && !Files.exists(backup) && folder.toFile().list().length == 4, "recovery");
      Files.write(slot, new byte[]{1, 2, 3});
      check(handler.readSummaries()[0] == SaveSummary.UNREADABLE, "corruption masked by legacy fallback");
      Files.delete(slot);
      check(handler.loadGame(0) == null && handler.readSummaries()[0] == null, "deleted slot came back");
      System.out.println("PASS: file recovery and no fallback to RMS");
      checkCatalogKeys();
      checkSaveNotices(folder);
      checkConverter(dir, legacy, backend.read(0), handler, backend);
      checkInterruptedConversion(folder, handler);
      checkMedalMigration();
      checkTaygeteSeller();
   }
}
