package zebrascan.adt;

/**
 * Stores value under comparable keys. One key can save multiple values.
 * 
 * @param <K> keys type used to order
 * @param <V> values type sorted in the tree
 */
public interface SearchTreeInterface<K extends Comparable<K>, V> {

	/**
	 * Adds a key-value pair to the tree.
	 * 
	 * @param key   the key to order the entries
	 * @param value the value being stored
	 */
	void insert(K key, V value);

	/**
	 * Returns all values fall between min and max, the bounds themselves are
	 * included.
	 * 
	 * @param min the lower bound
	 * @param max the upper bound
	 * @return a new bag of matching values, or an empty bag if none match
	 */
	BagInterface<V> rangeSearch(K min, K max);
}
