package game;

import game.carte.Carte;
import game.music_de_fond.Musique;
import game.view.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.*;

public class PlateauGraphique extends JPanel implements Observateur {
    private Plateau plateau;
    private Image tapisImage;
    private MainJoueurVue mainJoueurVue;
    private MainJoueurIAVue mainJoueurIAVue;
    private Deck deck;
    private Joueur joueur;
    private Joueur iaJoueur;
    private JLabel piocheLabel;
    private JLabel compteurLabel;
    private JPanel vueCartePiochéePanel;
    private JLabel cartePiochéeLabel;
    private JLabel defaussePanel;
    private JLabel carteAnimeeLabel;
    private int animationX, animationY;
    private Timer animationTimer;
    private Musique musique;

    public PlateauGraphique(Plateau plateau, Joueur joueur, Joueur iaJoueur, Deck deck, Musique musique) {
        this.musique = musique;
        this.plateau = plateau;
        this.deck = deck;
        this.joueur = joueur;
        this.iaJoueur = iaJoueur;
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int width = (int) screenSize.getWidth();
        int height = (int) screenSize.getHeight();

        this.setPreferredSize(new Dimension(width, height));

        try {
            tapisImage = ImageIO.read(new File("Images/tableee.jpg"));
        } catch (IOException e) {
            System.err.println("Erreur : Impossible de charger l'image du tapis.");
        }

        this.setLayout(new BorderLayout());
        // Vue pour la main du joueur
        this.mainJoueurVue = new MainJoueurVue(joueur);
        // Vue pour la main de l'IA
        this.mainJoueurIAVue = new MainJoueurIAVue(iaJoueur);

        this.mainJoueurVue = new MainJoueurVue(joueur);
        JPanel mainPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        mainPanel.setOpaque(false);
        mainPanel.add(mainJoueurVue);
        this.add(mainPanel, BorderLayout.SOUTH);

        // Panneau pour la défausse, la carte piochée et la pioche
        JPanel defaussePiochePanel = new JPanel(new GridLayout(1, 3, 20, 0));
        defaussePiochePanel.setOpaque(false);

        // Défausse
        defaussePanel = new JLabel();
        defaussePanel.setPreferredSize(new Dimension(80, 120)); // Taille de la carte
        defaussePanel.setHorizontalAlignment(SwingConstants.CENTER);
        defaussePanel.setBackground(Color.BLACK);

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
        // Ajouter la main de l'IA à droite de l'écran (est)
        JPanel iaPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        iaPanel.setOpaque(false);
        iaPanel.add(mainJoueurIAVue);
        this.add(iaPanel, BorderLayout.EAST); // Positionner à l'est

        // Ajout d'un événement de clic sur la pioche
        piocheLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (!deck.piocheEstVide())
                    piocherCarte();
            }
        });

        defaussePanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (!deck.defausseEstVide())
                    piocherCarteDefausse();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int margin = 0;
        int tableX = margin;
        int tableY = margin;
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int width = (int) screenSize.getWidth();
        int height = (int) screenSize.getHeight();
        g.drawImage(tapisImage, tableX, tableY, width, height, this);
    }

    public void popupConsulterCartes(Joueur joueur) {
        JOptionPane.showMessageDialog(
                this,
                "Joueur " + joueur.getJoueurID() + ", vous pouvez consulter vos 2 cartes pendant 5 secondes.",
                "Consultation des cartes",
                JOptionPane.INFORMATION_MESSAGE
        );

        Carte c1 = joueur.getMain().get(2);
        Carte c2 = joueur.getMain().get(3);
        c1.retourner();
        c2.retourner();
        actualiser();
        String messageCartes = "Vos cartes : " + c1 + " et " + c2;
        JLabel label = new JLabel(messageCartes);
        JDialog dialog = new JDialog((Frame) null, "Vos cartes", true);
        dialog.add(label);
        dialog.setSize(300, 150);
        dialog.setLocationRelativeTo(this);

        new Timer(5000, e -> dialog.dispose()).start();
        c1.retourner();
        c2.retourner();
        actualiser();
        dialog.setVisible(true);
    }

    public void popupDefausseOuPioche(Joueur joueur){
        String[] options = { "Pioche", "Défausse" };
        int choix = JOptionPane.showOptionDialog(
                this,
                "Joueur "+joueur.getJoueurID()+": Voulez-vous piocher dans la pioche ou dans la défausse ?",
                "Choix de l'action",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);
        if(choix==0){
            piocherCarte();
        }else{
            piocherCarteDefausse();
        }
    }

    public void popupAnnonceTamalou(Joueur joueur){
        int choix = JOptionPane.showConfirmDialog(
                this,
                "Joueur "+joueur.getJoueurID()+": Voulez-vous annoncer Tamalou ?",
                "Choix de l'action",
                JOptionPane.YES_NO_OPTION);
        if(choix==JOptionPane.YES_OPTION){
            joueur.annoncerTamalou();
        }
    }

    private void piocherCarte() {
        Carte carte = deck.piocher();
        musique.playMusic("Musique/Cartepioche.wav");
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
            mettreAJourAffichage();
            afficherPopupChoix(carte);

        } else {
            cartePiochéeLabel.setText("Pioche vide");
        }

    }

    private void piocherCarteDefausse() {
        Carte carte = deck.recupererDerniereCarteDefausse();
        if (deck.defausseEstVide()) {
            defaussePanel.setText("Aucune carte");
        }
        if (carte != null) {
            afficherCartePiochée(carte);
            mettreAJourAffichage();
            afficherPopupChoix(carte);
        } else {
            cartePiochéeLabel.setText("Pioche vide");
        }
    }

    // Afficher l'image de la carte piochée
    private void afficherCartePiochée(Carte carte) {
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
            cartePiochéeLabel.setIcon(new ImageIcon(img));
            cartePiochéeLabel.setText("");
        } catch (IOException e) {
            cartePiochéeLabel.setText("Carte piochée");
        }
    }

    // Afficher une popup pour choisir entre défausser ou échanger la carte
    private void afficherPopupChoix(Carte cartePiochée) {
        String[] options = { "Échanger", "Défausser" };
        int choix = JOptionPane.showOptionDialog(
                this,
                "Que voulez-vous faire avec cette carte ?",
                "Choix de l'action",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);

        if (choix == 0) { // Échanger
            echangerCarteAvecMain(cartePiochée);
        } else { // Défausser
            if (cartePiochée.possedeEffet()) {
                int activerEffet = JOptionPane.showConfirmDialog(
                        this,
                        "Voulez-vous activer l'effet de cette carte ?",
                        "Activer l'effet",
                        JOptionPane.YES_NO_OPTION);
                if (activerEffet == JOptionPane.YES_OPTION) {
                    joueur.activerEffetCarte(cartePiochée, deck); // Remplace joueurIA par l'autre joueur
                }
            }
            joueur.defausserCarte(deck, cartePiochée);
            afficherDerniereCarteDefausse();
            cartePiochéeLabel.setText("Aucune carte");
            cartePiochéeLabel.setIcon(null);
        }
        compteurLabel.setText("Cartes: " + deck.getTaillePioche());
    }

    // Échanger la carte piochée avec une carte de la main
    private void echangerCarteAvecMain(Carte cartePiochée) {
        if (joueur.getMain().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vous n'avez pas de carte à échanger.");
            return;
        }

        String[] cartesMain = new String[joueur.getMain().size()];
        for (int i = 0; i < joueur.getMain().size(); i++) {
            cartesMain[i] = "Carte " + (i + 1);
        }

        String choixCarte = (String) JOptionPane.showInputDialog(
                this,
                "Choisissez une carte à échanger :",
                "Échange de carte",
                JOptionPane.QUESTION_MESSAGE,
                null,
                cartesMain,
                cartesMain[0]);

        if (choixCarte != null) {
            int indexCarteEchange = Integer.parseInt(choixCarte.split(" ")[1]) - 1;
            joueur.echangerCarte(deck, cartePiochée, indexCarteEchange);
            cartePiochée.retourner();
            afficherDerniereCarteDefausse();

            // FORCER LA MISE À JOUR DE L'AFFICHAGE
            mainJoueurVue.actualiserAffichage(joueur); // Met à jour les cartes affichées
            this.repaint(); // Redessine l'interface
        }

        cartePiochéeLabel.setText("Aucune carte");
        cartePiochéeLabel.setIcon(null);
    }

    // Méthode pour afficher la dernière carte de la défausse dans le defaussePanel
    private void afficherDerniereCarteDefausse() {
        Carte carteDefausse = deck.voirDerniereCarteDefausse(); // Récupère la dernière carte de la pile de défausse
        if (carteDefausse != null) {
            try {
                String couleur = carteDefausse.getCouleur().toString().toLowerCase();
                String valeur;
                switch (carteDefausse.getType()) {
                    case VALET -> valeur = "V";
                    case DAME -> valeur = "D";
                    case ROI -> valeur = "R";
                    default -> valeur = String.format("%02d", carteDefausse.getType().ordinal() + 1);
                }
                // Chargement de l'image de la carte
                Image img = ImageIO.read(new File("Images/" + valeur + "-" + couleur + "-1.png"));
                img = img.getScaledInstance(80, 120, Image.SCALE_SMOOTH);
                // Mise à jour du defaussePanel avec l'image de la carte
                defaussePanel.removeAll(); // Supprime toute image/texte précédent
                defaussePanel.setIcon(new ImageIcon(img));
                defaussePanel.revalidate(); // Forcer la réévaluation du panneau
                defaussePanel.repaint(); // Redessine le panneau
            } catch (IOException e) {
                defaussePanel.setText("Erreur de chargement de la carte de la défausse");
            }
        } else {
            defaussePanel.setText("Aucune carte dans la défausse");
        }
    }

    @Override
    public void actualiser() {
        mettreAJourAffichage(); // Met à jour l'affichage du plateau
    }

    private void mettreAJourAffichage() {
        mainJoueurVue.actualiserAffichage(joueur); // Met à jour la main du joueur
        mainJoueurIAVue.actualiserAffichage(iaJoueur);
        afficherDerniereCarteDefausse(); // Met à jour la défausse
        this.revalidate(); // Revalide le panneau
        this.repaint(); // Redessine le panneau
    }

}
