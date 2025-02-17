package game;

import game.carte.Carte;
import game.view.*;




import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class PlateauGraphique extends JPanel {
    private Plateau plateau;
    private Image tapisImage;
    private MainJoueurVue mainJoueurVue;
    private MainJoueurIAVue mainJoueurIAVue; // Vue pour la main de l'IA
    private Deck deck;
    private JLabel piocheLabel;
    private JLabel compteurLabel;

    public PlateauGraphique(Plateau plateau, Joueur joueur, JoueurIA iaJoueur, Deck deck) {
        this.plateau = plateau;
        this.deck = deck;
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int width = (int) screenSize.getWidth();
        int height = (int) screenSize.getHeight();

        this.setPreferredSize(new Dimension(width, height));

        try {
            tapisImage = ImageIO.read(new File("Images/tapis.png"));
        } catch (IOException e) {
            System.err.println("Erreur : Impossible de charger l'image du tapis.");
        }

        this.setLayout(new BorderLayout());

        // Vue pour la main du joueur
        this.mainJoueurVue = new MainJoueurVue(joueur);
        // Vue pour la main de l'IA
        this.mainJoueurIAVue = new MainJoueurIAVue(iaJoueur);

        JPanel mainPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        mainPanel.setOpaque(false);
        mainPanel.add(mainJoueurVue);
        this.add(mainPanel, BorderLayout.SOUTH);

        // Panneau pour la défausse et la pioche côte à côte, centré
        JPanel defaussePiochePanel = new JPanel(new GridLayout(1, 2, 20, 0));
        defaussePiochePanel.setOpaque(false);

        JPanel defaussePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.BLACK);
                int carteWidth = 80;
                int carteHeight = 120;
                g.fillRect(0, 0, carteWidth, carteHeight);
                g.setColor(Color.WHITE);
                g.setFont(new Font("Arial", Font.BOLD, 20));
                String texte = "Défausse";
                FontMetrics fm = g.getFontMetrics();
                int textX = (carteWidth - fm.stringWidth(texte)) / 2;
                int textY = (carteHeight + fm.getHeight()) / 2;
                g.drawString(texte, textX, textY);
            }
        };
        defaussePanel.setPreferredSize(new Dimension(80, 120));

        JPanel piochePanel = new JPanel(new BorderLayout());
        piochePanel.setOpaque(false);
        piochePanel.setPreferredSize(new Dimension(80, 120));

        piocheLabel = new JLabel();
        try {
            Image img = ImageIO.read(new File("Images/dos-bleu-1.png"));
            img = img.getScaledInstance(80, 120, Image.SCALE_SMOOTH);
            piocheLabel.setIcon(new ImageIcon(img));
        } catch (IOException e) {
            piocheLabel.setText("Erreur");
        }
        piocheLabel.setHorizontalAlignment(SwingConstants.CENTER);

        compteurLabel = new JLabel("Cartes: " + deck.getTaillePioche(), SwingConstants.CENTER);

        piochePanel.add(piocheLabel, BorderLayout.CENTER);
        piochePanel.add(compteurLabel, BorderLayout.SOUTH);

        defaussePiochePanel.add(defaussePanel);
        defaussePiochePanel.add(piochePanel);

        // Panneau pour la défausse et la pioche dans un panneau centré
        JPanel centerPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        centerPanel.setOpaque(false);
        centerPanel.add(defaussePiochePanel, gbc);

        this.add(centerPanel, BorderLayout.CENTER);

        // Ajouter la main de l'IA à droite de l'écran (est)
        JPanel iaPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        iaPanel.setOpaque(false);
        iaPanel.add(mainJoueurIAVue);
        this.add(iaPanel, BorderLayout.EAST);  // Positionner à l'est
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int width = getWidth();
        int height = getHeight();

        // Dessiner l'image de fond
        g.drawImage(tapisImage, 0, 0, width, height, this);
    }
}

