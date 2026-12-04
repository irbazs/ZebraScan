package zebrascan.gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import zebrascan.matching.Matcher;

/**
   The guide page. Explains what a Raman fingerprint is, the three steps,
   how to read the result, and which demo files to try
*/
public class GuidePanel extends JPanel
{
   private static final long serialVersionUID = 1L;

   private static final Color CARD_COLOR = new Color(246, 246, 248);
   private static final Color BORDER_COLOR = new Color(220, 220, 225);
   private static final Color TEXT_COLOR = new Color(40, 40, 40);
   private static final Color REAL_COLOR = new Color(30, 130, 60);
   private static final Color FAKE_COLOR = new Color(200, 110, 0);
   private static final Color UNKNOWN_COLOR = Color.GRAY;

   /** Makes the guide page
       @param onBack   What to do when Back is clicked
       @param onStart  What to do when Start checking is clicked
       @throws IllegalArgumentException if onBack or onStart is null */
   public GuidePanel(Runnable onBack, Runnable onStart)
   {
      if (onBack == null || onStart == null)
         throw new IllegalArgumentException("Actions can't be null");

      setBackground(Color.WHITE);
      setLayout(new BorderLayout(0, 10));
      setBorder(BorderFactory.createEmptyBorder(18, 24, 14, 24));

      JLabel title = new JLabel("How ZebraScan works", JLabel.CENTER);
      title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
      add(title, BorderLayout.NORTH);

      JPanel cards = new JPanel(new GridLayout(2, 2, 14, 14));
      cards.setOpaque(false);
      cards.add(makeFingerprintCard());
      cards.add(makeStepsCard());
      cards.add(makeResultCard());
      cards.add(makeTryItCard());
      add(cards, BorderLayout.CENTER);

      // both buttons use the same font and size
      Font buttonFont = new Font(Font.SANS_SERIF, Font.BOLD, 16);
      Dimension buttonSize = new Dimension(170, 40);

      JButton backButton = new JButton("Back");
      backButton.setFont(buttonFont);
      backButton.setPreferredSize(buttonSize);
      backButton.addActionListener(e -> onBack.run());

      JButton startButton = new JButton("Start checking");
      startButton.setFont(buttonFont);
      startButton.setPreferredSize(buttonSize);
      startButton.addActionListener(e -> onStart.run());

      JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
      buttons.setOpaque(false);
      buttons.add(backButton);
      buttons.add(startButton);
      add(buttons, BorderLayout.SOUTH);
   } // end constructor

   // card 1: what a Raman fingerprint is, with a small picture of peaks
   private static JPanel makeFingerprintCard()
   {
      JPanel card = makeCard("1. A medicine's fingerprint");
      card.add(text("A laser scan (Raman) shows peaks at fixed places for each medicine, "
                    + "like a fingerprint. Same peaks = same medicine."), BorderLayout.CENTER);
      card.add(new PeaksPicture(), BorderLayout.SOUTH);
      return card;
   } // end makeFingerprintCard

   // card 2: the three steps in the main screen
   private static JPanel makeStepsCard()
   {
      JPanel card = makeCard("2. Three steps");
      card.add(text("<b>Load scan</b> &nbsp;Pick a scan file from the data folder.<br><br>"
                    + "<b>Translate</b> &nbsp;Every device reads peaks a bit off. "
                    + "This moves them back to the standard places.<br><br>"
                    + "<b>Check</b> &nbsp;Compare with the library of real medicines."),
               BorderLayout.CENTER);
      return card;
   } // end makeStepsCard

   // card 3: what each verdict color means
   private static JPanel makeResultCard()
   {
      JPanel card = makeCard("3. Reading the result");
      int real = (int) Math.round(Matcher.REAL_THRESHOLD * 100);
      int fake = (int) Math.round(Matcher.FAKE_THRESHOLD * 100);

      JPanel rows = new JPanel(new GridLayout(3, 1, 0, 8));
      rows.setOpaque(false);
      rows.add(verdictRow(Matcher.REAL, REAL_COLOR, real + "% or more of the peaks match"));
      rows.add(verdictRow(Matcher.POSSIBLY_FAKE, FAKE_COLOR,
                          fake + "-" + real + "% match, or wrong label"));
      rows.add(verdictRow(Matcher.UNKNOWN, UNKNOWN_COLOR, "Under " + fake + "%, not in the library"));
      card.add(rows, BorderLayout.CENTER);
      return card;
   } // end makeResultCard

