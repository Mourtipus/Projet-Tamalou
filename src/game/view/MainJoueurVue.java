package game.view;

import game.Joueur;
import game.carte.Carte;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainJoueurVue extends JPanel {
    public MainJoueurVue(Joueur joueur) {
        setLayout(new GridLayout(2, 2, 10, 10));
        setOpaque(false);

        
        List<Carte> mainJoueur = joueur.getMain();
        for (Carte carte : mainJoueur) {
            add(new CarteVue(carte));
        }
    }

    public void actualiserAffichage(Joueur joueur) {
        this.removeAll();  // Supprime les anciennes cartes affichées
        for (Carte carte : joueur.getMain()) {
            add(new CarteVue(carte));
        }
        this.revalidate();  // Force le réarrangement des composants
        this.repaint();  // Redessine l'affichage
    }
}

