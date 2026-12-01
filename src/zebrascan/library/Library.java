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
	// Keeps every registered spectrum available for the matcher.
	private final BagInterface<Spectrum> allSpec = new ArrayBag<>();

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
	private void addByMed(String medName, Spectrum spectrum) {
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

}
