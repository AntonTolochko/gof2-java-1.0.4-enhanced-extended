package GoF2;

import AE.GlobalStatus;
import java.io.*;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Base64;
import java.util.Random;

// Desktop only. Read nnx64 2.22.1 files directly so opening a store cannot rewrite its index.
public final class ImportSaves {
   private static String encoded(String name) {
      return Base64.getEncoder().encodeToString(name.getBytes(StandardCharsets.UTF_8));
   }

   private static byte[] read(Path suite, String name) throws IOException {
      Path store = suite.resolve(encoded(name));
      if (Files.notExists(store)) return null;
      int latest = 0;
      Path index = store.resolve("idx");
      if (Files.notExists(index)) {
         // Some exported V3 slots contain only the original 1.rms.
         latest = 1;
      } else {
         try (DataInputStream in = new DataInputStream(Files.newInputStream(index))) {
            in.readInt(); // next record ID
            int count = in.readInt();
            if (count < 0 || count > 65536) throw new IOException("Invalid index " + index);
            for (int i = 0; i < count; i++) latest = Math.max(latest, in.readInt());
            if (count == 0) return null;
         }
      }
      Path record = store.resolve(latest + ".rms");
      SaveStorage.checkSize(Files.size(record));
      return Files.readAllBytes(record);
   }

   private static boolean copy(Path suite, Path root, int slot) throws IOException {
      boolean settings = slot == SaveStorage.SETTINGS;
      String name = settings ? "settings.dat" : slot == 3 ? "autosave.sav" : "slot_" + (slot + 1) + ".sav";
      Path target = (settings ? root : root.resolve("saves")).resolve(name);
      for (String suffix : new String[]{"", ".bak", ".tmp"}) {
         if (!Files.notExists(target.resolveSibling(name + suffix))) {
            System.out.println("Keeping existing " + target);
            return false;
         }
      }
      byte[] data = read(suite, settings ? "G2_Settings" : "G2_Save_" + slot);
      boolean legacy = data == null;
      if (legacy) data = read(suite, settings ? "GOF2_Options" : "GOF2_" + slot);
      if (data == null) return false;
      if (settings) {
         data = RecordHandler.normalizeOptions(data);
      } else {
         SaveSerializer serializer = new SaveSerializer();
         GameRecord record = legacy ? new LegacySaveReader().readRecordFromByteArray(data) : serializer.decode(data);
         if (legacy || !serializer.keyed) {
            record.restore();
            data = serializer.encode();
            serializer.decode(data);
         }
      }
      Files.createDirectories(target.getParent());
      Path temp = Files.createTempFile(target.getParent(), "import-", ".tmp");
      try {
         Files.write(temp, data);
         SaveStorage.verify(Files.readAllBytes(temp), data);
         Files.move(temp, target); // No replacement, including a concurrent save.
      } finally {
         Files.deleteIfExists(temp);
      }
      System.out.println("Imported " + target);
      return true;
   }

   public static void main(String[] args) throws Exception {
      Path profile = Paths.get(args[0]);
      Path rms = Paths.get(args[1]);
      Path standard = rms.resolve(encoded("www.fishlabs.net_Galaxy on Fire 2"));
      Path suite = Files.isDirectory(standard) ? standard : rms;
      Path root = profile.resolve("file/root/private_Main_GOF2MIDlet");
      Field resource = FileRead.class.getDeclaredField("varClass");
      resource.setAccessible(true);
      resource.set(null, FileRead.class);
      GlobalStatus.random = new Random(1);
      Globals.OnInitialize();
      Status.startNewGame();
      int imported = 0, failed = 0;
      for (int slot = 0; slot <= SaveStorage.SETTINGS; slot++) {
         try {
            if (copy(suite, root, slot)) imported++;
         } catch (Exception e) {
            System.err.println("Cannot import " + (slot == 4 ? "settings" : "slot " + (slot + 1)) + " (" + e + ")");
            failed++;
         }
      }
      System.out.println("Imported " + imported + " from " + suite);
      if (failed > 0) throw new IOException("Failed imports: " + failed);
   }
}
