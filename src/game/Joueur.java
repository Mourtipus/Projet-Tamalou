package game;

import game.carte.Carte;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class Joueur {
    public static int nb = 0; //le nombre d'instances de Joueurs
    public int joueurID;
    private int score;
    private boolean didAnnounceTamalou;
    public ArrayList<Carte> mainJoueur;

    public Joueur() {
        nb++;
        this.joueurID = nb;
        this.score = 0;
        this.didAnnounceTamalou = false;
        this.mainJoueur = new ArrayList<>(4);
    }

    public void setScore(int score) {
        this.score = (score <= 5) ? 0 : score;
    }

    public int getScore() {
        return score;
    }

    public int getJoueurID() {
        return joueurID;
    }

    public ArrayList<Carte> getMain() {
        return mainJoueur;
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
                return true;
            } else {
                this.mainJoueur.add(deck.piocher());
                // on ajoute une nouvelle carte dans la main du joueur
            }
        }

        return false;
    }

    public void resetTamalou() {
        this.didAnnounceTamalou = false;
    }

    public void echangerCartesCachees() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Choisissez la première carte à échanger (0-3)");
        int index1 = scanner.nextInt();
        System.out.println("Choisissez la deuxième carte à échanger (0-3)");
        int index2 = scanner.nextInt();

        Collections.swap(mainJoueur, index1, index2);
        System.out.println("Deux cartes ont été échangées !");
    }

    public void regarderCarteAdversaire(List<Joueur> adversaires) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Choisissez un adversaire (0-" + (adversaires.size() - 1) + ")");
        int joueurIndex = scanner.nextInt();
        Joueur adversaire = adversaires.get(joueurIndex);

        if (adversaire.didAnnounceTamalou) return; //lever une exception car le jeu de l'annonceur
                                            // de tamalou est intouchable

        System.out.println("Choisissez une carte de l'adversaire (0-3)");
        int carteIndex = scanner.nextInt();
        adversaire.mainJoueur.get(carteIndex).retourner();
        System.out.println("Vous voyez : " + adversaire.mainJoueur.get(carteIndex));
    }

    public void regarderEtPossiblementEchanger() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Choisissez une carte à regarder (0-3)");
        int index1 = scanner.nextInt();
        mainJoueur.get(index1).retourner();
        System.out.println("Vous voyez : " + mainJoueur.get(index1));

        System.out.println("Voulez-vous l'échanger avec une autre carte ? (oui/non)");
        String reponse = scanner.next();
        if (reponse.equalsIgnoreCase("oui")) {
            System.out.println("Choisissez une autre carte à échanger (0-3)");
            int index2 = scanner.nextInt();
            Collections.swap(mainJoueur, index1, index2);
            System.out.println("Échange effectué !");
        }
    }

    public void regarderCarte() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Quelle carte voulez-vous regarder ? (0-3)");
        int choix = scanner.nextInt();
        if (choix >= 0 && choix < mainJoueur.size()) {
            mainJoueur.get(choix).retourner();
            System.out.println("Vous voyez : " + mainJoueur.get(choix));
        }
    }

}
