

package game;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

import game.carte.Carte;
import game.carte.Couleur;
import game.carte.Type;
import game.music_de_fond.Musique;
import game.view.CarteVue;


public class Game {
    private int numberOfPlayers;
    private ArrayList<Joueur> players;
    private int limiteScore = 50;

    public Game(int numberOfPlayers, ArrayList<Joueur> players, int limiteScore) {
        this.numberOfPlayers = numberOfPlayers;
        this.players = players;
        this.limiteScore = limiteScore;
    }

    //fonction qui retourne un boolean qui determine s'il faut arreter la partie
    boolean estTermine(){
        for (Joueur j : players){ // il faut verifier qu'aucun des joueurs ne depasse la limite de score
            if (j.getScore() >= limiteScore){
                return true; //si la limite est depasser donc il faut arreter la partie
            }
        }
        return false;
    }

    //affiche le score de chaque joueur, puis le joueur gagnant
    void afficherFinGame(){
        //affichage calcScoreJoueur()
        for(Joueur j : players){
            //afficher score de chacun
        }
        //afficher gagnant
    }

    //creation d'une nouvelle manche et la debuter
    void initNouvelleManche(){
        Manche manche = new Manche(this.players);
        manche.jouerManche();
    }

    //fonction principale de game: debute une partie
    void initGame(){
        while(!estTermine()){
            initNouvelleManche();
            for(Joueur j : players){
                //calcule des score de la manche j.calcScore
                j.resetTamalou();
            }
        }
        afficherFinGame();
    }

    public static void main(String[] args) {
        Game game = new Game(4, new ArrayList<Joueur>(), 50);
        for (int i=0; i<=game.numberOfPlayers; i++){
            game.players.add(new Joueur());
        }
        game.initGame();

    }

//    public static void main(String[] args) {
//        SwingUtilities.invokeLater(() -> {
//            // Création du joueur et du plateau
//            ArrayList<Joueur> joueurs = new ArrayList<>();
//
//            // Création du joueur humain et du joueur IA
//            Joueur joueur = new Joueur();
//            JoueurIA joueurIA = new JoueurIA(0);
//
//            // Ajout des joueurs à la liste
//            joueurs.add(joueur);
//            joueurs.add(joueurIA);
//
//            // Passer la liste des joueurs à chaque joueur
//            joueur.setJoueursPartie(joueurs);
//            joueurIA.setJoueursPartie(joueurs);
//
//            Plateau plateau = new Plateau(800, 600);
//            Musique musicPlayer = new Musique();
//
//            // Fenêtre principale
//            JFrame fenetre = new JFrame("Jeu de Cartes");
//            fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//            fenetre.setLayout(new BorderLayout());
//
//            Deck deck = new Deck(52);
//            for (Couleur couleur : Couleur.values()) { // On utilise Couleur directement
//                for (Type type : Type.values()) { // On utilise Type directement
//                    deck.ajouterCartePioche(new Carte(couleur, type));
//                }
//            }
//            deck.melangerPioche();
//            for (int i = 0; i < 4; i++) {
//                if (!deck.piocheEstVide()) {
//                    joueur.ajouterCarte(deck.piocher());
//                    joueurIA.ajouterCarte(deck.piocher());
//                }
//            }
//
//            // Création du plateau graphique
//            PlateauGraphique plateauGraphique = new PlateauGraphique(plateau, joueur, joueurIA, deck, musicPlayer);
//            joueur.ajouterObservateur(plateauGraphique);
//            fenetre.add(plateauGraphique, BorderLayout.CENTER);
//            fenetre.setUndecorated(true);
//            fenetre.pack();
//            fenetre.setLocationRelativeTo(null);
//            fenetre.setVisible(true);
//        });
//    }


}




