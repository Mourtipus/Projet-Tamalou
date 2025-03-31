package game;

import game.carte.Carte;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
public class JoueurIA extends Joueur {
    private int niveauIA;
    private Random random;
    private PlateauGraphique plateauGraphique; // Référence au plateau graphique

    public JoueurIA(int niveauIA) {
        super();
        this.niveauIA = niveauIA;
        this.random = new Random();
        // PlateauGraphique n'est plus passé dans le constructeur
        this.plateauGraphique = null; // Initialiser à null
    }

    // Setter pour initialiser PlateauGraphique après la création du joueur IA
    public void setPlateauGraphique(PlateauGraphique plateauGraphique) {
        this.plateauGraphique = plateauGraphique;
    }

    public void jouerTour(Deck deck, List<Joueur> joueurs, Game game) {
        String message;

        message = "L'IA (Niveau " + niveauIA + ") joue son tour...";
        if (plateauGraphique != null) {
            plateauGraphique.afficherMessageIA(message); // Affiche le message dans le chat
        }

        if (deck.piocheEstVide() && deck.defausseEstVide()) {
            message = "Aucune carte disponible, l'IA ne peut pas jouer !";
            if (plateauGraphique != null) {
                plateauGraphique.afficherMessageIA(message);
            }
            return;
        }

        // 1️⃣ L'IA choisit entre piocher dans la pioche et la défausse
        int choixPiocheOuDefausse = choisirSourceCarte(deck);
        Carte cartePiochee = piocherCarte(deck, choixPiocheOuDefausse);

        if (cartePiochee == null) {
            message = "L'IA n'a pas pu piocher de carte.";
            if (plateauGraphique != null) {
                plateauGraphique.afficherMessageIA(message);
            }
            return;
        }

        message = "L'IA a pioché : " + cartePiochee;
        if (plateauGraphique != null) {
            plateauGraphique.afficherMessageIA(message);
        }

        // 2️⃣ L'IA décide si elle échange ou non la carte piochée
        int action = choisirEchangeOuDefausse(cartePiochee);
        int indexCarteEchange = (action == 1) ? choisirCarteAEchanger() : -1;

        // 3️⃣ L'IA effectue son action
        gererAction(deck, cartePiochee, action, indexCarteEchange);

        // 4️⃣ Activation du pouvoir si la carte est défaussée
        if (action == 2 && cartePiochee.possedeEffet()) {
            message = "L'IA active l'effet de la carte !";
            if (plateauGraphique != null) {
                plateauGraphique.afficherMessageIA(message);
            }
            activerEffetCarteAutomatique(cartePiochee, deck, joueurs);
        }

        if (!game.getCurrentManche().isTamalouAnnounced() && doitAnnoncerTamalou()) {
            message = "L'IA annonce Tamalou !";
            if (plateauGraphique != null) {
                plateauGraphique.afficherMessageIA(message);
            }
            game.annoncerTamalou(this);
        }
    }

    // ... (Autres méthodes inchangées)




