package game;

import static game.Manche.nbrvalo;
import game.carte.Carte;
import game.music_de_fond.Musique;
import game.view.*;
import game.menu.*;
import game.menu.Menu;

import java.awt.*;
import game.carte.Couleur;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import game.carte.Type;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.Border;



import game.Settings;
import java.util.Random;


public class PlateauGraphique extends JPanel implements Observateur {
    private Plateau plateau;
    private Image tapisImage;
    private MainJoueurVue mainJoueurVue;
    private MainJoueurIAVue mainJoueurIAVue;
    private MainJoueurIAVue mainJoueurIAVue2;
    private MainJoueurIAVue mainJoueurIAVue3;
    private Deck deck;
    private Joueur joueur;
    private JoueurIA iaJoueur;
    private JoueurIA iaJoueur2;
    private JoueurIA iaJoueur3;
    private JLabel piocheLabel;
    private JLabel compteurLabel;
    private JPanel vueCartePiochéePanel;
    private JLabel cartePiochéeLabel;
    private JLabel defaussePanel;
    private JLabel carteAnimeeLabel;
    private int animationX, animationY;
    private Timer animationTimer;
    private Musique musique;
    private int currentPlayerIndex = 0;
    private ArrayList<Joueur> joueurs;
    private JLabel tourActuelLabel;
    private JPanel scorePanel;
    private JPanel valoPanel;
    private ArrayList<JLabel> scoreLabels;
    private JButton btnTamalou;
    private JButton btnFinirTour;
    private JTextArea chatArea;
    private boolean tourEnCours = true;
    private boolean isCardsVisible = false;
    public boolean done = false;
    private boolean piocheDefausseSelectionnee = false;
    private DuelAnimationPanel animationPanel;
    private JPanel animationLayer;
    private int pouvoirActif = -1;
    private JButton btnPouvoir; // pour pouvoir le désactiver
    private JPanel tutorielPanel;
    private boolean tutorielVisible = false;
    private boolean afficherTutorielAuDemarrage = false;

    private Game game;
    private boolean pressed = false;


