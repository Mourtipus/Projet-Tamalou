package game.joueur;

import game.Deck;
import game.Game;
import game.Variante;
import game.carte.Carte;
import game.carte.Type;
import game.joueur.Joueur;
import game.plateau.PlateauGraphique;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class JoueurIA extends Joueur {
    private int niveauIA; // Niveau de difficulté de l'IA : 0 = aléatoire, 1 = basique, 2 = avancé
    private Random random;
    private PlateauGraphique plateauGraphique;
    private Map<Integer, Carte> cartesVues; // Map pour stocker les cartes vues par l'IA

    public JoueurIA(int niveauIA) {
        super();
        this.niveauIA = niveauIA;
        this.random = new Random();
        this.plateauGraphique = null;
        this.cartesVues = new HashMap<>();
    }

    public void setPlateauGraphique(PlateauGraphique plateauGraphique) {
        this.plateauGraphique = plateauGraphique;
    }

    /**
     * Tour de jeu de l'IA :
     * 1. Choisit entre piocher dans la pioche ou prendre la carte de la défausse.
     * 2. Décide d'échanger ou de défausser la carte piochée.
     * 3. Si elle défausse, elle active le pouvoir si possible.
     */
    public void jouerTour(Deck deck, List<Joueur> joueurs, Game game) {
        String message;
        System.out.println();

        message = "Joueur " + getJoueurID() + " joue son tour...";
        if (plateauGraphique != null) {
            plateauGraphique.afficherMessageIA(message);
        }

        if (deck.piocheEstVide() && deck.defausseEstVide()) {
            System.out.println("Aucune carte disponible, Joueur " + getJoueurID() + " ne peut pas jouer !");
            return;
        }

        // 1 L'IA choisit entre piocher dans la pioche et la défausse
        int choixPiocheOuDefausse = choisirSourceCarte(deck);
        Carte cartePiochee = piocherCarte(deck, choixPiocheOuDefausse);

        if (cartePiochee == null) {
            System.out.println("Joueur " + getJoueurID() + " n'a pas pu piocher de carte.");
            return;
        }

        String sourceCarte = (choixPiocheOuDefausse == 1) ? "la pioche" : "la défausse";

        message = "Joueur " + getJoueurID() + " a pioché dans " + sourceCarte;
        if (plateauGraphique != null) {
            plateauGraphique.afficherMessageIA(message);
        }

        // 2) L'IA décide si elle échange ou non la carte piochée
        int action = choisirEchangeOuDefausse(cartePiochee);

        String actionTexte = (action == 1) ? "échanger" : "défausser";

        message = "Joueur " + getJoueurID() + " décide de " + actionTexte + " la carte piochée.";
        if (plateauGraphique != null) {
            plateauGraphique.afficherMessageIA(message);
        }
        int indexCarteEchange = (action == 1) ? choisirCarteAEchanger() : -1;

        // 3) L'IA effectue son action
        gererAction(deck, cartePiochee, action, indexCarteEchange, plateauGraphique);

        // 4) Activation du pouvoir si la carte est défaussée
        if (action == 2 && cartePiochee.possedeEffet()) {

            message = "Joueur " + getJoueurID() + " active l'effet de la carte !";
            if (plateauGraphique != null) {
                plateauGraphique.afficherMessageIA(message);
            }

            activerEffetCarteAutomatique(cartePiochee, deck, joueurs);
        }
        if (!game.getCurrentManche().isTamalouAnnounced() && doitAnnoncerTamalou()) {
            System.out.println("L'IA annonce Tamalou !");
            message = "Joueur " + getJoueurID() + " annonce Tamalou !";
            if (plateauGraphique != null) {
                plateauGraphique.afficherMessageIA(message);
            }

            game.annoncerTamalou(this);
        }

    }

    private boolean doitAnnoncerTamalou() {
        int seuilAnnonce = 10;

        switch (niveauIA) {
            case 0:
                // Niveau 0 : au hasard
                return random.nextInt(100) < 20; // 20% de chance d’annoncer Tamalou

            case 1:
            case 2:
                // Niveau 1 et 2 : se basent uniquement sur les cartes mémorisées
                int somme = 0;
                for (Carte carte : cartesVues.values()) {
                    somme += carte.getValeur();
                }
                // Plus il connaît de cartes, plus il est sûr
                if (cartesVues.size() >= 3 && somme <= seuilAnnonce) {
                    return true;
                }
                return false;

            default:
                return false;
        }
    }

    private int choisirSourceCarte(Deck deck) {
        if (deck.defausseEstVide()) {
            return 1; // Pioche aléatoirement si la défausse est vide
        }

        Carte derniereDefausse = deck.voirDerniereCarteDefausse();

        if (niveauIA == 0) {
            return random.nextBoolean() ? 1 : 2; // Niveau 0 : choix aléatoire
        }

        if (derniereDefausse.possedeEffet()) {
            double probabilitePrendreDefausse = 0.0;
            switch (niveauIA) {
                case 1:
                    probabilitePrendreDefausse = 0.3; // 40% de chance de prendre la défausse pour le niveau 1
                    break;
                case 2:
                    probabilitePrendreDefausse = 0.5; // 70% de chance de prendre la défausse pour le niveau 2
                    break;
            }
            if (random.nextDouble() < probabilitePrendreDefausse) {
                return 2; // Prendre la défausse
            }
        }

        if (niveauIA == 1 && derniereDefausse.getValeur() <= 5) {
            return 2; // Niveau 1 : Prend la défausse si c'est une carte faible
        }

        if (niveauIA == 2 && derniereDefausse.getValeur() <= 5) {
            return 2; // Niveau 2 : Prend la défausse si c'est une carte faible
        }

        return 1; // Par défaut, pioche une carte de la pioche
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
                return meilleureQueUneCarteMemorisee(cartePiochee) ? 1 : 2;

            case 2:
                if (cartePiochee.possedeEffet())
                    return 2;
                return meilleureQueUneCarteMemorisee(cartePiochee) ? 1 : 2;

            default:
                return 2;
        }
    }

    private int choisirCarteAEchanger() {
        if (niveauIA == 0) {
            // Niveau 0 : choix totalement aléatoire
            return random.nextInt(mainJoueur.size());
        }

        // Niveau 1 : utiliser les cartes mémorisées avec une probabilité d'oubli
        if (niveauIA == 1 && !cartesVues.isEmpty()) {
            int indexMax = -1;
            int valeurMax = -1;

            // Trouver la pire carte mémorisée
            for (Map.Entry<Integer, Carte> entry : cartesVues.entrySet()) {
                int index = entry.getKey();
                int valeur = entry.getValue().getValeur();

                if (valeur > valeurMax) {
                    valeurMax = valeur;
                    indexMax = index;
                }
            }

            // Introduire une probabilité d'oubli uniquement pour le niveau 1
            double probabiliteOubli = 0.2; // 20% de chance d'oublier
            if (random.nextDouble() < probabiliteOubli) {
                // Choisir une autre carte aléatoirement
                List<Integer> indices = new ArrayList<>(cartesVues.keySet());
                indices.remove(Integer.valueOf(indexMax)); // Exclure la pire carte
                if (!indices.isEmpty()) {
                    indexMax = indices.get(random.nextInt(indices.size()));
                }
            }

            return indexMax;
        }

        // Niveau 2 : utiliser les cartes mémorisées sans probabilité d'oubli
        if (niveauIA == 2 && !cartesVues.isEmpty()) {
            int indexMax = -1;
            int valeurMax = -1;

            for (Map.Entry<Integer, Carte> entry : cartesVues.entrySet()) {
                int index = entry.getKey();
                int valeur = entry.getValue().getValeur();

                if (valeur > valeurMax) {
                    valeurMax = valeur;
                    indexMax = index;
                }
            }
            System.out.println("l'indice max dans choix echanger est" + indexMax);
            return indexMax;

        }

        return random.nextInt(mainJoueur.size());
    }

    private boolean meilleureQueUneCarteMemorisee(Carte cartePiochee) {
        for (Carte c : cartesVues.values()) {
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
        String message = "";
        if (!carte.possedeEffet()) {
            return;
        }
        if (Game.variante == Variante.ORIGINALE) {
            switch (carte.getType()) {
                case SEPT, HUIT -> {
                    // Effet : Regarder une de ses cartes
                    int choix = random.nextInt(mainJoueur.size());

                    // carteRegardee.retourner(); // La rendre visible
                    System.out.println("L'IA regarde sa carte à l'index " + choix);
                    message = "Joueur " + getJoueurID() + " regarde sa carte à l'index " + (choix + 1);
                    plateauGraphique.afficherMessageIA(message);
                    ajouterCarteVue(choix, mainJoueur.get(choix));
                }
                case NEUF, DIX -> {
                    // Effet : Regarder une carte d'un autre joueur
                    Joueur autreJoueur = choisirAdversaireAutomatique(joueurs);
                    if (autreJoueur != null) {
                        int choix = random.nextInt(autreJoueur.getMain().size());
                        Carte carteRegardee = autreJoueur.getCarte(choix);
                        // carteRegardee.retourner(); // La rendre visible
                        System.out.println(
                                "L'IA regarde une carte de " + autreJoueur + " à l'index " + (choix + 1) + " : "
                                        + carteRegardee);
                        message = "Joueur " + getJoueurID() + " regarde une carte du joueur "
                                + autreJoueur.getJoueurID()
                                + " à l'index " + choix;
                        plateauGraphique.afficherMessageIA(message);
                    }
                }
                case VALET, DAME -> {
                    // Effet : Échanger deux cartes faces cachées
                    Joueur joueur1 = choisirJoueurAutomatique(joueurs);
                    if (joueur1 != null) {
                        System.out.println("lance de choisir joueur auto");
                        Carte carte1 = choisirCarteFaceCacheeAutomatique(joueur1);
                        if (carte1 != null) {
                            Joueur joueur2 = choisirJoueurAutomatique(joueurs);
                            System.out.println("lance de choisir joueur auto 2");
                            if (joueur2 != null) {
                                Carte carte2 = choisirCarteFaceCacheeAutomatique(joueur2);
                                if (carte2 != null) {
                                    // Échange les deux cartes
                                    int index1 = joueur1.getMain().indexOf(carte1);
                                    int index2 = joueur2.getMain().indexOf(carte2);
                                    System.out.println("lance de l'echange de carte");

                                    joueur1.getMain().set(index1, carte2);
                                    joueur2.getMain().set(index2, carte1);

                                    message = "Joueur " + getJoueurID() + " échange deux cartes entre le joueur "
                                            + joueur1.getJoueurID()
                                            + " et le joueur "
                                            + joueur2.getJoueurID();
                                    plateauGraphique.afficherMessageIA(message);

                                }
                            }
                        }
                    }
                }
                case ROI -> {
                    // Effet : Regarder une carte et décider de l'échanger
                    // Étape 1 : Choisir un joueur et une de ses cartes
                    Joueur joueur1 = choisirJoueurAutomatique(joueurs);
                    if (joueur1 != null) {
                        Carte carteRegardee = choisirCarteFaceCacheeAutomatique(joueur1);
                        if (carteRegardee != null) {
                            // carteRegardee.retourner(); // La rendre visible

                            message = "Joueur " + getJoueurID() + " regarde une carte du joueur "
                                    + joueur1.getJoueurID();
                            plateauGraphique.afficherMessageIA(message);

                            // Décision d'échanger ou non
                            if (random.nextBoolean()) {
                                // Étape 2 : Choisir un autre joueur et une de ses cartes
                                Joueur joueur2 = choisirJoueurAutomatique(joueurs);
                                if (joueur2 != null) {
                                    Carte carteEchange = choisirCarteFaceCacheeAutomatique(joueur2);
                                    if (carteEchange != null) {
                                        // Échange les deux cartes
                                        int index1 = joueur1.getMain().indexOf(carteRegardee);
                                        int index2 = joueur2.getMain().indexOf(carteEchange);

                                        joueur1.getMain().set(index1, carteEchange);
                                        joueur2.getMain().set(index2, carteRegardee);

                                        System.out.println("L'IA échange " + carteRegardee + " avec " + carteEchange);
                                        message = "Joueur " + getJoueurID()
                                                + "décide d'échanger la carte regardé avec la carte " + (index2 + 1)
                                                + "du joueur " + joueur2.getJoueurID();

                                        plateauGraphique.afficherMessageIA(message);

                                        // Étape 3 : Demander un autre joueur et une de ses cartes

                                        joueur1.getMain().set(index1, carteEchange);
                                        joueur2.getMain().set(index2, carteRegardee);

                                        System.out
                                                .println("Vous avez échangé : " + carteRegardee + " avec "
                                                        + carteEchange);

                                    }
                                }
                            } else {
                                message = "Joueur " + getJoueurID()
                                        + "décide de ne pas échanger";
                                plateauGraphique.afficherMessageIA(message);
                            }
                        }
                    }
                }
                default -> System.out.println("Aucun effet à activer.");
            }
        } else {
            switch (carte.getType()) {
                case SEPT, HUIT -> {
                    // Effet : Regarder une carte
                    Joueur joueur1 = choisirJoueurAutomatique(joueurs);
                    int choix = random.nextInt(joueur1.getMain().size());
                    Carte carteRegardee = joueur1.getMain().get(choix);
                    // carteRegardee.retourner(); // La rendre visible
                    System.out.println("L'IA regarde une carte de " + joueur1);
                }
                case NEUF, DIX -> {
                    // Effet : Échanger deux cartes faces cachées
                    Joueur joueur1 = choisirJoueurAutomatique(joueurs);
                    if (joueur1 != null) {
                        System.out.println("lance de choisir joueur auto");
                        Carte carte1 = choisirCarteFaceCacheeAutomatique(joueur1);
                        if (carte1 != null) {
                            Joueur joueur2 = choisirJoueurAutomatique(joueurs);
                            System.out.println("lance de choisir joueur auto 2");
                            if (joueur2 != null) {
                                Carte carte2 = choisirCarteFaceCacheeAutomatique(joueur2);
                                if (carte2 != null) {
                                    // Échange les deux cartes
                                    int index1 = joueur1.getMain().indexOf(carte1);
                                    int index2 = joueur2.getMain().indexOf(carte2);
                                    System.out.println("lance de l'echange de carte");

                                    joueur1.getMain().set(index1, carte2);
                                    joueur2.getMain().set(index2, carte1);

                                    System.out.println("L'IA échange deux cartes entre " + joueur1 + " et " + joueur2);
                                }
                            }
                        }
                    }
                }
                case VALET -> {
                    altValetIA(joueurs);
                }
                case DAME -> {
                    altDameIA(deck, joueurs);
                }
                case ROI -> {
                    altValetIA(joueurs);
                    altDameIA(deck, joueurs);
                }
                case JOKER -> {
                    switch ((int) (Math.random() * (4 - 1)) + 1) {
                        case 1 -> {
                            altValetIA(joueurs);
                        }
                        case 2 -> {
                            altDameIA(deck, joueurs);
                        }
                        case 3 -> {
                            altValetIA(joueurs);
                            altDameIA(deck, joueurs);
                        }
                    }
                }

                default -> System.out.println("Aucun effet à activer.");
            }
        }

        // Notifier les observateurs après avoir utilisé un effet
        notifierObservateurs();
    }

    private Joueur choisirAdversaireAutomatique(List<Joueur> joueurs) {
        if (joueurs.isEmpty()) {
            return null;
        }

        return joueurs.get(random.nextInt(joueurs.size()));
    }

    private Joueur choisirJoueurAutomatique(List<Joueur> joueurs) {
        if (joueurs.isEmpty()) {
            return null;
        }

        return joueurs.get(random.nextInt(joueurs.size()));
    }

    private Carte choisirCarteFaceCacheeAutomatique(Joueur joueur) {
        List<Carte> cartesFaceCachee = new ArrayList<>();
        for (Carte carte : joueur.getMain()) {
            if (!carte.isVisible()) {
                cartesFaceCachee.add(carte);
            }
        }
        if (cartesFaceCachee.isEmpty()) {
            return null;
        }
        return cartesFaceCachee.get(random.nextInt(cartesFaceCachee.size()));
    }

    private void altValetIA(List<Joueur> joueurs) {
        // Effet : Regarder une de ses cartes
        int choix = random.nextInt(mainJoueur.size());
        Carte carteRegardee = mainJoueur.get(choix);
        // carteRegardee.retourner(); // La rendre visible
        System.out.println("L'IA regarde sa carte : " + carteRegardee);
        ajouterCarteVue(choix, carteRegardee);
        // Effet : Regarder une carte d'un autre joueur
        Joueur autreJoueur = choisirAdversaireAutomatique(joueurs);
        if (autreJoueur != null) {
            choix = random.nextInt(autreJoueur.getMain().size());
            carteRegardee = autreJoueur.getCarte(choix);
            // carteRegardee.retourner(); // La rendre visible
            System.out.println("L'IA regarde une carte de " + autreJoueur + " : " + carteRegardee);
        }
    }

    private void altDameIA(Deck deck, List<Joueur> joueurs) {
        switch ((int) (Math.random() * (4 - 1)) + 1) {
            case 1 -> {
                Joueur joueur1 = choisirJoueurAutomatique(joueurs);
                if (joueur1 != null) {
                    System.out.println("lance de choisir joueur auto");
                    Carte carte1 = choisirCarteFaceCacheeAutomatique(joueur1);
                    if (carte1 != null) {
                        Joueur joueur2 = choisirJoueurAutomatique(joueurs);
                        System.out.println("lance de choisir joueur auto 2");
                        if (joueur2 != null) {
                            Carte carte2 = choisirCarteFaceCacheeAutomatique(joueur2);
                            if (carte2 != null) {
                                // Échange les deux cartes
                                int index1 = joueur1.getMain().indexOf(carte1);
                                int index2 = joueur2.getMain().indexOf(carte2);
                                System.out.println("lance de l'echange de carte");

                                joueur1.getMain().set(index1, carte2);
                                joueur2.getMain().set(index2, carte1);

                                System.out.println("L'IA échange deux cartes entre " + joueur1 + " et " + joueur2);
                            }
                        }
                    }
                }
            }
            case 2 -> {
                Joueur joueur = choisirJoueurAutomatique(joueurs); // Le joueur choisit un joueur
                if (joueur != null) {
                    Carte carte1 = choisirCarteFaceCacheeAutomatique(joueur); // Le joueur choisit une carte de ce
                                                                              // joueur
                    if (carte1 != null) {
                        Carte carte2 = deck.piocher();
                        if (carte2 != null) {
                            int index = joueur.getMain().indexOf(carte1);
                            carte2.retourner();
                            joueur.getMain().set(index, carte2);
                            if (carte2.isVisible()) {
                                carte2.retourner();
                            }
                            deck.ajouterCartePioche(carte1);
                            System.out.println("Vous avez échangé avec la pioche.");
                        }
                    }
                }
            }
            case 3 -> {
                Joueur joueurbis = choisirJoueurAutomatique(joueurs); // Le joueur choisit un joueur
                if (joueurbis != null) {
                    Carte carte1 = choisirCarteFaceCacheeAutomatique(joueurbis); // Le joueur choisit une carte de ce
                                                                                 // joueur
                    if (carte1 != null) {
                        Carte carte2 = deck.recupererDerniereCarteDefausse();
                        if (carte2 != null) {
                            int index = joueurbis.getMain().indexOf(carte1);
                            carte1.retourner();
                            deck.ajouterCarteDefausse(carte1);
                            joueurbis.getMain().set(index, carte2);
                            if (carte2.isVisible()) {
                                carte2.retourner();
                            }
                            System.out.println("Vous avez échangé avec la défausse.");
                        }
                    }
                }
            }

        }
    }

    // Méthode pour mettre à jour la mémoire des cartes vues
    public void ajouterCarteVue(int index, Carte carte) {
        cartesVues.put(index, carte);
    }

    public void memoriserDeuxPremieresCartes() {
        if (mainJoueur.size() >= 2) {
            for (int i = 0; i < 2; i++) {
                Carte carte = mainJoueur.get(i);
                ajouterCarteVue(i, carte);
            }
        }
    }

    // Méthode pour obtenir une carte vue
    public Carte obtenirCarteVue(int index) {
        return cartesVues.get(index);
    }

    // Méthode pour vérifier si une carte a déjà été vue
    public boolean aDejaVuCarte(int index) {
        return cartesVues.containsKey(index);
    }

    // Méthode pour retirer une carte de la mémoire
    public void retirerCarteVue(int index) {
        cartesVues.remove(index);
    }
}
