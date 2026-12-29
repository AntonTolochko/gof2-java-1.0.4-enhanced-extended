package GoF2;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;

// Backpatch lengths in place. CLDC has no java.util.zip.CRC32.
final class SaveBuffer extends ByteArrayOutputStream {
   final DataOutputStream out = new DataOutputStream(this);
   private int lengthOffset;

   SaveBuffer(int magic, int version) throws IOException {
      super(5120);
      out.writeInt(magic);
      out.writeInt(version);
      out.writeInt(0);
   }

   private void patch(int offset, int value) {
      for (int i = 3; i >= 0; i--) {
         buf[offset + i] = (byte)value;
         value >>>= 8;
      }
   }

   void begin(int tag) throws IOException {
      if (lengthOffset != 0) patch(lengthOffset, count - lengthOffset - 4);
      out.writeInt(tag);
      lengthOffset = count;
      out.writeInt(0);
   }

   byte[] finish() throws IOException {
      patch(lengthOffset, count - lengthOffset - 4);
      patch(8, count + 4);
      out.writeInt(checksum(buf, count));
      return toByteArray();
   }

   static int checksum(byte[] bytes, int length) {
      int crc = -1;
      for (int i = 0; i < length; i++) {
         crc ^= bytes[i] & 255;
         for (int bit = 0; bit < 8; bit++) {
            crc = (crc >>> 1) ^ ((crc & 1) == 0 ? 0 : 0xEDB88320);
         }
      }
      return ~crc;
   }
}
