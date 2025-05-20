package game.plateau;

import game.*;
import game.carte.Carte;
import game.joueur.Joueur;
import game.music_de_fond.Musique;
import game.view.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import javax.swing.*;

public class PlateauGraphiqueMulti extends JPanel implements Observateur {
    private Plateau plateau;
    private Image tapisImage;
    private MainJoueurVue mainJoueur1Vue;
    private MainJoueurVue mainJoueur2Vue;
    private MainJoueurVue mainJoueur3Vue;
    private MainJoueurVue mainJoueur4Vue;
    private Deck deck;
    private Joueur joueur1;
    private Joueur joueur2;
    private Joueur joueur3;
    private Joueur joueur4;
    private JLabel piocheLabel;
    private JLabel compteurLabel;
    private JPanel vueCartePiochéePanel;
    private JLabel cartePiochéeLabel;
    private JLabel defaussePanel;
    public static JPanel valoPanel;
    private JLabel carteAnimeeLabel;
    private int animationX, animationY;
    private Timer animationTimer;
    private Musique musique;
    private int currentPlayerIndex = 0;
    private ArrayList<Joueur> joueurs;
    private JLabel tourActuelLabel;
    private JPanel scorePanel;
    private ArrayList<JLabel> scoreLabels;
    private JButton btnTamalou;
    private JButton btnFinirTour;
    private boolean tourEnCours = true;
    private Game game;
    private boolean pressed = false;
    public boolean done = false;
    private boolean isCardsVisible = false;

