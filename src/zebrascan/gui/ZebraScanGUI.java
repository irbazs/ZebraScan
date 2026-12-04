package zebrascan.gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Cursor;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.io.IOException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

import zebrascan.io.SpectrumReader;
import zebrascan.library.Library;
import zebrascan.matching.MatchResult;
import zebrascan.matching.Matcher;
import zebrascan.model.Spectrum;

/**
   The ZebraScan window. Load a scan, pick its device, translate it to the
   standard format, and check it against the library of real medicines
*/
public class ZebraScanGUI extends JFrame
{
   private static final long serialVersionUID = 1L;

   /** Where the library of real medicines is kept */
   public static final String LIBRARY_FILE = "data/library.csv";

   private static final String[] DEVICES = { "Device A", "Device B", Matcher.STANDARD };
   private static final String NO_LABEL = "(no label)";
   private static final int TIMING_RUNS = 3;
   
   // names of the two pages in the window
   private static final String WELCOME_PAGE = "welcome";
   private static final String GUIDE_PAGE = "guide";
   private static final String MAIN_PAGE = "main";

   private static final Color REAL_COLOR = new Color(30, 130, 60);
   private static final Color FAKE_COLOR = new Color(200, 110, 0);
   private static final Color UNKNOWN_COLOR = Color.GRAY;

   private final Library library;
   private final Matcher matcher;
   private int librarySize;

   private Spectrum originalScan;   // the scan as it was loaded
   private Spectrum currentScan;    // the scan we check (translated or not)

   private final JButton loadButton = new JButton("Load scan");
   private final JComboBox<String> deviceBox = new JComboBox<>(DEVICES);
   private final JComboBox<String> labelBox = new JComboBox<>();
   private final JButton translateButton = new JButton("Translate");
   private final JButton checkButton = new JButton("Check");
   private final JButton speedButton = new JButton("Speed chart");
   private final JButton guideButton = new JButton("Guide");

   private final JLabel scanLabel = new JLabel("No scan loaded");
   private final JLabel verdictLabel = new JLabel("-", JLabel.CENTER);
   private final JLabel scoreLabel = new JLabel(" ", JLabel.CENTER);
   private final JTextArea topArea = new JTextArea(6, 22);
   private final JTextArea allArea = new JTextArea(6, 22);
   private final SpectrumPanel spectrumPanel = new SpectrumPanel();
   private final CardLayout pages = new CardLayout();   // switches between the two pages

   /** Makes the window and loads the library */
   public ZebraScanGUI()
   {
      super("ZebraScan - Zero fake medicines");
      library = new Library();
      matcher = new Matcher(library);
      loadLibrary();
      fillLabelBox();

      buildLayout();
      addListeners();
      updateButtons();

      setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      setSize(900, 560);
      setLocationRelativeTo(null);
   } // end constructor

   // reads the library file. Shows an error and keeps an empty library if it fails
   private void loadLibrary()
   {
      try
      {
         Spectrum[] spectra = SpectrumReader.read(LIBRARY_FILE);
         for (Spectrum spectrum : spectra)
         {
            library.addSpec(spectrum);
            librarySize++;
         } // end for
      }
      catch (IOException | RuntimeException e)
      {
         showError("Could not read the library file " + LIBRARY_FILE + ":\n" + e.getMessage()
                   + "\n\nThe app will open with an empty library.");
      } // end try

      if (librarySize == 0)
         showError("The library is empty, so every check will say Unknown.\n"
                   + "Make sure " + LIBRARY_FILE + " exists and has medicines in it.");
   } // end loadLibrary

   // puts "(no label)" and each medicine name once into the label dropdown
   private void fillLabelBox()
   {
      labelBox.addItem(NO_LABEL);
      Object[] spectra = library.getAllSpec().toArray();
      for (int index = 0; index < spectra.length; index++)
      {
         String name = ((Spectrum) spectra[index]).getName();
         if (!isInLabelBox(name))
            labelBox.addItem(name);
      } // end for
   } // end fillLabelBox

   // checks if a name is already in the label dropdown
   private boolean isInLabelBox(String name)
   {
      for (int index = 0; index < labelBox.getItemCount(); index++)
      {
         if (labelBox.getItemAt(index).equals(name))
            return true;
      } // end for
      return false;
   } // end isInLabelBox

