package game;

import game.carte.Carte;
import game.view.*;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class PlateauGraphique extends JPanel {
    private Plateau plateau;
    private Image tapisImage;
    private MainJoueurVue mainJoueurVue;
    private MainJoueurIAVue mainJoueurIAVue;
    private Joueur joueur;
    private Deck deck;
    private JLabel piocheLabel;
    private JLabel compteurLabel;
    private JPanel vueCartePiochéePanel;
    private JLabel cartePiochéeLabel; // Affichage temporaire de la carte piochée
    private JLabel carteAnimeeLabel;
    private int animationX, animationY;
    private Timer animationTimer;
    private JButton boutonDefausser;
    private Carte cartePiochée;

    public PlateauGraphique(Plateau plateau, Joueur joueur, JoueurIA iaJoueur, Deck deck) {
        this.plateau = plateau;
        this.deck = deck;
        this.joueur = joueur;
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
        // Vue pour la main de l'IA
        JPanel mainIAPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        mainIAPanel.setOpaque(false);
        mainIAPanel.add(mainJoueurIAVue);
        this.add(mainIAPanel, BorderLayout.NORTH);

        // Panneau pour la défausse, la carte piochée et la pioche
        JPanel defaussePiochePanel = new JPanel(new GridLayout(1, 3, 20, 0));
        defaussePiochePanel.setOpaque(false);

        // Défausse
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

        // Vue Carte Piochée (au centre)
        vueCartePiochéePanel = new JPanel(new BorderLayout());
        vueCartePiochéePanel.setOpaque(false);
        vueCartePiochéePanel.setPreferredSize(new Dimension(80, 120));

        cartePiochéeLabel = new JLabel("Aucune carte", SwingConstants.CENTER);
        vueCartePiochéePanel.add(cartePiochéeLabel, BorderLayout.CENTER);

        // Pioche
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

        // Ajout au panel principal
        defaussePiochePanel.add(defaussePanel);
        defaussePiochePanel.add(vueCartePiochéePanel);
        defaussePiochePanel.add(piochePanel);

        // Ajout du panel centré
        JPanel centerPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        centerPanel.setOpaque(false);
        centerPanel.add(defaussePiochePanel, gbc);
        carteAnimeeLabel = new JLabel();
        carteAnimeeLabel.setSize(80, 120);
        carteAnimeeLabel.setVisible(false);
        this.add(carteAnimeeLabel);

        this.add(centerPanel, BorderLayout.CENTER);

        // Ajout d'un événement de clic sur la pioche
        piocheLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (!deck.piocheEstVide())
                    piocherCarte();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // Appel à super pour que le composant soit bien dessiné
        // Ne pas dessiner de fond gris
        // g.setColor(Color.GRAY); // Cette ligne est supprimée
        // g.fillRect(0, 0, getWidth(), getHeight()); // Cette ligne est supprimée

        // Redimensionner l'image pour qu'elle prenne toute la taille du composant
        int width = getWidth();
        int height = getHeight();

        // Dessiner l'image de fond
        g.drawImage(tapisImage, 0, 0, width, height, this);
    }

    // Méthode pour gérer la pioche d'une carte
    private void piocherCarte() {
        Carte carte = joueur.piocherCarte(deck, 1);

        if (carte != null) {
            try {
                String couleur = carte.getCouleur().toString().toLowerCase();
                String valeur;
                switch (carte.getType()) {
                    case VALET -> valeur = "V";
                    case DAME -> valeur = "D";
                    case ROI -> valeur = "R";
                    default -> valeur = String.format("%02d", carte.getType().ordinal() + 1);
                }
                Image img = ImageIO.read(new File("Images/" + valeur + "-" + couleur + "-1.png"));
                img = img.getScaledInstance(80, 120, Image.SCALE_SMOOTH);
                carteAnimeeLabel.setIcon(new ImageIcon(img));
            } catch (IOException e) {
                carteAnimeeLabel.setText("Carte piochée");
            }
            Point piochePosition = SwingUtilities.convertPoint(piocheLabel, 0, 0, this);
            animationX = piochePosition.x;
            animationY = piochePosition.y;
            carteAnimeeLabel.setLocation(animationX, animationY);
            carteAnimeeLabel.setVisible(true);

            Point targetPosition = SwingUtilities.convertPoint(vueCartePiochéePanel,
                    vueCartePiochéePanel.getWidth() / 2 - carteAnimeeLabel.getWidth() / 2,
                    vueCartePiochéePanel.getHeight() / 2 - carteAnimeeLabel.getHeight() / 2,
                    this);
            int targetX = targetPosition.x;
            int targetY = targetPosition.y;

            animationTimer = new Timer(10, new ActionListener() {
                int step = 0;
                int steps = 20;

                @Override
                public void actionPerformed(ActionEvent e) {
                    step++;
                    int divisor = Math.max(1, (steps - step + 1)); // Empêche division par zéro
                    animationX += (targetX - animationX) / divisor;
                    animationY += (targetY - animationY) / divisor;

                    carteAnimeeLabel.setLocation(animationX, animationY);
                    if (step >= steps) {
                        animationTimer.stop();
                        carteAnimeeLabel.setVisible(false);
                        cartePiochéeLabel.setIcon(carteAnimeeLabel.getIcon());
                        cartePiochéeLabel.setText("");
                    }
                }
            });
            animationTimer.start();
            compteurLabel.setText("Cartes: " + deck.getTaillePioche());
        } else {
            cartePiochéeLabel.setText("Pioche vide");
        }
    }

}