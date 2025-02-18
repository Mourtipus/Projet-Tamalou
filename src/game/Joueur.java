package game;

import game.carte.Carte;
import game.view.MainJoueurVue;

import javax.swing.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Joueur {
    private int score;
    private boolean didAnnounceTamalou;
    public ArrayList<Carte> mainJoueur;
    private List<Joueur> joueursPartie;
    private MainJoueurVue vueJoueur;
    // Liste des joueurs de la partie

    public Joueur() {
        this.score = 0;
        this.didAnnounceTamalou = false;
        this.mainJoueur = new ArrayList<>(4);
        this.joueursPartie = new ArrayList<>();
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
        Carte cartePiochee = (choixPiocheOuDefausse == 1) ? deck.piocher() : deck.recupererDerniereCarteDefausse();
        if (cartePiochee == null)
            return null;

        JOptionPane.showMessageDialog(null, "Carte piochée : " + cartePiochee);

        // Activer immédiatement l'effet si la carte a un effet
        if (cartePiochee.possedeEffet()) {
            System.out.println("caca");
            cartePiochee.activerEffet(this);
        }

        return cartePiochee;
    }

    public void gererAction(Deck deck, Carte piochee, int action, int indexCarteEchange) {
        if (action == 1) {
            echangerCarte(deck, piochee, indexCarteEchange);
        } else {
            defausserCarte(deck, piochee);
        }
    }

    public void echangerCarte(Deck deck, Carte piochee, int indexCarteEchange) {
        Carte carteRemplacee = mainJoueur.set(indexCarteEchange, piochee);
        deck.ajouterCarteDefausse(carteRemplacee);
        JOptionPane.showMessageDialog(null, "Échange : " + carteRemplacee + " a été remplacée par " + piochee);
    }

    public void defausserCarte(Deck deck, Carte piochee) {
        deck.ajouterCarteDefausse(piochee);
        JOptionPane.showMessageDialog(null, "Défausse : " + piochee + " a été défaussée.");

        if (piochee.possedeEffet()) {
            piochee.activerEffet(this);
        }
    }

    public void resetTamalou() {
        this.didAnnounceTamalou = false;
    }

    public void echangerCartesCachees() {
        int index1 = demanderChoix("Choisissez la première carte à échanger", 4);
        int index2 = demanderChoix("Choisissez la deuxième carte à échanger", 4);

        Collections.swap(mainJoueur, index1, index2);
        JOptionPane.showMessageDialog(null, "Deux cartes ont été échangées !");
    }

    public void regarderCarteAdversaire(List<Joueur> adversaires) {
        if (adversaires.isEmpty()) {
            System.out.println("c'est vide");
            return;

        }

        int joueurIndex = demanderChoix("Choisissez un adversaire", adversaires.size());
        Joueur adversaire = adversaires.get(joueurIndex);

        int carteIndex = demanderChoix("Choisissez une carte de l'adversaire", 4);
        adversaire.mainJoueur.get(carteIndex).retourner();
        JOptionPane.showMessageDialog(null, "Vous voyez : " + adversaire.mainJoueur.get(carteIndex));
    }

    public void regarderEtPossiblementEchanger() {
        int index1 = demanderChoix("Choisissez une carte à regarder", 4);
        mainJoueur.get(index1).retourner();
        JOptionPane.showMessageDialog(null, "Vous voyez : " + mainJoueur.get(index1));

        int choix = JOptionPane.showConfirmDialog(null, "Voulez-vous l'échanger avec une autre carte ?", "Échange",
                JOptionPane.YES_NO_OPTION);
        if (choix == JOptionPane.YES_OPTION) {
            int index2 = demanderChoix("Choisissez une autre carte à échanger", 4);
            Collections.swap(mainJoueur, index1, index2);
            JOptionPane.showMessageDialog(null, "Échange effectué !");
        }
    }

    public void regarderCarte() {
        int choix = demanderChoix("Quelle carte voulez-vous regarder ?", 4);
        Carte carte = mainJoueur.get(choix);

        carte.retourner(); // La carte devient visible
        JOptionPane.showMessageDialog(null, "Vous voyez : " + carte);

        vueJoueur.mettreAJourAffichage(); // Mettre à jour l'affichage

        Timer timer = new Timer(2000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                carte.retourner(); // On la remet cachée
                vueJoueur.mettreAJourAffichage(); // Mettre à jour après la fermeture
                JOptionPane.showMessageDialog(null, "La carte est maintenant cachée.");
            }
        });

        timer.setRepeats(false);
        timer.start();
    }

    private int demanderChoix(String message, int max) {
        String[] options = new String[max];
        for (int i = 0; i < max; i++) {
            options[i] = String.valueOf(i);
        }
        return JOptionPane.showOptionDialog(null, message, "Choix", JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
    }

    public ArrayList<Carte> getMain() {
        return mainJoueur;
    }

    public List<Joueur> getJoueursPartie() {
        return joueursPartie;
    }

    public void setJoueursPartie(List<Joueur> joueurs) {
        this.joueursPartie = joueurs;
    }

    public void setVueJoueur(MainJoueurVue vue) {
        this.vueJoueur = vue;
    }

}