   // puts all the parts in the window
   private void buildLayout()
   {
      // top: the buttons in the order of the three steps
      JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
      controls.add(loadButton);
      controls.add(new JLabel("Device:"));
      controls.add(deviceBox);
      controls.add(translateButton);
      controls.add(new JLabel("Label says:"));
      controls.add(labelBox);
      controls.add(checkButton);
      controls.add(speedButton);
      controls.add(guideButton);

      JPanel top = new JPanel(new GridLayout(2, 1));
      top.add(controls);
      scanLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
      top.add(scanLabel);

      // center: the picture of the peaks
      spectrumPanel.setBorder(BorderFactory.createTitledBorder(
         "Peaks (red = scan, blue = best match)"));

      // right: the verdict and the top 5
      verdictLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26));
      verdictLabel.setOpaque(true);
      verdictLabel.setForeground(Color.WHITE);
      verdictLabel.setBackground(UNKNOWN_COLOR);
      verdictLabel.setPreferredSize(new Dimension(260, 60));

      topArea.setEditable(false);
      topArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
      allArea.setEditable(false);
      allArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));

      JPanel result = new JPanel(new BorderLayout(5, 5));
      result.setBorder(BorderFactory.createTitledBorder("Result"));
      JPanel verdictPanel = new JPanel(new BorderLayout());
      verdictPanel.add(verdictLabel, BorderLayout.CENTER);
      verdictPanel.add(scoreLabel, BorderLayout.SOUTH);
      result.add(verdictPanel, BorderLayout.NORTH);
      JTabbedPane tabs = new JTabbedPane();
      tabs.addTab("Top " + Matcher.TOP_COUNT + " (heap)", new JScrollPane(topArea));
      tabs.addTab("All (selection sort)", new JScrollPane(allArea));
      result.add(tabs, BorderLayout.CENTER);

      JLabel status = new JLabel("Library: " + librarySize + " medicines from " + LIBRARY_FILE);
      status.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 0));

      JPanel mainPage = new JPanel(new BorderLayout(5, 5));
      mainPage.add(top, BorderLayout.NORTH);
      mainPage.add(spectrumPanel, BorderLayout.CENTER);
      mainPage.add(result, BorderLayout.EAST);
      mainPage.add(status, BorderLayout.SOUTH);
      // welcome page -> Start -> guide page -> Start checking -> main page
      setLayout(pages);
      add(new WelcomePanel(this::showGuidePage), WELCOME_PAGE);
      add(new GuidePanel(this::showWelcomePage, this::showMainPage), GUIDE_PAGE);
      add(mainPage, MAIN_PAGE);
      pages.show(getContentPane(), WELCOME_PAGE);
   } // end buildLayout

   /** Shows the welcome page */
   public void showWelcomePage()
   {
      pages.show(getContentPane(), WELCOME_PAGE);
   } // end showWelcomePage

   /** Shows the guide page */
   public void showGuidePage()
   {
      pages.show(getContentPane(), GUIDE_PAGE);
   } // end showGuidePage
   

   /** Shows the main page where scans are checked */
   public void showMainPage()
   {
      pages.show(getContentPane(), MAIN_PAGE);
   } // end showMainPage
   
   /** Shows the main page where scans are checked */
   // connects each button to its method
   private void addListeners()
   {
      loadButton.addActionListener(e -> loadScan());
      translateButton.addActionListener(e -> translateScan());
      checkButton.addActionListener(e -> runMatch());
      speedButton.addActionListener(e -> showSpeedChart());
      guideButton.addActionListener(e -> showGuidePage());
   } // end addListeners

   /** Lets the user pick a CSV file and loads the first scan in it */
   public void loadScan()
   {
      JFileChooser chooser = new JFileChooser("data");
      if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION)
         return;

      try
      {
         Spectrum[] spectra = SpectrumReader.read(chooser.getSelectedFile().getPath());
         if (spectra.length == 0)
         {
            showError("That file has no scans in it.");
            return;
         } // end if

         originalScan = spectra[0];
         currentScan = originalScan;
         deviceBox.setSelectedItem(originalScan.getDevice());  // ignored if not in the list
         labelBox.setSelectedItem(originalScan.getName());     // the name in the file is the label
         clearResult();
         spectrumPanel.setSpectra(currentScan, null);
         scanLabel.setText("Loaded: " + currentScan);
      }
      catch (IOException | RuntimeException e)
      {
         showError("Could not read the file:\n" + e.getMessage()
                   + "\n\nPick a CSV file like data/real_pill.csv.");
      } // end try
      updateButtons();
   } // end loadScan

   /** Translates the loaded scan from the chosen device into the standard format */
   public void translateScan()
   {
      if (originalScan == null)
         return;

      String device = (String) deviceBox.getSelectedItem();
      try
      {
         currentScan = Matcher.translate(originalScan, device);
         clearResult();
         spectrumPanel.setSpectra(currentScan, null);
         scanLabel.setText("Translated from " + device + ": " + currentScan);
      }
      catch (IllegalArgumentException e)
      {
         showError(e.getMessage());
      } // end try
      updateButtons();
   } // end translateScan

   /** Checks the current scan against the library and shows the verdict,
       the top 5 (from the heap) and every result (from selection sort) */
   public void runMatch()
   {
      if (currentScan == null)
         return;

      try
      {
         MatchResult[] top = matcher.findTopMatches(currentScan);
         MatchResult[] all = matcher.rankAll(currentScan);

         // if we know what the label says, check that medicine with the hash table
         String label = (String) labelBox.getSelectedItem();
         MatchResult labelResult = null;
         String verdict;
         if (label == null || NO_LABEL.equals(label))
            verdict = Matcher.getVerdict(top);
         else
         {
            labelResult = matcher.checkLabel(currentScan, label);
            verdict = Matcher.getLabelVerdict(labelResult, top);
         } // end if

         showVerdict(verdict);
         topArea.setText(listResults(top));
         allArea.setText(listResults(all));

         if (top.length == 0)
         {
            scoreLabel.setText("The library is empty");
            spectrumPanel.setSpectra(currentScan, null);
         }
         else if (labelResult != null)
         {
            scoreLabel.setText("Label " + labelResult + ", best match " + top[0]);
            spectrumPanel.setSpectra(currentScan, findReference(label));
         }
         else
         {
            scoreLabel.setText("Best match: " + top[0]);
            spectrumPanel.setSpectra(currentScan, findReference(top[0].getMedName()));
         } // end if
      }
      catch (RuntimeException e)
      {
         showError("Something went wrong while checking:\n" + e.getMessage());
      } // end try
   } // end runMatch

   // shows the verdict with its color
   private void showVerdict(String verdict)
   {
      verdictLabel.setText(verdict);
      if (Matcher.REAL.equals(verdict))
         verdictLabel.setBackground(REAL_COLOR);
      else if (Matcher.POSSIBLY_FAKE.equals(verdict))
         verdictLabel.setBackground(FAKE_COLOR);
      else
         verdictLabel.setBackground(UNKNOWN_COLOR);
   } // end showVerdict

   // makes a numbered list of results, one per line
   private static String listResults(MatchResult[] results)
   {
      StringBuilder text = new StringBuilder();
      for (int index = 0; index < results.length; index++)
         text.append(index + 1).append(". ").append(results[index]).append("\n");
      return text.toString();
   } // end listResults

   // gets the library spectrum for a medicine, or null if there is none
   private Spectrum findReference(String medName)
   {
      Object[] found = library.findByMedicine(medName).toArray();
      if (found.length == 0)
         return null;
      return (Spectrum) found[0];
   } // end findReference

   // clears the verdict and the top 5
   private void clearResult()
   {
      verdictLabel.setText("-");
      verdictLabel.setBackground(UNKNOWN_COLOR);
      scoreLabel.setText(" ");
      topArea.setText("");
   } // end clearResult

   // turns buttons on and off so the user can only do steps that make sense
   private void updateButtons()
   {
      boolean hasScan = originalScan != null;
      deviceBox.setEnabled(hasScan);
      labelBox.setEnabled(hasScan);
      translateButton.setEnabled(hasScan);
      checkButton.setEnabled(hasScan);
   } // end updateButtons

   private void showError(String message)
   {
      JOptionPane.showMessageDialog(this, message, "ZebraScan", JOptionPane.ERROR_MESSAGE);
   } // end showError

   /** Makes test libraries of growing size and times the real matcher:
       findTopMatches (max heap, top 5) against rankAll (selection sort, all results).
       The test medicines are made up in memory, so no extra data files are needed */
   public void showSpeedChart()
   {
      int[] sizes = { 1000, 2000, 3000, 4000, 5000, 6000, 7000, 8000 };
      double[] heapMs = new double[sizes.length];
      double[] sortMs = new double[sizes.length];

      setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
      try
      {
         Spectrum scan = makeRandomSpectrum("Test scan");

         // warm up a few times so the timings are not slowed down by Java starting up
         Matcher warmUp = new Matcher(makeRandomLibrary(sizes[0]));
         for (int count = 0; count < 5; count++)
         {
            warmUp.findTopMatches(scan);
            warmUp.rankAll(scan);
         } // end for

         for (int index = 0; index < sizes.length; index++)
         {
            Matcher testMatcher = new Matcher(makeRandomLibrary(sizes[index]));
            heapMs[index] = Double.MAX_VALUE;
            sortMs[index] = Double.MAX_VALUE;

            // run each one a few times and keep the fastest, so one slow run doesn't spoil the chart
            for (int run = 0; run < TIMING_RUNS; run++)
            {
               long start = System.nanoTime();
               testMatcher.findTopMatches(scan);
               heapMs[index] = Math.min(heapMs[index], (System.nanoTime() - start) / 1_000_000.0);

               start = System.nanoTime();
               testMatcher.rankAll(scan);
               sortMs[index] = Math.min(sortMs[index], (System.nanoTime() - start) / 1_000_000.0);
            } // end for
         } // end for
      }
      catch (RuntimeException e)
      {
         showError("The speed test failed:\n" + e.getMessage());
         return;
      }
      finally
      {
         setCursor(Cursor.getDefaultCursor());
      } // end try

      JDialog dialog = new JDialog(this, "Speed: max heap top 5 vs selection sort", true);
      dialog.add(new SpeedChartPanel(sizes, heapMs, sortMs));
      dialog.setSize(640, 440);
      dialog.setLocationRelativeTo(this);
      dialog.setVisible(true);
   } // end showSpeedChart

   // makes a library of n made-up medicines
   private static Library makeRandomLibrary(int n)
   {
      Library testLibrary = new Library();
      for (int index = 0; index < n; index++)
         testLibrary.addSpec(makeRandomSpectrum("Test medicine " + index));
      return testLibrary;
   } // end makeRandomLibrary

   // makes a made-up spectrum with 4 to 8 peaks between 400 and 1800
   private static Spectrum makeRandomSpectrum(String name)
   {
      Spectrum spectrum = new Spectrum(name, Matcher.STANDARD);
      int peaks = 4 + (int) (Math.random() * 5);
      for (int count = 0; count < peaks; count++)
         spectrum.addPeak(400 + Math.random() * 1400);
      return spectrum;
   } // end makeRandomSpectrum

   /**
      Draws the scan's peaks (red, pointing up) and the best match's peaks
      (blue, pointing down) on the same axis so you can see if they line up
   */
   private static class SpectrumPanel extends JPanel
   {
      private static final long serialVersionUID = 1L;
      private static final double MIN_X = 400;
      private static final double MAX_X = 1800;

      private Spectrum scan;
      private Spectrum reference;

      /** Shows new spectra
          @param scan       The scan, or null for none
          @param reference  The best match, or null for none */
      public void setSpectra(Spectrum scan, Spectrum reference)
      {
         this.scan = scan;
         this.reference = reference;
         repaint();
      } // end setSpectra

      @Override
      protected void paintComponent(Graphics g)
      {
         super.paintComponent(g);
         Graphics2D g2 = (Graphics2D) g;
         g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

         int left = 40;
         int right = getWidth() - 20;
         int middle = getHeight() / 2;
         int barHeight = getHeight() / 2 - 50;

         if (scan == null)
         {
            g2.setColor(Color.GRAY);
            g2.drawString("Load a scan to see its peaks", left, middle);
            return;
         } // end if

         // axis with tick marks every 200 cm^-1
         g2.setColor(Color.DARK_GRAY);
         g2.drawLine(left, middle, right, middle);
         for (int x = (int) MIN_X; x <= MAX_X; x += 200)
         {
            int px = toPixel(x, left, right);
            g2.drawLine(px, middle - 4, px, middle + 4);
            g2.drawString(String.valueOf(x), px - 14, getHeight() - 12);
         } // end for
         g2.drawString("cm^-1", right - 40, getHeight() - 28);

         g2.setStroke(new BasicStroke(3));
         g2.setColor(Color.RED);
         for (double position : scan.getPositions())
         {
            int px = toPixel(position, left, right);
            g2.drawLine(px, middle, px, middle - barHeight);
         } // end for

         if (reference != null)
         {
            g2.setColor(Color.BLUE);
            for (double position : reference.getPositions())
            {
               int px = toPixel(position, left, right);
               g2.drawLine(px, middle, px, middle + barHeight);
            } // end for
         } // end if
      } // end paintComponent

      // changes a peak position into an x pixel
      private static int toPixel(double position, int left, int right)
      {
         double clamped = Math.max(MIN_X, Math.min(MAX_X, position));
         return left + (int) ((clamped - MIN_X) / (MAX_X - MIN_X) * (right - left));
      } // end toPixel
   } // end SpectrumPanel

   /** Draws a line chart of the two timing results */
   private static class SpeedChartPanel extends JPanel
   {
      private static final long serialVersionUID = 1L;
      private final int[] sizes;
      private final double[] heapMs;
      private final double[] sortMs;

      /** Makes a chart
          @param sizes   The number of results for each point
          @param heapMs  Heap times in milliseconds
          @param sortMs  Selection sort times in milliseconds */
      public SpeedChartPanel(int[] sizes, double[] heapMs, double[] sortMs)
      {
         this.sizes = sizes;
         this.heapMs = heapMs;
         this.sortMs = sortMs;
      } // end constructor

      @Override
      protected void paintComponent(Graphics g)
      {
         super.paintComponent(g);
         Graphics2D g2 = (Graphics2D) g;
         g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

         int left = 70;
         int right = getWidth() - 30;
         int top = 40;
         int bottom = getHeight() - 60;

         double maxMs = 0.001;
         for (int index = 0; index < sizes.length; index++)
            maxMs = Math.max(maxMs, Math.max(heapMs[index], sortMs[index]));
         int maxSize = sizes[sizes.length - 1];

         g2.setColor(Color.DARK_GRAY);
         g2.drawLine(left, bottom, right, bottom);
         g2.drawLine(left, bottom, left, top);
         g2.drawString("number of medicines in the library", (left + right) / 2 - 50, bottom + 40);
         g2.drawString("ms", left - 30, top - 10);
         g2.drawString(String.format("%.1f", maxMs), left - 45, top + 5);
         g2.drawString("0", left - 15, bottom + 5);
         for (int size : sizes)
         {
            int px = left + (int) ((double) size / maxSize * (right - left));
            g2.drawString(String.valueOf(size), px - 15, bottom + 18);
         } // end for

         drawLine(g2, sortMs, maxMs, maxSize, left, right, top, bottom, Color.RED);
         drawLine(g2, heapMs, maxMs, maxSize, left, right, top, bottom, new Color(30, 130, 60));

         g2.setColor(Color.RED);
         g2.drawString("rankAll: selection sort, all results  O(n^2)", left + 20, top + 10);
         g2.setColor(new Color(30, 130, 60));
         g2.drawString("findTopMatches: max heap, top " + Matcher.TOP_COUNT + "  O(n log n)", left + 20, top + 28);
      } // end paintComponent

      // draws one line of the chart
      private void drawLine(Graphics2D g2, double[] times, double maxMs, int maxSize,
                            int left, int right, int top, int bottom, Color color)
      {
         g2.setColor(color);
         g2.setStroke(new BasicStroke(2));
         int prevX = left;
         int prevY = bottom;
         for (int index = 0; index < sizes.length; index++)
         {
            int px = left + (int) ((double) sizes[index] / maxSize * (right - left));
            int py = bottom - (int) (times[index] / maxMs * (bottom - top));
            g2.drawLine(prevX, prevY, px, py);
            g2.fillOval(px - 3, py - 3, 6, 6);
            prevX = px;
            prevY = py;
         } // end for
      } // end drawLine
   } // end SpeedChartPanel

   /** Starts the app
       @param args  Not used */
   public static void main(String[] args)
   {
      SwingUtilities.invokeLater(() -> new ZebraScanGUI().setVisible(true));
   } // end main
} // end ZebraScanGUI