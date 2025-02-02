public class Carte {
    private boolean isRed;
    private boolean isVisible;
    private int valeur;
    private Couleur couleur;
    private Type type;
    

    enum Couleur{
        PIQUE,
        TREFLE,
        COEUR,
        CARREAU
    }
    enum Type{
        AS,
        DEUX,
        TROIS,
        QQUATRE,
        CINQ,
        SIX,
        SEPT,
        HUIT,
        NEUF,
        DIX,
        VALET,
        DAME,
        ROI
    }
}
