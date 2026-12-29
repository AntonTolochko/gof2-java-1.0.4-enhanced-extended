package GoF2;

// A menu entry owns no cargo, prices or other mutable game state.
public final class SaveSummary {
   public static final SaveSummary UNREADABLE = new SaveSummary(0L, "");
   public static final SaveSummary INCOMPATIBLE = new SaveSummary(0L, "");
   public final long playTime;
   public final String stationName;

   SaveSummary(long time, String name) {
      playTime = time;
      stationName = name;
   }
}
