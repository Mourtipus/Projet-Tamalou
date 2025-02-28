package game;

import javax.swing.*;
import java.awt.*;
import game.carte.Carte;
import game.carte.Couleur;
import game.carte.Type;
import game.view.CarteVue;

public class Game {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Création du joueur et du plateau
            Joueur joueur = new Joueur();
            JoueurIA joueurIA = new JoueurIA(0);
            Plateau plateau = new Plateau(800, 600);

            // Fenêtre principale
            JFrame fenetre = new JFrame("Jeu de Cartes");
            fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fenetre.setLayout(new BorderLayout());

            Deck deck = new Deck(52);
            for (Couleur couleur : Couleur.values()) { // On utilise Couleur directement
                for (Type type : Type.values()) { // On utilise Type directement
                    deck.ajouterCartePioche(new Carte(couleur, type));
                }
            }
            deck.melangerPioche();
            for (int i = 0; i < 4; i++) {
                if (!deck.piocheEstVide()) {
                    joueur.ajouterCarte(deck.piocher());
                    joueurIA.ajouterCarte(deck.piocher());
                }
            }

            // Création du plateau graphique
            PlateauGraphique plateauGraphique = new PlateauGraphique(plateau, joueur,joueurIA, deck);
            fenetre.add(plateauGraphique, BorderLayout.CENTER);
            fenetre.setUndecorated(true);
            fenetre.pack();
            fenetre.setLocationRelativeTo(null);
            fenetre.setVisible(true);
        });
    }
}
