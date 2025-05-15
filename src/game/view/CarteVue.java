package game.view;

import game.carte.Carte;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.*;

public class CarteVue extends JPanel {
    private Carte carte;
    private JLabel imageLabel;
    private static String themeFolder = "1"; // Thème par défaut

    public CarteVue(Carte carte) {
        this.carte = carte;
        this.imageLabel = new JLabel();
        this.setPreferredSize(new Dimension(80, 120)); // Taille par défaut

        // Désactivation des bordures et marges du JLabel
        imageLabel.setBorder(null);
        imageLabel.setOpaque(false);

        this.setLayout(new BorderLayout());
        this.add(imageLabel, BorderLayout.CENTER); // Ajouter l'imageLabel dans le centre du JPanel

        // Ajouter un écouteur de clic pour retourner la carte
        /*
         * this.addMouseListener(new MouseAdapter() {
         * 
         * @Override
         * public void mouseClicked(MouseEvent e) {
         * retournerCarte();
         * }
         * });
         */
    }

    private String getImagePath() {
        // Utiliser le dossier du thème pour construire le chemin
        String themePath = "Images/" + themeFolder + "/"; // Exemple: Images/1/
        if (carte.isVisible()) {
            String couleur = carte.getCouleur().toString().toLowerCase();
            String valeur;

            // Pour l'affichage des cartes
            switch (carte.getType()) {
                case VALET -> valeur = "V";
                case DAME -> valeur = "D";
                case ROI -> valeur = "R";
                case JOKER -> valeur = "Joker";
                default -> valeur = String.format("%02d", carte.getType().ordinal() + 1);
            }
            if ("Joker".equals(valeur) && carte.isRed()) {
                couleur = "rouge";
            } else if ("Joker".equals(valeur) && !carte.isRed()) {
                couleur = "noir";
            }
            return themePath + valeur + "-" + couleur + "-1.png"; // Exemple: Images/1/07-trefle-1.png
        } else {
            return themePath + "dos-bleu-1.png";
        }
    }

    // Méthode pour redimensionner l'image en fonction de la taille du panneau
    public void actualiserAffichage() {
        // S'assurer que la taille du panneau est valide
        if (getWidth() > 0 && getHeight() > 0) {
            try {
                String imagePath = getImagePath();
                BufferedImage img = ImageIO.read(new File(imagePath));
                // Redimensionner l'image en fonction des dimensions du panneau
                Image scaledImage = img.getScaledInstance(getWidth(), getHeight(), Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(scaledImage));
            } catch (IOException e) {
                imageLabel.setText("Erreur chargement");
                this.setBackground(Color.GRAY);
            }

            this.removeAll();
            this.add(imageLabel, BorderLayout.CENTER);
            this.revalidate();
            this.repaint();
        }
    }

    public void retournerCarte() {
        carte.retourner();
        actualiserAffichage();
    }

    @Override
    public void doLayout() {
        // Appel à actualiserAffichage lorsque le layout est mis à jour
        super.doLayout();
        actualiserAffichage();
    }

    // Méthode pour définir le dossier du thème
    public static void setThemeFolder(String theme) {
        themeFolder = theme;
    }
}
