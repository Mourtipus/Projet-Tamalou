package game;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import game.carte.*;
import game.view.CarteVue;


public class Game {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Test des Cartes");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLayout(new FlowLayout());

            Carte carte1 = new Carte(Couleur.COEUR, Type.AS);
            Carte carte2 = new Carte(Couleur.PIQUE, Type.ROI);

            CarteVue vue1 = new CarteVue(carte1);
            CarteVue vue2 = new CarteVue(carte2);

            // Ajouter un clic pour retourner les cartes
            vue1.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    vue1.retournerCarte();
                }
            });

            vue2.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseClicked(java.awt.event.MouseEvent evt) {
                    vue2.retournerCarte();
                }
            });

            frame.add(vue1);
            frame.add(vue2);

            frame.pack();
            frame.setVisible(true);
        });
    }
}

