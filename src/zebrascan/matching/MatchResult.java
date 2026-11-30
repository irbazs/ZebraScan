package zebrascan.matching;

/**
 * Stores a medicine name and its match score.
 */
public class MatchResult implements Comparable<MatchResult> {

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

	/**
	 * Compares two results by score, so a higher score means a bigger result.
	 *
	 * @param other the result to compare with
	 * @return a negative number, zero, or a positive number if this score is
	 *         lower than, equal to, or higher than the other score
	 */
	@Override
	public int compareTo(MatchResult other) {
		return Double.compare(score, other.score);
	}

	/**
	 * @return the result as text, for example "Paracetamol (100%)"
	 */
	@Override
	public String toString() {
		return medName + " (" + Math.round(score * 100) + "%)";
	}

}