package game;

import game.carte.Carte;
import game.carte.Couleur;
import game.carte.Type;
import game.joueur.Joueur;
import game.menu.SelectionVar;
import game.plateau.PlateauGraphique;
import game.plateau.PlateauGraphiqueMulti;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Stack;

public class Deck {
    private Stack<Carte> defausse;
    private ArrayList<Carte> pioche;
    private int capaciteMax;

    public Deck(int capaciteMax) {
        this.capaciteMax = capaciteMax;
        this.defausse = new Stack<>();
        this.pioche = new ArrayList<>();
        initPioche();

    }

    public Stack<Carte> getDefausse() {
        return defausse;
    }

    public ArrayList<Carte> getPioche() {
        return pioche;
    }

    public int getCapaciteMax() {
        return capaciteMax;
    }

    // Gestion de la pioche
    public boolean ajouterCartePioche(Carte carte) {
        if (pioche.size() < capaciteMax) {
            pioche.add(carte);
            return true;
        }
        return false;
    }

    public Carte piocher() {
        if (!pioche.isEmpty()) {
            Carte carte = pioche.remove(0);
            if (Game.variante == Variante.V_ONE) {
                if (this.getTaillePioche() == 30 || this.getTaillePioche() == 20 || this.getTaillePioche() == 10
                        || this.getTaillePioche() == 0) {
                    if (SelectionVar.mult == true) {
                        PlateauGraphiqueMulti.valoPanel.removeAll();
                        Manche.revelerValorisee();
                        PlateauGraphiqueMulti.actuvalo();
                    } else {
                        PlateauGraphique.valoPanel.removeAll();
                        Manche.revelerValorisee();
                        PlateauGraphique.actuvalo();
                    }

                }

            }
            if (!carte.isVisible()) {
                carte.retourner();
            }
            return carte;
        }
        return null;
    }

    public void melangerPioche() {
        Collections.shuffle(pioche);
    }

    public boolean piocheEstVide() {
        return pioche.isEmpty();
    }

    public int getTaillePioche() {
        return pioche.size();
    }

    public void afficherPioche() {
        if (pioche.isEmpty()) {
            System.out.println("Pioche vide.");
        } else {
            System.out.println("Cartes dans la pioche :");
            for (int i = 0; i < pioche.size(); i++) {
                Carte carte = pioche.get(i);
                carte.retourner();
                System.out.println(carte);
                carte.retourner();
            }
        }
    }

    // fonction qui initialise la pioche de 52 cartes
    void initPioche() {
        for (Couleur couleur : Couleur.values()) {
            for (Type type : Type.values()) {
                if (capaciteMax == 52) {
                    if (type != Type.JOKER) {
                        this.ajouterCartePioche(new Carte(couleur, type));
                    }
                } else {
                    this.ajouterCartePioche(new Carte(couleur, type));
                }

            }
        }
    }

    public void remettreCartesDansDeck(ArrayList<Joueur> joueurs) {
        for (Joueur joueur : joueurs) {
            while (!joueur.getMain().isEmpty()) {
                Carte carte = joueur.getMain().remove(0); // Retirer la carte de la main du joueur
                carte.retourner(); // Réinitialiser l'état de la carte si nécessaire
                pioche.add(carte); // Ajouter la carte au deck
            }
        }
        while (!this.defausseEstVide()) {
            Carte carte = this.recupererDerniereCarteDefausse(); // Récupérer la dernière carte de la défausse
            if (carte != null) {
                carte.retourner();// Réinitialiser l'état de la carte si nécessaire
                pioche.add(carte); // Ajouter la carte au deck
            }
        }
        melangerPioche(); // Mélanger le deck après avoir ajouté toutes les cartes
    }

    public void remplirPioche() {
        while (!this.defausseEstVide()) {
            Carte carte = this.recupererDerniereCarteDefausse(); // Récupérer la dernière carte de la défausse
            if (carte != null) {
                if (carte.isVisible()) {
                    carte.retourner();
                } // Réinitialiser l'état de la carte si nécessaire
                pioche.add(carte); // Ajouter la carte au deck
            }
        }
        melangerPioche();
    }

    // Gestion de la défausse

    public void ajouterCarteDefausse(Carte carte) {
        defausse.push(carte);
    }

    public Carte voirDerniereCarteDefausse() {
        return defausse.isEmpty() ? null : defausse.peek();
    }

    public Carte recupererDerniereCarteDefausse() {
        return defausse.isEmpty() ? null : defausse.pop();
    }

    public boolean defausseEstVide() {
        return defausse.isEmpty();
    }

    public void viderDefausse() {
        defausse.clear();
    }

    public void afficherDefausse() {
        if (defausse.isEmpty()) {
            System.out.println("Défausse vide.");
        } else {
            System.out.println("Cartes défaussées:");
            for (int i = defausse.size() - 1; i >= 0; i--) {
                System.out.println(defausse.get(i));
            }
        }
    }
}