   // card 4: which demo files to try
   private static JPanel makeTryItCard()
   {
      JPanel card = makeCard("4. Try it");
      card.add(text("<b>real_pill.csv</b> &nbsp;Check first: Unknown. "
                    + "Translate, then Check: Real.<br><br>"
                    + "<b>fake_pill.csv</b> &nbsp;Translate, then Check: Possibly fake "
                    + "(3 peaks are missing).<br><br>"
                    + "<b>Label says</b> &nbsp;Change it to Aspirin for the real pill: "
                    + "the label is wrong, so Possibly fake."),
               BorderLayout.CENTER);
      return card;
   } // end makeTryItCard

   // makes an empty card with a title
   private static JPanel makeCard(String heading)
   {
      JPanel card = new JPanel(new BorderLayout(0, 8));
      card.setBackground(CARD_COLOR);
      card.setBorder(BorderFactory.createCompoundBorder(
         BorderFactory.createLineBorder(BORDER_COLOR),
         BorderFactory.createEmptyBorder(12, 14, 12, 14)));

      JLabel label = new JLabel(heading);
      label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
      card.add(label, BorderLayout.NORTH);
      return card;
   } // end makeCard

   // makes a label that wraps its text (HTML lets a JLabel wrap lines)
   private static JLabel text(String html)
   {
      JLabel label = new JLabel("<html>" + html + "</html>");
      label.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
      label.setForeground(TEXT_COLOR);
      label.setVerticalAlignment(JLabel.TOP);
      return label;
   } // end text

   // one row: a colored verdict chip and what it means
   private static JPanel verdictRow(String verdict, Color color, String meaning)
   {
      JLabel chip = new JLabel(verdict, JLabel.CENTER);
      chip.setOpaque(true);
      chip.setBackground(color);
      chip.setForeground(Color.WHITE);
      chip.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
      chip.setPreferredSize(new Dimension(110, 26));

      JLabel description = new JLabel(meaning);
      description.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
      description.setForeground(TEXT_COLOR);

      JPanel row = new JPanel(new BorderLayout(10, 0));
      row.setOpaque(false);
      row.add(chip, BorderLayout.WEST);
      row.add(description, BorderLayout.CENTER);
      return row;
   } // end verdictRow

   /** A small drawing of a scan's peaks for the first card */
   private static class PeaksPicture extends JPanel
   {
      private static final long serialVersionUID = 1L;
      private static final double[] PEAKS = { 0.12, 0.2, 0.38, 0.46, 0.66, 0.72, 0.78 };
      private static final double[] HEIGHTS = { 0.6, 0.35, 0.8, 0.5, 0.9, 0.55, 0.7 };

      /** Makes the drawing */
      public PeaksPicture()
      {
         setOpaque(false);
         setPreferredSize(new Dimension(200, 60));
      } // end constructor

      @Override
      protected void paintComponent(Graphics g)
      {
         super.paintComponent(g);
         Graphics2D g2 = (Graphics2D) g;
         g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

         int left = 4;
         int width = getWidth() - 8;
         int base = getHeight() - 6;
         g2.setColor(Color.DARK_GRAY);
         g2.drawLine(left, base, left + width, base);

         g2.setColor(Color.RED);
         g2.setStroke(new BasicStroke(3));
         for (int index = 0; index < PEAKS.length; index++)
         {
            int x = left + (int) (PEAKS[index] * width);
            g2.drawLine(x, base, x, base - (int) (HEIGHTS[index] * (base - 6)));
         } // end for
      } // end paintComponent
   } // end PeaksPicture
} // end GuidePanel
