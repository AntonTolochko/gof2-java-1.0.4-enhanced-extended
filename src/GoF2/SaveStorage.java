package GoF2;

import java.io.IOException;

// Storage handles complete, opaque records. A missing slot returns null.
// I/O errors must never be treated as an empty slot.
abstract class SaveStorage {
   static final int SETTINGS = 4;
   static final int MAX_BYTES = 1024 * 1024;

   abstract byte[] read(int slot) throws IOException;
   abstract void write(int slot, byte[] data) throws IOException;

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
