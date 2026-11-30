package zebrascan.adt;

/**
 * Stores key-value pairs in a hash table that resolves collisions using a
 * linked list in each bucket.
 *
 * @param <K> the type of keys
 * @param <V> the type of values
 */
public class HashedDictionary<K, V> implements DictionaryInterface<K, V> {

	private int size;
	private static final int INITIAL_CAPACITY = 16;
	private Entry<K, V>[] buckets = createBuckets(INITIAL_CAPACITY);

	/**
	 * Assign or replace a value for that key.
	 * 
	 * @param key   non-null key to insert or update
	 * @param value non-null value to be assigned
	 */
	@Override
	public void put(K key, V value) {
		if (key == null) {
			throw new NullPointerException("key");
		}
		if (value == null) {
			throw new NullPointerException("value");
		}

		Entry<K, V> existed = findEntry(key);

		if (existed != null) {
			existed.value = value;
			return;
		}

		if (size + 1 > buckets.length * 0.75) {
			resize();
		}

		int index = bucketIndex(key, buckets.length);
		buckets[index] = new Entry<>(key, value, buckets[index]);
		size++;
	}

	/**
	 * Doubles the bucket array capacity and moves each existing entry to the bucket
	 * determined by the new capacity.
	 */
	private void resize() {
		Entry<K, V>[] bucketsNew = createBuckets(buckets.length * 2);

		for (int i = 0; i < buckets.length; i++) {
			Entry<K, V> head = buckets[i];
			Entry<K, V> entry = head;
			while (entry != null) {
				Entry<K, V> next = entry.next;
				int index = bucketIndex(entry.key, bucketsNew.length);
				entry.next = bucketsNew[index];
				bucketsNew[index] = entry;
				entry = next;
			}
		}
		buckets = bucketsNew;
	}

	/**
	 * Looks up the key's value.
	 * 
	 * @param key non-null key to look up
	 * @return the key's value, or null if the key is not associated at all
	 */
	@Override
	public V get(K key) {
		if (key == null) {
			throw new NullPointerException("key");
		}

		Entry<K, V> entry = findEntry(key);
		if (entry == null) {
			return null;
		} else {
			return entry.value;
		}
	}

	/**
	 * Checks if the key exists.
	 * 
	 * @param key non-null key to look up
	 * @return True if key exists, False otherwise
	 */
	@Override
	public boolean isContainsKey(K key) {
		boolean contain = (get(key) != null);
		return contain;
	}

	/**
	 * Number of entries.
	 * 
	 * @return the number of keys
	 */
	@Override
	public int size() {
		return size;
	}

	private Entry<K, V> findEntry(K key) {
		int index = bucketIndex(key, buckets.length);
		Entry<K, V> entry = buckets[index];

		while (entry != null) {
			if (entry.key.equals(key)) {
				return entry;
			}
			entry = entry.next;
		}

		return null;
	}

	/**
	 * Maps the key's hash code to a valid bucket index for the given capacity.
	 *
	 * @param key      the key to hash
	 * @param capacity the number of buckets
	 * @return an index between zero and capacity - 1, inclusive
	 */
	private int bucketIndex(K key, int capacity) {
		return Math.floorMod(key.hashCode(), capacity);
	}

	@SuppressWarnings("unchecked")
	private Entry<K, V>[] createBuckets(int capacity) {
		return (Entry<K, V>[]) new Entry<?, ?>[capacity];
	}

	private static class Entry<K, V> {
		private final K key;
		private V value;
		private Entry<K, V> next;

		private Entry(K key, V value, Entry<K, V> next) {
			this.key = key;
			this.value = value;
			this.next = next;
		}
	}

	public static void main(String[] args) {
		// tests
		DictionaryInterface<String, Integer> table = new HashedDictionary<>();

		table.put("Aa", 10);
		table.put("BB", 20);
		System.out.println(table.get("Aa")); // 10
		System.out.println(table.get("BB")); // 20

		table.put("Aa", 30);
		System.out.println(table.get("Aa")); // 30
		System.out.println(table.size()); // 2

		for (int i = 0; i < 20; i++) {
			table.put("key-" + i, i);
		}
		System.out.println(table.get("BB")); // 20
		System.out.println(table.size());// 22

	}
}
