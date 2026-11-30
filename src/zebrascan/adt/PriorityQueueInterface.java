package zebrascan.adt;

/**
   Describes what a priority queue can do. The item with the highest
   priority (the biggest one, by compareTo) always comes out first
   @param <T> The type of item in the queue
*/
public interface PriorityQueueInterface<T extends Comparable<? super T>>
{
   /** Adds a new item to the queue
       @param newEntry  The item to add
       @return  True if it was added, false if newEntry is null */
   public boolean add(T newEntry);

   /** Removes and returns the item with the highest priority
       @return  The highest item, or null if the queue is empty */
   public T remove();

   /** Looks at the item with the highest priority without removing it
       @return  The highest item, or null if the queue is empty */
   public T peek();

   /** Checks if the queue is empty
       @return  True if the queue has no items, false if not */
   public boolean isEmpty();

   /** Gets how many items are in the queue
       @return  The number of items in the queue */
   public int getSize();

   /** Removes every item from the queue */
   public void clear();
} // end PriorityQueueInterface