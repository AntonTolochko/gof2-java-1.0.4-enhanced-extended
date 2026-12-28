package GoF2;

import java.io.IOException;
import javax.microedition.rms.InvalidRecordIDException;
import javax.microedition.rms.RecordEnumeration;
import javax.microedition.rms.RecordStore;
import javax.microedition.rms.RecordStoreException;
import javax.microedition.rms.RecordStoreNotFoundException;

final class RmsStorage extends SaveStorage {
   private static String name(int slot) {
      return slot == SETTINGS ? "G2_Settings" : "G2_Save_" + slot;
   }

   static byte[] legacy(int slot) throws IOException {
      return readStore(slot == SETTINGS ? "GOF2_Options" : "GOF2_" + slot);
   }

   byte[] read(int slot) throws IOException {
      return readStore(name(slot));
   }

   private static byte[] readStore(String name) throws IOException {
      try {
         RecordStore store = RecordStore.openRecordStore(name, false);
         try {
            int id = 0;
            RecordEnumeration records = store.enumerateRecords(null, null, false);
            try {
               while (records.hasNextElement()) id = Math.max(id, records.nextRecordId());
            } finally {
               records.destroy();
            }
            if (id == 0) return null;
            checkSize(store.getRecordSize(id));
            return store.getRecord(id);
         } finally {
            store.closeRecordStore();
         }
      } catch (RecordStoreNotFoundException missing) {
         return null;
      } catch (RecordStoreException failure) {
         throw new IOException(failure.toString());
      }
   }

   void write(int slot, byte[] data) throws IOException {
      checkSize(data.length);
      try {
         RecordStore store = RecordStore.openRecordStore(name(slot), true);
         try {
            // Add before deleting. Never truncate the previous record in place.
            int next = store.getNextRecordID();
            int id;
            try {
               id = store.addRecord(data, 0, data.length);
            } catch (RecordStoreException failure) {
               // KEmulator may index a failed append before writing its bytes.
               // Drop only the still-unassigned ID, never the committed record.
               if (store.getNextRecordID() == next) {
                  try {
                     store.deleteRecord(next);
                  } catch (InvalidRecordIDException absent) {
                     // A conforming RMS implementation did not create an entry.
                  }
               }
               throw failure;
            }
            boolean verified = false;
            try {
               verify(store.getRecord(id), data);
               verified = true;
            } finally {
               if (!verified) store.deleteRecord(id);
            }
            RecordEnumeration records = store.enumerateRecords(null, null, false);
            try {
               while (records.hasNextElement()) {
                  int old = records.nextRecordId();
                  if (old < id) store.deleteRecord(old);
               }
            } finally {
               records.destroy();
            }
         } finally {
            store.closeRecordStore();
         }
      } catch (RecordStoreException failure) {
         throw new IOException(failure.toString());
      }
   }
}
