package zebrascan.library;

import zebrascan.adt.*;
import zebrascan.model.*;

/**
 * Stores reference spectra and indexes them by medicine name and main peak
 * position.
 */
public class Library {

	// Groups the spectrum by medicine name.
	private final DictionaryInterface<String, LinkedBag<Spectrum>> byMedName = new HashTable<>();
	// Index the spectrum by main peak.
	private final SearchTreeInterface<Double, Spectrum> byMainPeak = new BinarySearchTree<>();

	/**
	 * Adds a reference spectrum to both indexes. A medicine can have multiple
	 * reference spectrum.
	 *
	 * @param medName  the name of the medicine
	 * @param mainPeak the main peak position in inverse centimeters
	 * @param spectrum the reference spectrum to store
	 * @throws NullPointerException if the medicine name or spectrum is null
	 */
	public void addSpec(String medName, double mainPeak, Spectrum spectrum) {
		if (spectrum == null) {
			throw new NullPointerException("spectrum");
		}

		LinkedBag<Spectrum> spec = byMedName.get(medName);
		if (spec == null) {
			spec = new LinkedBag<>();
			byMedName.put(medName, spec);
		}
		spec.add(spectrum);
		byMainPeak.insert(mainPeak, spectrum);
	}

	/**
	 * Finds all reference spectra stored under the given medicine name. Modifying
	 * the returned bag does NOT affect the library's indexes.
	 *
	 * @param medicineName the exact medicine name to look up
	 * @return a new bag of matching spectrum, or an empty bag if none match
	 * @throws NullPointerException if the medicine name is null
	 */
	public BagInterface<Spectrum> findByMedicine(String medicineName) {
		// Returns a separate bag so callers can modify the results safely.
		LinkedBag<Spectrum> results = new LinkedBag<>();
		LinkedBag<Spectrum> spec = byMedName.get(medicineName);

		if (spec != null) {
			Object[] values = spec.toArray();

			for (int i = 0; i < values.length; i++) {
				results.add((Spectrum) values[i]);
			}
		}
		return results;
	}

	/**
	 * Finds all reference spectrum whose main peaks are within the given range.
	 * Both upper and lower bounds are included.
	 *
	 * @param min the lower bound in inverse centimeters(cm^-1)
	 * @param max the upper bound in inverse centimeters(cm^-1)
	 * @return a new bag of matching spectrum, or an empty bag if none match
	 */
	public BagInterface<Spectrum> findByMainPeak(double min, double max) {
		return byMainPeak.rangeSearch(min, max);
	}

	public static void main(String[] args) {
		// test
		Library library = new Library();

		Spectrum aspirinA = new Spectrum("Aspirin", "Device A");
		aspirinA.addPeak(510.0);

		Spectrum aspirinB = new Spectrum("Aspirin", "Device B");
		aspirinB.addPeak(525.0);

		Spectrum ibuprofen = new Spectrum("Ibuprofen", "Device A");
		ibuprofen.addPeak(510.0);

		library.addSpec(aspirinA.getName(), 510.0, aspirinA);
		library.addSpec(aspirinB.getName(), 525.0, aspirinB);
		library.addSpec(ibuprofen.getName(), 510.0, ibuprofen);

		// Check that one medicine can have multiple reference spectra.
		BagInterface<Spectrum> byName = library.findByMedicine("Aspirin");
		if (byName.getCurrentSize() != 2 || !byName.contains(aspirinA) || !byName.contains(aspirinB)) {
			throw new AssertionError("Expected both Aspirin spectra");
		}

		// Check that an exact peak search includes both spectra at 510.
		BagInterface<Spectrum> byPeak = library.findByMainPeak(510.0, 510.0);
		if (byPeak.getCurrentSize() != 2 || !byPeak.contains(aspirinA) || !byPeak.contains(ibuprofen)) {
			throw new AssertionError("Expected both spectra at 510 cm^-1");
		}

		// Check that missing names and ranges return empty bags.
		if (!library.findByMedicine("Unknown").isEmpty() || !library.findByMainPeak(700.0, 750.0).isEmpty()) {
			throw new AssertionError("Expected empty results");
		}

		// Check that removing a result does not change the library.
		byName.remove(aspirinA);
		if (library.findByMedicine("Aspirin").getCurrentSize() != 2) {
			throw new AssertionError("Removing a result changed the library");
		}

		System.out.println("All Library tests passed.");

	}
}
