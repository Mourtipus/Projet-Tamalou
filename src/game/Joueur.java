package game;

import game.carte.Carte;

import java.util.ArrayList;

public class Joueur {
    private int score;
    private boolean didAnnouceTamalou;
    private ArrayList<Carte> main; //a changer l'attribut car 'main' est ambigue // mainJoueur ?

    public Joueur() {
        this.score = 0;
        this.didAnnouceTamalou = false;
        this.main = new ArrayList<>();
    }

    public void addCarte(Carte carte){
        this.main.add(carte);
    }

    public int getScore() {
        return score;
    }

    public boolean isDidAnnouceTamalou() {
        return didAnnouceTamalou;
    }

    public ArrayList<Carte> getMain() {
        return main;
    }

    //cette fonction complete une autre fontion dans Manche, celle-ci en elle meme est insuffisante
    public void announceTamalou(){
        this.didAnnouceTamalou = true;
    }
}
