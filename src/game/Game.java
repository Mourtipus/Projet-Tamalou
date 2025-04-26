package game;

import game.carte.Carte;
import game.music_de_fond.Musique;
import java.awt.*;
import java.util.ArrayList;
import java.util.concurrent.CountDownLatch;

import javax.swing.*;

public class Game {
    private ArrayList<Joueur> joueurs;
    private Deck deck;
    private Manche currentManche;
    private PlateauGraphique plateauGraphique;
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
        plateauGraphique.setCarteVisible(true);
        plateauGraphique.setComponentsEnabled(false);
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

    public static void lancer_partie(int gamemode, int ia) {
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
            if (gamemode == 0) {
                deck = new Deck(52);
            } else {
                deck = new Deck(56);
            }
            Game game = new Game(joueurs, deck, gamemode);

            PlateauGraphique plateauGraphique = new PlateauGraphique(plateau, joueur, joueurIA, joueurIA2, joueurIA3,
                    deck, musicPlayer, joueurs, game);
            joueur.ajouterObservateur(plateauGraphique);
            joueurIA.ajouterObservateur(plateauGraphique);
            joueurIA2.ajouterObservateur(plateauGraphique);
            joueurIA3.ajouterObservateur(plateauGraphique);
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

    public void setPlateauGraphique(PlateauGraphique plateauGraphique) {
        this.plateauGraphique = plateauGraphique;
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
    *

    public static void main(String[] args) {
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
     * }*/

}
