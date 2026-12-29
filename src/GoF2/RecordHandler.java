package GoF2;

import AE.GlobalStatus;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

// The menu, manual saves and autosave share a single storage policy.
public final class RecordHandler {
   private static final SaveStorage DEFAULT = new FileStorage();
   private final SaveStorage storage;

   public RecordHandler() {
      this(DEFAULT);
   }

   RecordHandler(SaveStorage storage) {
      this.storage = storage;
   }

   public SaveSummary[] readSummaries() {
      SaveSummary[] slots = new SaveSummary[4];
      for (int i = 0; i < slots.length; i++) slots[i] = summary(i);
      return slots;
   }

   private SaveSummary summary(int slot) {
      try {
         byte[] data = storage.read(slot);
         if (data == null) return null;
         int version = SaveSerializer.fileVersion(data);
         if (version == 0) return SaveSummary.UNREADABLE;
         return version == SaveSerializer.VERSION ? SaveSerializer.summary(data) : SaveSummary.INCOMPATIBLE;
      } catch (Exception failure) {
         return SaveSummary.UNREADABLE;
      }
   }

   public GameRecord loadGame(int slot) {
      try {
         SaveFields.index(slot, 4);
         byte[] data = storage.read(slot);
         return data == null ? null : new SaveSerializer().decode(data);
      } catch (Exception failure) {
         failure.printStackTrace();
         return null;
      }
   }

   public boolean saveGame(int slot) {
      try {
         SaveFields.index(slot, 4);
         // Preserve incompatible files and recovery copies if the current slot fails validation.
         SaveSummary existing = summary(slot);
         if (existing == SaveSummary.UNREADABLE || existing == SaveSummary.INCOMPATIBLE) return false;
         byte[] data = new SaveSerializer().encode();
         // Check actual content and catalog references before committing.
         new SaveSerializer().decode(data);
         storage.write(slot, data);
         return true;
      } catch (Exception failure) {
         failure.printStackTrace();
         return false;
      }
   }

   // The old layout had an extra flag between music and vertical inversion.
   static byte[] normalizeOptions(byte[] data) throws IOException {
      if (data.length == 11) return data;
      SaveFields.require(data.length == 12);
      byte[] current = new byte[11];
      current[0] = data[0];
      System.arraycopy(data, 2, current, 1, 10);
      return current;
   }

   public void readOptions() {
      try {
         byte[] data = storage.read(SaveStorage.SETTINGS);
         if (data == null) return;
         DataInputStream in = new DataInputStream(new ByteArrayInputStream(normalizeOptions(data)));
         GlobalStatus.musicOn = in.readBoolean();
         GlobalStatus.invertedControlsOn = in.readBoolean();
         GlobalStatus.musicVolume = in.readInt();
         GlobalStatus.sfxVolume = in.readInt();
         GlobalStatus.sfxOn = in.readBoolean();
      } catch (Exception failure) {
         failure.printStackTrace();
      }
   }

   public boolean writeOptions() {
      try {
         ByteArrayOutputStream bytes = new ByteArrayOutputStream();
         DataOutputStream out = new DataOutputStream(bytes);
         out.writeBoolean(GlobalStatus.musicOn);
         out.writeBoolean(GlobalStatus.invertedControlsOn);
         out.writeInt(GlobalStatus.musicVolume);
         out.writeInt(GlobalStatus.sfxVolume);
         out.writeBoolean(GlobalStatus.sfxOn);
         storage.write(SaveStorage.SETTINGS, bytes.toByteArray());
         return true;
      } catch (Exception failure) {
         failure.printStackTrace();
         return false;
      }
   }
}
