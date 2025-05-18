package game.view;

import game.joueur.Joueur;
import game.carte.Carte;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainJoueurIAVue extends JPanel {
    public MainJoueurIAVue(Joueur joueur) {
        setLayout(new GridLayout(2, 2, 10, 10)); // Grille de 2x2 pour les cartes
        setOpaque(false);

        List<Carte> mainJoueur = joueur.getMain();
        for (Carte carte : mainJoueur) {
            add(new CarteVue(carte)); // CarteVue affiche la carte
        }
    }

    public void actualiserAffichage(Joueur joueur) {
        this.removeAll(); // Supprime les anciennes cartes affichées
        for (Carte carte : joueur.getMain()) {
            add(new CarteVue(carte));
        }
        this.revalidate(); // Force le réarrangement des composants
        this.repaint(); // Redessine l'affichage
    }
}
