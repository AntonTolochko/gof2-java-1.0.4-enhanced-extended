package GoF2;

import java.io.IOException;

// Storage handles complete, opaque records. A missing slot returns null.
// I/O errors must never be treated as an empty slot.
abstract class SaveStorage {
   static final int SETTINGS = 4;
   static final int MAX_BYTES = 1024 * 1024;

   abstract byte[] read(int slot) throws IOException;
   abstract void write(int slot, byte[] data) throws IOException;

   static SaveStorage open() {
      // The RMS-only build has no static references to JSR-75, even at verification.
      if (ModConfig.FILE_SAVES) {
         try {
            String root = System.getProperty("fileconn.dir.private");
            if (root != null && root.startsWith("file://")) {
               Class.forName("javax.microedition.io.file.FileConnection");
               return (SaveStorage)Class.forName("GoF2.FileStorage").newInstance();
            }
         } catch (ClassNotFoundException missing) {
            // Optional package absent on this device.
         } catch (SecurityException denied) {
            // A restricted profile may hide its private directory.
         } catch (Exception failure) {
            failure.printStackTrace();
         }
      }
      return new RmsStorage();
   }

   static void checkSize(long size) throws IOException {
      if (size <= 0 || size > MAX_BYTES) throw new IOException("Invalid record size");
   }

   static void verify(byte[] actual, byte[] expected) throws IOException {
      if (actual == null || actual.length != expected.length) throw new IOException("Missing save bytes");
      for (int i = 0; i < actual.length; i++) {
         if (actual[i] != expected[i]) throw new IOException("Save verification failed");
      }
   }
}
