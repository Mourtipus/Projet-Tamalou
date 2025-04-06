package game.menu;

import static game.Game.partie_facile;
import static game.Game.partie_poker;
import static game.Game.partie_valo;
import game.music_de_fond.Musique;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.*;

public class DifficultySelection extends JPanel {

    private BufferedImage background;
    private JButton btnEasy;
    private JButton btnMedium;
    private JButton btnHard;
    private ImageIcon easyIcon;
    private ImageIcon easyHoverIcon;
    private ImageIcon mediumIcon;
    private ImageIcon mediumHoverIcon;
    private ImageIcon hardIcon;
    private ImageIcon hardHoverIcon;
    private ImageIcon retourIcon;
    private ImageIcon retourHoverIcon;
    private Font customFont;
    private JButton btnRetour;

    public DifficultySelection(JFrame frame) {
        try {
            background = ImageIO.read(new File("imageMenu/fond.jpg"));
            customFont = Font.createFont(Font.TRUETYPE_FONT, new File("font/CoffeetinInitials-YXJ2.ttf"))
                    .deriveFont(60f);

            easyIcon = new ImageIcon(
                    new ImageIcon("imageMenu/dos.jpg").getImage().getScaledInstance(200, 70, Image.SCALE_SMOOTH)); // image
                                                                                                                   // +
                                                                                                                   // pour
                                                                                                                   // que
                                                                                                                   // la
                                                                                                                   // taille
                                                                                                                   // prend
                                                                                                                   // une
                                                                                                                   // taille
                                                                                                                   // defini
                                                                                                                   // et
                                                                                                                   // pas
                                                                                                                   // celle
                                                                                                                   // de
                                                                                                                   // base
            easyHoverIcon = new ImageIcon(
                    new ImageIcon("imageMenu/Facile.png").getImage().getScaledInstance(200, 70, Image.SCALE_SMOOTH));

            mediumIcon = new ImageIcon(
                    new ImageIcon("imageMenu/dos.jpg").getImage().getScaledInstance(200, 70, Image.SCALE_SMOOTH));
            mediumHoverIcon = new ImageIcon(
                    new ImageIcon("imageMenu/Moyen.png").getImage().getScaledInstance(200, 70, Image.SCALE_SMOOTH));

            hardIcon = new ImageIcon(
                    new ImageIcon("imageMenu/dos.jpg").getImage().getScaledInstance(200, 70, Image.SCALE_SMOOTH));
            hardHoverIcon = new ImageIcon(
                    new ImageIcon("imageMenu/Difficile.png").getImage().getScaledInstance(200, 70, Image.SCALE_SMOOTH));

            retourIcon = new ImageIcon(
                    new ImageIcon("imageMenu/ret.png").getImage().getScaledInstance(100, 50, Image.SCALE_SMOOTH));
            retourHoverIcon = new ImageIcon(
                    new ImageIcon("imageMenu/retover.png").getImage().getScaledInstance(100, 50, Image.SCALE_SMOOTH));
        } catch (IOException | FontFormatException e) {
            e.printStackTrace();
        }

        setLayout(null);
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int width = (int) screenSize.getWidth();
        int height = (int) screenSize.getHeight();

        int middleW = width / 2;
        int middleH = height / 2;

        btnEasy = createImageButton(easyIcon, easyHoverIcon);
        btnEasy.setBounds(middleW - 100, middleH - 100, 200, 70);
        btnEasy.addActionListener(e -> {
            Musique.getInstance().stopMusic(); // Arrête la musique actuelle
            frame.dispose(); // Ferme le menu
            Musique.getInstance().playMusic2("Musique/yu.wav"); // Joue la nouvelle musique
            partie_facile();
        });
        /*
         * btnEasy.addActionListener(e -> {
         * Musique.getInstance().stopMusic(); // Arrête la musique actuelle
         * frame.dispose(); // Ferme le menu
         * Musique.getInstance().playMusic2("Musique/yu.wav"); // Joue la nouvelle
         * musique
         * Game.main(null); // Lance la partie
         * });
         */
        add(btnEasy);

        btnMedium = createImageButton(mediumIcon, mediumHoverIcon);
        btnMedium.setBounds(middleW - 100, middleH, 200, 70);
        btnMedium.addActionListener(e -> {
            Musique.getInstance().stopMusic(); // Arrête la musique actuelle
            frame.dispose(); // Ferme le menu
            Musique.getInstance().playMusic2("Musique/yu.wav"); // Joue la nouvelle musique
            partie_poker();
        });
        add(btnMedium);

        btnHard = createImageButton(hardIcon, hardHoverIcon);
        btnHard.setBounds(middleW - 100, middleH + 100, 200, 70);
        btnHard.addActionListener(e -> {
            Musique.getInstance().stopMusic(); // Arrête la musique actuelle
            frame.dispose(); // Ferme le menu
            Musique.getInstance().playMusic2("Musique/yu.wav"); // Joue la nouvelle musique
            partie_valo();
        });
        add(btnHard);

        btnRetour = new JButton(retourIcon);
        btnRetour.setBounds(50, 50, retourIcon.getIconWidth(), retourIcon.getIconHeight()); // Taille ajustée à l'image
        btnRetour.setBorderPainted(false); // Supprime la bordure
        btnRetour.setContentAreaFilled(false); // Supprime le fond du bouton
        btnRetour.setFocusPainted(false); // Supprime l'effet de sélection
        btnRetour.setOpaque(false); // Rend le bouton totalement transparent
        btnRetour.setRolloverIcon(retourHoverIcon); // Image au survol
        btnRetour.addActionListener(e -> {
            frame.setContentPane(new SelectionMode(frame)); // Retour au menu principal
            frame.revalidate();
        });
        add(btnRetour);
    }

    private JButton createImageButton(ImageIcon icon, ImageIcon hoverIcon) {
        JButton button = new JButton(icon);
        button.setBorderPainted(false); // enleve la ptite bordure
        button.setSize(icon.getIconWidth(), icon.getIconHeight());
        button.setRolloverIcon(hoverIcon);
        return button;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (background != null) {
            g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
        }
        if (customFont != null) {
            g.setFont(customFont);
        } else {
            g.setFont(new Font("Arial", Font.BOLD, 60));
        }
        g.setColor(Color.WHITE);

        String title = "Dutch Tamalou";
        FontMetrics fm = g.getFontMetrics();
        int textWidth = fm.stringWidth(title);
        int middleW = getWidth() / 2;
        int middleH = getHeight() / 2 + 50;

        g.drawString(title, middleW - textWidth / 2, middleH - 350);
    }

}
