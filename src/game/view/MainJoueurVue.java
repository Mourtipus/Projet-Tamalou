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

    public void mettreAJourAffichage() {
        this.revalidate();
        this.repaint();
    }

}
