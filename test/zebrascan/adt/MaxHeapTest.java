package zebrascan.adt;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
   Tests for MaxHeap, mostly the edge cases.
*/
public class MaxHeapTest
{
   @Test
   public void newHeapIsEmpty()
   {
      PriorityQueueInterface<Integer> pq = new MaxHeap<>();
      assertTrue(pq.isEmpty());
      assertEquals(0, pq.getSize());
   } // end newHeapIsEmpty

   @Test
   public void removeAndPeekOnEmptyReturnNull()
   {
      PriorityQueueInterface<Integer> pq = new MaxHeap<>();
      assertNull(pq.remove());
      assertNull(pq.peek());
   } // end removeAndPeekOnEmptyReturnNull

   @Test
   public void addNullReturnsFalse()
   {
      PriorityQueueInterface<Integer> pq = new MaxHeap<>();
      assertFalse(pq.add(null));
      assertTrue(pq.isEmpty());
   } // end addNullReturnsFalse

   @Test
   public void removeGivesBiggestFirst()
   {
      PriorityQueueInterface<Integer> pq = new MaxHeap<>();
      int[] values = { 40, 10, 70, 30, 70, 90, 20 };
      for (int value : values)
         pq.add(value);

      assertEquals(90, pq.peek());
      int[] expected = { 90, 70, 70, 40, 30, 20, 10 };
      for (int value : expected)
         assertEquals(value, pq.remove());
      assertTrue(pq.isEmpty());
   } // end removeGivesBiggestFirst

   @Test
   public void growsPastStartingSize()
   {
      PriorityQueueInterface<Integer> pq = new MaxHeap<>(2);
      for (int value = 1; value <= 100; value++)
         assertTrue(pq.add(value));

      assertEquals(100, pq.getSize());
      assertEquals(100, pq.remove());
      assertEquals(99, pq.remove());
   } // end growsPastStartingSize

   @Test
   public void clearEmptiesHeap()
   {
      PriorityQueueInterface<Integer> pq = new MaxHeap<>();
      pq.add(5);
      pq.add(8);
      pq.clear();
      assertTrue(pq.isEmpty());
      assertNull(pq.peek());
   } // end clearEmptiesHeap

   @Test
   public void badCapacityThrows()
   {
      assertThrows(IllegalArgumentException.class, () -> new MaxHeap<Integer>(0));
   } // end badCapacityThrows
} // end MaxHeapTest