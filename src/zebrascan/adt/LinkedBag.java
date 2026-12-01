package zebrascan.adt;

/**
 * A bag backed by a singly linked chain of nodes. Supports duplicate entries.
 *
 * @param <T> the type of entries stored in the bag
 */
public class LinkedBag<T> implements BagInterface<T> {
	private Node<T> head;
	private int size;

	private static class Node<T> {
		private final T value;
		private Node<T> next;

		private Node(T value, Node<T> next) {
			this.value = value;
			this.next = next;
		}
	}

	/**
	 * Adds an entry to the front of the linked chain.
	 *
	 * @param value the entry to add
	 * @return true after the value is added, false if value is null
	 */
	@Override
	public boolean add(T value) {
		if (value == null) {
			return false;
		}
		head = new Node<>(value, head);
		size++;
		return true;
	}

	/**
	 * Gets the number of entries currently stored in this bag.
	 *
	 * @return the number of entries in this bag
	 */
	@Override
	public int getCurrentSize() {
		return size;
	}

	/**
	 * Checks whether this bag is empty.
	 *
	 * @return true if this bag has no entries, or false otherwise
	 */
	@Override
	public boolean isEmpty() {
		return size == 0;
	}

	/**
	 * Removes the first matching entry from the head of the chain.
	 *
	 * @param value the entry to remove
	 * @return {@code true} if an entry was removed, or {@code false} otherwise
	 */
	@Override
	public boolean remove(T value) {
		Node<T> previous = null;
		Node<T> current = head;

		while (current != null) {
			if (current.value.equals(value)) {
				if (previous == null) {
					head = current.next;
				} else {
					previous.next = current.next;
				}
				size--;
				return true;
			}

			previous = current;
			current = current.next;
		}

		return false;
	}

	/**
	 * Counts how many times an item is in the bag
	 * 
	 * @param value The item to count
	 * @return How many times value is in the bag (0 if null)
	 */
	@Override
	public int getFrequencyOf(T value) {
		int count = 0;

		for (Node<T> node = head; node != null; node = node.next) {
			if (node.value.equals(value)) {
				count++;
			}
		}
		return count;
	}

	/**
	 * Checks if the bag has a given item
	 * 
	 * @param value The item to look for
	 * @return True if the bag has value, false if not
	 */
	@Override
	public boolean contains(T value) {
		Node<T> node = head;
		while (node != null) {
			if (node.value.equals(value)) {
				return true;
			}
			node = node.next;
		}
		return false;
	}

	/**
	 * Gets all the items in the bag
	 * 
	 * @return a new array containing the entries in the bag
	 */
	@Override
	public T[] toArray() {
		@SuppressWarnings("unchecked")
		T[] result = (T[]) new Object[size];
		Node<T> node = head;

		for (int i = 0; i < result.length; i++) {
			result[i] = node.value;
			node = node.next;
		}
		return result;
	}
}
