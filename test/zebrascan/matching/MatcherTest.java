package zebrascan.matching;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import zebrascan.library.Library;
import zebrascan.model.Spectrum;

/**
   Tests for Matcher, using small made-up spectra
*/
public class MatcherTest
{
   // makes a spectrum with the given peaks
   private static Spectrum make(String name, String device, double... peaks)
   {
      Spectrum spectrum = new Spectrum(name, device);
      for (double peak : peaks)
         spectrum.addPeak(peak);
      return spectrum;
   } // end make

   // makes a library with three medicines
   private static Library makeLibrary()
   {
      Library library = new Library();
      library.addSpec(make("Paracetamol", "Standard", 797, 858, 1236, 1324, 1560, 1611, 1649));
      library.addSpec(make("Aspirin", "Standard", 540, 649, 1043, 1608));
      library.addSpec(make("Ibuprofen", "Standard", 819, 1339, 1457, 1609));
      return library;
   } // end makeLibrary

   @Test
   public void nullLibraryThrows()
   {
      assertThrows(IllegalArgumentException.class, () -> new Matcher(null));
   } // end nullLibraryThrows

   @Test
   public void translateUndoesDeviceShift()
   {
      Spectrum scan = make("Paracetamol", "Device B", 805.5);
      Spectrum standard = Matcher.translate(scan, "Device B");
      assertEquals("Standard", standard.getDevice());
      assertEquals(797.0, standard.getPositions()[0], 0.0001);
   } // end translateUndoesDeviceShift

   @Test
   public void translateUnknownDeviceThrows()
   {
      Spectrum scan = make("X", "Device Z", 500);
      assertThrows(IllegalArgumentException.class, () -> Matcher.translate(scan, "Device Z"));
   } // end translateUnknownDeviceThrows

   @Test
   public void samePeaksScoreOne()
   {
      Spectrum a = make("A", "Standard", 500, 600, 700);
      assertEquals(1.0, Matcher.score(a, a), 0.0001);
   } // end samePeaksScoreOne

   @Test
   public void emptyReferenceScoresZero()
   {
      Spectrum scan = make("A", "Standard", 500);
      Spectrum empty = new Spectrum("B", "Standard");
      assertEquals(0.0, Matcher.score(scan, empty), 0.0001);
   } // end emptyReferenceScoresZero

   @Test
   public void realPillIsReal()
   {
      Matcher matcher = new Matcher(makeLibrary());
      Spectrum scan = make("Paracetamol", "Device B",
                           805.5, 866.5, 1244.5, 1332.5, 1568.5, 1619.5, 1657.5);
      MatchResult[] top = matcher.findTopMatches(Matcher.translate(scan, "Device B"));

      assertEquals("Paracetamol", top[0].getMedName());
      assertEquals(Matcher.REAL, Matcher.getVerdict(top));
   } // end realPillIsReal

   @Test
   public void untranslatedPillIsUnknown()
   {
      Matcher matcher = new Matcher(makeLibrary());
      Spectrum scan = make("Paracetamol", "Device B",
                           805.5, 866.5, 1244.5, 1332.5, 1568.5, 1619.5, 1657.5);
      assertEquals(Matcher.UNKNOWN, Matcher.getVerdict(matcher.findTopMatches(scan)));
   } // end untranslatedPillIsUnknown

   @Test
   public void missingPeaksIsPossiblyFake()
   {
      Matcher matcher = new Matcher(makeLibrary());
      Spectrum scan = make("Paracetamol", "Device B", 1332.5, 1568.5, 1619.5, 1657.5);
      MatchResult[] top = matcher.findTopMatches(Matcher.translate(scan, "Device B"));
      assertEquals(Matcher.POSSIBLY_FAKE, Matcher.getVerdict(top));
   } // end missingPeaksIsPossiblyFake

   @Test
   public void heapAndSortGiveSameOrder()
   {
      Matcher matcher = new Matcher(makeLibrary());
      Spectrum scan = make("Aspirin", "Standard", 540, 649, 1043, 1608);
      MatchResult[] top = matcher.findTopMatches(scan);
      MatchResult[] all = matcher.rankAll(scan);

      assertEquals(3, top.length);
      for (int index = 0; index < top.length; index++)
         assertEquals(all[index].getScore(), top[index].getScore(), 0.0001);
   } // end heapAndSortGiveSameOrder

   @Test
   public void emptyLibraryIsUnknown()
   {
      Matcher matcher = new Matcher(new Library());
      MatchResult[] top = matcher.findTopMatches(make("A", "Standard", 500));
      assertEquals(0, top.length);
      assertEquals(Matcher.UNKNOWN, Matcher.getVerdict(top));
   } // end emptyLibraryIsUnknown

   @Test
   public void nullScanThrows()
   {
      Matcher matcher = new Matcher(makeLibrary());
      assertThrows(IllegalArgumentException.class, () -> matcher.findTopMatches(null));
   } // end nullScanThrows
   
   @Test
   public void labelMatchesIsReal()
   {
         Matcher matcher = new Matcher(makeLibrary());
         Spectrum scan = make("Paracetamol", "Standard", 797, 858, 1236, 1324, 1560, 1611, 1649);
         MatchResult label = matcher.checkLabel(scan, "Paracetamol");
         assertEquals(1.0, label.getScore(), 0.0001);
         assertEquals(Matcher.REAL,
                      Matcher.getLabelVerdict(label, matcher.findTopMatches(scan)));
   } // end labelMatchesIsReal

      @Test
      public void wrongLabelIsPossiblyFake()
      {
         Matcher matcher = new Matcher(makeLibrary());
         Spectrum scan = make("Paracetamol", "Standard", 797, 858, 1236, 1324, 1560, 1611, 1649);
         MatchResult label = matcher.checkLabel(scan, "Aspirin");
         assertEquals(Matcher.POSSIBLY_FAKE,
                      Matcher.getLabelVerdict(label, matcher.findTopMatches(scan)));
      } // end wrongLabelIsPossiblyFake

      @Test
      public void labelNotInLibraryIsUnknown()
      {
         Matcher matcher = new Matcher(makeLibrary());
         Spectrum scan = make("A", "Standard", 500);
         assertNull(matcher.checkLabel(scan, "Vitamin C"));
         assertEquals(Matcher.UNKNOWN,
                      Matcher.getLabelVerdict(null, matcher.findTopMatches(scan)));
      } // end labelNotInLibraryIsUnknown
} // end MatcherTest

