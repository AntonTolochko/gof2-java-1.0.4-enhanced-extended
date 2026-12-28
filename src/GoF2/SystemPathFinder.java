package GoF2;

import java.util.Vector;

public final class SystemPathFinder {
   // Follow the same visible links as getSystemPath in one pass for all job destinations.
   static boolean[] reachableSystems(SolarSystem[] systems, int origin) {
      boolean[] visible = Status.getVisibleSystems();
      boolean[] reached = new boolean[systems.length];
      int[] queue = new int[systems.length];
      reached[origin] = true;
      queue[0] = origin;
      int count = 1;
      for (int i = 0; i < count; i++) {
         int[] neighbors = systems[queue[i]].getNeighbourSystems();
         if (neighbors == null) continue;
         for (int j = 0; j < neighbors.length; j++) {
            int next = neighbors[j];
            if (visible[next] && !reached[next]) {
               reached[next] = true;
               queue[count++] = next;
            }
         }
      }
      return reached;
   }

   public final int[] getSystemPath(SolarSystem[] var1, int var2, int var3) {
      Node[] var4 = new Node[var1.length];

      for (int var5 = 0; var5 < var1.length; var5++) {
         var4[var5] = new Node(this, var5);
      }

      for (int var12 = 0; var12 < var1.length; var12++) {
         SolarSystem var6;
         int[] var7;
         if ((var7 = (var6 = var1[var12]).getNeighbourSystems()) != null) {
            for (int var15 = 0; var15 < var7.length; var15++) {
               if (Status.getVisibleSystems()[var1[var7[var15]].getId()]) {
                  var4[var12].neighbors.addElement(var4[var7[var15]]);
               }
            }
         }
      }

      Node var10001 = var4[var2];
      Node var11 = var4[var3];
      Node var9 = var10001;
      Vector var8 = new Vector();
      Vector var13;
      (var13 = new Vector()).addElement(var9);
      var9.parentNode = null;

      Vector var10000;
      label56:
      while (true) {
         if (!var13.isEmpty()) {
            Node var10 = (Node)var13.firstElement();
            var13.removeElementAt(0);
            if (var10 == var11) {
               var10000 = constructPath(var11);
               break;
            }

            var8.addElement(var10);
            int var16 = 0;

            while (true) {
               if (var16 >= var10.neighbors.size()) {
                  continue label56;
               }

               Node var18 = (Node)var10.neighbors.elementAt(var16);
               if (!var8.contains(var18) && !var13.contains(var18)) {
                  var18.parentNode = var10;
                  var13.addElement(var18);
               }

               var16++;
            }
         }

         var10000 = null;
         break;
      }

      var13 = var10000;
      int[] var17 = null;
      if (var13 != null && var13.size() > 0) {
         (var17 = new int[var13.size() + 1])[0] = var2;

         for (int var19 = 1; var19 < var17.length; var19++) {
            var17[var19] = ((Node)var13.elementAt(var19 - 1)).systemIndex;
         }
      }

      return var17;
   }

   private static Vector constructPath(Node var0) {
      Vector var1 = new Vector();

      while (var0.parentNode != null) {
         var1.insertElementAt(var0, 0);
         var0 = var0.parentNode;
      }

      return var1;
   }
}
