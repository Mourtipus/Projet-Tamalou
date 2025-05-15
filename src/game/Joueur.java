package game;

import static game.Manche.revelerValorisee;
import game.carte.Carte;
import game.carte.Type;
import game.view.MainJoueurVue;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import java.awt.Frame;
import java.awt.Point;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;

public class Joueur {
    private static int nb = 0; // le nombre d'instances de Joueurs
    private int joueurID;
    private int score;
    private boolean didAnnounceTamalou;
    public ArrayList<Carte> mainJoueur;
    private MainJoueurVue mainJoueurVue;
    private List<Observateur> observateurs = new ArrayList<>();
    private ArrayList<Joueur> joueursPartie;

    public Joueur() {
        nb++;
        this.joueurID = nb;
        this.score = 0;
        this.didAnnounceTamalou = false;
        this.mainJoueur = new ArrayList<>(4);
        this.mainJoueurVue = new MainJoueurVue(this);

    }

    public int getJoueurID() {
        return joueurID;
    }

    public void setJoueursPartie(ArrayList<Joueur> joueursPartie) {
        this.joueursPartie = joueursPartie;
    }

    public String getNom() {
        return getClass().getSimpleName();
    }

    // Getter pour accéder à la liste des joueurs
    public ArrayList<Joueur> getJoueursPartie() {
        return joueursPartie;
    }

    public void ajouterObservateur(Observateur observateur) {
        observateurs.add(observateur);
    }

    // Supprimer un observateur
    public void supprimerObservateur(Observateur observateur) {
        observateurs.remove(observateur);
    }

    // Notifier tous les observateurs
    public void notifierObservateurs() {
        for (Observateur observateur : observateurs) {
            observateur.actualiser();
        }
    }

    public void setScore(int score) {
        this.score = (score <= 5) ? 0 : score;
    }

