package game;

import game.carte.Carte;
import game.carte.Couleur;
import game.carte.Type;

import java.util.ArrayList;

public class Manche {
    private Deck deck;
    private ArrayList<Joueur> players;
    private boolean isTamalouAnnouced;
    private Joueur turnPlayer;

    public Manche(ArrayList<Joueur> players) {
        this.deck = new Deck(52);
        this.players = players;
        this.isTamalouAnnouced = false;
        this.turnPlayer = players.get(0);
        initJeuPlayer();
    }

    // Distribuer les cartes aux joueurs
    void initJeuPlayer() {
        for (int i = 0; i < 4; i++) { // Chaque joueur reçoit 4 cartes
            for (Joueur j : players) {
                Carte c = this.deck.piocher();
                if (c != null) {
                    j.ajouterCarte(c);
                }
            }
        }
    }

    // Fonction pour gérer un tour de jeu
    public void jouerTour() {
        System.out.println("C'est au tour de : " + turnPlayer);

        passerAuJoueurSuivant();
    }

    private void passerAuJoueurSuivant() {
        int currentIndex = players.indexOf(turnPlayer);
        turnPlayer = players.get((currentIndex + 1) % players.size());
    }
}
