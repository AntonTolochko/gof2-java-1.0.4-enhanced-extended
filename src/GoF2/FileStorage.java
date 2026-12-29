package GoF2;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.OutputStream;
import javax.microedition.io.Connector;
import javax.microedition.io.file.FileConnection;

// KEmulator JSR-75 storage. Never use a host-specific drive or absolute path.
final class FileStorage extends SaveStorage {
   private String root;
   private static final String[] NAMES = {
      "slot_1.sav", "slot_2.sav", "slot_3.sav", "autosave.sav", "settings.dat"
   };

   private String root() throws IOException {
      if (root != null) return root;
      String path = System.getProperty("fileconn.dir.private");
      if (path == null || !path.startsWith("file://")) throw new IOException("Missing private directory");
      return root = path.endsWith("/") ? path : path + "/";
   }

   private String directory(int slot) throws IOException {
      return slot == SETTINGS ? root() : root() + "saves/";
   }

   private FileConnection file(String path) throws IOException {
      return (FileConnection)Connector.open(path, Connector.READ_WRITE);
   }

   private boolean exists(String path) throws IOException {
      FileConnection f = file(path);
      try {
         return f.exists();
      } finally {
         f.close();
      }
   }

   private void ensureDirectory(String path) throws IOException {
      FileConnection dir = file(path);
      try {
         if (!dir.exists()) dir.mkdir();
         if (!dir.exists() || !dir.isDirectory()) throw new IOException("Save directory unavailable");
      } finally {
         dir.close();
      }
   }

   private void remove(String path) throws IOException {
      FileConnection f = file(path);
      try {
         if (f.exists()) f.delete();
      } finally {
         f.close();
      }
      if (exists(path)) throw new IOException("Could not remove temporary file");
   }

   private void move(String dir, String from, String to) throws IOException {
      if (exists(dir + to)) throw new IOException("Save destination exists");
      FileConnection source = file(dir + from);
      try {
         source.rename(to);
      } finally {
         source.close();
      }
      // Some FileConnection implementations silently ignore a failed rename.
      if (exists(dir + from) || !exists(dir + to)) throw new IOException("Save rename failed");
   }

   private byte[] readFile(String path) throws IOException {
      FileConnection f = file(path);
      try {
         if (!f.exists()) return null;
         long size = f.fileSize();
         checkSize(size);
         byte[] data = new byte[(int)size];
         DataInputStream in = f.openDataInputStream();
         try {
            in.readFully(data);
            return data;
         } finally {
            in.close();
         }
      } finally {
         f.close();
      }
   }

   byte[] read(int slot) throws IOException {
      String path = directory(slot) + NAMES[slot];
      byte[] main = readFile(path);
      // A shutdown between the two renames leaves only the previous commit.
      if (main != null) return main;
      byte[] previous = readFile(path + ".bak");
      // A lone staging file may be the only remaining save. Never load or discard it automatically.
      if (slot != SETTINGS && previous == null && exists(path + ".tmp"))
         throw new IOException("Uncommitted save requires recovery");
      return previous;
   }

   void write(int slot, byte[] data) throws IOException {
      checkSize(data.length);
      String dir = directory(slot);
      String name = NAMES[slot], staging = name + ".tmp", previous = name + ".bak";
      ensureDirectory(root());
      if (slot != SETTINGS) ensureDirectory(dir);
      if (!exists(dir + name) && exists(dir + previous)) move(dir, previous, name);
      remove(dir + staging);
      FileConnection temp = file(dir + staging);
      try {
         temp.create();
         OutputStream out = temp.openOutputStream();
         try {
            out.write(data);
         } finally {
            out.close();
         }
      } finally {
         temp.close();
      }
      verify(readFile(dir + staging), data);
      boolean replacing = exists(dir + name);
      if (replacing) {
         remove(dir + previous);
         move(dir, name, previous);
      }
      boolean installed = false;
      try {
         move(dir, staging, name);
         installed = true;
         verify(readFile(dir + name), data);
      } catch (IOException failure) {
         if (installed) remove(dir + name);
         if (replacing && !exists(dir + name)) move(dir, previous, name);
         throw failure;
      }
      if (replacing) {
         try {
            remove(dir + previous);
         } catch (Exception cleanup) {
            // A verified primary takes precedence. Retry cleanup on next save.
         }
      }
   }
}
