package zebrascan.adt;

/**
   A max heap that keeps its items in an array. The biggest item is
   always at the root (index 1). Index 0 is not used, so for an item
   at index i, its parent is at i / 2 and its children are at 2i and 2i + 1.
   The array doubles in size when it gets full
   @param <T> The type of item in the heap
*/
public final class MaxHeap<T extends Comparable<? super T>>
       implements PriorityQueueInterface<T>
{
   private T[] heap;      // heap[1] is the root, heap[0] is not used
   private int lastIndex; // index of the last item, 0 when empty
   private static final int DEFAULT_CAPACITY = 25;
   private static final int MAX_CAPACITY = 10000;

   /** Makes an empty heap with the default size */
   public MaxHeap()
   {
      this(DEFAULT_CAPACITY);
   } // end default constructor

   /** Makes an empty heap with a given starting size
       @param initialCapacity  The starting size
       @throws IllegalArgumentException if the size is not between 1 and MAX_CAPACITY */
   public MaxHeap(int initialCapacity)
   {
      if (initialCapacity < 1 || initialCapacity > MAX_CAPACITY)
         throw new IllegalArgumentException("Capacity must be between 1 and " + MAX_CAPACITY);

      // Safe cast: the new array only holds nulls
      @SuppressWarnings("unchecked")
      T[] tempHeap = (T[]) new Comparable<?>[initialCapacity + 1];
      heap = tempHeap;
      lastIndex = 0;
   } // end constructor

   /** Adds a new item and moves it up until the heap is in order again
       @param newEntry  The item to add
       @return  True if added, false if newEntry is null or the heap is at its max size */
   @Override
   public boolean add(T newEntry)
   {
      if (newEntry == null)
         return false;

      if (lastIndex == heap.length - 1)
      {
         if (heap.length - 1 >= MAX_CAPACITY)
            return false;
         doubleCapacity();
      } // end if

      // "Bubble up": start at the new spot and pull parents down while
      // they are smaller than the new item
      int newIndex = lastIndex + 1;
      int parentIndex = newIndex / 2;
      while (parentIndex > 0 && newEntry.compareTo(heap[parentIndex]) > 0)
      {
         heap[newIndex] = heap[parentIndex];
         newIndex = parentIndex;
         parentIndex = newIndex / 2;
      } // end while

      heap[newIndex] = newEntry;
      lastIndex++;
      return true;
   } // end add

   /** Removes and returns the biggest item
       @return  The biggest item, or null if the heap is empty */
   @Override
   public T remove()
   {
      if (isEmpty())
         return null;

      T root = heap[1];
      heap[1] = heap[lastIndex];   // move the last item to the root
      heap[lastIndex] = null;
      lastIndex--;
      if (lastIndex > 1)
         reheap(1);                // then sink it down to its right spot
      return root;
   } // end remove

   /** Looks at the biggest item without removing it
       @return  The biggest item, or null if the heap is empty */
   @Override
   public T peek()
   {
      if (isEmpty())
         return null;
      return heap[1];
   } // end peek

   /** Checks if the heap is empty
       @return  True if the heap has no items, false if not */
   @Override
   public boolean isEmpty()
   {
      return lastIndex == 0;
   } // end isEmpty

   /** Gets how many items are in the heap
       @return  The number of items in the heap */
   @Override
   public int getSize()
   {
      return lastIndex;
   } // end getSize

   /** Removes every item from the heap */
   @Override
   public void clear()
   {
      while (lastIndex > 0)
      {
         heap[lastIndex] = null;
         lastIndex--;
      } // end while
   } // end clear

   // moves the item at rootIndex down until both children are smaller
   private void reheap(int rootIndex)
   {
      T orphan = heap[rootIndex];
      boolean done = false;
      int leftChildIndex = 2 * rootIndex;

      while (!done && leftChildIndex <= lastIndex)
      {
         // find the bigger child
         int largerChildIndex = leftChildIndex;
         int rightChildIndex = leftChildIndex + 1;
         if (rightChildIndex <= lastIndex
             && heap[rightChildIndex].compareTo(heap[largerChildIndex]) > 0)
            largerChildIndex = rightChildIndex;

         if (orphan.compareTo(heap[largerChildIndex]) < 0)
         {
            heap[rootIndex] = heap[largerChildIndex];
            rootIndex = largerChildIndex;
            leftChildIndex = 2 * rootIndex;
         }
         else
            done = true;
      } // end while

      heap[rootIndex] = orphan;
   } // end reheap

   // doubles the array size but not past MAX_CAPACITY
   private void doubleCapacity()
   {
      int newLength = Math.min(2 * (heap.length - 1), MAX_CAPACITY) + 1;
      @SuppressWarnings("unchecked")
      T[] newHeap = (T[]) new Comparable<?>[newLength];
      for (int index = 1; index <= lastIndex; index++)
         newHeap[index] = heap[index];
      heap = newHeap;
   } // end doubleCapacity
} // end MaxHeap