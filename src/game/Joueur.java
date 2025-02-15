package game;

import game.carte.Carte;

import java.util.ArrayList;

public class Joueur {
    private int score;
    private boolean didAnnounceTamalou;
    private ArrayList<Carte> mainJoueur;

    public Joueur() {
        this.score = 0;
        this.didAnnounceTamalou = false;
        this.mainJoueur = new ArrayList<>(4);
    }

    public void addCarte(Carte carte){
        this.mainJoueur.add(carte);
    }

    public void annoncerTamalou() {
        this.didAnnounceTamalou = true;
    }

    public boolean aAnnonceTamalou() {
        return this.didAnnounceTamalou;
    }

    public void ajouterCarte(Carte carte) {
        if (mainJoueur.size() < 4) {
            mainJoueur.add(carte);
        }
    }

    public Carte piocherCarte(Deck deck, int choixPiocheOuDefausse) {
        if (choixPiocheOuDefausse == 1) {
            return deck.piocher(); 
        } else if (choixPiocheOuDefausse == 2) {
            return deck.recupererDerniereCarteDefausse(); 
        }
        return null;
    }
    
}
