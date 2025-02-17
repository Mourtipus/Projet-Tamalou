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

    public void gererAction(Deck deck, Carte piochee, int action, int indexCarteEchange) {
        if (action == 1) {  
            echangerCarte(deck, piochee, indexCarteEchange);
        } else {  
            defausserCarte(deck, piochee);
        }
    }

    public void echangerCarte(Deck deck, Carte piochee, int indexCarteEchange) {
        Carte carteRemplacee = mainJoueur.set(indexCarteEchange, piochee);
        deck.ajouterCarteDefausse(carteRemplacee);  
    }

    public void defausserCarte(Deck deck, Carte piochee) {
        deck.ajouterCarteDefausse(piochee); 
    }

    /*  defausserCarte(Deck deck, Carte piochee, boolean effet) 
     if (a activer effet boolean et que il y a un effet dans la carte) {
            carteDefaussee.activerEffet(this, deck);
        }
    */

    public boolean brulerCarte(Deck deck, int indexCarte, boolean dejaBruler) {
        if (!dejaBruler) {
            Carte carteBrulee = mainJoueur.get(indexCarte); 
            Carte carteDefausse = deck.voirDerniereCarteDefausse(); 
        
            if (carteDefausse != null && carteBrulee.getValeur() == carteDefausse.getValeur()) {
                mainJoueur.remove(indexCarte); 
                deck.ajouterCarteDefausse(carteBrulee); 
                return true; 
            }
            else{
                this.mainJoueur.add(deck.piocher());
                //on ajoute une nouvelle carte dans la main du joueur
            }
        }
    
    
        return false;
    }
    

    

    public void resetTamalou() {
        this.didAnnounceTamalou = false;
    }
    public ArrayList<Carte> getMain() {
        return mainJoueur;
    }
    
    
}
