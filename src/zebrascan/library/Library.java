package zebrascan.library;

import zebrascan.adt.*;
import zebrascan.model.Spectrum;

/**
 * Stores reference spectra and indexes them by medicine name and main peak
 * position.
 */
public class Library {

	// Groups the spectrum by medicine name.
	private final DictionaryInterface<String, LinkedBag<Spectrum>> byMedName = new HashedDictionary<>();
	// Indexes the spectrum by main peak.
	private final SearchTreeInterface<Double, Spectrum> byMainPeak = new BinarySearchTree<>();
	// Keeps every registered spectrum available for the matcher.
	private final BagInterface<Spectrum> allSpec = new ArrayBag<>();

	/**
	 * Registers a reference spectrum and indexes its supplied main peak.
	 *
	 * @param medName  the medicine name to use for lookup
	 * @param mainPeak the main peak position in inverse centimeters
	 * @param spectrum the reference spectrum to store
	 * @throws NullPointerException  if the medicine name or spectrum is null
	 * @throws IllegalStateException if the library is full
	 */
	public void addSpec(String medName, double mainPeak, Spectrum spectrum) {
		addByMed(medName, spectrum);
		byMainPeak.insert(mainPeak, spectrum);
	}

	/**
	 * Registers a reference spectrum using the name. Is available for name lookup
	 * and matching.
	 *
	 * @param spectrum the reference spectrum to store
	 * @throws NullPointerException  if the spectrum is null
	 * @throws IllegalStateException if the library is full
	 */
	public void addSpec(Spectrum spectrum) {
		if (spectrum == null) {
			throw new NullPointerException("spectrum");
		}

		addByMed(spectrum.getName(), spectrum);
	}

	/**
	 * Registers a spectrum in the medicine index and the complete collection.
	 *
	 * @param medName  the medicine name to use for lookup
	 * @param spectrum the reference spectrum to store
	 */
	public void addByMed(String medName, Spectrum spectrum) {
		if (spectrum == null) {
			throw new NullPointerException("spectrum");
		}

		LinkedBag<Spectrum> spec = byMedName.get(medName);

		if (!allSpec.add(spectrum)) {
			throw new IllegalStateException("Library is full.");
		}

		if (spec == null) {
			spec = new LinkedBag<>();
			byMedName.put(medName, spec);
		}

		spec.add(spectrum);
	}

	/**
	 * Gets a separate bag for a matcher to use as its reference collection.
	 *
	 * @return a new bag containing every registered reference spectrum
	 */
	public BagInterface<Spectrum> getAllSpec() {
		BagInterface<Spectrum> results = new ArrayBag<>();
		Object[] entries = allSpec.toArray();

		for (int i = 0; i < entries.length; i++) {
			results.add((Spectrum) entries[i]);
		}
		return results;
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

		// Check the new overload with a spectrum that has a peak at 510.
		Spectrum aspirinC = new Spectrum("Aspirin", "Device C");
		aspirinC.addPeak(510.0);
		library.addSpec(aspirinC);

		BagInterface<Spectrum> updatedByName = library.findByMedicine("Aspirin");
		if (updatedByName.getCurrentSize() != 3 || !updatedByName.contains(aspirinC)) {
			throw new AssertionError("Expected three Aspirin spectra");
		} // end if

		// A spectrum is indexed by main peak only when the caller supplies one.
		BagInterface<Spectrum> updatedByPeak = library.findByMainPeak(510.0, 510.0);
		if (updatedByPeak.getCurrentSize() != 2 || updatedByPeak.contains(aspirinC)) {
			throw new AssertionError("Expected only explicitly indexed peaks");
		} // end if

		BagInterface<Spectrum> all = library.getAllSpec();
		if (all.getCurrentSize() != 4 || !all.contains(aspirinA) || !all.contains(aspirinB) || !all.contains(ibuprofen)
				|| !all.contains(aspirinC)) {
			throw new AssertionError("Expected all four reference spectra");
		}

		// The returned bag can be changed independently.
		all.remove(aspirinC);
		if (library.getAllSpec().getCurrentSize() != 4) {
			throw new AssertionError("Removing a result changed the library");
		}

		if (!new Library().getAllSpec().isEmpty()) {
			throw new AssertionError("Expected an empty reference library");
		}

		System.out.println("All Library tests passed.");

	}
}
