package zebrascan.matching;

/**
 * Sorts match results by score using selection sort.
 */
public class SortArray {

	public static void selectionSort(MatchResult[] result) {
		if (result == null) {
			throw new NullPointerException("result");
		}

		for (int i = 0; i < result.length; i++) {
			if (result[i] == null) {
				throw new NullPointerException("result");
			}
		}

		for (int first = 0; first < result.length - 1; first++) {
			int max = first;
			for (int cur = first + 1; cur < result.length; cur++) {
				if (result[cur].getScore() > result[max].getScore()) {
					max = cur;
				}
			}
			MatchResult temp = result[first];
			result[first] = result[max];
			result[max] = temp;
		}
	}

	public static void main(String[] args) {
		// test
		MatchResult[] results = { new MatchResult("Aspirin", 0.72), new MatchResult("Ibuprofen", 0.95),
				new MatchResult("Paracetamol", 0.83) };

		SortArray.selectionSort(results);

		for (MatchResult result : results) {
			System.out.println(result.getMedName() + " " + result.getScore());
		}
	}

}