    private boolean doitAnnoncerTamalou() {
        // Exemple de logique : annoncer "Tamalou" si la somme des valeurs des cartes
        // est inférieure à un certain seuil
        int seuilAnnonce = 10; // Vous pouvez ajuster ce seuil en fonction de la stratégie de l'IA
        int sommeValeurs = 0;
        for (Carte carte : mainJoueur) {
            sommeValeurs += carte.getValeur();
        }
        return sommeValeurs <= seuilAnnonce;
    }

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

public void activerEffetCarteAutomatique(Carte carte, Deck deck, List<Joueur> joueurs) {
    if (!carte.possedeEffet()) {
        return;
    }

    String message = "";

    switch (carte.getType()) {
        case SEPT, HUIT -> {
            // Effet : Regarder une de ses cartes
            int choix = random.nextInt(mainJoueur.size());
            Carte carteRegardee = mainJoueur.get(choix);
            message = "L'IA regarde sa carte : " + carteRegardee;
            plateauGraphique.afficherMessageIA(message); // Affiche l'effet dans le chat
            System.out.println(message); // Affichage console également
        }
        case NEUF, DIX -> {
            // Effet : Regarder une carte d'un autre joueur
            Joueur autreJoueur = choisirAdversaireAutomatique(joueurs);
            if (autreJoueur != null) {
                int choix = random.nextInt(autreJoueur.getMain().size());
                Carte carteRegardee = autreJoueur.getCarte(choix);
                message = "L'IA regarde une carte de " + autreJoueur + " : " + carteRegardee;
                plateauGraphique.afficherMessageIA(message); // Affiche l'effet dans le chat
                System.out.println(message); // Affichage console également
            }
        }
        case VALET, DAME -> {
            // Effet : Échanger deux cartes faces cachées
            Joueur joueur1 = choisirJoueurAutomatique(joueurs);
            if (joueur1 != null) {
                Carte carte1 = choisirCarteFaceCacheeAutomatique(joueur1);
                if (carte1 != null) {
                    Joueur joueur2 = choisirJoueurAutomatique(joueurs);
                    if (joueur2 != null) {
                        Carte carte2 = choisirCarteFaceCacheeAutomatique(joueur2);
                        if (carte2 != null) {
                            // Échange les deux cartes
                            int index1 = joueur1.getMain().indexOf(carte1);
                            int index2 = joueur2.getMain().indexOf(carte2);

                            joueur1.getMain().set(index1, carte2);
                            joueur2.getMain().set(index2, carte1);

                            message = "L'IA échange deux cartes entre " + joueur1 + " et " + joueur2;
                            plateauGraphique.afficherMessageIA(message); // Affiche l'effet dans le chat
                            System.out.println(message); // Affichage console également
                        }
                    }
                }
            }
        }
        case ROI -> {
            // Effet : Regarder une carte et décider de l'échanger
            Joueur joueur1 = choisirJoueurAutomatique(joueurs);
            if (joueur1 != null) {
                Carte carteRegardee = choisirCarteFaceCacheeAutomatique(joueur1);
                if (carteRegardee != null) {
                    message = "L'IA regarde une carte de " + joueur1 + " : " + carteRegardee;
                    plateauGraphique.afficherMessageIA(message); // Affiche l'effet dans le chat
                    System.out.println(message); // Affichage console également

                    // Décision d'échanger ou non
                    if (random.nextBoolean()) {
                        Joueur joueur2 = choisirJoueurAutomatique(joueurs);
                        if (joueur2 != null) {
                            Carte carteEchange = choisirCarteFaceCacheeAutomatique(joueur2);
                            if (carteEchange != null) {
                                // Échange les deux cartes
                                int index1 = joueur1.getMain().indexOf(carteRegardee);
                                int index2 = joueur2.getMain().indexOf(carteEchange);

                                joueur1.getMain().set(index1, carteEchange);
                                joueur2.getMain().set(index2, carteRegardee);

                                message = "L'IA échange " + carteRegardee + " avec " + carteEchange;
                                plateauGraphique.afficherMessageIA(message); // Affiche l'effet dans le chat
                                System.out.println(message); // Affichage console également
                            }
                        }
                    }
                }
            }
        }
        default -> {
            message = "Aucun effet à activer pour cette carte.";
            plateauGraphique.afficherMessageIA(message); // Affiche le message dans le chat
            System.out.println(message); // Affichage console également
        }
    }

    // Notifier les observateurs après avoir utilisé un effet
    notifierObservateurs();
}


    private Joueur choisirAdversaireAutomatique(List<Joueur> joueurs) {
        if (joueurs.isEmpty()) {
            return null;
        }
        System.out.println("un joueur a ete chosii");
        return joueurs.get(random.nextInt(joueurs.size()));
    }

    private Joueur choisirJoueurAutomatique(List<Joueur> joueurs) {
        if (joueurs.isEmpty()) {
            return null;
        }
        System.out.println("un joueur a ete chosii");
        return joueurs.get(random.nextInt(joueurs.size()));
    }

    private Carte choisirCarteFaceCacheeAutomatique(Joueur joueur) {
        List<Carte> cartesFaceCachee = new ArrayList<>();
        for (Carte carte : joueur.getMain()) {
            if (carte.isVisible()) {
                cartesFaceCachee.add(carte);
            }
        }
        if (cartesFaceCachee.isEmpty()) {
            return null;
        }
        return cartesFaceCachee.get(random.nextInt(cartesFaceCachee.size()));
    }

}
