package zebrascan.gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
   The start page of ZebraScan. Shows a welcome title, a picture,
   and a Start button that opens the main screen
*/
public class WelcomePanel extends JPanel
{
   private static final long serialVersionUID = 1L;

   /** The picture shown on the start page */
   public static final String IMAGE_FILE = "images/zebrascan_logo.png";

   private static final int IMAGE_WIDTH = 420;

   /** Makes the start page
       @param onStart  What to do when the Start button is clicked
       @throws IllegalArgumentException if onStart is null */
   public WelcomePanel(Runnable onStart)
   {
      if (onStart == null)
         throw new IllegalArgumentException("onStart can't be null");

      setBackground(Color.WHITE);
      setLayout(new GridBagLayout());   // keeps the content in the middle of the window

      JPanel content = new JPanel();
      content.setOpaque(false);
      content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

      JLabel title = new JLabel("Welcome to ZebraScan");
      title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 36));

      JLabel subtitle = new JLabel("Zero fake medicines. Checking medicines across any Raman device");
      subtitle.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 16));
      subtitle.setForeground(Color.DARK_GRAY);

      JLabel picture = makePicture();

      JButton startButton = new JButton("Start");
      startButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
      startButton.setPreferredSize(new Dimension(160, 48));
      startButton.setMaximumSize(new Dimension(160, 48));
      startButton.addActionListener(e -> onStart.run());

      JLabel team = new JLabel("INFO 6205 - Team ZebraCrossing");
      team.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
      team.setForeground(Color.GRAY);

      center(title);
      center(subtitle);
      center(picture);
      center(startButton);
      center(team);

      content.add(title);
      content.add(Box.createVerticalStrut(8));
      content.add(subtitle);
      content.add(Box.createVerticalStrut(24));
      content.add(picture);
      content.add(Box.createVerticalStrut(28));
      content.add(startButton);
      content.add(Box.createVerticalStrut(20));
      content.add(team);

      add(content);
   } // end constructor

   // loads the picture. If it is missing or broken, shows a gray box with
   // text instead, so the app still opens during the demo
   private static JLabel makePicture()
   {
      try
      {
         BufferedImage image = ImageIO.read(new File(IMAGE_FILE));
         if (image != null)
         {
            int height = image.getHeight() * IMAGE_WIDTH / image.getWidth();
            Image scaled = image.getScaledInstance(IMAGE_WIDTH, height, Image.SCALE_SMOOTH);
            return new JLabel(new ImageIcon(scaled));
         } // end if
      }
      catch (IOException e)
      {
         // fall through to the placeholder below
      } // end try

      JLabel placeholder = new JLabel("(picture not found: " + IMAGE_FILE + ")", JLabel.CENTER);
      placeholder.setForeground(Color.GRAY);
      placeholder.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
      placeholder.setPreferredSize(new Dimension(IMAGE_WIDTH, 240));
      placeholder.setMaximumSize(new Dimension(IMAGE_WIDTH, 240));
      return placeholder;
   } // end makePicture

   // centers a part inside the column
   private static void center(JLabel label)
   {
      label.setAlignmentX(Component.CENTER_ALIGNMENT);
   } // end center

   private static void center(JButton button)
   {
      button.setAlignmentX(Component.CENTER_ALIGNMENT);
   } // end center
} // end WelcomePanel
