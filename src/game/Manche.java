package game;

import game.carte.Carte;
import java.util.ArrayList;

public class Manche {
    private Deck deck;
    private ArrayList<Joueur> players;
    private boolean isTamalouAnnounced;
    private Joueur turnPlayer;

    public Manche(ArrayList<Joueur> players, Deck deck) {
        System.out.println("On demarre une nouvelle manche!");
        this.deck = deck;
        this.players = players;
        this.isTamalouAnnounced = false;
        this.turnPlayer = players.get(0);
        for (Joueur joueur : players) {
            joueur.getMain().clear(); // Réinitialiser les mains des joueurs
        }

        initJeuPlayer();
    }

    // Distribuer les cartes aux joueurs au début de la manche
    void initJeuPlayer() {
        for (int i = 0; i < 4; i++) {
            for (Joueur j : players) {
                Carte c = this.deck.piocher();
                if(c.isVisible()){
                c.retourner();
                }
                if (c != null) {
                    j.ajouterCarte(c);
                }
            }
        }
    }

    public void annoncerTamalou(Joueur joueur) {
        if (!isTamalouAnnounced) {
            isTamalouAnnounced = true;
            joueur.annoncerTamalou();
            // Calculer les scores sans les réinitialiser
            for (Joueur j : players) {
                int scoreManche = 0;
                for (Carte carte : j.getMain()) {
                    scoreManche += carte.getValeur();
                }
                j.setScore(j.getScore() + scoreManche); // Ajouter le score de la manche au score total
            }
        }
    }

    public boolean isTamalouAnnounced() {
        return isTamalouAnnounced;
    }

    public void passerTourSuivant() {
        int currentIndex = players.indexOf(turnPlayer);
        currentIndex = (currentIndex + 1) % players.size();
        turnPlayer = players.get(currentIndex);
    }

    public Joueur getTurnPlayer() {
        return turnPlayer;
    }
}