    public int getScore() {
        return this.score;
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

    public void activerEffetCarte(Carte carte, Deck deck) {
        if (!carte.possedeEffet()) {
            return; // Pas d'effet à activer
        }
        if (Game.variante == Variante.ORIGINALE) {
            switch (carte.getType()) {
                case SEPT, HUIT -> {
                    // Effet : Regarder une de ses cartes
                    int choix = demanderChoixCarteARegarder();
                    Carte carteRegardee = this.getCarte(choix);
                    carteRegardee.retourner();
                    new Thread(() -> {
                        try {
                            Thread.sleep(1000);
                            carteRegardee.retourner();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }).start();

                }

                case NEUF, DIX -> {
                    // Effet : Regarder une carte d'un autre joueur
                    Joueur autreJoueur = choisirAdversaire();
                    if (autreJoueur != null) {
                        int choix = demanderChoixCarteARegarder(autreJoueur);
                        Carte carteRegardee = autreJoueur.getCarte(choix);
                        carteRegardee.retourner(); // La rendre visible
                        new Thread(() -> {
                            try {
                                Thread.sleep(1000);
                                carteRegardee.retourner();
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                        }).start();
                    }
                }
                case VALET, DAME -> {
                    // Effet : Échanger deux cartes faces cachées
                    // Étape 1 : Choisir le premier joueur et une de ses cartes
                    Joueur joueur1 = choisirJoueur(); // Le joueur choisit un autre joueur
                    if (joueur1 != null) {
                        Carte carte1 = choisirCarteFaceCachee(joueur1); // Le joueur choisit une carte de ce joueur
                        if (carte1 != null) {
                            // Étape 2 : Choisir le deuxième joueur et une de ses cartes
                            Joueur joueur2 = choisirJoueur(); // Le joueur choisit un autre joueur
                            if (joueur2 != null) {
                                Carte carte2 = choisirCarteFaceCachee(joueur2); // Le joueur choisit une carte de ce
                                                                                // joueur
                                if (carte2 != null) {
                                    // Échange les deux cartes
                                    int index1 = joueur1.getMain().indexOf(carte1);
                                    int index2 = joueur2.getMain().indexOf(carte2);

                                    joueur1.getMain().set(index1, carte2);
                                    joueur2.getMain().set(index2, carte1);

                                    System.out.println("Vous avez échangé deux cartes.");
                                    notifierObservateurs(); // Met à jour l'affichage
                                }
                            }
                        }
                    }
                }
                case ROI -> {
                    // Effet : Regarder une carte et décider de l'échanger
                    // Étape 1 : Choisir un joueur et une de ses cartes
                    Joueur joueur1 = choisirJoueur(); // Le joueur choisit un joueur (y compris lui-même)
                    if (joueur1 != null) {
                        Carte carteRegardee = choisirCarteFaceCachee(joueur1); // Le joueur choisit une carte de ce
                                                                               // joueur
                        if (carteRegardee != null) {
                            carteRegardee.retourner(); // La rendre visible
                            System.out.println("Vous avez regardé : " + carteRegardee);
                            carteRegardee.retourner();
                            // Étape 2 : Demander si le joueur veut échanger cette carte
                            boolean echanger = demanderSiEchanger();
                            if (echanger) {
                                // Étape 3 : Choisir un autre joueur et une de ses cartes
                                Joueur joueur2 = choisirJoueur(); // Le joueur choisit un autre joueur (y compris
                                                                  // lui-même)
                                if (joueur2 != null) {
                                    Carte carteEchange = choisirCarteFaceCachee(joueur2); // Le joueur choisit une carte
                                                                                          // de
                                                                                          // ce joueur
                                    if (carteEchange != null) {
                                        // Échange les deux cartes
                                        int index1 = joueur1.getMain().indexOf(carteRegardee);
                                        int index2 = joueur2.getMain().indexOf(carteEchange);

                                        joueur1.getMain().set(index1, carteEchange);
                                        joueur2.getMain().set(index2, carteRegardee);

                                        System.out
                                                .println("Vous avez échangé : " + carteRegardee + " avec "
                                                        + carteEchange);

                                    }
                                }
                            }
                        }
                    }
                }
                default -> System.out.println("Aucun effet à activer.");
            }
        } else {
            switch (carte.getType()) {
                case SEPT, HUIT -> {
                    // Effet : Regarder une cartes
                    Joueur autreJoueur = choisirJoueur();
                    if (autreJoueur != null) {
                        int choix = demanderChoixCarteARegarder(autreJoueur);
                        Carte carteRegardee = autreJoueur.getCarte(choix);
                        carteRegardee.retourner(); // La rendre visible
                        new Thread(() -> {
                            try {
                                Thread.sleep(1000);
                                carteRegardee.retourner();
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                        }).start();

                    }
                }
                case NEUF, DIX -> {
                    // Effet : Échanger deux cartes faces cachées
                    // Étape 1 : Choisir le premier joueur et une de ses cartes
                    Joueur joueur1 = choisirJoueur(); // Le joueur choisit un autre joueur
                    if (joueur1 != null) {
                        Carte carte1 = choisirCarteFaceCachee(joueur1); // Le joueur choisit une carte de ce joueur
                        if (carte1 != null) {
                            // Étape 2 : Choisir le deuxième joueur et une de ses cartes
                            Joueur joueur2 = choisirJoueur(); // Le joueur choisit un autre joueur
                            if (joueur2 != null) {
                                Carte carte2 = choisirCarteFaceCachee(joueur2); // Le joueur choisit une carte de ce
                                                                                // joueur
                                if (carte2 != null) {
                                    // Échange les deux cartes
                                    int index1 = joueur1.getMain().indexOf(carte1);
                                    int index2 = joueur2.getMain().indexOf(carte2);

                                    joueur1.getMain().set(index1, carte2);
                                    joueur2.getMain().set(index2, carte1);

                                    System.out.println("Vous avez échangé deux cartes.");
                                    notifierObservateurs(); // Met à jour l'affichage
                                }
                            }
                        }
                    }
                }
                case VALET -> {
                    altValet();
                }
                case DAME -> {
                    altDame(deck);
                }
                case ROI -> {
                    altValet();
                    altDame(deck);
                }
                case JOKER -> {
                    switch (valetDameRoi()) {
                        case 1 -> {
                            altValet();
                        }
                        case 2 -> {
                            altDame(deck);
                        }
                        case 3 -> {
                            altValet();
                            altDame(deck);
                        }

                    }
                }
                default -> System.out.println("Aucun effet à activer.");
            }
        }

        // Notifier les observateurs après avoir utilisé un effet
        notifierObservateurs();
    }

    public void activerEffetCarte2(Type type) {

        if (Game.variante == Variante.ORIGINALE) {
            switch (type) {
                case SEPT, HUIT -> {
                    int choix = demanderChoixCarteARegarder();
                    Carte carteRegardee = this.getCarte(choix);
                    carteRegardee.retourner();
                    System.out.println("Vous avez regardé : " + carteRegardee);
                    carteRegardee.retourner();
                }
                case NEUF, DIX -> {
                    Joueur autreJoueur = choisirAdversaire();
                    if (autreJoueur != null) {
                        int choix = demanderChoixCarteARegarder(autreJoueur);
                        Carte carteRegardee = autreJoueur.getCarte(choix);
                        carteRegardee.retourner();
                        System.out.println("Vous avez regardé : " + carteRegardee);
                        carteRegardee.retourner();
                    }
                }
                case DEUX -> {
                    // Choisir un autre joueur
                    Joueur autreJoueur = choisirAdversaire(); // ou choisirJoueur(), selon ta logique
                    if (autreJoueur != null) {
                        System.out.println("Cartes du joueur " + autreJoueur.getJoueurID() + " :");
                        for (Carte c : autreJoueur.getMain()) {
                            c.retourner(); // Rendre visible temporairement
                            System.out.println(c);
                            c.retourner(); // Cacher à nouveau
                        }
                    }
                }
                case TROIS -> {
                    // Demander au joueur de choisir une carte à brûler (supprimer)
                    int indexCarte = DemanderCarteABruler(); // Cette méthode peut être définie pour demander l'index de
                                                             // la carte à supprimer
                    if (indexCarte >= 0 && indexCarte < mainJoueur.size()) {
                        brulerCarte2(indexCarte);
                        System.out.println("Vous avez brûlé la carte : " + mainJoueur.get(indexCarte));
                    } else {
                        System.out.println("Choix de carte invalide.");
                    }
                }
                case QUATRE -> {
                    // Choisir un autre joueur avec qui échanger toutes les cartes
                    Joueur autreJoueur = choisirJoueur(); // Choisir un joueur avec lequel échanger
                    if (autreJoueur != null) {
                        echangerToutesLesCartes(autreJoueur);
                        System.out.println("Vous avez échangé toutes vos cartes avec celles du joueur "
                                + autreJoueur.getJoueurID());
                    } else {
                        System.out.println("Aucun joueur choisi pour l'échange.");
                    }
                }

                case VALET, DAME -> {
                    Joueur joueur1 = choisirJoueur();
                    if (joueur1 != null) {
                        Carte carte1 = choisirCarteFaceCachee(joueur1);
                        if (carte1 != null) {
                            Joueur joueur2 = choisirJoueur();
                            if (joueur2 != null) {
                                Carte carte2 = choisirCarteFaceCachee(joueur2);
                                if (carte2 != null) {
                                    int index1 = joueur1.getMain().indexOf(carte1);
                                    int index2 = joueur2.getMain().indexOf(carte2);

                                    joueur1.getMain().set(index1, carte2);
                                    joueur2.getMain().set(index2, carte1);

                                    System.out.println("Vous avez échangé deux cartes.");
                                    notifierObservateurs();
                                }
                            }
                        }
                    }
                }
                case ROI -> {
                    Joueur joueur1 = choisirJoueur();
                    if (joueur1 != null) {
                        Carte carteRegardee = choisirCarteFaceCachee(joueur1);
                        if (carteRegardee != null) {
                            carteRegardee.retourner();
                            System.out.println("Vous avez regardé : " + carteRegardee);
                            carteRegardee.retourner();
                            boolean echanger = demanderSiEchanger();
                            if (echanger) {
                                Joueur joueur2 = choisirJoueur();
                                if (joueur2 != null) {
                                    Carte carteEchange = choisirCarteFaceCachee(joueur2);
                                    if (carteEchange != null) {
                                        int index1 = joueur1.getMain().indexOf(carteRegardee);
                                        int index2 = joueur2.getMain().indexOf(carteEchange);

                                        joueur1.getMain().set(index1, carteEchange);
                                        joueur2.getMain().set(index2, carteRegardee);

                                        System.out.println(
                                                "Vous avez échangé : " + carteRegardee + " avec " + carteEchange);
                                    }
                                }
                            }
                        }
                    }
                }
                default -> System.out.println("Aucun effet à activer.");
            }
        } else {
            switch (type) {
                case SEPT, HUIT -> {
                    Joueur autreJoueur = choisirJoueur();
                    if (autreJoueur != null) {
                        int choix = demanderChoixCarteARegarder(autreJoueur);
                        Carte carteRegardee = autreJoueur.getCarte(choix);
                        carteRegardee.retourner();
                        System.out.println("Vous avez regardé : " + carteRegardee);
                        if (carteRegardee.isVisible()) {
                            carteRegardee.retourner();
                        }
                    }
                }
                case NEUF, DIX -> {
                    Joueur joueur1 = choisirJoueur();
                    if (joueur1 != null) {
                        Carte carte1 = choisirCarteFaceCachee(joueur1);
                        if (carte1 != null) {
                            Joueur joueur2 = choisirJoueur();
                            if (joueur2 != null) {
                                Carte carte2 = choisirCarteFaceCachee(joueur2);
                                if (carte2 != null) {
                                    int index1 = joueur1.getMain().indexOf(carte1);
                                    int index2 = joueur2.getMain().indexOf(carte2);

                                    joueur1.getMain().set(index1, carte2);
                                    joueur2.getMain().set(index2, carte1);

                                    System.out.println("Vous avez échangé deux cartes.");
                                    notifierObservateurs();
                                }
                            }
                        }
                    }
                }
            }
        }

        notifierObservateurs();

    }

    public void echangerToutesLesCartes(Joueur autreJoueur) {
        // Sauvegarder les cartes de chaque joueur dans des variables temporaires
        ArrayList<Carte> cartesTemp = new ArrayList<>(mainJoueur);
        ArrayList<Carte> autresCartesTemp = new ArrayList<>(autreJoueur.getMain());

        // Échanger les mains entre les deux joueurs
        mainJoueur.clear();
        autreJoueur.getMain().clear();

        mainJoueur.addAll(autresCartesTemp);
        autreJoueur.getMain().addAll(cartesTemp);
    }

    public Carte getCarte(int pos) {
        if (pos >= 0 && pos < mainJoueur.size()) {
            return mainJoueur.get(pos);
        }
        return null; // Gérer le cas où l'index est invalide
    }

    public void echangerCarte(Deck deck, Carte piochee, int indexCarteEchange) {
        Carte carteRemplacee = mainJoueur.set(indexCarteEchange, piochee);
        deck.ajouterCarteDefausse(carteRemplacee);
        System.out.println("Échange : " + carteRemplacee + " a été remplacée par " + piochee);
        if (piochee.isVisible()) {
            piochee.retourner();
        }

    }

    public void defausserCarte(Deck deck, Carte piochee) {
        deck.ajouterCarteDefausse(piochee);
        System.out.println("Défausse : " + piochee + " a été défaussée.");
    }

    public boolean brulerCarte(Deck deck, int indexCarte, boolean dejaBruler) {
        if (!dejaBruler) {
            Carte carteBrulee = mainJoueur.get(indexCarte);
            Carte carteDefausse = deck.voirDerniereCarteDefausse();

            if (carteDefausse != null && carteBrulee.getValeur() == carteDefausse.getValeur()) {
                mainJoueur.remove(indexCarte);
                deck.ajouterCarteDefausse(carteBrulee);
                if (Game.variante == Variante.V_ONE) {
                    revelerValorisee();
                }
                return true;
            } else {
                this.mainJoueur.add(deck.piocher());
                // on ajoute une nouvelle carte dans la main du joueur
            }
        }

        return false;
    }

    public void brulerCarte2(int indexCarte) {
        mainJoueur.remove(indexCarte);
    }

    private int demanderChoixCarteARegarder() {
        String[] options = new String[mainJoueur.size()];
        for (int i = 0; i < mainJoueur.size(); i++) {
            options[i] = "Carte " + (i + 1);
        }
        return showElegantPopupJoueur("Choisissez une carte à regarder :", options);
    }

    private int DemanderCarteABruler() {
        String[] options = new String[mainJoueur.size()];
        for (int i = 0; i < mainJoueur.size(); i++) {
            options[i] = "Carte " + (i + 1);
        }
        return showElegantPopupJoueur("Choisissez une carte à Bruler :", options);
    }

    private int demanderChoixCarteARegarder(Joueur autreJoueur) {
        String[] options = new String[autreJoueur.getMain().size()];
        for (int i = 0; i < autreJoueur.getMain().size(); i++) {
            options[i] = "Carte " + (i + 1);
        }
        return showElegantPopupJoueur("Choisissez une carte à regarder :", options);
    }

    private boolean demanderSiEchanger() {
        return showElegantConfirmJoueur("Voulez-vous échanger cette carte ?");
    }

    private int demanderChoixCarteAEchanger() {
        String[] options = new String[mainJoueur.size()];
        for (int i = 0; i < mainJoueur.size(); i++) {
            options[i] = "Carte " + (i + 1);
        }
        return showElegantPopupJoueur("Choisissez une carte à échanger :", options);
    }

    private Joueur choisirAdversaire() {
        if (joueursPartie == null || joueursPartie.size() <= 1) {
            return null;
        }
        String[] nomsAdversaires = new String[joueursPartie.size() - 1];
        int index = 0;
        for (int i = 0; i < joueursPartie.size(); i++) {
            if (joueursPartie.get(i) != this) {
                nomsAdversaires[index] = "Joueur " + (i + 1);
                index++;
            }
        }
        int choix = showElegantPopupJoueur("Choisissez un adversaire :", nomsAdversaires);
        if (choix >= 0) {
            int idx = 0;
            for (int i = 0; i < joueursPartie.size(); i++) {
                if (joueursPartie.get(i) != this) {
                    if (idx == choix) return joueursPartie.get(i);
                    idx++;
                }
            }
        }
        return null;
    }

    private void altValet() {
        // Effet : Regarder une de ses cartes
        int choix = demanderChoixCarteARegarder();
        Carte carteRegardee = this.getCarte(choix);
        carteRegardee.retourner(); // La rendre visible

        // Effet : Regarder une carte d'un autre joueur
        Joueur autreJoueur = choisirAdversaire();
        if (autreJoueur != null) {
            int choix2 = demanderChoixCarteARegarder(autreJoueur);
            Carte carteRegardee2 = autreJoueur.getCarte(choix2);
            carteRegardee2.retourner(); // La rendre visible
            new Thread(() -> {
                try {
                    Thread.sleep(1000);
                    carteRegardee.retourner();
                    carteRegardee2.retourner();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();

        }
    }

    private void altDame(Deck deck) {
        // Effet : Échanger deux cartes faces cachées
        switch (joueurPiocheDefausse()) {
            case 1 -> {
                Joueur joueur1 = choisirJoueur(); // Le joueur choisit un autre joueur
                if (joueur1 != null) {
                    Carte carte1 = choisirCarteFaceCachee(joueur1); // Le joueur choisit une carte de ce
                                                                    // joueur
                    if (carte1 != null) {
                        // Étape 2 : Choisir le deuxième joueur et une de ses cartes
                        Joueur joueur2 = choisirJoueur(); // Le joueur choisit un autre joueur
                        if (joueur2 != null) {
                            Carte carte2 = choisirCarteFaceCachee(joueur2); // Le joueur choisit une carte
                                                                            // de ce
                                                                            // joueur
                            if (carte2 != null) {
                                // Échange les deux cartes
                                int index1 = joueur1.getMain().indexOf(carte1);
                                int index2 = joueur2.getMain().indexOf(carte2);

                                joueur1.getMain().set(index1, carte2);
                                joueur2.getMain().set(index2, carte1);

                                System.out.println("Vous avez échangé deux cartes.");
                                notifierObservateurs(); // Met à jour l'affichage
                            }
                        }
                    }
                }

            }
            case 2 -> {
                Joueur joueur = choisirJoueur(); // Le joueur choisit un joueur
                if (joueur != null) {
                    Carte carte1 = choisirCarteFaceCachee(joueur); // Le joueur choisit une carte de ce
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
                Joueur joueurbis = choisirJoueur(); // Le joueur choisit un joueur
                if (joueurbis != null) {
                    Carte carte1 = choisirCarteFaceCachee(joueurbis); // Le joueur choisit une carte de ce joueur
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
        notifierObservateurs();
    }

    private int joueurPiocheDefausse() {
        String[] choixStrings = {"joueurs", "pioche", "défausse"};
        int choix = showElegantPopupJoueur("échanger avec :", choixStrings);
        return choix + 1;
    }

    private int valetDameRoi() {
        String[] choixStrings = {"valet", "dame", "roi"};
        int choix = showElegantPopupJoueur("Choisissez un pouvoir:", choixStrings);
        return choix + 1;
    }

    private Joueur choisirJoueur() {
        if (joueursPartie == null || joueursPartie.isEmpty()) {
            return null;
        }
        String[] nomsJoueurs = new String[joueursPartie.size()];
        for (int i = 0; i < joueursPartie.size(); i++) {
            nomsJoueurs[i] = "Joueur " + (i + 1);
        }
        int choix = showElegantPopupJoueur("Choisissez un joueur :", nomsJoueurs);
        if (choix >= 0) {
            return joueursPartie.get(choix);
        }
        return null; // Si aucun choix n'a été fait
    }

    private Carte choisirCarteFaceCachee(Joueur joueur) {
        ArrayList<Carte> cartesFaceCachee = new ArrayList<>();
        ArrayList<String> descriptions = new ArrayList<>();
        for (int i = 0; i < joueur.getMain().size(); i++) {
            Carte carte = joueur.getCarte(i);
            if (!carte.isVisible()) {
                cartesFaceCachee.add(carte);
                descriptions.add("Carte " + (i + 1) + " de Joueur " + (joueursPartie.indexOf(joueur) + 1));
            }
        }
        if (descriptions.isEmpty()) return null;
        int choix = showElegantPopupJoueur("Choisissez une carte face cachée de Joueur " + (joueursPartie.indexOf(joueur) + 1) + " :", descriptions.toArray(new String[0]));
        if (choix >= 0) {
            return cartesFaceCachee.get(choix);
        }
        return null; // Si aucun choix n'a été fait
    }

    public void resetTamalou() {
        this.didAnnounceTamalou = false;
    }

    public ArrayList<Carte> getMain() {
        return mainJoueur;
    }

    private int showElegantPopupJoueur(String message, String[] options) {
        final int[] result = { -1 };
        JDialog dialog = new JDialog((Frame) null, true);
        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        dialog.setLayout(new BorderLayout());
        dialog.getRootPane().setBorder(BorderFactory.createLineBorder(new Color(255, 215, 0), 4, true));
        dialog.getContentPane().setBackground(new Color(20, 20, 20, 230));

        JLabel label = new JLabel("<html><div style='text-align:center;'>" + message.replace("\n", "<br>") + "</div></html>");
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Georgia", Font.BOLD, 22));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setBorder(BorderFactory.createEmptyBorder(30, 30, 10, 30));
        dialog.add(label, BorderLayout.CENTER);
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 20));
        buttonPanel.setOpaque(false);
        for (int i = 0; i < options.length; i++) {
            JButton btn = new JButton(options[i]);
            btn.setFont(new Font("Georgia", Font.BOLD, 18));
            btn.setBackground(new Color(255, 215, 0));
            btn.setForeground(Color.BLACK);
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createEmptyBorder(8, 25, 8, 25));
            int idx = i;
            btn.addActionListener(e -> {
                result[0] = idx;
                dialog.dispose();
            });
            buttonPanel.add(btn);
        }
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(null);
        Point loc = dialog.getLocation();
        dialog.setLocation(loc.x, loc.y - 200);
        dialog.setVisible(true);
        return result[0];
    }

    // Popup élégant pour Oui/Non (retourne true si Oui)
    private boolean showElegantConfirmJoueur(String message) {
        final boolean[] result = { false };
        JDialog dialog = new JDialog((Frame) null, true);
        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        dialog.setLayout(new BorderLayout());
        dialog.getRootPane().setBorder(BorderFactory.createLineBorder(new Color(255, 215, 0), 4, true));
        dialog.getContentPane().setBackground(new Color(20, 20, 20, 230));

        JLabel label = new JLabel("<html><div style='text-align:center;'>" + message.replace("\n", "<br>") + "</div></html>");
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Georgia", Font.BOLD, 22));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setBorder(BorderFactory.createEmptyBorder(30, 30, 10, 30));
        dialog.add(label, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 20));
        buttonPanel.setOpaque(false);
        JButton btnOui = new JButton("Oui");
        btnOui.setFont(new Font("Georgia", Font.BOLD, 18));
        btnOui.setBackground(new Color(255, 215, 0));
        btnOui.setForeground(Color.BLACK);
        btnOui.setFocusPainted(false);
        btnOui.setBorder(BorderFactory.createEmptyBorder(8, 25, 8, 25));
        btnOui.addActionListener(e -> {
            result[0] = true;
            dialog.dispose();
        });
        JButton btnNon = new JButton("Non");
        btnNon.setFont(new Font("Georgia", Font.BOLD, 18));
        btnNon.setBackground(new Color(255, 215, 0));
        btnNon.setForeground(Color.BLACK);
        btnNon.setFocusPainted(false);
        btnNon.setBorder(BorderFactory.createEmptyBorder(8, 25, 8, 25));
        btnNon.addActionListener(e -> {
            result[0] = false;
            dialog.dispose();
        });
        buttonPanel.add(btnOui);
        buttonPanel.add(btnNon);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(null);
        Point loc = dialog.getLocation();
        dialog.setLocation(loc.x, loc.y - 200);
        dialog.setVisible(true);
        return result[0];
    }


}
