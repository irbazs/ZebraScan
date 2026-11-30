package zebrascan.data;

import java.io.IOException;
import java.io.PrintWriter;

import zebrascan.io.SpectrumReader;
import zebrascan.model.Spectrum;

/**
   Makes test scans for the demo: real pills that look like they came
   from another device and fake pills that are missing peaks
*/
public class TestDataGenerator
{
   /** how far Device A reads peaks off from the standard */
   public static final double DEVICE_A_OFFSET = -4.0;

   /** how far Device B reads peaks off from the standard */
   public static final double DEVICE_B_OFFSET = 8.5;

   /** Gets how far a device reads peaks off
       @param device  "Device A", "Device B", or "Standard"
       @return  The offset for that device
       @throws IllegalArgumentException if the device is unknown */
   public static double getOffset(String device)
   {
      if ("Device A".equals(device))
         return DEVICE_A_OFFSET;
      else if ("Device B".equals(device))
         return DEVICE_B_OFFSET;
      else if ("Standard".equals(device))
         return 0.0;
      else
         throw new IllegalArgumentException("Unknown device: " + device);
   } // end getOffset

   /** Makes a copy of a scan as if a given device made it
       @param standard  A scan in the standard format
       @param device    "Device A" or "Device B"
       @return  The same scan, shifted the way that device reads it */
   public static Spectrum toDevice(Spectrum standard, String device)
   {
      if (standard == null)
         throw new IllegalArgumentException("Scan can't be null");
      return standard.shift(getOffset(device), device);
   } // end toDevice

   /** Makes a fake pill by leaving out the first few peaks of a real one, like a pill that is missing its main ingredient
       @param real    The real pill's scan
       @param peaksToRemove  How many peaks to leave out
       @return  A new scan with fewer peaks
       @throws IllegalArgumentException if real is null or peaksToRemove is out of range */
   public static Spectrum makeFake(Spectrum real, int peaksToRemove)
   {
      if (real == null)
         throw new IllegalArgumentException("Scan can't be null");
      if (peaksToRemove < 0 || peaksToRemove >= real.getNumberOfPeaks())
         throw new IllegalArgumentException("peaksToRemove must be from 0 to "
                                            + (real.getNumberOfPeaks() - 1));

      double[] positions = real.getPositions();
      Spectrum fake = new Spectrum(real.getName(), real.getDevice());
      for (int index = peaksToRemove; index < positions.length; index++)
         fake.addPeak(positions[index]);
      return fake;
   } // end makeFake

   /** saves scans to a CSV file, in the same format SpectrumReader reads
       @param spectra   The scans to save
       @param filePath  Where to save, like "data/real_pill.csv"
       @throws IOException if the file can't be written */
   public static void write(Spectrum[] spectra, String filePath) throws IOException
   {
      if (spectra == null)
         throw new IllegalArgumentException("Scans can't be null");

      try (PrintWriter writer = new PrintWriter(filePath))
      {
         writer.println("# name,device,peaks...");
         for (Spectrum spectrum : spectra)
         {
            if (spectrum == null)
               continue;   // skip empty spots in the array

            writer.print(spectrum.getName() + "," + spectrum.getDevice());
            for (double position : spectrum.getPositions())
               writer.print("," + position);
            writer.println();
         } // end for
      } // end try
   } // end write

   /** Makes the demo files from the first medicine in the library
       @param args  Not used
       @throws IOException if a file can't be read or written */
   public static void main(String[] args) throws IOException
   {
      Spectrum[] library = SpectrumReader.read("data/library.csv");
      if (library.length == 0)
      {
         System.out.println("library.csv has no medicines");
         return;
      } // end if

      Spectrum real = toDevice(library[0], "Device B");
      Spectrum fake = makeFake(real, 3);

      write(new Spectrum[] { real }, "data/real_pill.csv");
      write(new Spectrum[] { fake }, "data/fake_pill.csv");
      System.out.println("Made real_pill.csv and fake_pill.csv");
   } // end main
} // end TestDataGenerator