package GoF2;

import java.io.DataInputStream;
import java.io.IOException;

// Desktop only. G2SV v2 uses catalog keys except for the old medal grades.
class LegacySaveV2 extends SaveSerializer {
   int version() {
      return 2;
   }

   // RMS, v1 and v2 share this layout. GameRecord.restore derives the new
   // medals from the restored campaign, visits, cores and production history.
   final void readMedals(DataInputStream in, GameRecord record) throws IOException {
      int length = in.readInt();
      require(length == 37);
      for (int i = 0; i < length; i++) in.readInt();
   }
}
