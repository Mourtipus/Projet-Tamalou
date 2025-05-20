package game;

import game.carte.Carte;
import game.joueur.Joueur;
import game.joueur.JoueurIA;
import game.music_de_fond.Musique;
import game.plateau.Plateau;
import game.plateau.PlateauGraphique;
import game.plateau.PlateauGraphiqueMulti;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;

public class Game {
    private ArrayList<Joueur> joueurs;
    private Deck deck;
    private Manche currentManche;
    public static Variante variante;
    private PlateauGraphique plateauGraphique;
    private PlateauGraphiqueMulti plateauGraphiqueMulti;

    public Game(ArrayList<Joueur> joueurs, Deck deck, Variante var) {
        this.joueurs = joueurs;
        this.deck = deck;
        variante = var;
        this.plateauGraphique = null;
    }

    public void startNewManche() {
        plateauGraphique.done = false;
        deck.remettreCartesDansDeck(joueurs); // Remettre toutes les cartes dans le deck
        currentManche = new Manche(joueurs, variante, deck);
        plateauGraphique.setCarteVisible(true);
        plateauGraphique.setComponentsEnabled(false);
        for (Joueur joueur : joueurs) {
            if (joueur instanceof JoueurIA) {
                ((JoueurIA) joueur).memoriserDeuxPremieresCartes();
            }
        }
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                for (Joueur joueur : joueurs) {
                    if (joueur instanceof Joueur) {
                        ArrayList<Carte> main = joueur.getMain();
                        if (main.size() >= 2) {
                            main.get(0).retourner(); // Affiche
                            main.get(1).retourner();
                        }
                        break;
                    }
                }

                plateauGraphique.actualiser();
                Thread.sleep(5000);
                for (Joueur joueur : joueurs) {
                    if (joueur instanceof Joueur) {
                        ArrayList<Carte> main = joueur.getMain();
                        if (main.size() >= 2) {
                            main.get(0).retourner(); // Re-cache
                            main.get(1).retourner();
                        }
                        break;
                    }
                }

                return null;
            }

