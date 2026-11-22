package zebrascan.adt;

/**
   Describes what a bag can do. A bag holds items in no order and can hold the same item more than once
   @param <T> The type of item in the bag
*/
public interface BagInterface<T>
{
   /** Gets how many items are in the bag
       @return  The number of items in the bag */
   public int getCurrentSize();

   /** Checks if the bag is empty
       @return  True if the bag has no items, false if not */
   public boolean isEmpty();

   /** Adds a new item to the bag
       @param newEntry  The item to add
       @return  True if it was added, false if not */
   public boolean add(T newEntry);

   /** Removes one copy of an item from the bag
       @param anEntry  The item to remove
       @return  True if it was removed, false if it was not in the bag */
   public boolean remove(T anEntry);

   /** Counts how many times an item is in the bag
       @param anEntry  The item to count
       @return  How many times anEntry is in the bag */
   public int getFrequencyOf(T anEntry);

   /** Checks if the bag has a given item
       @param anEntry  The item to look for
       @return  True if the bag has anEntry, false if not */
   public boolean contains(T anEntry);

   /** Gets all the items in the bag
       @return  A new array with all the items */
   public T[] toArray();
} // end BagInterface