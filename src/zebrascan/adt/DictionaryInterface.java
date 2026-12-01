package zebrascan.adt;

/**
 * A dictionary that associate keys with values.
 * 
 * @param <K> The type of keys
 * @param <V> The type of values
 */

public interface DictionaryInterface<K, V> {

	/**
	 * Assign or replace a value for that key.
	 * 
	 * @param key   non-null key to insert or update
	 * @param value non-null value to be assigned
	 */
	void put(K key, V value);

	/**
	 * Looks up the key's value.
	 * 
	 * @param key non-null key to look up
	 * @return the key's value, or null if the key is not associated at all
	 */
	V get(K key);

	/**
	 * Checks if the key exists.
	 * 
	 * @param key the non-null key to look up
	 * @return True if key exists, False otherwise
	 */
	boolean isContainsKey(K key);

	/**
	 * Number of entries.
	 * 
	 * @return the number of keys
	 */
	int size();
}
