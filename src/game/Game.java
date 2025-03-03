package game;

import game.music_de_fond.Musique;
import java.awt.BorderLayout;
import java.util.ArrayList;
import javax.swing.*;

public class Game {
    static JFrame fenetre = new JFrame("Jeu de Cartes");
    static Plateau plateau = new Plateau(800, 600);
    static Musique musicPlayer = new Musique();
    public static ArrayList<Joueur> joueurs;
    public static int limiteScore = 50;
    public static int nbManche=0;

    static public boolean estTermine(){
        for (Joueur j : joueurs){ // il faut verifier qu'aucun des joueurs ne depasse la limite de score
            if (j.getScore() >= limiteScore){
                return true; //si la limite est depasser donc il faut arreter la partie
            }
        }
        return false;
    }

    public static void nouvelleManche(){
            Manche manche = new Manche(joueurs);
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Création du joueur et du plateau
            joueurs = new ArrayList<>();
            
            // Création du joueur humain et du joueur IA
            Joueur joueur = new Joueur();
            JoueurIA joueurIA = new JoueurIA(0);
//            JoueurIA joueurIA1 = new JoueurIA(0);
//            JoueurIA joueurIA2 = new JoueurIA(0);

            // Ajout des joueurs à la liste
            joueurs.add(joueur);
            joueurs.add(joueurIA);
//            joueurs.add(joueurIA1);
//            joueurs.add(joueurIA2);

            // Passer la liste des joueurs à chaque joueur
            joueur.setJoueursPartie(joueurs);
            joueurIA.setJoueursPartie(joueurs);
//            joueurIA1.setJoueursPartie(joueurs);
//            joueurIA2.setJoueursPartie(joueurs);

            fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fenetre.setLayout(new BorderLayout());
            

            while(!estTermine()){
                System.out.println("Manche: "+nbManche);
                nouvelleManche();
                nbManche++;
            }            
            System.out.print("Libre");
           
        });
    }
}
