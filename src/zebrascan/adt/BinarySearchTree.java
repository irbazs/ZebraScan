package zebrascan.adt;

/**
 * A binary search tree that stores values under comparable keys, supports
 * inclusive.
 *
 * @param <K> the type of keys used to order entries
 * @param <V> the type of values stored in the tree
 */
public class BinarySearchTree<K extends Comparable<K>, V> implements SearchTreeInterface<K, V> {

	private Node<K, V> root;

	private static class Node<K, V> {
		private final K key;
		private final V value;
		private Node<K, V> left;
		private Node<K, V> right;

		private Node(K key, V value) {
			this.key = key;
			this.value = value;
		}
	}

	/**
	 * Adds a key-value pair to the tree.
	 * 
	 * @param key   the key to order the entries
	 * @param value the value being stored
	 */
	@Override
	public void insert(K key, V value) {
		root = insert(root, key, value);
	}

	/**
	 * Returns all values fall between min and max, the bounds themselves are
	 * included.
	 * 
	 * @param min the lower bound
	 * @param max the upper bound
	 * @return a new bag of matching values, or an empty bag if none match
	 */
	@Override
	public BagInterface<V> rangeSearch(K min, K max) {
		BagInterface<V> match = new LinkedBag<>();
		rangeSearch(root, min, max, match);
		return match;

	}

	private void rangeSearch(Node<K, V> node, K min, K max, BagInterface<V> match) {
		if (node == null) {
			return;
		}

		if (node.key.compareTo(min) > 0) {
			rangeSearch(node.left, min, max, match);
		}
		if (node.key.compareTo(min) >= 0 && node.key.compareTo(max) <= 0) {
			match.add(node.value);
		}
		if (node.key.compareTo(max) <= 0) {
			rangeSearch(node.right, min, max, match);
		}
	}

	private Node<K, V> insert(Node<K, V> node, K key, V value) {
		if (node == null) {
			return new Node<>(key, value);
		}

		if (key.compareTo(node.key) < 0) {
			node.left = insert(node.left, key, value);
		} else {
			node.right = insert(node.right, key, value);
		}

		return node;
	}

	public static void main(String[] args) {
		// test
		BinarySearchTree<Integer, String> tree = new BinarySearchTree<>();

		tree.insert(510, "Spectrum A");
		tree.insert(495, "Spectrum B");
		tree.insert(525, "Spectrum C");
		tree.insert(510, "Spectrum D");

		System.out.println(tree.root.key); // 510
		System.out.println(tree.root.left.key); // 495
		System.out.println(tree.root.right.key); // 525
		System.out.println(tree.root.right.left.value); // Spectrum D

		Object[] matches = tree.rangeSearch(510, 510).toArray();
		for (Object match : matches) {
			System.out.println(match);
		} // Spectrum D, Spectrum A

	}
}
