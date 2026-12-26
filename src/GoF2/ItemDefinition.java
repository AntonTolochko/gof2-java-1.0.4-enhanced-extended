package GoF2;

// One record per catalog entry. All copies share the read-only attribute and recipe arrays.
final class ItemDefinition {
   final int[] ingredients;
   final int[] quantities;
   final int[] attributes;

   ItemDefinition(int[] ingredients, int[] quantities, int[] attributes) {
      this.ingredients = ingredients;
      this.quantities = quantities;
      this.attributes = attributes;
   }

   // The V3 table encoder guarantees that pairs 0 through 8 are in ID order.
   int core(int key) {
      return attributes[key * 2 + 1];
   }

   int attribute(int key) {
      for (int i = 0; i < attributes.length; i += 2) {
         if (attributes[i] == key) {
            return attributes[i + 1];
         }
      }
      return Item.NO_ATTRIBUTE;
   }
}
