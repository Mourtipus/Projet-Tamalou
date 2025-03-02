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
        // this.deck = new Deck(52);
        this.players = players;
        this.isTamalouAnnouced = false;
        this.turnPlayer = players.get(0);
        for (Joueur joueur : players) {
            joueur.setJoueursPartie(players);
        }

        initJeuPlayer();
    }

    // fonction qui distribue a chaque joueur ses 4 cartes au debut du jeu
    void initJeuPlayer() {
        for (int i = 0; i < 4; i++) { // chaque joueur recevra 4 cartes
            for (Joueur j : players) {
                Carte c = this.deck.piocher();
                if (c != null) {
                    j.ajouterCarte(c);// donne au joueur la carte au dessu de la pioche
                } // comme une vrai distribution de cartes en rond
            }
        }
    }

}