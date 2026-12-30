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
      return readFile(store.resolve(latest + ".rms"));
   }

   private static byte[] readFile(Path record) throws IOException {
      SaveStorage.checkSize(Files.size(record));
      return Files.readAllBytes(record);
   }

   // Detect the format from the record, including G2SV files in old RMS stores.
   static byte[] convert(byte[] data) throws IOException {
      SaveStorage.checkSize(data.length);
      DataInputStream header = new DataInputStream(new ByteArrayInputStream(data));
      GameRecord record;
      if (header.readInt() == SaveSerializer.MAGIC) { // G2SV
         int version = header.readInt();
         if (version == SaveSerializer.VERSION) {
            new SaveSerializer().decode(data);
            return data; // Preserve optional sections byte for byte.
         }
         if (version == 2) record = new LegacySaveV2().decode(data);
         else if (version == 1) record = new LegacySaveReader().decode(data);
         else throw new IOException("Unknown G2SV version " + version);
      } else {
         // V3 starts with boolean station flags. Reject damaged headers before parsing RMS.
         for (int i = 0; i < 4; i++) {
            if (data[i] != 0 && data[i] != 1) throw new IOException("Unrecognized save header");
         }
         record = new LegacySaveReader().readRecordFromByteArray(data);
      }
      record.restore();
      SaveSerializer serializer = new SaveSerializer();
      byte[] converted = serializer.encode();
      serializer.decode(converted);
      return converted;
   }

   private static boolean occupied(Path target) {
      for (String suffix : new String[]{"", ".bak", ".tmp"}) {
         Path path = target.resolveSibling(target.getFileName() + suffix);
         if (!Files.notExists(path, LinkOption.NOFOLLOW_LINKS)) return true;
      }
      return false;
   }

   private static boolean copy(Path suite, Path root, int slot) throws IOException {
      boolean settings = slot == SaveStorage.SETTINGS;
      String name = settings ? "settings.dat" : slot == 3 ? "autosave.sav" : "slot_" + (slot + 1) + ".sav";
      Path target = (settings ? root : root.resolve("saves")).resolve(name);
      if (occupied(target)) {
         System.out.println("Keeping existing " + target);
         return false;
      }
      byte[] data = read(suite, settings ? "G2_Settings" : "G2_Save_" + slot);
      if (data == null) data = read(suite, settings ? "GOF2_Options" : "GOF2_" + slot);
      if (data == null) return false;
      write(target, settings ? RecordHandler.normalizeOptions(data) : convert(data));
      return true;
   }

   private static void write(Path target, byte[] data) throws IOException {
      Files.createDirectories(target.getParent());
      Path temp = Files.createTempFile(target.getParent(), "import-", ".tmp");
      try {
         Files.write(temp, data);
         SaveStorage.verify(Files.readAllBytes(temp), data);
         if (occupied(target)) throw new FileAlreadyExistsException(target.toString());
         Files.move(temp, target); // No replacement, including a concurrent save.
      } finally {
         Files.deleteIfExists(temp);
      }
      System.out.println("Imported " + target);
   }

   public static void main(String[] args) throws Exception {
      boolean single = args.length > 0 && "--file".equals(args[0]);
      if (args.length != (single ? 3 : 2)) throw new IllegalArgumentException("Expected PROFILE RMS or --file INPUT OUTPUT");
      Field resource = FileRead.class.getDeclaredField("varClass");
      resource.setAccessible(true);
      resource.set(null, FileRead.class);
      GlobalStatus.random = new Random(1);
      Globals.OnInitialize();
      Status.startNewGame();
      if (single) {
         Path target = Paths.get(args[2]).toAbsolutePath();
         if (!target.toString().toLowerCase(java.util.Locale.ROOT).endsWith(".sav"))
            throw new IOException("Output must be a new .sav file");
         if (occupied(target)) throw new FileAlreadyExistsException(target + " or its backup or temporary file");
         write(target, convert(readFile(Paths.get(args[1]))));
         return;
      }
      Path profile = Paths.get(args[0]);
      Path rms = Paths.get(args[1]);
      Path standard = rms.resolve(encoded("www.fishlabs.net_Galaxy on Fire 2"));
      Path suite = Files.isDirectory(standard) ? standard : rms;
      Path root = profile.resolve("file/root/private_Main_GOF2MIDlet");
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
