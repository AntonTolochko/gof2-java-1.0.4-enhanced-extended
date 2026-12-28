package GoF2;

import AE.GlobalStatus;
import emulator.Emulator;
import emulator.ui.IEmulatorFrontend;
import emulator.ui.ILogStream;
import emulator.ui.IProperty;
import java.io.*;
import java.lang.reflect.*;
import java.nio.ByteBuffer;
import java.nio.file.*;
import java.util.*;
import java.util.zip.CRC32;
import javax.microedition.rms.RecordStore;

// Desktop-only test. Run in an isolated VM with CheckSaves.ps1.
// Use the emulator's real RecordStore, Connector and FileConnection.
public final class CheckSaves {
   private static void check(boolean ok, String reason) {
      if (!ok) throw new AssertionError(reason);
   }

   private static void init(Path dir, boolean files) throws Exception {
      check(dir.getFileName().toString().startsWith("gof2-test-") &&
            Files.isSameFile(dir, Paths.get(Emulator.getUserPath())), "Refusing a shared emulator profile");
      Path rms = Files.createDirectory(dir.resolve("rms"));
      check(!Files.exists(dir.resolve("file")), "Use a fresh scratch directory");
      String folder = rms.toString() + File.separator;
      Properties props = new Properties();
      props.setProperty("MIDlet-Vendor", "test");
      props.setProperty("MIDlet-Name", "SaveChecks");
      ILogStream log = proxy(ILogStream.class, (p, method, args) -> null);
      IProperty property = proxy(IProperty.class, (p, method, args) -> folder);
      IEmulatorFrontend frontend = proxy(IEmulatorFrontend.class, (p, method, args) -> {
         switch (method.getName()) {
            case "getLogStream": return log;
            case "getProperty": return property;
            case "getAppProperty": return props.getProperty((String)args[0]);
            case "getAppProperties": return props;
            default: throw new AssertionError(method);
         }
      });
      for (Field f : Emulator.class.getDeclaredFields()) {
         if (f.getType() == IEmulatorFrontend.class) {
            f.setAccessible(true);
            f.set(null, frontend);
         }
      }
      if (files) System.setProperty("fileconn.dir.private", "file://root/private_Main_GOF2MIDlet/");
      else System.clearProperty("fileconn.dir.private");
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
      check(buf.getInt(12) == 0x4D455441 && buf.getInt(16) == 12, "metadata size");
      check(buf.getLong(20) == Status.getPlayingTime() && buf.getInt(28) == Status.getStation().getId(), "metadata");
      check(buf.getInt(32) == 0x504C5952 && buf.getInt(40) == Status.getCredits(), "credits in PLYR");
      reject(Arrays.copyOf(save, save.length - 1), "truncated save");
      byte[] bad = save.clone();
      bad[40] ^= 1;
      reject(bad, "bad checksum");
      bad = save.clone();
      bad[7]++;
      reject(seal(bad), "new version");
      bad = save.clone();
      ByteBuffer.wrap(bad).putInt(36, Integer.MAX_VALUE);
      reject(seal(bad), "invalid length");
      bad = save.clone();
      ByteBuffer.wrap(bad).putInt(32, 0x4D455441);
      reject(seal(bad), "duplicate metadata");
      bad = save.clone();
      ByteBuffer.wrap(bad).putInt(32, 0);
      reject(seal(bad), "missing player");
      byte[] longer = Arrays.copyOf(save, save.length + 9);
      ByteBuffer ext = ByteBuffer.wrap(longer);
      ext.position(save.length - 4);
      ext.putInt(0x584D4F44).putInt(1).put((byte)42);
      check(new SaveSerializer().decode(seal(longer)).credits == Status.getCredits(), "unknown optional block");
      System.out.println("PASS: header, independent CRC32, section bounds, versions, duplicate and unknown blocks");
   }

   private static void expectFailure(RecordHandler handler, int slot, String reason) throws Exception {
      PrintStream err = System.err;
      ByteArrayOutputStream log = new ByteArrayOutputStream();
      try {
         System.setErr(new PrintStream(log));
         check(!handler.saveGame(slot), "save succeeded despite " + reason);
      } finally {
         System.setErr(err);
      }
      check(log.toString().contains(reason), "unexpected error: " + log);
   }

