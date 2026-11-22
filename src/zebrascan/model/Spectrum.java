package zebrascan.model;

import zebrascan.adt.ArrayBag;
import zebrascan.adt.BagInterface;

/**
1 scan of a pill: its name, which device made it, and where its peaks are (in cm^-1)
*/
public class Spectrum
{
   /** Peaks closer than this are treated as the same peak */
   public static final double BIN_SIZE = 5.0;

   private final String name;
   private final String device;
   private final BagInterface<Double> positions;

   /** Makes an empty spectrum
       @param name    The medicine or sample name
       @param device  The device that made the scan
       @throws IllegalArgumentException if name or device is null or empty */
   public Spectrum(String name, String device)
   {
      if (name == null || name.isBlank() || device == null || device.isBlank())
         throw new IllegalArgumentException("Name and device can't be empty");

      this.name = name;
      this.device = device;
      positions = new ArrayBag<>();
   } // end constructor

   /** Gets the name
       @return  The medicine or sample name */
   public String getName()
   {
      return name;
   } // end getName

   /** Gets the device
       @return  The device that made the scan */
   public String getDevice()
   {
      return device;
   } // end getDevice

   /** Adds a peak
       @param position  where the peak is
       @return  True if added, false if the position is negative */
   public boolean addPeak(double position)
   {
      if (position < 0)
         return false;
      return positions.add(position);
   } // end addPeak

   /** gets how many peaks the scan has
       @return  The number of peaks */
   public int getNumberOfPeaks()
   {
      return positions.getCurrentSize();
   } // end getNumberOfPeaks

   /** gets the peak positions
       @return  A new array with the positions */
   public double[] getPositions()
   {
      Object[] items = positions.toArray();
      double[] result = new double[items.length];
      for (int index = 0; index < items.length; index++)
         result[index] = (Double) items[index];
      return result;
   } // end getPositions

   /** gets the peaks as bin numbers, so close peaks count as the same
   @return  A new bag of bin numbers */
   public BagInterface<Integer> getBins()
   {
      BagInterface<Integer> bins = new ArrayBag<>();
      for (double position : getPositions())
         bins.add(toBin(position));
      return bins;
   } // end getBins

   /** makes a new spectrum with every peak moved by the same amount
       this spectrum does not change
       @param amount     how far to move each peak (can be negative)
       @param newDevice  the device name for the new spectrum
       @return  the shifted spectrum. Peaks that would go below 0 are left out */
   public Spectrum shift(double amount, String newDevice)
   {
      Spectrum result = new Spectrum(name, newDevice);
      for (double position : getPositions())
         result.addPeak(position + amount);   // addPeak skips negatives
      return result;
   } // end shift

   /** rounds a peak position to its bin number
       @param position  where the peak is
       @return  The bin number */
   public static int toBin(double position)
   {
      return (int) Math.round(position / BIN_SIZE);
   } // end toBin

   /** gives a short description for the GUI
       @return  For example "Paracetamol (Device B, 14 peaks)" */
   @Override
   public String toString()
   {
      return name + " (" + device + ", " + getNumberOfPeaks() + " peaks)";
   } // end toString
} // end Spectrum