    public PlateauGraphiqueMulti(Plateau plateau, Joueur joueur1, Joueur joueur2, Joueur joueur3, Joueur joueur4,
            Deck deck, Musique musique, ArrayList<Joueur> joueurs, Game game) {
        this.game = game;
        this.musique = musique;
        this.plateau = plateau;
        this.deck = deck;
        this.joueur1 = joueur1;
        this.joueur2 = joueur2;
        this.joueur3 = joueur3;
        this.joueur4 = joueur4;
        this.joueurs = joueurs;

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int width = (int) screenSize.getWidth();
        int height = (int) screenSize.getHeight();

        this.setPreferredSize(new Dimension(width, height));

        try {
            tapisImage = ImageIO.read(new File("Images/tableee.jpg"));
            System.err.println("image affichée");

        } catch (IOException e) {
            System.err.println("Erreur : Impossible de charger l'image du tapis.");
        }

        this.setLayout(new BorderLayout());

        // Création du panneau de score en haut à gauche
        scorePanel = new JPanel();
        scorePanel.setLayout(new GridLayout(joueurs.size(), 1));
        scorePanel.setOpaque(true);
        scorePanel.setBackground(new Color(255, 255, 255, 150));

        scoreLabels = new ArrayList<>();
        for (Joueur j : joueurs) {
            JLabel label = new JLabel("Joueur " + j.getJoueurID() + " : " + j.getScore() + " points");
            scoreLabels.add(label);
            scorePanel.add(label);
        }

        this.add(scorePanel, BorderLayout.WEST);

        if (Game.variante == Variante.V_ONE) {
            valoPanel = new JPanel();
            valoPanel.setLayout(new GridLayout(1, 5));
            valoPanel.setBackground(new Color(255, 255, 255, 150));
            valoPanel.setBounds(width - 450, 0, 450, 140);
            this.add(valoPanel);
        }

        this.mainJoueur1Vue = new MainJoueurVue(joueur1);
        this.mainJoueur2Vue = new MainJoueurVue(joueur2);
        this.mainJoueur3Vue = new MainJoueurVue(joueur3);
        this.mainJoueur4Vue = new MainJoueurVue(joueur4);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.setOpaque(false);

        JPanel mainPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        mainPanel.setOpaque(false);
        mainPanel.add(mainJoueur1Vue);
        southPanel.add(mainPanel, BorderLayout.CENTER);

        JPanel panelBouton = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBouton.setOpaque(false);
        btnTamalou = new JButton("Annoncer Tamalou");
        btnTamalou.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pressed = false;
                System.out.println("Joueur " + (currentPlayerIndex + 1) + " a annoncé Tamalou!");
                game.annoncerTamalouMult(getJoueurCourant());
                btnTamalou.setEnabled(false);
                mettreAJourAffichage();
            }
        });
        panelBouton.add(btnTamalou);

        btnFinirTour = new JButton("Finir Tour");
        btnFinirTour.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.out.println("Bouton 'Finir Tour' cliqué !");
                pressed = false;
                if (tourEnCours) {
                    setTourEnCours(false);
                    btnFinirTour.setEnabled(false);
                    btnTamalou.setEnabled(false);

                    System.out.println("Appel de passerTourSuivant()");
                    passerTourSuivant();

                    SwingUtilities.invokeLater(() -> {
                        mettreAJourAffichage();
                        revalidate();
                        repaint();
                    });
                }
            }
        });
        panelBouton.add(btnFinirTour);

        southPanel.add(panelBouton, BorderLayout.SOUTH);
        this.add(southPanel, BorderLayout.SOUTH);

        JPanel joueur2PanelGauche = new JPanel(new GridBagLayout());
        joueur2PanelGauche.setOpaque(false);
        GridBagConstraints gbcGauche = new GridBagConstraints();
        gbcGauche.gridx = 10;
        gbcGauche.gridy = 0;
        gbcGauche.anchor = GridBagConstraints.CENTER;
        joueur2PanelGauche.add(mainJoueur2Vue, gbcGauche);
        this.add(joueur2PanelGauche, BorderLayout.WEST);

        JPanel joueur3PanelDroite = new JPanel(new GridBagLayout());
        joueur3PanelDroite.setOpaque(false);
        GridBagConstraints gbcDroite = new GridBagConstraints();
        gbcDroite.gridx = 10;
        gbcDroite.gridy = 0;
        gbcDroite.anchor = GridBagConstraints.CENTER;
        joueur3PanelDroite.add(mainJoueur3Vue, gbcDroite);
        this.add(joueur3PanelDroite, BorderLayout.EAST);

        JPanel defaussePiochePanel = new JPanel(new GridLayout(1, 3, 20, 0));
        defaussePiochePanel.setOpaque(false);

        defaussePanel = new JLabel();
        defaussePanel.setPreferredSize(new Dimension(80, 120));
        defaussePanel.setHorizontalAlignment(SwingConstants.CENTER);
        defaussePanel.setBackground(Color.BLACK);

        vueCartePiochéePanel = new JPanel(new BorderLayout());
        vueCartePiochéePanel.setOpaque(false);
        vueCartePiochéePanel.setPreferredSize(new Dimension(80, 120));

        cartePiochéeLabel = new JLabel("Aucune carte", SwingConstants.CENTER);
        vueCartePiochéePanel.add(cartePiochéeLabel, BorderLayout.CENTER);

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
        defaussePiochePanel.add(vueCartePiochéePanel);
        defaussePiochePanel.add(piochePanel);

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

        JPanel joueur4PanelHaut = new JPanel();
        joueur4PanelHaut.setLayout(new BoxLayout(joueur4PanelHaut, BoxLayout.Y_AXIS));
        joueur4PanelHaut.setOpaque(false);

        tourActuelLabel = new JLabel("Tour de : Joueur " + (currentPlayerIndex + 1));
        tourActuelLabel.setHorizontalAlignment(SwingConstants.CENTER);
        tourActuelLabel.setForeground(Color.WHITE);
        tourActuelLabel.setFont(new Font("Arial", Font.BOLD, 24));
        tourActuelLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        joueur4PanelHaut.add(tourActuelLabel);

        joueur4PanelHaut.add(Box.createVerticalStrut(10));

        JPanel joueur4MainPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        joueur4MainPanel.setOpaque(false);
        joueur4MainPanel.add(mainJoueur4Vue);
        joueur4PanelHaut.add(joueur4MainPanel);

        this.add(joueur4PanelHaut, BorderLayout.NORTH);

        // --- Remplace les listeners pour utiliser le joueur courant ---
        piocheLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (!deck.piocheEstVide() && tourEnCours && !pressed) {
                    pressed = true;
                    btnFinirTour.setEnabled(true);
                    btnTamalou.setEnabled(true);
                    piocherCarte();
                }
            }
        });

        defaussePanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (!deck.defausseEstVide() && tourEnCours && !pressed) {
                    btnFinirTour.setEnabled(true);
                    btnTamalou.setEnabled(true);
                    pressed = true;
                    piocherCarteDefausse();
                }
            }
        });

        this.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "menu"); // bind echap a une action
        this.getActionMap().put("menu", new AbstractAction() { // définie l'action quand on press echap
            @Override
            public void actionPerformed(ActionEvent e) {
                afficherMenu();
            }
        });
    }

    public void setTourEnCours(boolean valeur) {
        this.tourEnCours = valeur;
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
        afficherScores(g);
    }

    private void afficherMenu() {
        String[] options = { "Reprendre", "Options", "Quitter" };
        Runnable[] actions = new Runnable[3];
        actions[0] = () -> {
        };
        actions[1] = () -> {
            JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
            frame.setContentPane(new game.menu.OptionsMenu(frame, musique, this));
            frame.revalidate();
        };
        actions[2] = () -> System.exit(0);

        showElegantPopup("Choisissez une option :", options, actions, -200);
    }

    public void afficherScores(Graphics g) {
        g.setFont(new Font("Arial", Font.PLAIN, 12));
        g.setColor(Color.WHITE);

        int x = 10;
        int y = 20;

        g.drawString("Joueur 1: " + joueurs.get(0).getScore(), x, y);
        g.drawString("Joueur 2: " + joueurs.get(1).getScore(), x, y + 15);
        g.drawString("Joueur 3: " + joueurs.get(2).getScore(), x, y + 30);
        g.drawString("Joueur 4: " + joueurs.get(3).getScore(), x, y + 45);
    }

    private void piocherCarte() {
        Joueur joueurCourant = getJoueurCourant();
        MainJoueurVue mainVue = getMainJoueurVueCourant();
        Carte carte = deck.piocher();
        musique.playSoundEffect("Musique/Cartepioche.wav");
        if (carte != null) {
            try {
                String imagePath = getImagePath(carte);
                Image img = ImageIO.read(new File(imagePath));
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
                    int divisor = Math.max(1, (steps - step + 1));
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
            afficherPopupChoix(carte);
        } else {
            cartePiochéeLabel.setText("Pioche vide");
        }
    }

    private String getImagePath(Carte carte) {
        String themePath = "Images/" + CarteVue.themeFolder + "/";

        if (carte.isVisible()) {
            String couleur = carte.getCouleur().toString().toLowerCase();
            String valeur;

            switch (carte.getType()) {
                case VALET -> valeur = "V";
                case DAME -> valeur = "D";
                case ROI -> valeur = "R";
                case JOKER -> {
                    return themePath + (carte.isRed() ? "Joker-rouge-1.png" : "Joker-noir-1.png");
                }
                default -> valeur = String.format("%02d", carte.getType().ordinal() + 1);
            }

            return themePath + valeur + "-" + couleur + "-1.png";
        } else {
            return themePath + "dos-bleu-1.png";
        }
    }

    private void afficherCartePiochée(Carte carte) {
        try {
            if (!carte.isVisible()) {
                carte.retourner();
            }
            String imagePath = getImagePath(carte);
            Image img = ImageIO.read(new File(imagePath));
            img = img.getScaledInstance(80, 120, Image.SCALE_SMOOTH);
            cartePiochéeLabel.setIcon(new ImageIcon(img));
            cartePiochéeLabel.setText("");
        } catch (IOException e) {
            cartePiochéeLabel.setText("Carte piochée");
        }
    }

    private void piocherCarteDefausse() {
        Joueur joueurCourant = getJoueurCourant();
        MainJoueurVue mainVue = getMainJoueurVueCourant();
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

    private void afficherPopupChoix(Carte cartePiochée) {
        Joueur joueurCourant = getJoueurCourant();
        MainJoueurVue mainVue = getMainJoueurVueCourant();
        String[] options = { "Échanger", "Défausser" };
        Runnable[] actions = new Runnable[2];
        actions[0] = () -> echangerCarteAvecMain(cartePiochée);
        actions[1] = () -> {
            if (cartePiochée.possedeEffet()) {
                String[] effetOptions = { "Activer l'effet", "Ignorer" };
                Runnable[] effetActions = new Runnable[2];
                effetActions[0] = () -> joueurCourant.activerEffetCarte(cartePiochée, deck);
                effetActions[1] = null;
                showElegantPopup("Voulez-vous activer l'effet de cette carte ?", effetOptions, effetActions);
            }
            joueurCourant.defausserCarte(deck, cartePiochée);
            afficherDerniereCarteDefausse();
            cartePiochéeLabel.setText("Aucune carte");
            cartePiochéeLabel.setIcon(null);
        };
        showElegantPopup("Que voulez-vous faire avec cette carte ?\n" + cartePiochée, options, actions, -250);
        compteurLabel.setText("Cartes: " + deck.getTaillePioche());
    }

    private void echangerCarteAvecMain(Carte cartePiochée) {
        Joueur joueurCourant = getJoueurCourant();
        MainJoueurVue mainVue = getMainJoueurVueCourant();
        if (joueurCourant.getMain().isEmpty()) {
            showElegantPopup("Vous n'avez pas de carte à échanger.", new String[] { "OK" }, new Runnable[] { null });
            return;
        }
        String[] cartesMain = new String[joueurCourant.getMain().size()];
        Runnable[] actions = new Runnable[joueurCourant.getMain().size()];
        for (int i = 0; i < joueurCourant.getMain().size(); i++) {
            cartesMain[i] = "Carte " + (i + 1);
            final int index = i;
            actions[i] = () -> {
                joueurCourant.echangerCarte(deck, cartePiochée, index);
                afficherDerniereCarteDefausse();
                mainVue.actualiserAffichage(joueurCourant);
                this.repaint();
                cartePiochéeLabel.setText("Aucune carte");
                cartePiochéeLabel.setIcon(null);
            };
        }
        showElegantPopup("Choisissez une carte à échanger :", cartesMain, actions);
    }

    private void afficherDerniereCarteDefausse() {
        // Récupère la dernière carte de la défausse
        Carte carteDefausse = deck.voirDerniereCarteDefausse();

        // Supprime tout contenu précédent
        defaussePanel.removeAll();
        defaussePanel.setLayout(new GridBagLayout()); // Utilise un layout qui centre

        if (carteDefausse != null) {
            try {
                String themePath = "Images/" + CarteVue.themeFolder + "/"; // Utilisation du thème global
                String couleur = carteDefausse.getCouleur().toString().toLowerCase();
                String valeur;

                switch (carteDefausse.getType()) {
                    case VALET:
                        valeur = "V";
                        break;
                    case DAME:
                        valeur = "D";
                        break;
                    case ROI:
                        valeur = "R";
                        break;
                    case JOKER:
                        valeur = "Joker";
                        break;
                    default:
                        valeur = String.format("%02d", carteDefausse.getType().ordinal() + 1);
                }

                // Construire le chemin de l'image en fonction du thème et de la carte
                String imagePath;
                if ("Joker".equals(valeur)) {
                    imagePath = themePath + valeur + "-" + (carteDefausse.isRed() ? "rouge" : "noir") + "-1.png";
                } else {
                    imagePath = themePath + valeur + "-" + couleur + "-1.png";
                }
                Image img = ImageIO.read(new File(imagePath));
                img = img.getScaledInstance(77, 117, Image.SCALE_SMOOTH);
                JLabel carteLabel = new JLabel(new ImageIcon(img)) {
                    @Override
                    public Dimension getPreferredSize() {
                        return new Dimension(77, 117); // Dimensions fixes
                    }
                };
                defaussePanel.add(carteLabel);
            } catch (IOException e) {
                // En cas d'erreur, affiche un texte d'erreur centré
                JLabel erreurLabel = new JLabel("Erreur", SwingConstants.CENTER);
                defaussePanel.add(erreurLabel);
            }
        } else {
            // Si la défausse est vide
            JLabel videLabel = new JLabel("Aucune carte", SwingConstants.CENTER);
            defaussePanel.add(videLabel);
        }

        // Force la mise à jour de l'affichage
        defaussePanel.revalidate();
        defaussePanel.repaint();
    }

    @Override
    public void actualiser() {
        mettreAJourAffichage();
    }

    private void mettreAJourAffichage() {
        mainJoueur1Vue.actualiserAffichage(joueur1);
        mainJoueur2Vue.actualiserAffichage(joueur2);
        mainJoueur3Vue.actualiserAffichage(joueur3);
        mainJoueur4Vue.actualiserAffichage(joueur4);
        actuThemePioche();
        // Met en surbrillance la main du joueur courant (optionnel)
        mainJoueur1Vue.setBorder(currentPlayerIndex == 0 ? BorderFactory.createLineBorder(Color.YELLOW, 3) : null);
        mainJoueur2Vue.setBorder(currentPlayerIndex == 1 ? BorderFactory.createLineBorder(Color.YELLOW, 3) : null);
        mainJoueur3Vue.setBorder(currentPlayerIndex == 2 ? BorderFactory.createLineBorder(Color.YELLOW, 3) : null);
        mainJoueur4Vue.setBorder(currentPlayerIndex == 3 ? BorderFactory.createLineBorder(Color.YELLOW, 3) : null);
        defaussePanel.setIcon(null);
        if (Game.variante == Variante.V_ONE && !done) { // initialise l'affiche du tableau valo
            valoPanel.removeAll();
            actuvalo();
            done = true;
        }
        afficherDerniereCarteDefausse();
        compteurLabel.setText("Cartes: " + deck.getTaillePioche());
        mettreAJourScores();
        this.revalidate();
        this.repaint();
    }

    private void passerTourSuivant() {
        System.out.println("Passage au joueur suivant !");
        if (deck.piocheEstVide()) {
            deck.remplirPioche();
            mettreAJourAffichage();
        }
        currentPlayerIndex = (currentPlayerIndex + 1) % joueurs.size();
        Joueur currentPlayer = getJoueurCourant();
        System.out.println("C'est au tour du joueur " + (currentPlayerIndex + 1));
        setTourEnCours(true);

        piocheLabel.setEnabled(true);
        defaussePanel.setEnabled(true);
        mettreAJourAffichage();
        tourActuelLabel.setText("Tour de : Joueur " + (currentPlayerIndex + 1));
        if (deck.piocheEstVide() && deck.defausseEstVide()) {
            System.out.println("La partie est terminée !");
            JFrame fenetre = (JFrame) SwingUtilities.getWindowAncestor(this);
            fenetre.dispose();
        }
    }

    private void mettreAJourScores() {
        for (int i = 0; i < joueurs.size(); i++) {
            Joueur j = joueurs.get(i);
            scoreLabels.get(i).setText("Joueur " + j.getJoueurID() + " : " + j.getScore() + " points");
        }
    }

    // Ajoute une méthode utilitaire pour obtenir le joueur courant
    private Joueur getJoueurCourant() {
        return joueurs.get(currentPlayerIndex);
    }

    // Ajoute une méthode utilitaire pour obtenir la vue de la main du joueur
    // courant
    private MainJoueurVue getMainJoueurVueCourant() {
        switch (currentPlayerIndex) {
            case 0:
                return mainJoueur1Vue;
            case 1:
                return mainJoueur2Vue;
            case 2:
                return mainJoueur3Vue;
            case 3:
                return mainJoueur4Vue;
            default:
                return mainJoueur1Vue;
        }
    }

    public void afficherMainsDepart() {
        setComponentsEnabled(false); // Désactive les boutons pendant la présentation
        setTourEnCours(false);
        new javax.swing.SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                for (int i = 0; i < joueurs.size(); i++) {
                    currentPlayerIndex = i;
                    // Rendre visibles uniquement les 2 premières cartes du joueur courant
                    ArrayList<game.carte.Carte> main = joueurs.get(i).getMain();
                    for (int j = 0; j < main.size(); j++) {
                        if (j < 2 && !main.get(j).isVisible()) {
                            main.get(j).retourner();
                        } else if (j >= 2 && main.get(j).isVisible()) {
                            main.get(j).retourner(); // S'assure que les autres restent cachées
                        }
                    }
                    tourActuelLabel.setText("Regardez vos cartes ! Joueur " + (i + 1));
                    mettreAJourAffichage();
                    Thread.sleep(5000); // 5 secondes d'affichage

                    // Re-cache les 2 premières cartes du joueur courant
                    for (int j = 0; j < main.size(); j++) {
                        if (j < 2 && main.get(j).isVisible()) {
                            main.get(j).retourner();
                        }
                    }
                    mettreAJourAffichage();
                    Thread.sleep(800); // Petite pause entre joueurs
                }
                return null;
            }

            @Override
            protected void done() {
                // Après la présentation, démarre la partie normalement
                currentPlayerIndex = 0;
                tourActuelLabel.setText("Tour de : Joueur 1");
                mettreAJourAffichage();
                setComponentsEnabled(true); // Réactive les boutons
                btnFinirTour.setEnabled(false);
                btnTamalou.setEnabled(false);
                setTourEnCours(true);
            }
        }.execute();
    }

    /**
     * Active ou désactive tous les boutons et actions du plateau.
     */
    public void setComponentsEnabled(boolean enabled) {
        if (btnFinirTour != null)
            btnFinirTour.setEnabled(enabled);
        if (btnTamalou != null)
            btnTamalou.setEnabled(enabled);
        if (piocheLabel != null)
            piocheLabel.setEnabled(enabled);
        if (defaussePanel != null)
            defaussePanel.setEnabled(enabled);
        // Ajoute ici d'autres composants si besoin
    }

    private void showElegantPopup(String message, String[] options, Runnable[] actions) {
        showElegantPopup(message, options, actions, 0);
    }

    private void showElegantPopup(String message, String[] options, Runnable[] actions, int verticalOffset) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), true);
        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        dialog.setLayout(new BorderLayout());
        dialog.getRootPane().setBorder(BorderFactory.createLineBorder(new Color(255, 215, 0), 4, true));
        dialog.getContentPane().setBackground(new Color(20, 20, 20, 230));

        JLabel label = new JLabel(
                "<html><div style='text-align:center;'>" + message.replace("\n", "<br>") + "</div></html>");
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Georgia", Font.BOLD, 22));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setBorder(BorderFactory.createEmptyBorder(30, 30, 10, 30));
        dialog.add(label, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 20));
        buttonPanel.setOpaque(false);

        for (int i = 0; i < options.length; i++) {
            buttonPanel.add(createElegantButton(options[i], actions[i], dialog));
        }
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        if (verticalOffset != 0) {
            Point loc = dialog.getLocation();
            dialog.setLocation(loc.x, loc.y + verticalOffset);
        }
        dialog.setVisible(true);
    }

    private JButton createElegantButton(String text, Runnable action, JDialog dialog) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Georgia", Font.BOLD, 18));
        btn.setBackground(new Color(255, 215, 0));
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 25, 8, 25));
        btn.addActionListener(e -> {
            dialog.dispose();
            if (action != null)
                action.run();
        });
        return btn;
    }

    public void setCarteVisible(boolean visible) {
        this.isCardsVisible = visible;
    }

    public void retournerCartesJoueurs(ArrayList<Joueur> joueurs) {
        // Afficher les cartes (exécuté dans l'EDT)
        SwingUtilities.invokeLater(() -> {
            for (Joueur joueur : joueurs) {
                for (Carte carte : joueur.getMain()) {
                    carte.retourner(); // Rendre la carte visible
                    System.out.println("Carte retournée visible: " + carte);
                }
            }
            mettreAJourAffichage();
            repaint();
        });

        // Démarrer un Timer qui exécutera le code après 5 secondes
        Timer timer = new Timer(5000, e -> {
            SwingUtilities.invokeLater(() -> {
                for (Joueur joueur : joueurs) {
                    for (Carte carte : joueur.getMain()) {
                        carte.retourner(); // Cacher la carte à nouveau
                        System.out.println("Carte retournée face cachée: " + carte);
                    }
                }
                mettreAJourAffichage();
                repaint();
            });
        });

        timer.setRepeats(false); // On l'exécute une seule fois
        timer.start(); // Lancer le timer
    }

    public static void actuvalo() {
        for (Carte c : Manche.valorisee) {
            JLabel label = new JLabel();
            if (c == null) {
                try {
                    Image img = ImageIO.read(new File("Images/dos-bleu-1.png"));
                    img = img.getScaledInstance(80, 120, Image.SCALE_SMOOTH);
                    label.setIcon(new ImageIcon(img));
                } catch (IOException e) {
                    label.setText("Erreur");
                }
            } else {
                try {
                    String couleur = c.getCouleur().toString().toLowerCase();
                    String valeur;
                    switch (c.getType()) {
                        case VALET -> valeur = "V";
                        case DAME -> valeur = "D";
                        case ROI -> valeur = "R";
                        case JOKER -> valeur = "Joker";
                        default -> valeur = String.format("%02d", c.getType().ordinal() + 1);
                    }
                    Image img;
                    if ("Joker".equals(valeur) && c.isRed()) {
                        img = ImageIO.read(new File("Images/" + valeur + "-" + "rouge" + "-1.png"));
                    } else if ("Joker".equals(valeur) && !c.isRed()) {
                        img = ImageIO.read(new File("Images/" + valeur + "-" + "noir" + "-1.png"));
                    } else {
                        img = ImageIO.read(new File("Images/" + valeur + "-" + couleur + "-1.png"));
                    }
                    img = img.getScaledInstance(80, 120, Image.SCALE_SMOOTH);
                    label.setIcon(new ImageIcon(img));
                    label.setText("");
                } catch (IOException e) {
                    label.setText("Carte piochée");
                }
            }
            valoPanel.add(label);
        }
    }

    private void actuThemePioche() {
        try {
            Image img = ImageIO.read(new File("Images/" + CarteVue.themeFolder + "/dos-bleu-1.png"));
            img = img.getScaledInstance(80, 120, Image.SCALE_SMOOTH);
            piocheLabel.setIcon(new ImageIcon(img));
        } catch (IOException e) {
            piocheLabel.setText("Erreur");
        }
    }
}