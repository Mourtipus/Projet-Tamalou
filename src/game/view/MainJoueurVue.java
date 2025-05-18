package game.view;

import game.joueur.Joueur;
import game.carte.Carte;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainJoueurVue extends JPanel {
    private JButton btnTamalou;

    public MainJoueurVue(Joueur joueur) {
        setLayout(new GridLayout(2, 2, 10, 10));
        setOpaque(false);

        List<Carte> mainJoueur = joueur.getMain();
        for (Carte carte : mainJoueur) {
            add(new CarteVue(carte));
        }
        btnTamalou = new JButton("Annoncer Tamalou");
        btnTamalou.setEnabled(false); // Désactivé par défaut
        btnTamalou.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                joueur.annoncerTamalou(); // Appelle la méthode d'annonce
                btnTamalou.setEnabled(false); // Désactiver après annonce
                JOptionPane.showMessageDialog(null, "Joueur " + joueur.getJoueurID() + " a annoncé Tamalou !");
            }
        });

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
