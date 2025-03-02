package game;

import game.carte.Carte;

import java.util.Collections;
import java.util.List;
import java.util.Random;

public class JoueurIA extends Joueur {
    private int niveauIA; // Niveau de difficulté de l'IA : 0 = aléatoire, 1 = basique, 2 = avancé
    private Random random;

    public JoueurIA(int niveauIA) {
        super();
        this.niveauIA = niveauIA;
        this.random = new Random();
    }

    /**
     * Tour de jeu de l'IA :
     * 1. Choisit entre piocher dans la pioche ou prendre la carte de la défausse.
     * 2. Décide d'échanger la carte ou de la défausser.
     * 3. Si elle défausse, elle active le pouvoir si possible.
     */
    public void jouerTour(Deck deck, List<Joueur> joueurs) {
        System.out.println("L'IA (Niveau " + niveauIA + ") joue son tour...");

        if (deck.piocheEstVide() && deck.defausseEstVide()) {
            System.out.println("Aucune carte disponible, l'IA ne peut pas jouer !");
            return;
        }

        // 1️⃣ L'IA choisit entre la pioche et la défausse
        int choixPiocheOuDefausse = choisirSourceCarte(deck);
        Carte cartePiochee = piocherCarte(deck, choixPiocheOuDefausse);

        if (cartePiochee == null) {
            System.out.println("L'IA n'a pas pu piocher de carte.");
            return;
        }

        System.out.println("L'IA a pioché : " + cartePiochee);

        // 2️⃣ L'IA décide si elle échange ou non la carte piochée
        int action = choisirEchangeOuDefausse(cartePiochee);
        int indexCarteEchange = (action == 1) ? choisirCarteAEchanger() : -1;

        // 3️⃣ L'IA effectue son action
        gererAction(deck, cartePiochee, action, indexCarteEchange);

        // 4️⃣ Activation du pouvoir si la carte est défaussée
        if (action == 2 && cartePiochee.possedeEffet()) {
            System.out.println("L'IA active l'effet de la carte !");
            // cartePiochee.activerEffet(this, joueurs);
        }
    }

    /**
     * L'IA choisit entre piocher dans la pioche ou récupérer la carte de la
     * défausse.
     * - Niveau 0 : Aléatoire
     * - **Niveau 1 & 2 : Prend la défausse si elle contient une bonne carte sinon
     * la pioche.
     */
    private int choisirSourceCarte(Deck deck) {
        if (niveauIA == 0 || deck.defausseEstVide()) {
            return 1; // Pioche aléatoirement
        }

        Carte derniereDefausse = deck.voirDerniereCarteDefausse();
        if (niveauIA == 1 && derniereDefausse.getValeur() <= 5) {
            return 2; // Niveau 1 : Prend la défausse si c'est une carte faible
        }

        if (niveauIA == 2 && derniereDefausse.possedeEffet()) {
            return 2; // Niveau 2 : Privilégie les cartes avec effet
        }
        return 1;
    }

    /**
     * L'IA décide d'échanger ou de défausser la carte piochée.
     * Niveau 0 : Aléatoire
     * Niveau 1 : Échange si la carte piochée est meilleure que la pire carte
     * de la main
     * - **Niveau 2** : Privilégie les cartes avec effets et optimise l'échange
     */
    private int choisirEchangeOuDefausse(Carte cartePiochee) {
        switch (niveauIA) {
            case 0:
                return random.nextBoolean() ? 1 : 2;

            case 1:
                return meilleureQueUneCarte(cartePiochee) ? 1 : 2;

            case 2:
                if (cartePiochee.possedeEffet())
                    return 2;
                return meilleureQueUneCarte(cartePiochee) ? 1 : 2;

            default:
                return 2;
        }
    }

    private int choisirCarteAEchanger() {
        int pireIndex = 0;
        for (int i = 1; i < mainJoueur.size(); i++) {
            if (mainJoueur.get(i).getValeur() > mainJoueur.get(pireIndex).getValeur()) {
                pireIndex = i;
            }
        }
        return pireIndex;
    }

    private boolean meilleureQueUneCarte(Carte cartePiochee) {
        for (Carte c : mainJoueur) {
            if (cartePiochee.getValeur() < c.getValeur()) {
                return true;
            }
        }
        return false;
    }

    public int getNiveauIA() {
        return niveauIA;
    }

    public void regarderCarteAutomatique() {
        int index = random.nextInt(4); // Choisir une carte au hasard
        mainJoueur.get(index).retourner();
        System.out.println("L'IA regarde sa carte : " + mainJoueur.get(index));
    }

    public void regarderCarteAdversaireAutomatique(List<Joueur> adversaires) {
        int adversaireIndex = random.nextInt(adversaires.size());
        Joueur adversaire = adversaires.get(adversaireIndex);

        int carteIndex = random.nextInt(4);
        adversaire.mainJoueur.get(carteIndex).retourner();
        System.out.println("L'IA regarde une carte de " + adversaire + " : " + adversaire.mainJoueur.get(carteIndex));
    }

    public void echangerCartesCacheesAutomatique(List<Joueur> joueurs) {
        Random random = new Random();

        // Sélectionner un premier joueur au hasard (y compris soi-même)
        Joueur joueur1 = joueurs.get(random.nextInt(joueurs.size()));

        // Sélectionner une carte cachée chez ce joueur
        int index1 = random.nextInt(4);

        // Sélectionner un deuxième joueur (peut être le même ou un autre)
        Joueur joueur2;
        do {
            joueur2 = joueurs.get(random.nextInt(joueurs.size()));
        } while (joueur2 == joueur1 && joueur1.mainJoueur.size() < 2); // Si même joueur, s'assurer qu'il a 2 cartes

        // Sélectionner une carte cachée chez le deuxième joueur
        int index2 = random.nextInt(4);

        // Échanger les cartes
        Carte temp = joueur1.mainJoueur.get(index1);
        joueur1.mainJoueur.set(index1, joueur2.mainJoueur.get(index2));
        joueur2.mainJoueur.set(index2, temp);

        System.out.println("L'IA échange une carte cachée entre " + joueur1 + " et " + joueur2 + ".");
    }

    public void regarderEtPossiblementEchangerAutomatique() {
        int index1 = random.nextInt(4);
        mainJoueur.get(index1).retourner();
        System.out.println("L'IA regarde cette carte : " + mainJoueur.get(index1));

        // Décision d'échanger ou non
        if (random.nextBoolean()) {
            int index2;
            do {
                index2 = random.nextInt(4);
            } while (index1 == index2);

            Collections.swap(mainJoueur, index1, index2);
            System.out.println("L'IA décide d'échanger la carte.");
        }
    }

}