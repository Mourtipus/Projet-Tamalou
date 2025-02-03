public class Carte {
    private boolean isRed;
    private boolean isVisible;
    private Couleur couleur;
    private Type type;

    public enum Couleur {
        PIQUE, TREFLE, COEUR, CARREAU
    }

    public enum Type {
        AS(1), DEUX(2), TROIS(3), QUATRE(4), CINQ(5), SIX(6),
        SEPT(7), HUIT(8), NEUF(9), DIX(10),
        VALET(10), DAME(10), ROI(0); // Valeurs de base

        private final int valeur; // on met la valeur directement dans l'enum comme ca chaque carte aura
                                  // directement sa valeur associé par rapport a son type donc on aura pas a
                                  // chaque fois a definir la valeur quand on construit l'objet Carte.

        Type(int valeur) {
            this.valeur = valeur;
        }

        public int getValeur(boolean isRed) {
            if (this == ROI) {
                return isRed ? 0 : 15; // Roi rouge = 0 et noir = 15
            }
            return valeur;
        }
    }

    public Carte(Couleur couleur, Type type) {
        this.couleur = couleur;
        this.type = type;
        this.isVisible = false;
        this.isRed = (couleur == Couleur.COEUR || couleur == Couleur.CARREAU);
    }

    // Méthodes d'accès
    public int getValeur() {
        return type.getValeur(isRed);
    }

    public Couleur getCouleur() {
        return couleur;
    }

    public Type getType() {
        return type;
    }

    public boolean isRed() {
        return isRed;
    }

    public boolean isVisible() {
        return isVisible;
    }

    public void retourner() {
        isVisible = !isVisible;
    }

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
