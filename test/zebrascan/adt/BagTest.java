package zebrascan.adt;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
   Tests for ArrayBag, mostly the edge cases.
*/
public class BagTest
{
   @Test
   public void newBagIsEmpty()
   {
      BagInterface<Integer> bag = new ArrayBag<>();
      assertTrue(bag.isEmpty());
      assertEquals(0, bag.getCurrentSize());
   } // end newBagIsEmpty

   @Test
   public void addPutsItemInBag()
   {
      BagInterface<Integer> bag = new ArrayBag<>();
      assertTrue(bag.add(200));
      assertEquals(1, bag.getCurrentSize());
      assertTrue(bag.contains(200));
   } // end addPutsItemInBag

   @Test
   public void addNullReturnsFalse()
   {
      BagInterface<Integer> bag = new ArrayBag<>();
      assertFalse(bag.add(null));
      assertTrue(bag.isEmpty());
   } // end addNullReturnsFalse

   @Test
   public void duplicatesAreCounted()
   {
      BagInterface<Integer> bag = new ArrayBag<>();
      bag.add(200);
      bag.add(200);
      bag.add(202);
      assertEquals(2, bag.getFrequencyOf(200));
      assertEquals(1, bag.getFrequencyOf(202));
      assertEquals(0, bag.getFrequencyOf(999));
      assertEquals(0, bag.getFrequencyOf(null));
   } // end duplicatesAreCounted

   @Test
   public void removeFromEmptyBagReturnsFalse()
   {
      BagInterface<Integer> bag = new ArrayBag<>();
      assertFalse(bag.remove(200));
   } // end removeFromEmptyBagReturnsFalse

   @Test
   public void removeMissingItemReturnsFalse()
   {
      BagInterface<Integer> bag = new ArrayBag<>();
      bag.add(200);
      assertFalse(bag.remove(999));
      assertEquals(1, bag.getCurrentSize());
   } // end removeMissingItemReturnsFalse

   @Test
   public void removeTakesOutOneCopy()
   {
      BagInterface<Integer> bag = new ArrayBag<>();
      bag.add(200);
      bag.add(200);
      assertTrue(bag.remove(200));
      assertEquals(1, bag.getFrequencyOf(200));
   } // end removeTakesOutOneCopy

   @Test
   public void bagGrowsWhenFull()
   {
      // starts with 25 spots, so 30 items makes it double
      BagInterface<Integer> bag = new ArrayBag<>();
      for (int index = 0; index < 30; index++)
         assertTrue(bag.add(index));
      assertEquals(30, bag.getCurrentSize());
      assertTrue(bag.contains(29));
   } // end bagGrowsWhenFull

   @Test
   public void toArrayGivesACopy()
   {
      BagInterface<Integer> bag = new ArrayBag<>();
      bag.add(200);
      Object[] items = bag.toArray();
      items[0] = 999;   // changing the copy shouldn't change the bag
      assertTrue(bag.contains(200));
      assertFalse(bag.contains(999));
   } // end toArrayGivesACopy

   @Test
   public void badCapacityThrowsError()
   {
      assertThrows(IllegalArgumentException.class, () -> new ArrayBag<Integer>(0));
      assertThrows(IllegalArgumentException.class, () -> new ArrayBag<Integer>(-5));
      assertThrows(IllegalArgumentException.class, () -> new ArrayBag<Integer>(20000));
   } // end badCapacityThrowsError
} // end BagTest