    public PlateauGraphique(Plateau plateau, Joueur joueur, JoueurIA iaJoueur, JoueurIA iaJoueur2, JoueurIA iaJoueur3,
            Deck deck, Musique musique,
            ArrayList<Joueur> joueurs, Game game, boolean tutoriel) {
        this.game = game;
        this.musique = musique;
        this.plateau = plateau;
        this.deck = deck;
        this.joueur = joueur;
        this.iaJoueur = iaJoueur;
        this.iaJoueur2 = iaJoueur2;
        this.iaJoueur3 = iaJoueur3;
        this.joueurs = joueurs;
        this.afficherTutorielAuDemarrage = tutoriel;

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

        Border surbrillance = BorderFactory.createLineBorder(Color.RED, 3);
        Border normal = BorderFactory.createLineBorder(Color.GRAY, 1);

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setBackground(Color.BLACK);
        chatArea.setForeground(Color.WHITE);
        chatArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(chatArea);
        scrollPane.setBounds(10, 800, 400, 120);
        add(scrollPane);

        // Création du panneau de score en haut à gauche
        scorePanel = new JPanel();
        scorePanel.setLayout(new GridLayout(joueurs.size(), 1)); // Une ligne par joueur
        scorePanel.setOpaque(true);
        scorePanel.setBackground(new Color(255, 255, 255, 150)); // Fond semi-transparent

        if (Game.gamemode == 1) {
            valoPanel = new JPanel();
            valoPanel.setLayout(new GridLayout(1, 5));
            valoPanel.setBackground(new Color(255, 255, 255, 150));
            valoPanel.setBounds(width - 450, 0, 450, 140);
            this.add(valoPanel);
        }

        // Initialisation des labels pour chaque joueur
        scoreLabels = new ArrayList<>();
        for (Joueur j : joueurs) {
            JLabel label = new JLabel(j.getNom() + " : " + j.getScore() + " points");
            scoreLabels.add(label);
            scorePanel.add(label);
        }

        // Ajout du panneau des scores en haut à gauche
        this.add(scorePanel, BorderLayout.WEST);

        // Vue pour la main du joueur
        this.mainJoueurVue = new MainJoueurVue(joueur);
        // Vue pour la main de l'IA
        this.mainJoueurIAVue = new MainJoueurIAVue(iaJoueur);
        this.mainJoueurIAVue2 = new MainJoueurIAVue(iaJoueur2);
        this.mainJoueurIAVue3 = new MainJoueurIAVue(iaJoueur3);

        // Panel pour contenir la main du joueur et le bouton
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.setOpaque(false);

        // Panel pour la main du joueur (au centre du southPanel)
        JPanel mainPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        mainPanel.setOpaque(false);
        mainPanel.add(mainJoueurVue);
        southPanel.add(mainPanel, BorderLayout.CENTER);

        // Panel pour le bouton (en bas à droite du southPanel)
        JPanel panelBouton = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBouton.setOpaque(false);
        btnTamalou = new JButton("Annoncer Tamalou");
        btnTamalou.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pressed = false;
                System.out.println("Joueur " + (currentPlayerIndex + 1) + " a annoncé Tamalou!");
                game.annoncerTamalou(joueur);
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

        if (Settings.isPouvoirActif()) {
            Random rand = new Random();
            pouvoirActif = 1 + rand.nextInt(7);
            System.out.println("Pouvoir pour ce tour : " + pouvoirActif);
            if (btnPouvoir != null) {
                btnPouvoir.setEnabled(true);
            }
        } else {
            pouvoirActif = -1;
        }

        if (Settings.isPouvoirActif()) {
            btnPouvoir = new JButton("Pouvoir");
            btnPouvoir.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    switch (pouvoirActif) {
                        case 1:
                            joueur.activerEffetCarte2(Type.SEPT);
                            break;
                        case 2:
                            joueur.activerEffetCarte2(Type.NEUF);
                            break;
                        case 3:
                            joueur.activerEffetCarte2(Type.VALET);
                            break;
                        case 4:
                            joueur.activerEffetCarte2(Type.ROI);
                            break;
                        case 5:
                            joueur.activerEffetCarte2(Type.DEUX);
                            break;
                        case 6:
                            joueur.activerEffetCarte2(Type.TROIS);
                            break;
                        case 7:
                            joueur.activerEffetCarte2(Type.QUATRE);
                            break;
                        default:
                            afficherMessageIA("Pas de pouvoir disponible.");
                    }

                    // Désactive le bouton pour empêcher d'utiliser le pouvoir plusieurs fois
                    btnPouvoir.setEnabled(false);
                }
            });
            panelBouton.add(btnPouvoir);
        }

        southPanel.add(panelBouton, BorderLayout.SOUTH);

        // Ajout du panneau sud contenant la main du joueur et le bouton
        this.add(southPanel, BorderLayout.SOUTH);

        // ----- IA à gauche (centrée verticalement) -----
        JPanel iaPanelGauche = new JPanel(new GridBagLayout());
        iaPanelGauche.setOpaque(false);
        GridBagConstraints gbcGauche = new GridBagConstraints();
        gbcGauche.gridx = 0;
        gbcGauche.gridy = 0;
        gbcGauche.anchor = GridBagConstraints.CENTER;
        JLabel nomJoueurGauche = new JLabel("Joueur 2");
        nomJoueurGauche.setForeground(Color.WHITE);
        nomJoueurGauche.setFont(new Font("Arial", Font.BOLD, 18));
        iaPanelGauche.add(nomJoueurGauche, gbcGauche);
        gbcGauche.gridy = 1;
        iaPanelGauche.add(mainJoueurIAVue, gbcGauche);
        this.add(iaPanelGauche, BorderLayout.WEST);

        // ----- IA à droite (centrée verticalement) -----
        JPanel iaPanelDroite = new JPanel(new GridBagLayout());
        iaPanelDroite.setOpaque(false);
        GridBagConstraints gbcDroite = new GridBagConstraints();
        gbcDroite.gridx = 0;
        gbcDroite.gridy = 0;
        gbcDroite.anchor = GridBagConstraints.CENTER;
        JLabel nomJoueurDroite = new JLabel("Joueur 3");
        nomJoueurDroite.setForeground(Color.WHITE);
        nomJoueurDroite.setFont(new Font("Arial", Font.BOLD, 18)); // Police plus grande
        iaPanelDroite.add(nomJoueurDroite, gbcDroite);
        gbcDroite.gridy = 1;
        iaPanelDroite.add(mainJoueurIAVue2, gbcDroite);
        this.add(iaPanelDroite, BorderLayout.EAST);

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

        piocheLabel.setBorder(surbrillance);

        compteurLabel = new JLabel("Cartes: " + deck.getTaillePioche(), SwingConstants.CENTER);

        piochePanel.add(piocheLabel, BorderLayout.CENTER);
        piochePanel.add(compteurLabel, BorderLayout.SOUTH);

        // Ajout au panel principal
        defaussePiochePanel.add(defaussePanel);
        defaussePiochePanel.add(vueCartePiochéePanel);
        defaussePiochePanel.add(piochePanel);

        if (deck.defausseEstVide()) {
            defaussePanel.setBorder(normal);
        }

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

        // ----- IA en haut (centrée horizontalement) -----
        JPanel iaPanelHaut = new JPanel();
        iaPanelHaut.setLayout(new BoxLayout(iaPanelHaut, BoxLayout.Y_AXIS)); // Layout vertical
        iaPanelHaut.setOpaque(false);

        // Label du tour actuel (en haut)
        tourActuelLabel = new JLabel("Tour de : Joueur " + (currentPlayerIndex + 1));
        tourActuelLabel.setHorizontalAlignment(SwingConstants.CENTER);
        tourActuelLabel.setForeground(Color.WHITE);
        tourActuelLabel.setFont(new Font("Arial", Font.BOLD, 24));
        tourActuelLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        iaPanelHaut.add(tourActuelLabel);

        // Espace
        iaPanelHaut.add(Box.createVerticalStrut(10));

        // Label "Joueur 4"
        JLabel nomJoueurHaut = new JLabel("Joueur 4");
        nomJoueurHaut.setForeground(Color.WHITE);
        nomJoueurHaut.setFont(new Font("Arial", Font.BOLD, 18));
        nomJoueurHaut.setAlignmentX(Component.CENTER_ALIGNMENT);
        iaPanelHaut.add(nomJoueurHaut);

        // 🔽 Réduction de l'espacement ici 🔽
        iaPanelHaut.add(Box.createVerticalStrut(2));

        // La main de l'IA
        JPanel iaMainPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        iaMainPanel.setOpaque(false);
        iaMainPanel.add(mainJoueurIAVue3);
        iaPanelHaut.add(iaMainPanel);

        // Ajouter le panneau au layout principal
        this.add(iaPanelHaut, BorderLayout.NORTH);

        // Ajouter un événement de clic sur la pioche
        piocheLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (!deck.piocheEstVide() && currentPlayerIndex == 0 && !isCardsVisible && !pressed) {
                    pressed = true;
                    musique.playSoundEffect("Musique/Cartepioche.wav");
                    piocheDefausseSelectionnee = true;
                    piocheLabel.setBorder(normal);
                    defaussePanel.setBorder(normal);
                    SwingUtilities.invokeLater(() -> {
                        if(afficherTutorielAuDemarrage){
                        afficherTutorielApresPioche();
                        btnTamalou.setEnabled(false);
                        btnFinirTour.setEnabled(true);
                        piocheLabel.setEnabled(false);
                        defaussePanel.setEnabled(false);
                    }
                    });

                    piocherCarte();
                }
            }

            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                // Appliquer l'effet de surbrillance, par exemple en ajoutant une bordure jaune
                // piocheLabel.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 2));
                piocheLabel.setBorder(normal);
                // Ou changer le fond :
                // piocheLabel.setBackground(Color.YELLOW);
                // piocheLabel.setOpaque(true);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                // Réinitialiser l'apparence normale
                if (!piocheDefausseSelectionnee) {
                    piocheLabel.setBorder(surbrillance);
                }
                // Si tu as modifié le fond, penser à réinitialiser :
                // piocheLabel.setBackground(null);
                // piocheLabel.setOpaque(false);
            }
        });

        defaussePanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (!deck.defausseEstVide() && currentPlayerIndex == 0 && !isCardsVisible && !pressed) {
                    pressed = true;
                    musique.playSoundEffect("Musique/Cartepioche.wav");
                    piocheDefausseSelectionnee = true;
                    piocheLabel.setBorder(normal);
                    defaussePanel.setBorder(normal);
                    piocherCarteDefausse();
                }
            }

            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                // Appliquer l'effet de surbrillance, par exemple en ajoutant une bordure jaune
                defaussePanel.setBorder(normal);
                // Ou changer le fond :
                // piocheLabel.setBackground(Color.YELLOW);
                // piocheLabel.setOpaque(true);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                // Réinitialiser l'apparence normale
                if (!piocheDefausseSelectionnee && !deck.defausseEstVide()) {
                    defaussePanel.setBorder(surbrillance);
                }
                // Si tu as modifié le fond, penser à réinitialiser :
                // piocheLabel.setBackground(null);
                // piocheLabel.setOpaque(false);
            }

        });

        btnFinirTour.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pressed = false;
                piocheDefausseSelectionnee = false;
                btnFinirTour.setEnabled(false);
                mettreAJourAffichage();

                AnimationTourPanel animationTamalou = new AnimationTourPanel();
                animationTamalou.setBounds(0, 0, getWidth(), getHeight()); // Plein écran
                PlateauGraphique.this.add(animationTamalou);

                PlateauGraphique.this.revalidate();
                PlateauGraphique.this.repaint();

                // Supprimer l'animation après 3 secondes
                Timer removeTimer = new Timer(3000, new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        PlateauGraphique.this.remove(animationTamalou);
                        PlateauGraphique.this.revalidate();
                        PlateauGraphique.this.repaint();
                    }
                });
                removeTimer.setRepeats(false);
                removeTimer.start();
                SwingUtilities.invokeLater(() -> {
                    if(afficherTutorielAuDemarrage){
                    afficherTutorielFinTour();
                    }
                });
            }

        });

        btnTamalou.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pressed = false;
                piocheDefausseSelectionnee = false;
                piocheLabel.setBorder(surbrillance);
                defaussePanel.setBorder(normal);
                btnTamalou.setEnabled(false);
                mettreAJourAffichage();

                AnimationTamalouPanel animationTamalou = new AnimationTamalouPanel();
                animationTamalou.setBounds(0, 0, getWidth(), getHeight()); // Plein écran
                PlateauGraphique.this.add(animationTamalou);

                PlateauGraphique.this.revalidate();
                PlateauGraphique.this.repaint();

                // Supprimer l'animation après 3 secondes
                Timer removeTimer = new Timer(3000, new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        PlateauGraphique.this.remove(animationTamalou);
                        PlateauGraphique.this.revalidate();
                        PlateauGraphique.this.repaint();
                    }
                });
                removeTimer.setRepeats(false);
                removeTimer.start();
                SwingUtilities.invokeLater(() -> {
                    if(afficherTutorielAuDemarrage){
                        afficherTutorielTamalou();
                    }
                });
            }

        });


        SwingUtilities.invokeLater(() -> {
            creerPanneauTutoriel();
            if (afficherTutorielAuDemarrage) {
                afficherTutorielDebut();
            }
        });

        switch (pouvoirActif) {
            case 1:
                afficherMessageIA("Pouvoir 1 : Regarder une de ses cartes");
                break;
            case 2:
                afficherMessageIA("Pouvoir 2 : Regarder une carte d'un autre joueur");
                break;
            case 3:
                afficherMessageIA("Pouvoir 3 : Échanger DEUX cartes faces cachées");
                break;
            case 4:
                afficherMessageIA("Pouvoir 4 : Regarder une carte et décider de l'échanger");
                break;
            case 5:
                afficherMessageIA("Pouvoir 5 :voir toutes les cartes d'un joueur ");
                break;
            case 6:
                afficherMessageIA("Pouvoir 6 : Bruler une de vos cartes");
                break;
            case 7:
                afficherMessageIA("Pouvoir 7 : échange ta main complète avec un joueur");
                break;
            default:
                afficherMessageIA("Pas de pouvoir disponible.");
        }

    }

    public void setTourEnCours(boolean valeur) {
        this.tourEnCours = valeur;
    }

    public void afficherMessageIA(String message) {
        chatArea.append(message + "\n");
        chatArea.setCaretPosition(chatArea.getDocument().getLength()); // Scroll automatique vers le bas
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
        lancerAnimationDuel();

    }

    private void afficherTutorielDebut() {
        if (tutorielPanel == null) {
            creerPanneauTutoriel();
        }
        tutorielVisible = true;
        tutorielPanel.setVisible(true);
        // Positionnement correct après que le layout soit calculé
        tutorielPanel.setBounds(50, 50, 400, getHeight() - 100);
        repaint();
    }

    private void afficherMenu() {
        String[] options = { "Reprendre", "Options", "Quitter" };
        int choice = JOptionPane.showOptionDialog(
                this,
                "Choisissez une option:",
                "Menu",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]);
        if (choice == 0) {
            // Reprendre, on peut simplement fermer le menu
            return;
        } else if (choice == 1) {
            // Aller aux options
            JOptionPane.showMessageDialog(this, "Options non implémentées.");
        } else if (choice == 2) {
            // Quitter le jeu
            System.exit(0);
        }
    }

    public void afficherScores(Graphics g) {
        g.setFont(new Font("Arial", Font.PLAIN, 12));
        g.setColor(Color.WHITE);

        int x = 10; // Position X (gauche)
        int y = 20; // Position Y (haut)

        // Afficher le score de chaque joueur
        g.drawString("Joueur 1: " + joueurs.get(0).getScore(), x, y);
        g.drawString("Joueur 2: " + joueurs.get(1).getScore(), x, y + 15);
        g.drawString("Joueur 3: " + joueurs.get(2).getScore(), x, y + 30);
        g.drawString("Joueur 4: " + joueurs.get(3).getScore(), x, y + 45);
    }

    public void lancerAnimationDuel() {
        // Vérifie si l'animationPanel existe déjà, sinon initialise-le
        if (animationPanel == null) {
            animationPanel = new DuelAnimationPanel(() -> {
                // Suppression de l'animation une fois qu'elle est terminée
                PlateauGraphique.this.remove(animationPanel);
                PlateauGraphique.this.revalidate();
                PlateauGraphique.this.repaint();
            });
        }

        // Positionner l'animation sur toute la taille du plateau
        animationPanel.setBounds(0, 0, getWidth(), getHeight());

        // Vérification si animationPanel est déjà ajouté
        boolean found = false;
        for (Component component : this.getComponents()) {
            if (component == animationPanel) {
                found = true;
                break;
            }
        }

        // Ajouter animationPanel si ce n'est pas déjà fait
        if (!found) {
            this.add(animationPanel);
        }

        // Revalidate et repaint pour actualiser l'affichage
        this.revalidate();
        this.repaint();
    }

    private void piocherCarte() {

        Carte carte = deck.piocher();
        musique.playSoundEffect("Musique/Cartepioche.wav");
        if (carte != null) {
            try {
                String couleur = carte.getCouleur().toString().toLowerCase();
                String valeur;
                switch (carte.getType()) {
                    case VALET -> valeur = "V";
                    case DAME -> valeur = "D";
                    case ROI -> valeur = "R";
                    case JOKER -> valeur = "Joker";
                    default -> valeur = String.format("%02d", carte.getType().ordinal() + 1);
                }
                Image img;
                if ("Joker".equals(valeur) && carte.isRed()) {
                    img = ImageIO.read(new File("Images/" + valeur + "-" + "rouge" + "-1.png"));
                } else if ("Joker".equals(valeur) && !carte.isRed()) {
                    img = ImageIO.read(new File("Images/" + valeur + "-" + "noir" + "-1.png"));
                } else {
                    img = ImageIO.read(new File("Images/" + valeur + "-" + couleur + "-1.png"));
                }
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
                case JOKER -> valeur = "Joker";
                default -> valeur = String.format("%02d", carte.getType().ordinal() + 1);
            }
            Image img;
            if ("Joker".equals(valeur) && carte.isRed()) {
                img = ImageIO.read(new File("Images/" + valeur + "-" + "rouge" + "-1.png"));
            } else if ("Joker".equals(valeur) && !carte.isRed()) {
                img = ImageIO.read(new File("Images/" + valeur + "-" + "noir" + "-1.png"));
            } else {
                img = ImageIO.read(new File("Images/" + valeur + "-" + couleur + "-1.png"));
            }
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
    Runnable[] actions = new Runnable[2];
    actions[0] = () -> echangerCarteAvecMain(cartePiochée);
    actions[1] = () -> {
        if (cartePiochée.possedeEffet()) {
            String[] effetOptions = {"Activer l'effet", "Ignorer"};
            Runnable[] effetActions = new Runnable[2];
            effetActions[0] = () -> joueur.activerEffetCarte(cartePiochée, deck);
            effetActions[1] = null;
            showElegantPopup("Voulez-vous activer l'effet de cette carte ?", effetOptions, effetActions);
        }
        // ...existing code for animation and défausse...
        Point piochePosition = SwingUtilities.convertPoint(cartePiochéeLabel, 0, 0, this);
        animationX = piochePosition.x;
        animationY = piochePosition.y;
        carteAnimeeLabel.setLocation(animationX, animationY);
        carteAnimeeLabel.setVisible(true);
        Point targetPosition = SwingUtilities.convertPoint(defaussePanel, 
                defaussePanel.getWidth() / 2 - carteAnimeeLabel.getWidth() / 2, 
                defaussePanel.getHeight() / 2 - carteAnimeeLabel.getHeight() / 2, 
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
                    joueur.defausserCarte(deck, cartePiochée);
                    afficherDerniereCarteDefausse();
                    cartePiochéeLabel.setText("Aucune carte");
                    cartePiochéeLabel.setIcon(null);
                }
            }
        });
        animationTimer.start();
    };
    // Utilise le décalage vertical pour placer le popup plus haut
    showElegantPopup("Que voulez-vous faire avec cette carte ?\n" + cartePiochée, options, actions, -250);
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
        int indexCarteEchange = 0;
        if (choixCarte != null) {
            indexCarteEchange = Integer.parseInt(choixCarte.split(" ")[1]) - 1;
            joueur.echangerCarte(deck, cartePiochée, indexCarteEchange);
        } else {
            joueur.defausserCarte(deck, cartePiochée);
            joueur.activerEffetCarte(cartePiochée, deck);
        }

        // cartePiochée.retourner();
        afficherDerniereCarteDefausse();

        // FORCER LA MISE À JOUR DE L'AFFICHAGE
        mainJoueurVue.actualiserAffichage(joueur); // Met à jour les cartes affichées
        this.repaint(); // Redessine l'interface
        // passerTourSuivant(); // Passer automatiquement au tour suivant

        cartePiochéeLabel.setText("Aucune carte");
        cartePiochéeLabel.setIcon(null);
    }

    // Méthode pour afficher la dernière carte de la défausse dans le defaussePanel
    private void afficherDerniereCarteDefausse() {
        // Récupère la dernière carte de la défausse
        Carte carteDefausse = deck.voirDerniereCarteDefausse();

        // Supprime tout contenu précédent
        defaussePanel.removeAll();
        defaussePanel.setLayout(new GridBagLayout()); // Utilise un layout qui centre

        if (carteDefausse != null) {
            try {
                // Convertit la carte en image
                String couleur = carteDefausse.getCouleur().toString().toLowerCase();
                String valeur;

                // Gestion des valeurs spéciales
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
                Image img;
                if ("Joker".equals(valeur)) {
                    String couleurJoker = carteDefausse.isRed() ? "rouge" : "noir";
                    img = ImageIO.read(new File("Images/" + valeur + "-" + couleurJoker + "-1.png"));
                } else {
                    img = ImageIO.read(new File("Images/" + valeur + "-" + couleur + "-1.png"));
                }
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
        mettreAJourAffichage(); // Met à jour l'affichage du plateau
    }

    private void mettreAJourAffichage() {
        mainJoueurVue.actualiserAffichage(joueur); // Met à jour la main du joueur
        mainJoueurIAVue.actualiserAffichage(iaJoueur);
        mainJoueurIAVue2.actualiserAffichage(iaJoueur2);
        mainJoueurIAVue3.actualiserAffichage(iaJoueur3);

        if (Game.gamemode == 1 && !done) {
            valoPanel.removeAll();
            actuvalo();
            done = true;
        }

        defaussePanel.setIcon(null);
        afficherDerniereCarteDefausse(); // Met à jour la défausse
        compteurLabel.setText("Cartes: " + deck.getTaillePioche());
        mettreAJourScores();
        this.revalidate(); // Revalide le panneau
        this.repaint(); // Redessine le panneau
    }

    private void passerTourSuivant() {
        System.out.println("Passage au joueur suivant !");
        if (deck.piocheEstVide()) {
            deck.remplirPioche();
            mettreAJourAffichage();
        }
        currentPlayerIndex = (currentPlayerIndex + 1) % joueurs.size();
        Joueur currentPlayer = joueurs.get(currentPlayerIndex);

        if (currentPlayer instanceof JoueurIA) {
            btnFinirTour.setEnabled(false);
            btnTamalou.setEnabled(false);
            JoueurIA ia = (JoueurIA) currentPlayer;
            // Simuler un délai pour l'IA
            new Thread(() -> {
                try {
                    Thread.sleep(5000); // Délai de 5 secondes
                    ia.jouerTour(deck, joueurs, game);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
                // Passer immédiatement au tour suivant après l'IA
                SwingUtilities.invokeLater(this::passerTourSuivant);
            }).start();
        } else {
            Border surbrillance = BorderFactory.createLineBorder(Color.RED, 3);
            System.out.println("C'est au tour du joueur humain.");
            setTourEnCours(true);
            piocheLabel.setBorder(surbrillance);
            defaussePanel.setBorder(surbrillance);
            btnFinirTour.setEnabled(true);
            btnTamalou.setEnabled(true);
            piocheLabel.setEnabled(true);
            defaussePanel.setEnabled(true);

        }
        mettreAJourAffichage();

        if (!(currentPlayer instanceof JoueurIA)) {
            SwingUtilities.invokeLater(() -> {
                btnTamalou.setEnabled(true);
                System.out.println("btnTamalou activé après mise à jour !");
            });
        }

        tourActuelLabel.setText("Tour de : Joueur " + (currentPlayerIndex + 1));

        if (deck.piocheEstVide() && deck.defausseEstVide()) {
            System.out.println("La partie est terminée !");
            JFrame fenetre = (JFrame) SwingUtilities.getWindowAncestor(this);
            fenetre.dispose();
        }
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

    private void mettreAJourScores() {
        for (int i = 0; i < joueurs.size(); i++) {
            Joueur j = joueurs.get(i);
            scoreLabels.get(i).setText(j.getNom() + " : " + j.getScore() + " points");
        }
    }

    public void setComponentsEnabled(boolean enabled) {
        btnTamalou.setEnabled(enabled);
        btnFinirTour.setEnabled(enabled);
        piocheLabel.setEnabled(enabled);
        defaussePanel.setEnabled(enabled);
    }

    public void setCarteVisible(boolean visible) {
        this.isCardsVisible = visible;
    }

    private void majValo() {
        if (Game.gamemode == 1) {
            Carte c = Manche.valorisé.get(Manche.nbrvalo - 1);
            JLabel label = new JLabel();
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
            valoPanel.remove(nbrvalo - 1);
            valoPanel.add(label, Manche.nbrvalo - 1);
        }
    }

    private void actuvalo() {
        for (Carte c : Manche.valorisé) {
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

    
    private void creerPanneauTutoriel() {
        musique.playSoundEffect("Musique/me.wav");
        tutorielPanel = new JPanel();
        tutorielPanel.setLayout(new BorderLayout());
        tutorielPanel.setBackground(new Color(0, 0, 0, 180));
        tutorielPanel.setBounds(0, 0, getWidth() / 2, getHeight());
    
        // Panel principal pour le contenu
        JPanel mainContentPanel = new JPanel(new BorderLayout());
        mainContentPanel.setOpaque(false);
    
        // Contenu du tutoriel (texte)
        JTextArea texteTutoriel = new JTextArea();
        texteTutoriel.setText("TUTORIEL:\n\n"
                + "Voici le début du Tamalou\n"
                + "Regardez vos 2 premières cartes en bas de l'écran\n"
                + "Elles seront les seules cartes que vous verrez en début de jeu\n"
                + "Ces cartes serviront à calculer votre score");
        texteTutoriel.setEditable(false);
        texteTutoriel.setForeground(Color.WHITE);
        texteTutoriel.setFont(new Font("Arial", Font.BOLD, 16));
        texteTutoriel.setOpaque(false);
        texteTutoriel.setFocusable(false);
        texteTutoriel.setHighlighter(null);
    
        JPanel contenuPanel = new JPanel(new BorderLayout());
        contenuPanel.setOpaque(false);
        contenuPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        contenuPanel.add(texteTutoriel, BorderLayout.CENTER);
    
        // Ajout de l'image en bas à gauche
        try {
            Image img = ImageIO.read(new File("imageMenu/tete.jpg")); // Chemin de votre image
            img = img.getScaledInstance(200, 200, Image.SCALE_SMOOTH); // Taille ajustable
            JLabel imageLabel = new JLabel(new ImageIcon(img));
            
            // Panel pour positionner l'image en bas à gauche
            JPanel imagePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            imagePanel.setOpaque(false);
            imagePanel.add(imageLabel);
            
            // Ajout des composants au panel principal
            mainContentPanel.add(contenuPanel, BorderLayout.CENTER);
            mainContentPanel.add(imagePanel, BorderLayout.SOUTH);
        } catch (IOException e) {
            // Si l'image n'est pas trouvée, on utilise juste le texte
            mainContentPanel.add(contenuPanel, BorderLayout.CENTER);
            System.err.println("Image du tutoriel non trouvée");
        }
    
        tutorielPanel.add(mainContentPanel, BorderLayout.CENTER);
        tutorielPanel.setVisible(false);
    
        // ECOUTEUR GLOBAL SUR tutorielPanel
        MouseAdapter fermerTutoriel = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                btnTamalou.setEnabled(false);
                btnFinirTour.setEnabled(false);
                piocheLabel.setEnabled(true);
                defaussePanel.setEnabled(false);
                musique.playSoundEffect("Musique/po.wav");
                tutorielVisible = false;
                tutorielPanel.setVisible(false);
    
                afficherTutorielPioche();
            }
        };
        tutorielPanel.addMouseListener(fermerTutoriel);
    
        this.add(tutorielPanel);
        this.setComponentZOrder(tutorielPanel, 0);
    }
    
    private void afficherTutorielPioche() {
        musique.playSoundEffect("Musique/me.wav");
        JPanel tutorielPiochePanel = new JPanel();
        tutorielPiochePanel.setLayout(new BorderLayout());
        tutorielPiochePanel.setBackground(new Color(0, 0, 0, 180));
        tutorielPiochePanel.setBounds(0, 0, getWidth() / 2, getHeight());
    
        // Contenu du tutoriel
        JTextArea texteTutoriel = new JTextArea();
        texteTutoriel.setText("TUTORIEL:\n\n"
                + "Pour commencer, cliquez sur la pioche (le paquet de cartes illuminer en rouge)\n"
                + "");
        texteTutoriel.setEditable(false);
        texteTutoriel.setForeground(Color.WHITE);
        texteTutoriel.setFont(new Font("Arial", Font.BOLD, 16));
        texteTutoriel.setOpaque(false);
        texteTutoriel.setFocusable(false);
        texteTutoriel.setHighlighter(null);
    
        JPanel contenuPanel = new JPanel(new BorderLayout());
        contenuPanel.setOpaque(false);
        contenuPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        contenuPanel.add(texteTutoriel, BorderLayout.CENTER);
    

                // Ajout de l'image en bas à gauche
                try {
                    Image img = ImageIO.read(new File("imageMenu/tete.jpg")); // Chemin de votre image
                    img = img.getScaledInstance(200, 200, Image.SCALE_SMOOTH); // Taille ajustable
                    JLabel imageLabel = new JLabel(new ImageIcon(img));
                    
                    // Panel pour positionner l'image en bas à gauche
                    JPanel imagePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                    imagePanel.setOpaque(false);
                    imagePanel.add(imageLabel);
                    tutorielPiochePanel.add(imagePanel, BorderLayout.SOUTH);
                } catch (IOException e) {
                    // Si l'image n'est pas trouvée, on utilise juste le texte
                    tutorielPiochePanel.add(contenuPanel, BorderLayout.CENTER);
                    System.err.println("Image du tutoriel non trouvée");
                }
        tutorielPiochePanel.add(contenuPanel);
        tutorielPiochePanel.setVisible(true);
    
        // Ajouter un écouteur pour fermer ce tutoriel
        MouseAdapter fermerTutoriel = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                musique.playSoundEffect("Musique/po.wav");
                tutorielPiochePanel.setVisible(false);
                remove(tutorielPiochePanel);
                revalidate();
                repaint();
                
            }
        };
        tutorielPiochePanel.addMouseListener(fermerTutoriel);
        texteTutoriel.addMouseListener(fermerTutoriel);
        contenuPanel.addMouseListener(fermerTutoriel);
    
        this.add(tutorielPiochePanel);
        this.setComponentZOrder(tutorielPiochePanel, 0);
        revalidate();
        repaint();
    }
    /* 
    private void animerClignotementPioche() {
        // Sauvegarder la bordure originale
        Border bordureOriginale = piocheLabel.getBorder();
        Color couleurOriginale = piocheLabel.getBackground();
        
        // Créer une bordure clignotante
        Border bordureClignotante = BorderFactory.createLineBorder(Color.YELLOW, 3);
        
        Timer timerClignotement = new Timer(500, new ActionListener() {
            boolean clignotementActif = true;
            int compteur = 0;
            
            @Override
            public void actionPerformed(ActionEvent e) {
                if (clignotementActif) {
                    piocheLabel.setBorder(bordureClignotante);
                    piocheLabel.setBackground(Color.YELLOW);
                } else {
                    piocheLabel.setBorder(bordureOriginale);
                    piocheLabel.setBackground(couleurOriginale);
                }
                clignotementActif = !clignotementActif;
                
                // Arrêter après 6 clignotements (3 secondes)
                compteur++;
                if (compteur >= 6) {
                    ((Timer)e.getSource()).stop();
                    piocheLabel.setBorder(bordureOriginale);
                    piocheLabel.setBackground(couleurOriginale);
                }
            }
        });
        timerClignotement.start();
    }*/

    private void afficherTutorielApresPioche() {
        musique.playSoundEffect("Musique/me.wav");
        JPanel tutorielPanel = new JPanel();
        tutorielPanel.setLayout(new BorderLayout());
        tutorielPanel.setBackground(new Color(0, 0, 0, 180));
        tutorielPanel.setBounds(0, 0, getWidth() / 2, getHeight());
    
        // Contenu du tutoriel adapté
        JTextArea texteTutoriel = new JTextArea();
        texteTutoriel.setText("TUTORIEL:\n\n"
                + "Maintenant que vous avez pioché une carte, vous avez deux options :\n\n"
                + "1. ÉCHANGER: Remplacer une carte de votre main par cette carte\n"
                + "2. DÉFAUSSER: Jeter cette carte (peut activer un effet spécial, a vous de découvrir tous les pouvoirs des cartes)\n\n"
                + "Choisissez l'option qui vous convient le mieux !\n"
                + " (le but est d'avoir le moins de points)");
        texteTutoriel.setEditable(false);
        texteTutoriel.setForeground(Color.WHITE);
        texteTutoriel.setFont(new Font("Arial", Font.BOLD, 16));
        texteTutoriel.setOpaque(false);
        texteTutoriel.setFocusable(false);
        texteTutoriel.setHighlighter(null);
    
        JPanel contenuPanel = new JPanel(new BorderLayout());
        contenuPanel.setOpaque(false);
        contenuPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        contenuPanel.add(texteTutoriel, BorderLayout.CENTER);

            
        // Ajouter un bouton OK pour une meilleure expérience utilisateur
        JButton okButton = new JButton("c'est bon!");
        okButton.addActionListener(e -> {
            musique.playSoundEffect("Musique/po.wav");
            tutorielPanel.setVisible(false);
            remove(tutorielPanel);
            revalidate();
            repaint();
            afficherApresPioche(); 
        });
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(okButton);
        contenuPanel.add(buttonPanel, BorderLayout.SOUTH);

        tutorielPanel.add(contenuPanel);
        tutorielPanel.setVisible(true);
    
    
        this.add(tutorielPanel);
        this.setComponentZOrder(tutorielPanel, 0);
        revalidate();
        repaint();
    }

    private void afficherApresPioche() {
        musique.playSoundEffect("Musique/me.wav");
        JPanel tutorielPanel = new JPanel();
        tutorielPanel.setLayout(new BorderLayout());
        tutorielPanel.setBackground(new Color(0, 0, 0, 180));
        tutorielPanel.setBounds(0, 0, getWidth() / 2, getHeight());
    
        // Contenu du tutoriel adapté
        JTextArea texteTutoriel = new JTextArea();
        texteTutoriel.setText("TUTORIEL:\n\n"
                + "Maintenant que vous avez effectué votre action, deux options s'offrent à vous : ( en bas a droite) \n\n"
                + "1. FINIR LE TOUR:\n"
                + "   - Passez au joueur suivant\n"
                + "   - Conservez vos cartes actuelles\n"
                + "   - À utiliser quand vous ne voulez pas prendre de risque a annoncer tamalou car vous pensez avoir bcp de points de cartes\n\n"
                + "2. ANNONCER TAMALOU:\n"
                + "   - Déclarez que vous avez les meilleures cartes\n"
                + "   - Si c'est vrai, vous etes forts\n"
                + "   - Mais si c'est faux, vous gagner des points...\n"
                + "   - À utiliser quand vous êtes confiant dans votre main\n\nEssayer d'appuyer sur fin de tour");
        texteTutoriel.setEditable(false);
        texteTutoriel.setForeground(Color.WHITE);
        texteTutoriel.setFont(new Font("Arial", Font.BOLD, 14));
        texteTutoriel.setOpaque(false);
        texteTutoriel.setFocusable(false);
        texteTutoriel.setHighlighter(null);
    
        JPanel contenuPanel = new JPanel(new BorderLayout());
        contenuPanel.setOpaque(false);
        contenuPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        contenuPanel.add(texteTutoriel, BorderLayout.CENTER);
    
        // Ajouter un bouton OK pour une meilleure expérience utilisateur
        JButton okButton = new JButton("D'accord");
        okButton.addActionListener(e -> {
            musique.playSoundEffect("Musique/po.wav");
            tutorielPanel.setVisible(false);
            remove(tutorielPanel);
            revalidate();
            repaint();
        });
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(okButton);
        contenuPanel.add(buttonPanel, BorderLayout.SOUTH);
    
        tutorielPanel.add(contenuPanel);
        tutorielPanel.setVisible(true);
    
    
        this.add(tutorielPanel);
        this.setComponentZOrder(tutorielPanel, 0);
        revalidate();
        repaint();
    }

    private void afficherTutorielFinTour() {
        musique.playSoundEffect("Musique/me.wav");
        JPanel tutorielPanel = new JPanel();
        tutorielPanel.setLayout(new BorderLayout());
        tutorielPanel.setBackground(new Color(0, 0, 0, 180));
        tutorielPanel.setBounds(0, 0, getWidth() / 2, getHeight());
    
        // Contenu du tutoriel adapté
        JTextArea texteTutoriel = new JTextArea();
        texteTutoriel.setText("TUTORIEL - Fin de tour\n\n"
                + "Lorsque vous choisissez FINIR LE TOUR :\n\n"
                + "- Votre tour se termine immédiatement\n"
                + "- La main passe au joueur suivant\n"
                + "- Toutes vos cartes restent en place\n"
                + "- Aucun point n'est calculé pour l'instant\n\n"
                + "Conseil stratégique :\n"
                + "Choisissez cette option quand :\n"
                + "- Vous n'êtes pas sûr de votre main\n"
                + "- Vous voulez observer les actions des autres\n"
                + "- Vous attendez une meilleure opportunité\n\n"
                + "Attention :\n"
                + "Si tous les joueurs passent leur tour sans annoncer Tamalou,\n"
                + "Rien ne se passe et se sera votre tour\n"
                + "Essayer d'appuyer sur Tamalou lorsque ce sera votre tour");
        texteTutoriel.setEditable(false);
        texteTutoriel.setForeground(Color.WHITE);
        texteTutoriel.setFont(new Font("Arial", Font.BOLD, 11));
        texteTutoriel.setOpaque(false);
        texteTutoriel.setFocusable(false);
        texteTutoriel.setHighlighter(null);
    
        JPanel contenuPanel = new JPanel(new BorderLayout());
        contenuPanel.setOpaque(false);
        contenuPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        contenuPanel.add(texteTutoriel, BorderLayout.CENTER);
    
        // Ajouter un bouton OK pour une meilleure expérience utilisateur
        JButton okButton = new JButton("D'accord");
        musique.playSoundEffect("Musique/po.wav");
        okButton.addActionListener(e -> {
            tutorielPanel.setVisible(false);
            remove(tutorielPanel);
            revalidate();
            repaint();
        });
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(okButton);
        contenuPanel.add(buttonPanel, BorderLayout.SOUTH);
    
        tutorielPanel.add(contenuPanel);
        tutorielPanel.setVisible(true);
    
    
        this.add(tutorielPanel);
        this.setComponentZOrder(tutorielPanel, 0);
        revalidate();
        repaint();
    }

    private void afficherTutorielTamalou() {
        musique.playSoundEffect("Musique/me.wav");
        JPanel tutorielPanel = new JPanel();
        tutorielPanel.setLayout(new BorderLayout());
        tutorielPanel.setBackground(new Color(0, 0, 0, 180));
        tutorielPanel.setBounds(0, 0, getWidth() / 2, getHeight());
    
        // Contenu du tutoriel adapté
        JTextArea texteTutoriel = new JTextArea();
        texteTutoriel.setText(" WOOHOO ! TAMALOU TIME ! \n\n"
                + " VOUS SENTEZ LA VICTOIRE ?\n"
                + "    Main parfaite? "
                + "CE QUI VOUS ATTEND :\n"
                + "    Si vous AVEZ la meilleure main :\n"   
                + "       Vous prenez l'avantage !\n"
                + "MAIS ATTENTION COWBOY :\n"
                + "    Si vous vous TROMPEZ :\n"
                + "      Pénalité immédiate !\n"
                + "      Vos adversaires rigolent !\n"
                + "      -1000 auras\n\n"
                + "PRÊT À TENTER LE TOUT POUR LE TOUT ?");
        texteTutoriel.setEditable(false);
        texteTutoriel.setForeground(Color.WHITE);
        texteTutoriel.setFont(new Font("Arial", Font.BOLD, 14));
        texteTutoriel.setOpaque(false);
        texteTutoriel.setFocusable(false);
        texteTutoriel.setHighlighter(null);
    
        JPanel contenuPanel = new JPanel(new BorderLayout());
        contenuPanel.setOpaque(false);
        contenuPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        contenuPanel.add(texteTutoriel, BorderLayout.CENTER);
    
        // Ajouter un bouton OK pour une meilleure expérience utilisateur
        JButton okButton = new JButton("OUIIII");
        okButton.addActionListener(e -> {

            musique.playSoundEffect("Musique/po.wav");
            tutorielPanel.setVisible(false);
            remove(tutorielPanel);
            revalidate();
            repaint();
            afficherTutorielQuestion(); 

        });
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(okButton);
        contenuPanel.add(buttonPanel, BorderLayout.SOUTH);
    
        tutorielPanel.add(contenuPanel);
        tutorielPanel.setVisible(true);
    
    
        this.add(tutorielPanel);
        this.setComponentZOrder(tutorielPanel, 0);
        revalidate();
        repaint();
    }

    private void afficherTutorielQuestion() {
        musique.playSoundEffect("Musique/me.wav");
        JPanel tutorielPanel = new JPanel();
        tutorielPanel.setLayout(new BorderLayout());
        tutorielPanel.setBackground(new Color(0, 0, 0, 180));
        tutorielPanel.setBounds(0, 0, getWidth() / 2, getHeight());
    
        // Contenu du tutoriel
        JTextArea texteTutoriel = new JTextArea();
        texteTutoriel.setText("FIN DU TUTORIEL! \n\n"
                + "Avant que vous ne partiez, voyons si vous avez retenu les règles !\n\n"
                + "Un paquet standard contient 52 cartes.\n"
                + "Au Tamalou, chaque joueur reçoit 4 cartes.\n\n"
                + "Si 6 joueurs participent à la partie :\n"
                + "Combien de cartes restera-t-il dans la pioche\n" 
                + "après avoir distribué les cartes aux joueurs aux 1er tour\n");
        texteTutoriel.setEditable(false);
        texteTutoriel.setForeground(Color.WHITE);
        texteTutoriel.setFont(new Font("Arial", Font.BOLD, 14));
        texteTutoriel.setOpaque(false);
        texteTutoriel.setFocusable(false);
        texteTutoriel.setHighlighter(null);
    
        JPanel contenuPanel = new JPanel(new BorderLayout());
        contenuPanel.setOpaque(false);
        contenuPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        contenuPanel.add(texteTutoriel, BorderLayout.CENTER);
    
        // Panel pour les boutons de réponse
        JPanel reponsesPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        reponsesPanel.setOpaque(false);
        
        // Création des boutons de réponse
        String[] reponses = {"17,5", "28", "52", "quarante douze"};
        for (String reponse : reponses) {
            JButton btnReponse = new JButton(reponse);
            btnReponse.setFont(new Font("Arial", Font.BOLD, 16));
            btnReponse.setForeground(Color.WHITE);
            btnReponse.setBackground(new Color(70, 70, 70));
            btnReponse.setFocusPainted(false);
            btnReponse.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 2));
            
            btnReponse.addActionListener(e -> {
                musique.playSoundEffect("Musique/po.wav");
                tutorielPanel.setVisible(false);
                remove(tutorielPanel);
                revalidate();
                repaint();
                afficherfintutotiel(); 
                
            });
            
            reponsesPanel.add(btnReponse);
        }
    
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.add(reponsesPanel, BorderLayout.CENTER);
        contenuPanel.add(bottomPanel, BorderLayout.SOUTH);
    
        tutorielPanel.add(contenuPanel);
        tutorielPanel.setVisible(true);
    
        this.add(tutorielPanel);
        this.setComponentZOrder(tutorielPanel, 0);
        revalidate();
        repaint();
    }

    private void afficherfintutotiel() {
        musique.playSoundEffect("Musique/me.wav");
        JPanel tutorielPanel = new JPanel();
        tutorielPanel.setLayout(new BorderLayout());
        tutorielPanel.setBackground(new Color(0, 0, 0, 180));
        tutorielPanel.setBounds(0, 0, getWidth() / 2, getHeight());
    
        // Contenu du tutoriel adapté
        JTextArea texteTutoriel = new JTextArea();
        texteTutoriel.setText("Vous avez sans doute raison\n"
        +"De toute facon je ne sais pas compter.");
        texteTutoriel.setEditable(false);
        texteTutoriel.setForeground(Color.WHITE);
        texteTutoriel.setFont(new Font("Arial", Font.BOLD, 14));
        texteTutoriel.setOpaque(false);
        texteTutoriel.setFocusable(false);
        texteTutoriel.setHighlighter(null);
    
        JPanel contenuPanel = new JPanel(new BorderLayout());
        contenuPanel.setOpaque(false);
        contenuPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

                                        // Ajout de l'image en bas à gauche
                                        try {
                                            Image img = ImageIO.read(new File("imageMenu/tete.jpg")); // Chemin de votre image
                                            img = img.getScaledInstance(200, 200, Image.SCALE_SMOOTH); // Taille ajustable
                                            JLabel imageLabel = new JLabel(new ImageIcon(img));
                                            
                                            // Panel pour positionner l'image en bas à gauche
                                            JPanel imagePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                                            imagePanel.setOpaque(false);
                                            imagePanel.add(imageLabel);
                                            tutorielPanel.add(imagePanel, BorderLayout.SOUTH);
                                        } catch (IOException e) {
                                            // Si l'image n'est pas trouvée, on utilise juste le texte
                                            tutorielPanel.add(contenuPanel, BorderLayout.CENTER);
                                            System.err.println("Image du tutoriel non trouvée");
                                        }
        contenuPanel.add(texteTutoriel, BorderLayout.CENTER);
    
        // Ajouter un écouteur pour fermer ce tutoriel
        MouseAdapter fermerTutoriel = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                musique.playSoundEffect("Musique/po.wav");
                JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(PlateauGraphique.this);
                frame.dispose();
                musique.stopMusic();
                
                // Recréer et afficher le menu principal
                SwingUtilities.invokeLater(() -> {
                    Musique.getInstance().playMusic2("Musique/cla.wav");
                    JFrame menuFrame = new JFrame("TAMALOUUUUUUUUUUUUUUUUUUUUUUUUUUUUU");
                    Menu menu = new Menu(menuFrame);
                    menuFrame.setContentPane(menu);
                    
                    Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
                    menuFrame.setSize(screenSize.width, screenSize.height);
                    menuFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                    menuFrame.setUndecorated(true);
                    menuFrame.setVisible(true);
                });

            }
        };
        tutorielPanel.addMouseListener(fermerTutoriel);
        texteTutoriel.addMouseListener(fermerTutoriel);
        contenuPanel.addMouseListener(fermerTutoriel);
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        contenuPanel.add(buttonPanel, BorderLayout.SOUTH);
    
        tutorielPanel.add(contenuPanel);
        tutorielPanel.setVisible(true);
    
    
        this.add(tutorielPanel);
        this.setComponentZOrder(tutorielPanel, 0);
        revalidate();
        repaint();
    }

    
    // Affiche un popup élégant, sans barre du haut, non fermable par la croix
    private void showElegantPopup(String message, String[] options, Runnable[] actions) {
        showElegantPopup(message, options, actions, 0);
    }

    // Surcharge avec décalage vertical
    private void showElegantPopup(String message, String[] options, Runnable[] actions, int verticalOffset) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), true);
        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        dialog.setLayout(new BorderLayout());
        dialog.getRootPane().setBorder(BorderFactory.createLineBorder(new Color(255, 215, 0), 4, true));
        dialog.getContentPane().setBackground(new Color(20, 20, 20, 230));

        JLabel label = new JLabel("<html><div style='text-align:center;'>" + message.replace("\n", "<br>") + "</div></html>");
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Georgia", Font.BOLD, 22));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setBorder(BorderFactory.createEmptyBorder(30, 30, 10, 30));
        dialog.add(label, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 20));
        buttonPanel.setOpaque(false);
        for (int i = 0; i < options.length; i++) {
            JButton btn = new JButton(options[i]);
            btn.setFont(new Font("Georgia", Font.BOLD, 18));
            btn.setBackground(new Color(255, 215, 0));
            btn.setForeground(Color.BLACK);
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createEmptyBorder(8, 25, 8, 25));
            int idx = i;
            btn.addActionListener(e -> {
                dialog.dispose();
                if (actions[idx] != null) actions[idx].run();
            });
            buttonPanel.add(btn);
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
}
