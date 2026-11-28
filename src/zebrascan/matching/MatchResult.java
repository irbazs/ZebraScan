package zebrascan.matching;

/**
 * Stores a medicine name and its match score.
 */
public class MatchResult {

	private final String medName;
	private final double score;

	/**
	 * Creates a match result for a medicine.
	 *
	 * @param medName the name of the matched medicine
	 * @param score   the score assigned by the matcher
	 * @throws NullPointerException if the medicine name is null
	 */
	public MatchResult(String medName, double score) {
		if (medName == null) {
			throw new NullPointerException("medicineName");
		}

		this.medName = medName;
		this.score = score;
	}

	/**
	 * @return the name of the matched medicine
	 */
	public String getMedName() {
		return medName;
	}

	/**
	 * @return the score
	 */
	public double getScore() {
		return score;
	}

}
