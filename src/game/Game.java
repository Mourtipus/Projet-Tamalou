package game;

import javax.swing.*;
import java.awt.*;
import game.carte.Carte;
import game.carte.Couleur;
import game.carte.Type;
import game.view.CarteVue;
import java.util.ArrayList;

public class Game {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Joueur joueur = new Joueur();
            JoueurIA joueurIA = new JoueurIA(0);

            ArrayList<Joueur> joueurs = new ArrayList<>();
            joueurs.add(joueur);
            joueurs.add(joueurIA);

            Manche manche = new Manche(joueurs); // On crée une manche avec les joueurs

            Plateau plateau = new Plateau(800, 600);
            PlateauGraphique plateauGraphique = new PlateauGraphique(plateau, joueur, joueurIA, manche.getDeck());

            JFrame fenetre = new JFrame("Jeu de Cartes");
            fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fenetre.setLayout(new BorderLayout());
            fenetre.add(plateauGraphique, BorderLayout.CENTER);
            fenetre.setUndecorated(true);
            fenetre.pack();
            fenetre.setLocationRelativeTo(null);
            fenetre.setVisible(true);
        });
    }
}
