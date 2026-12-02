package zebrascan.matching;

import zebrascan.adt.BagInterface;
import zebrascan.adt.MaxHeap;
import zebrascan.adt.PriorityQueueInterface;
import zebrascan.data.TestDataGenerator;
import zebrascan.library.Library;
import zebrascan.model.Spectrum;

/**
   Compares a scan with every medicine in the library, keeps the top
   matches with a max heap, and decides if the pill is real, possibly fake,
   or unknown
*/
public class Matcher
{
   /** A best score at or above this means the pill is real */
   public static final double REAL_THRESHOLD = 0.8;

   /** A best score at or above this (but below REAL_THRESHOLD) means possibly fake */
   public static final double FAKE_THRESHOLD = 0.4;

   /** How many top matches to keep */
   public static final int TOP_COUNT = 5;

   public static final String REAL = "Real";
   public static final String POSSIBLY_FAKE = "Possibly fake";
   public static final String UNKNOWN = "Unknown";

   /** The device name for scans in the standard format */
   public static final String STANDARD = "Standard";

   private final Library library;

   /** Makes a matcher that compares scans with a library
       @param library  The library of real medicines
       @throws IllegalArgumentException if library is null */
   public Matcher(Library library)
   {
      if (library == null)
         throw new IllegalArgumentException("Library can't be null");
      this.library = library;
   } // end constructor

   /** Translates a scan into the standard format by undoing its device's shift
       @param scan        The scan to translate
       @param fromDevice  The device that made the scan, like "Device B"
       @return  A new scan in the standard format (the same scan if it is already standard)
       @throws IllegalArgumentException if scan is null or the device is unknown */
   public static Spectrum translate(Spectrum scan, String fromDevice)
   {
      if (scan == null)
         throw new IllegalArgumentException("Scan can't be null");
      if (STANDARD.equals(fromDevice))
         return scan;

      double offset = TestDataGenerator.getOffset(fromDevice); // throws if unknown
      return scan.shift(-offset, STANDARD);
   } // end translate

   /** Scores how well a scan matches one reference medicine.
       The score is the part of the reference's peaks that the scan also has
       @param scan       The scan to check
       @param reference  A real medicine from the library
       @return  A score from 0.0 (no shared peaks) to 1.0 (has every peak)
       @throws IllegalArgumentException if scan or reference is null */
   public static double score(Spectrum scan, Spectrum reference)
   {
      if (scan == null || reference == null)
         throw new IllegalArgumentException("Scans can't be null");
      if (reference.getNumberOfPeaks() == 0)
         return 0.0;

      // Remove each shared bin from the scan's bag, so a scan peak
      // can only be counted once
      BagInterface<Integer> scanBins = scan.getBins();
      Object[] referenceBins = reference.getBins().toArray();

      int shared = 0;
      for (int index = 0; index < referenceBins.length; index++)
      {
         if (scanBins.remove((Integer) referenceBins[index]))
            shared++;
      } // end for

      return (double) shared / reference.getNumberOfPeaks();
   } // end score

   /** Finds the best matches using the max heap
       @param scan  The scan to check (should already be translated)
       @return  Up to TOP_COUNT results, best first (empty if the library is empty)
       @throws IllegalArgumentException if scan is null */
   public MatchResult[] findTopMatches(Spectrum scan)
   {
      if (scan == null)
         throw new IllegalArgumentException("Scan can't be null");

      PriorityQueueInterface<MatchResult> heap = new MaxHeap<>();
      Object[] references = library.getAllSpec().toArray();
      for (int index = 0; index < references.length; index++)
      {
         Spectrum reference = (Spectrum) references[index];
         heap.add(new MatchResult(reference.getName(), score(scan, reference)));
      } // end for

      int count = Math.min(TOP_COUNT, heap.getSize());
      MatchResult[] top = new MatchResult[count];
      for (int index = 0; index < count; index++)
         top[index] = heap.remove();   // remove gives the biggest score first
      return top;
   } // end findTopMatches

   /** Scores every medicine and sorts all of them with selection sort.
       Gives the same order as findTopMatches but for every result,
       so we can compare the speed of the two ways
       @param scan  The scan to check (should already be translated)
       @return  Every result, best first (empty if the library is empty)
       @throws IllegalArgumentException if scan is null */
   public MatchResult[] rankAll(Spectrum scan)
   {
      if (scan == null)
         throw new IllegalArgumentException("Scan can't be null");

      Object[] references = library.getAllSpec().toArray();
      MatchResult[] results = new MatchResult[references.length];
      for (int index = 0; index < references.length; index++)
      {
         Spectrum reference = (Spectrum) references[index];
         results[index] = new MatchResult(reference.getName(), score(scan, reference));
      } // end for

      SortArray.selectionSort(results);
      return results;
   } // end rankAll

   /** Scores a scan against the medicine its label says it is.
   Uses the library's hash table (findByMedicine) to find that medicine fast
   @param scan     The scan to check (should already be translated)
   @param medName  The medicine name on the label
   @return  The best score for that medicine, or null if it is not in the library
   @throws IllegalArgumentException if scan or medName is null */
public MatchResult checkLabel(Spectrum scan, String medName)
{
  if (scan == null || medName == null)
     throw new IllegalArgumentException("Scan and medicine name can't be null");

  Object[] references = library.findByMedicine(medName).toArray();
  if (references.length == 0)
     return null;

  double best = 0.0;
  for (int index = 0; index < references.length; index++)
     best = Math.max(best, score(scan, (Spectrum) references[index]));
  return new MatchResult(medName, best);
} // end checkLabel

/** Decides the verdict when we know what the label says.
   If the pill matches its label it is real. If it only partly matches,
   or it clearly matches a different medicine, it is possibly fake
   @param labelResult  The result from checkLabel (null if the label is not in the library)
   @param topMatches   The results from findTopMatches, best first
   @return  REAL, POSSIBLY_FAKE, or UNKNOWN */
public static String getLabelVerdict(MatchResult labelResult, MatchResult[] topMatches)
{
  if (labelResult == null)
     return UNKNOWN;

  double labelScore = labelResult.getScore();
  if (labelScore >= REAL_THRESHOLD)
     return REAL;
  if (labelScore >= FAKE_THRESHOLD)
     return POSSIBLY_FAKE;

  // the label doesn't match, but the pill is clearly some other medicine
  if (REAL.equals(getVerdict(topMatches)))
     return POSSIBLY_FAKE;
  return UNKNOWN;
} // end getLabelVerdict

/** Decides if a pill is real, possibly fake, or unknown from its top matches
   @param topMatches  The results from findTopMatches, best first
   @return  REAL, POSSIBLY_FAKE, or UNKNOWN */
public static String getVerdict(MatchResult[] topMatches)
{
  if (topMatches == null || topMatches.length == 0 || topMatches[0] == null)
     return UNKNOWN;

  double best = topMatches[0].getScore();
  if (best >= REAL_THRESHOLD)
     return REAL;
  else if (best >= FAKE_THRESHOLD)
     return POSSIBLY_FAKE;
  else
     return UNKNOWN;
} // end getVerdict
} // end Matcher