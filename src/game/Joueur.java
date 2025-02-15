package game;

import game.carte.Carte;

import java.util.ArrayList;

public class Joueur {
    private int score;
    private boolean didAnnouceTamalou;
    private ArrayList<Carte> mainJoueur;

    public Joueur() {
        this.score = 0;
        this.didAnnouceTamalou = false;
        this.mainJoueur = new ArrayList<>(4);
    }

    public void addCarte(Carte carte){
        this.mainJoueur.add(carte);
    }
}
