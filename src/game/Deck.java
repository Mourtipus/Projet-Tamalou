package game;

import game.carte.Carte;

import java.util.Stack;

public class Deck {
    private Stack <Carte> cardPile;

    public Deck() {
        this.cardPile = new Stack<>();
    }

    //ajoute une Carte en haut de la Deck
    public void addCarte(Carte carte){
        this.cardPile.push(carte);
    }

    //fonction qui pioche la carte au dessu du deck
    public Carte piocheCarte(){
        return this.cardPile.pop();
    }
}
