package game;

import game.music_de_fond.Musique;
import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;

public class Game {
    private ArrayList<Joueur> joueurs;
    private Deck deck;
    private Manche currentManche;
    public static int gamemode;

    public Game(ArrayList<Joueur> joueurs, Deck deck, int gamemode) {
        this.joueurs = joueurs;
        this.deck = deck;
        Game.gamemode = gamemode;
        startNewManche();
    }

    public void startNewManche() {
        deck.remettreCartesDansDeck(joueurs); // Remettre toutes les cartes dans le deck
        currentManche = new Manche(joueurs, deck);

    }

    public Manche getCurrentManche() {
        return currentManche;
    }

    public void annoncerTamalou(Joueur joueur) {
        currentManche.annoncerTamalou(joueur);
        if (currentManche.isTamalouAnnounced()) {
            if (!verifierFinPartie()) {
                startNewManche(); // Démarrer une nouvelle manche seulement si la partie continue
            }
        }
    }

    public boolean verifierFinPartie() {
        for (Joueur j : joueurs) {
            if (j.getScore() >= 50) { // 🛠 Correction ici : c'était ">= 0" avant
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
                        gagnant.getNom() + " a gagné avec " + gagnant.getScore()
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

    public static void partie_facile() {
        SwingUtilities.invokeLater(() -> {
            // Initialisation des joueurs et du plateau
            ArrayList<Joueur> joueurs = new ArrayList<>();
            Joueur joueur = new Joueur();
            JoueurIA joueurIA = new JoueurIA(0);
            JoueurIA joueurIA2 = new JoueurIA(0);
            JoueurIA joueurIA3 = new JoueurIA(0);
            joueurs.add(joueur);
            joueurs.add(joueurIA);
            joueurs.add(joueurIA2);
            joueurs.add(joueurIA3);
            joueur.setJoueursPartie(joueurs);
            joueurIA.setJoueursPartie(joueurs);
            joueur.setJoueursPartie(joueurs);
            joueurIA2.setJoueursPartie(joueurs);
            joueurIA3.setJoueursPartie(joueurs);

            Plateau plateau = new Plateau(800, 600);
            Musique musicPlayer = Musique.getInstance();

            JFrame fenetre = new JFrame("Jeu de Cartes");
            fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fenetre.setLayout(new BorderLayout());

            Deck deck = new Deck(52);
            Game game = new Game(joueurs, deck, 0);

            PlateauGraphique plateauGraphique = new PlateauGraphique(plateau, joueur, joueurIA, joueurIA2, joueurIA3,
                    deck, musicPlayer,
                    joueurs, game);
            joueur.ajouterObservateur(plateauGraphique);
            joueurIA.ajouterObservateur(plateauGraphique);
            joueurIA2.ajouterObservateur(plateauGraphique);
            joueurIA3.ajouterObservateur(plateauGraphique);
            fenetre.add(plateauGraphique, BorderLayout.CENTER);

            fenetre.setUndecorated(true);
            fenetre.pack();
            fenetre.setLocationRelativeTo(null);
            fenetre.setVisible(true);
        });
    }

    public static void partie_poker() {
        SwingUtilities.invokeLater(() -> {
            // Initialisation des joueurs et du plateau
            ArrayList<Joueur> joueurs = new ArrayList<>();
            Joueur joueur = new Joueur();
            JoueurIA joueurIA = new JoueurIA(0);
            JoueurIA joueurIA2 = new JoueurIA(0);
            JoueurIA joueurIA3 = new JoueurIA(0);
            joueurs.add(joueur);
            joueurs.add(joueurIA);
            joueurs.add(joueurIA2);
            joueurs.add(joueurIA3);
            joueur.setJoueursPartie(joueurs);
            joueurIA.setJoueursPartie(joueurs);
            joueur.setJoueursPartie(joueurs);
            joueurIA2.setJoueursPartie(joueurs);
            joueurIA3.setJoueursPartie(joueurs);

            Plateau plateau = new Plateau(800, 600);
            Musique musicPlayer = Musique.getInstance();

            JFrame fenetre = new JFrame("Jeu de Cartes");
            fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fenetre.setLayout(new BorderLayout());

            Deck deck = new Deck(56);
            Game game = new Game(joueurs, deck, 1);

            PlateauGraphique plateauGraphique = new PlateauGraphique(plateau, joueur, joueurIA, joueurIA2, joueurIA3,
                    deck, musicPlayer,
                    joueurs, game);
            joueur.ajouterObservateur(plateauGraphique);
            joueurIA.ajouterObservateur(plateauGraphique);
            joueurIA2.ajouterObservateur(plateauGraphique);
            joueurIA3.ajouterObservateur(plateauGraphique);
            fenetre.add(plateauGraphique, BorderLayout.CENTER);

            fenetre.setUndecorated(true);
            fenetre.pack();
            fenetre.setLocationRelativeTo(null);
            fenetre.setVisible(true);
        });
    }

    public static void partie_valo() {
        SwingUtilities.invokeLater(() -> {
            // Initialisation des joueurs et du plateau
            ArrayList<Joueur> joueurs = new ArrayList<>();
            Joueur joueur = new Joueur();
            JoueurIA joueurIA = new JoueurIA(0);
            JoueurIA joueurIA2 = new JoueurIA(0);
            JoueurIA joueurIA3 = new JoueurIA(0);
            joueurs.add(joueur);
            joueurs.add(joueurIA);
            joueurs.add(joueurIA2);
            joueurs.add(joueurIA3);
            joueur.setJoueursPartie(joueurs);
            joueurIA.setJoueursPartie(joueurs);
            joueur.setJoueursPartie(joueurs);
            joueurIA2.setJoueursPartie(joueurs);
            joueurIA3.setJoueursPartie(joueurs);

            Plateau plateau = new Plateau(800, 600);
            Musique musicPlayer = Musique.getInstance();

            JFrame fenetre = new JFrame("Jeu de Cartes");
            fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fenetre.setLayout(new BorderLayout());

            Deck deck = new Deck(56);
            Game game = new Game(joueurs, deck, 2);

            PlateauGraphique plateauGraphique = new PlateauGraphique(plateau, joueur, joueurIA, joueurIA2, joueurIA3,
                    deck, musicPlayer,
                    joueurs, game);
            joueur.ajouterObservateur(plateauGraphique);
            joueurIA.ajouterObservateur(plateauGraphique);
            joueurIA2.ajouterObservateur(plateauGraphique);
            joueurIA3.ajouterObservateur(plateauGraphique);
            fenetre.add(plateauGraphique, BorderLayout.CENTER);

            fenetre.setUndecorated(true);
            fenetre.pack();
            fenetre.setLocationRelativeTo(null);
            fenetre.setVisible(true);
        });
    }

    /*
     * public static void main(String[] args) {
     * SwingUtilities.invokeLater(() -> {
     * // Initialisation des joueurs et du plateau
     * ArrayList<Joueur> joueurs = new ArrayList<>();
     * Joueur joueur = new Joueur();
     * JoueurIA joueurIA = new JoueurIA(0);
     * JoueurIA joueurIA2 = new JoueurIA(0);
     * JoueurIA joueurIA3 = new JoueurIA(0);
     * joueurs.add(joueur);
     * joueurs.add(joueurIA);
     * joueurs.add(joueurIA2);
     * joueurs.add(joueurIA3);
     * joueur.setJoueursPartie(joueurs);
     * joueurIA.setJoueursPartie(joueurs);
     * joueur.setJoueursPartie(joueurs);
     * joueurIA2.setJoueursPartie(joueurs);
     * joueurIA3.setJoueursPartie(joueurs);
     * 
     * Plateau plateau = new Plateau(800, 600);
     * Musique musicPlayer = new Musique();
     * 
     * JFrame fenetre = new JFrame("Jeu de Cartes");
     * fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
     * fenetre.setLayout(new BorderLayout());
     * 
     * Deck deck = new Deck(52);
     * Game game = new Game(joueurs, deck);
     * 
     * PlateauGraphique plateauGraphique = new PlateauGraphique(plateau, joueur,
     * joueurIA,joueurIA2,joueurIA3, deck, musicPlayer,
     * joueurs, game);
     * joueur.ajouterObservateur(plateauGraphique);
     * joueurIA.ajouterObservateur(plateauGraphique);
     * joueurIA2.ajouterObservateur(plateauGraphique);
     * joueurIA3.ajouterObservateur(plateauGraphique);
     * fenetre.add(plateauGraphique, BorderLayout.CENTER);
     * 
     * fenetre.setUndecorated(true);
     * fenetre.pack();
     * fenetre.setLocationRelativeTo(null);
     * fenetre.setVisible(true);
     * });
     * }
     */

}
