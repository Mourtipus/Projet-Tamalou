package game.view;
import game.carte.Carte;


import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class CarteVue extends JPanel {
    private Carte carte;
    private JLabel imageLabel;

    public CarteVue(Carte carte) {
        this.carte = carte;
        this.imageLabel = new JLabel();
        this.setPreferredSize(new Dimension(80, 120));
        this.setBorder(BorderFactory.createLineBorder(Color.BLACK));
        actualiserAffichage();

        // Ajouter un écouteur de clic pour retourner la carte
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                retournerCarte();
            }
        });
    }

    private String getImagePath() {
        if (carte.isVisible()) {
            String couleur = carte.getCouleur().toString().toLowerCase();
            String valeur;

            // Pour l'affichage des cartes
            switch (carte.getType()) {
                case VALET -> valeur = "V";
                case DAME -> valeur = "D";
                case ROI -> valeur = "R";
                default -> valeur = String.format("%02d", carte.getType().ordinal() + 1);
            }

            return "Images/" + valeur + "-" + couleur + "-1.png"; // Exemple: "Images/07-trefle-1.png"
        } else {
            return "Images/dos-bleu-1.png";
        }
    }

    public void actualiserAffichage() {
        try {
            String imagePath = getImagePath();
            BufferedImage img = ImageIO.read(new File(imagePath));
            Image scaledImage = img.getScaledInstance(80, 120, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(scaledImage));
        } catch (IOException e) {
            imageLabel.setText("Erreur chargement");
            this.setBackground(Color.GRAY);
        }

        this.removeAll();
        this.add(imageLabel);
        this.revalidate();
        this.repaint();
    }

    public void retournerCarte() {
        carte.retourner();
        actualiserAffichage();
    }
}
