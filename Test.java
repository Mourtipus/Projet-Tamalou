public class Test {
    public static void main(String[] args) {
        Deck deck = new Deck(52);
        Carte[] cartes = {
            new Carte(Carte.Couleur.COEUR, Carte.Type.AS),
            new Carte(Carte.Couleur.PIQUE, Carte.Type.ROI),
            new Carte(Carte.Couleur.CARREAU, Carte.Type.DAME),
            new Carte(Carte.Couleur.TREFLE, Carte.Type.VALET),
            new Carte(Carte.Couleur.COEUR, Carte.Type.DIX)
        };

        for (Carte carte : cartes) {
            deck.ajouterCartePioche(carte);
        }

        deck.afficherPioche();
        deck.melangerPioche();
        deck.afficherPioche();

        for (int i = 0; i < 3; i++) {
            System.out.println("Carte piochée : " + deck.piocher());
        }
        
        while (!deck.piocheEstVide()) {
            deck.ajouterCarteDefausse(deck.piocher());
        }
        deck.afficherDefausse();

        System.out.println("dernière carte de la défausse : " + deck.recupererDerniereCarteDefausse());
        deck.afficherDefausse();
    }
}