            @Override
            protected void done() {
                plateauGraphique.setComponentsEnabled(true);
                plateauGraphique.btnFinirTour.setEnabled(false);
                plateauGraphique.btnTamalou.setEnabled(false);
                plateauGraphique.setCarteVisible(false);
                plateauGraphique.actualiser();
            }
        }.execute();
    }

    public Manche getCurrentManche() {
        return currentManche;
    }

    public void annoncerTamalou(Joueur joueur) {
        currentManche.annoncerTamalou(joueur);
        if (currentManche.isTamalouAnnounced()) {
            // Désactiver les composants interactifs
            plateauGraphique.setCarteVisible(true);
            plateauGraphique.setComponentsEnabled(false);

            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    // Retourner les cartes des joueurs pendant 5 secondes
                    plateauGraphique.retournerCartesJoueurs(joueurs);

                    // Attendre 5 secondes
                    Thread.sleep(5000);
                    return null;
                }

                @Override
                protected void done() {
                    // Réactiver les composants interactifs
                    plateauGraphique.setComponentsEnabled(true);

                    if (!verifierFinPartie()) {
                        startNewManche(); // Démarrer une nouvelle manche seulement si la partie continue
                    }
                }
            }.execute();
        }
    }

    public boolean verifierFinPartie() {
        for (Joueur j : joueurs) {
            if (j.getScore() >= 50) {
                // Trouver le joueur avec le moins de points
                Joueur gagnant = joueurs.get(0);
                for (Joueur joueur : joueurs) {
                    if (joueur.getScore() < gagnant.getScore()) {
                        gagnant = joueur;
                    }
                }

                // Affichage du gagnant avec une boîte de dialogue
                int choix = JOptionPane.showOptionDialog(
                        null,
                        "Joueur " + gagnant.getJoueurID() + " a gagné avec " + gagnant.getScore()
                                + " points !\nVoulez-vous recommencer une partie ou quitter ?",
                        "Fin de Partie",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.INFORMATION_MESSAGE,
                        null,
                        new String[] { "Rejouer", "Quitter" },
                        "Rejouer");

                if (choix == JOptionPane.YES_OPTION) {
                    for (Joueur joueur : joueurs) {
                        joueur.setScore(0); // Réinitialiser les scores
                    }
                    startNewManche(); // Relancer une nouvelle partie
                } else {
                    System.exit(0); // Quitter le jeu
                }

                return true; // La partie est terminée
            }
        }
        return false; // La partie continue
    }

    public static void lancer_partie(Variante variante, int ia) {
        lancer_partie(variante, ia, false);
    }

    public static void lancer_partie(Variante variante, int ia, boolean tutoriel) {
        SwingUtilities.invokeLater(() -> {
            // Initialisation des joueurs et du plateau
            ArrayList<Joueur> joueurs = new ArrayList<>();
            Joueur joueur = new Joueur();
            JoueurIA joueurIA = new JoueurIA(ia);
            JoueurIA joueurIA2 = new JoueurIA(ia);
            JoueurIA joueurIA3 = new JoueurIA(ia);
            joueurs.add(joueur);
            joueurs.add(joueurIA);
            joueurs.add(joueurIA2);
            joueurs.add(joueurIA3);
            joueur.setJoueursPartie(joueurs);
            joueurIA.setJoueursPartie(joueurs);
            joueurIA2.setJoueursPartie(joueurs);
            joueurIA3.setJoueursPartie(joueurs);

            Plateau plateau = new Plateau(800, 600);
            Musique musicPlayer = Musique.getInstance();

            JFrame fenetre = new JFrame("Jeu de Cartes");
            fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fenetre.setLayout(new BorderLayout());

            Deck deck;
            if (variante == Variante.ORIGINALE || variante == Variante.V_POKER) {
                deck = new Deck(52);
            } else {
                deck = new Deck(56);
            }
            Game game = new Game(joueurs, deck, variante);

            PlateauGraphique plateauGraphique = new PlateauGraphique(plateau, joueur, joueurIA, joueurIA2, joueurIA3,
                    deck, musicPlayer, joueurs, game, tutoriel);
            joueur.ajouterObservateur(plateauGraphique);
            joueurIA.ajouterObservateur(plateauGraphique);
            joueurIA2.ajouterObservateur(plateauGraphique);
            joueurIA3.ajouterObservateur(plateauGraphique);
            joueurIA.setPlateauGraphique(plateauGraphique);
            joueurIA2.setPlateauGraphique(plateauGraphique);
            joueurIA3.setPlateauGraphique(plateauGraphique);
            fenetre.add(plateauGraphique, BorderLayout.CENTER);

            fenetre.setUndecorated(true);
            fenetre.pack();
            fenetre.setLocationRelativeTo(null);
            fenetre.setVisible(true);

            // Mettez à jour l'instance de Game avec la référence à PlateauGraphique
            game.setPlateauGraphique(plateauGraphique);
            game.startNewManche();

        });
    }

    public static void lancer_partiemulti(Variante variante) {
        Musique musicPlayer = Musique.getInstance();
        SwingUtilities.invokeLater(() -> {
            ArrayList<Joueur> joueurs = new ArrayList<>();
            for (int i = 0; i < 4; i++) {
                joueurs.add(new Joueur());
            }
            for (Joueur j : joueurs)
                j.setJoueursPartie(joueurs);
            Plateau plateau = new Plateau(800, 600);
            Deck deck;
            if (variante == Variante.ORIGINALE || variante == Variante.V_POKER) {
                deck = new Deck(52);
            } else {
                deck = new Deck(56);
            }
            deck.melangerPioche();
            Game gameInstance = new Game(joueurs, deck, variante);
            int nbCartesMain = 4;
            for (Joueur joueur : joueurs) {
                for (int c = 0; c < nbCartesMain; c++) {
                    joueur.ajouterCarte(deck.piocher());
                }
            }
            for (Joueur joueur : joueurs) {
                for (Carte carte : joueur.getMain()) {
                    if (carte.isVisible()) {
                        carte.retourner();
                    }
                }
            }

            JFrame fenetre = new JFrame("Dutch Tamalou - Multijoueur local");
            fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fenetre.setLayout(new BorderLayout());
            PlateauGraphiqueMulti plateauGraphique = new PlateauGraphiqueMulti(
                    plateau,
                    joueurs.get(0), joueurs.get(1), joueurs.get(2), joueurs.get(3),
                    deck, musicPlayer, joueurs, gameInstance);
            for (Joueur j : joueurs)
                j.ajouterObservateur(plateauGraphique);
            fenetre.add(plateauGraphique, BorderLayout.CENTER);
            fenetre.setUndecorated(true);
            fenetre.pack();
            fenetre.setLocationRelativeTo(null);
            fenetre.setVisible(true);
            gameInstance.setPlateauGraphiqueMult(plateauGraphique);
            gameInstance.startNewMancheMult();
        });
    }

    public void startNewMancheMult() {
        plateauGraphiqueMulti.done = false;
        deck.remettreCartesDansDeck(joueurs); // Remettre toutes les cartes dans le deck
        currentManche = new Manche(joueurs, variante, deck);
        plateauGraphiqueMulti.setCarteVisible(true);
        plateauGraphiqueMulti.setComponentsEnabled(false);
        plateauGraphiqueMulti.afficherMainsDepart();

    }

    public void annoncerTamalouMult(Joueur joueur) {
        currentManche.annoncerTamalou(joueur);
        if (currentManche.isTamalouAnnounced()) {
            // Désactiver les composants interactifs
            plateauGraphiqueMulti.setCarteVisible(true);
            plateauGraphiqueMulti.setComponentsEnabled(false);

            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    // Retourner les cartes des joueurs pendant 5 secondes
                    plateauGraphiqueMulti.retournerCartesJoueurs(joueurs);

                    // Attendre 5 secondes
                    Thread.sleep(5000);
                    return null;
                }

                @Override
                protected void done() {
                    // Réactiver les composants interactifs
                    plateauGraphiqueMulti.setComponentsEnabled(true);

                    if (!verifierFinPartie()) {
                        startNewMancheMult(); // Démarrer une nouvelle manche seulement si la partie continue
                    }
                }
            }.execute();
        }
    }

    public void setPlateauGraphique(PlateauGraphique plateauGraphique) {
        this.plateauGraphique = plateauGraphique;
    }

    public void setPlateauGraphiqueMult(PlateauGraphiqueMulti plateauGraphique) {
        this.plateauGraphiqueMulti = plateauGraphique;
    }

}