   public static void main(String[] args) throws Exception {
      boolean files = args[0].equals("files");
      Path dir = Paths.get("").toRealPath();
      init(dir, files);
      // A forced RMS build must also ignore an available file provider.
      if (args[0].equals("forced")) {
         check(!ModConfig.FILE_SAVES, "expected RMS-only build");
         System.setProperty("fileconn.dir.private", "file://root/private_Main_GOF2MIDlet/");
      }
      SaveStorage backend = SaveStorage.open();
      check((backend instanceof RmsStorage) != files, "storage selection");
      RecordHandler handler = new RecordHandler();
      Status.setPlayingTime(900000);
      Status.setCredits(137421);
      Status.setCurrentCampaignMission(22);
      Status.getShip().addCargo(Globals.getItems()[154].makeItem(7));
      Status.getStanding().getStanding()[0] = 18;
      Status.getBluePrints()[13].unlocked = true;
      Status.highestItemPrices[176] = 301200;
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
      Status.waitingGoods = new ProducedGood[]{new ProducedGood(176, "Kappa", 55, 1)};

      Method writer = LegacyWriter.class.getDeclaredMethod("recordStoreToByteArray");
      writer.setAccessible(true);
      byte[] legacy = (byte[])writer.invoke(new LegacyWriter());
      putRms("GOF2_Options", ByteBuffer.allocate(12).putInt(3, 35).array());
      handler.readOptions();
      check(GlobalStatus.musicVolume == 35, "legacy settings");
      putRms("GOF2_0", legacy);
      putRms("GOF2_Preview_1", new byte[]{1,2});
      putRms("GOF2_2", Arrays.copyOf(legacy, 120));
      Status.setCredits(5);
      Status.maxFreeCargo = 0;
      Status.standing.getStanding()[0] = 1;
      SaveSummary[] menu = handler.readSummaries();
      check(menu[0] != null && menu[0].playTime == 900000 && menu[0].stationName.equals(Status.getStation().getName()), "missing preview");
      check(menu[1] == null && menu[2] == SaveSummary.UNREADABLE && menu[3] == null, "orphan preview or damaged RMS");
      GameRecord old = handler.loadGame(0);
      check(old.credits == 137421 && old.standing.getStanding()[0] == 18, "legacy progress");
      check(Status.getCredits() == 5 && Status.maxFreeCargo == 0 && Status.standing.getStanding()[0] == 1, "read mutated state");
      System.out.println("PASS: missing/orphan previews, damaged legacy slot, no changes to live state");

      if (files) {
         // A user enabling file storage can still load progress from an RMS-only build.
         new RmsStorage().write(0, new SaveSerializer().encode());
         check(handler.loadGame(0).credits == 5, "new RMS should take priority over legacy");
         new RmsStorage().write(SaveStorage.SETTINGS, ByteBuffer.allocate(12).putInt(3, 50).array());
         handler.readOptions();
         check(GlobalStatus.musicVolume == 50, "new RMS settings should take priority over legacy");
      }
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
            check(r.minedOreTypes[2] && r.highestItemPrices[176] == 301200 && r.blueprints[13].unlocked &&
                  r.waitingGoods[0].stationId == 55 && r.wingmenNames[0].equals("Wingman"), "progress");
         }
      }
      check(Arrays.equals(legacy, RmsStorage.legacy(0)), "legacy slot changed");
      byte[] first = backend.read(0);
      byte[] second = backend.read(1);
      check(Arrays.equals(Arrays.copyOfRange(first, 20, 32), Arrays.copyOfRange(second, 20, 32)),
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
      check(RmsStorage.legacy(SaveStorage.SETTINGS)[6] == 35, "legacy settings changed");
      checkFormat(backend.read(3));
      System.out.println("PASS: " + args[0] + " all four slots, overwrites, legacy retention, settings, inventory and missions");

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
      if (files) {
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
      } else {
         byte[] before = backend.read(0);
         // Force a real FileOutputStream failure in KEmulator's addRecord.
         Path blocked;
         try (java.util.stream.Stream<Path> paths = Files.walk(dir.resolve("rms"))) {
            Path record = paths.filter(p -> p.endsWith("3.rms")).filter(p -> {
               try { return Arrays.equals(before, Files.readAllBytes(p)); }
               catch (IOException e) { throw new UncheckedIOException(e); }
            }).findFirst().get();
            blocked = Files.createDirectory(record.resolveSibling("4.rms"));
         }
         expectFailure(handler, 0, "RecordStoreException");
         Files.deleteIfExists(blocked);
         check(Arrays.equals(before, backend.read(0)), "failed addRecord hid previous RMS record");
         check(handler.saveGame(0) && handler.saveGame(0), "retry after failed RMS write");
         check(!Files.exists(dir.resolve("file")), "RMS build touched files");
         byte[] broken = backend.read(0);
         broken[40] ^= 1;
         backend.write(0, broken);
         check(handler.readSummaries()[0] == SaveSummary.UNREADABLE, "bad CRC masked by old RMS slot");
      }
      System.out.println("PASS: failure handling and recovery (" + args[0] + ")");
   }
}
