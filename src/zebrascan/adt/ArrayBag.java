package zebrascan.adt;

import java.util.Arrays;

/**
   A bag that keeps its items in an array
   The array doubles in size when it gets full
   @param <T> The type of item in the bag
*/
public final class ArrayBag<T> implements BagInterface<T>
{
   private T[] bag;
   private int numberOfEntries;
   private static final int DEFAULT_CAPACITY = 25;
   private static final int MAX_CAPACITY = 10000;

   /** Makes an empty bag with the default size */
   public ArrayBag()
   {
      this(DEFAULT_CAPACITY);
   } // end default constructor

   /** makes an empty bag with a given starting size
       @param initialCapacity  The starting size of the array
       @throws IllegalArgumentException if the size is not between 1 and MAX_CAPACITY */
   public ArrayBag(int initialCapacity)
   {
      if (initialCapacity < 1 || initialCapacity > MAX_CAPACITY)
         throw new IllegalArgumentException("Capacity must be between 1 and " + MAX_CAPACITY);

      // Safe cast: the new array only holds nulls
      @SuppressWarnings("unchecked")
      T[] tempBag = (T[]) new Object[initialCapacity];
      bag = tempBag;
      numberOfEntries = 0;
   } // end constructor

   /** Gets how many items are in the bag
       @return  The number of items in the bag */
   @Override
   public int getCurrentSize()
   {
      return numberOfEntries;
   } // end getCurrentSize

   /** Checks if the bag is empty
       @return  True if the bag has no items, false if not */
   @Override
   public boolean isEmpty()
   {
      return numberOfEntries == 0;
   } // end isEmpty

   /** Adds a new item. Grows the array if it is full
       @param newEntry  The item to add
       @return  True if added, false if the item is null or the bag is at its max size */
   @Override
   public boolean add(T newEntry)
   {
      if (newEntry == null)
         return false;

      if (numberOfEntries == bag.length)
      {
         if (bag.length >= MAX_CAPACITY)
            return false;
         doubleCapacity();
      } // end if

      bag[numberOfEntries] = newEntry;
      numberOfEntries++;
      return true;
   } // end add

   /** Removes one copy of an item
       @param anEntry  The item to remove
       @return  True if removed, false if it was not in the bag */
   @Override
   public boolean remove(T anEntry)
   {
      int index = getIndexOf(anEntry);
      if (index < 0)
         return false;

      removeEntry(index);
      return true;
   } // end remove

   /** Counts how many times an item is in the bag
       @param anEntry  The item to count
       @return  How many times anEntry is in the bag (0 if null) */
   @Override
   public int getFrequencyOf(T anEntry)
   {
      if (anEntry == null)
         return 0;

      int counter = 0;
      for (int index = 0; index < numberOfEntries; index++)
      {
         if (anEntry.equals(bag[index]))
            counter++;
      } // end for
      return counter;
   } // end getFrequencyOf

   /** checks if the bag has a given item
       @param anEntry  The item to look for
       @return  True if the bag has anEntry, false if not */
   @Override
   public boolean contains(T anEntry)
   {
      return getIndexOf(anEntry) >= 0;
   } // end contains

   /** Gets all the items in the bag
       @return  A new array with the items (a copy, not the real array) */
   @Override
   public T[] toArray()
   {
      // Safe cast: the new array only holds nulls
      @SuppressWarnings("unchecked")
      T[] result = (T[]) new Object[numberOfEntries];
      for (int index = 0; index < numberOfEntries; index++)
         result[index] = bag[index];
      return result;
   } // end toArray

   // finds where an item is in the array. returns -1 if not found
   private int getIndexOf(T anEntry)
   {
      if (anEntry == null)
         return -1;

      for (int index = 0; index < numberOfEntries; index++)
      {
         if (anEntry.equals(bag[index]))
            return index;
      } // end for
      return -1;
   } // end getIndexOf

   // removes the item at index by moving the last item into its spot
   private void removeEntry(int index)
   {
      int lastIndex = numberOfEntries - 1;
      bag[index] = bag[lastIndex];
      bag[lastIndex] = null;
      numberOfEntries--;
   } // end removeEntry

   // doubles the array size but not past MAX_CAPACITY
   private void doubleCapacity()
   {
      int newLength = Math.min(2 * bag.length, MAX_CAPACITY);
      bag = Arrays.copyOf(bag, newLength);
   } // end doubleCapacity
} // end ArrayBag