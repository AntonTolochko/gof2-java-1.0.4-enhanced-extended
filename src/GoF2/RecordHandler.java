package GoF2;

import AE.GlobalStatus;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

// The menu, manual saves and autosave share a single storage policy.
public final class RecordHandler {
   private static final SaveStorage DEFAULT = SaveStorage.open();
   private final SaveStorage storage;

   public RecordHandler() {
      this(DEFAULT);
   }

   RecordHandler(SaveStorage storage) {
      this.storage = storage;
   }

   // Only absence permits fallback. A broken or newer save must not silently
   // turn into an older game or an empty slot.
   private byte[] current(int slot) throws IOException {
      byte[] data = storage.read(slot);
      if (data == null && !(storage instanceof RmsStorage)) data = new RmsStorage().read(slot);
      return data;
   }

   private GameRecord legacy(int slot) throws IOException {
      byte[] data = RmsStorage.legacy(slot);
      return data == null ? null : new LegacySaveReader().readRecordFromByteArray(data);
   }

   public SaveSummary[] readSummaries() {
      SaveSummary[] slots = new SaveSummary[4];
      for (int i = 0; i < slots.length; i++) slots[i] = summary(i);
      return slots;
   }

   private SaveSummary summary(int slot) {
      try {
         byte[] data = current(slot);
         if (data != null) return SaveSerializer.summary(data);
         GameRecord record = legacy(slot);
         if (record == null) return null;
         return new SaveSummary(record.playTime, record.currentStation.getName());
      } catch (Exception failure) {
         return SaveSummary.UNREADABLE;
      }
   }

   public GameRecord loadGame(int slot) {
      try {
         SaveFields.index(slot, 4);
         byte[] data = current(slot);
         return data == null ? legacy(slot) : new SaveSerializer().decode(data);
      } catch (Exception failure) {
         failure.printStackTrace();
         return null;
      }
   }

   public boolean saveGame(int slot) {
      try {
         SaveFields.index(slot, 4);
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

   public void readOptions() {
      try {
         byte[] data = current(SaveStorage.SETTINGS);
         if (data == null) data = RmsStorage.legacy(SaveStorage.SETTINGS);
         if (data == null) return;
         SaveFields.require(data.length == 12);
         DataInputStream in = new DataInputStream(new ByteArrayInputStream(data));
         GlobalStatus.musicOn = in.readBoolean();
         GlobalStatus.vibrationOn = in.readBoolean();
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
         out.writeBoolean(GlobalStatus.vibrationOn);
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
