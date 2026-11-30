package zebrascan.io;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

import zebrascan.adt.ArrayBag;
import zebrascan.adt.BagInterface;
import zebrascan.model.Spectrum;

/**
   reads spectra from a CSV file
   each line is: name,device,peak1,peak2,...
   lines that start with # are comments and get skipped
*/
public class SpectrumReader
{
   /** reads all the spectra in a file
       @param filePath  The path to the CSV file, like "data/library.csv"
       @return  an array with the spectra in the file (empty if none)
       @throws IOException if the file can't be found or read */
   public static Spectrum[] read(String filePath) throws IOException
   {
      BagInterface<Spectrum> spectra = new ArrayBag<>();

      try (BufferedReader reader = new BufferedReader(new FileReader(filePath)))
      {
         String line;
         while ((line = reader.readLine()) != null)
         {
            Spectrum spectrum = parseLine(line);
            if (spectrum != null)
               spectra.add(spectrum);
         } // end while
      } // end try

      Object[] items = spectra.toArray();
      Spectrum[] result = new Spectrum[items.length];
      for (int index = 0; index < items.length; index++)
         result[index] = (Spectrum) items[index];
      return result;
   } // end read

   // turns one line into a spectrum
   // returns null if the line is empty, a comment, or broken
   private static Spectrum parseLine(String line)
   {
      line = line.trim();
      if (line.isEmpty() || line.startsWith("#"))
         return null;

      String[] parts = line.split(",");
      if (parts.length < 3)   // needs a name, a device, and at least one peak
         return null;

      String name = parts[0].trim();
      String device = parts[1].trim();
      if (name.isEmpty() || device.isEmpty())
         return null;

      Spectrum spectrum = new Spectrum(name, device);
      for (int index = 2; index < parts.length; index++)
      {
         try
         {
            spectrum.addPeak(Double.parseDouble(parts[index].trim()));
         }
         catch (NumberFormatException e)
         {
            return null;   // a peak isn't a number, so skip the whole line
         } // end try
      } // end for
      return spectrum;
   } // end parseLine
} // end SpectrumReader