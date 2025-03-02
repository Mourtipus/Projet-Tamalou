package game.carte;

import java.util.List;

import game.JoueurIA;
import game.Joueur;

public class Carte {
    private boolean isRed;
    private boolean isVisible;
    private int valeur;
    private Couleur couleur;
    private Type type;

    public Carte(Couleur couleur, Type type) {
        if (couleur.equals(Couleur.CARREAU) || couleur.equals(Couleur.COEUR)) {
            this.isRed = true;
        } else {
            this.isRed = false;
        }
        this.isVisible = false;
        this.valeur = determineValue(couleur, type);
        this.couleur = couleur;
        this.type = type;
    }

    // fonction qui determine la valeure d'une carte en fonction de la couleur et du
    // type passé en param
    public static int determineValue(Couleur couleur, Type type) {
        switch (type) {
            case AS:
                return 1;
            case DEUX:
                return 2;
            case TROIS:
                return 3;
            case QUATRE:
                return 4;
            case CINQ:
                return 5;
            case SIX:
                return 6;
            case SEPT:
                return 7;
            case HUIT:
                return 8;
            case NEUF:
                return 9;
            case ROI:
                if (couleur.equals(Couleur.COEUR) || couleur.equals(Couleur.CARREAU)) {
                    return 0; // ROI rouge
                } else {
                    return 15; // ROI noir
                }
            default:
                return 10; // DIX, VALET et DAME
        }
    }

    // Méthodes d'accès
    public boolean isRed() {
        return isRed;
    }

    public boolean isVisible() {
        return isVisible;
    }

    public int getValeur() {
        return valeur;
    }

    public Couleur getCouleur() {
        return couleur;
    }

    public Type getType() {
        return type;
    }

    // pour retourner une carte (la rendre visible ou cachée)
    public void retourner() {
        isVisible = !isVisible;
    }

    // vérifie qu'une certaine carte possède un effet
    public boolean possedeEffet() {
        return switch (type) {
            case SEPT, HUIT, NEUF, DIX, VALET, DAME, ROI -> true;
            default -> false;
        };
    }

    @Override
    public String toString() {
        return isVisible ? type + " de " + couleur : "Carte cachée";
    }

}
