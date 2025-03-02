package game;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

import game.carte.Carte;
import game.carte.Couleur;
import game.carte.Type;
import game.music_de_fond.Musique;
import game.view.CarteVue;

public class Game {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Création du joueur et du plateau
            ArrayList<Joueur> joueurs = new ArrayList<>();

            // Création du joueur humain et du joueur IA
            Joueur joueur = new Joueur();
            JoueurIA joueurIA = new JoueurIA(0);

            // Ajout des joueurs à la liste
            joueurs.add(joueur);
            joueurs.add(joueurIA);

            // Passer la liste des joueurs à chaque joueur
            joueur.setJoueursPartie(joueurs);
            joueurIA.setJoueursPartie(joueurs);

            Plateau plateau = new Plateau(800, 600);
            Musique musicPlayer = new Musique();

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
            PlateauGraphique plateauGraphique = new PlateauGraphique(plateau, joueur, joueurIA, deck, musicPlayer);
            joueur.ajouterObservateur(plateauGraphique);
            fenetre.add(plateauGraphique, BorderLayout.CENTER);
            fenetre.setUndecorated(true);
            fenetre.pack();
            fenetre.setLocationRelativeTo(null);
            fenetre.setVisible(true);
        });
    }
}
