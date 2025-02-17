
package game;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

import game.carte.*;
import game.view.CarteVue;


public class Game {

    private ArrayList<Joueur> players;
    private int limiteScore = 50;

    public Game(ArrayList<Joueur> players, int limiteScore) {
        this.players = players;
        this.limiteScore = limiteScore;
    }

    //fonction qui retourne un boolean qui determine s'il faut arreter la partie
    boolean estTermine(){
        for (Joueur j : players){ // il faut verifier qu'aucun des joueurs ne depasse la limite de score
            if (j.getScore() >= limiteScore){
                return true; //si la limite est depasser donc il faut arreter la partie
            }
        }
        return false;
    }

    void finirOuContinuer(){
        if (estTermine()){
            afficherFinGame();
        } else {
            initNouvelleManche();
        }
    }

    void afficherFinGame(){

    }

    void initNouvelleManche(){

    }

    public static void main(String[] args) {
//        SwingUtilities.invokeLater(() -> {
//            JFrame frame = new JFrame("Test des Cartes");
//            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//            frame.setLayout(new FlowLayout());
//
//            Carte carte1 = new Carte(Couleur.COEUR, Type.AS);
//            Carte carte2 = new Carte(Couleur.PIQUE, Type.ROI);
//
//            CarteVue vue1 = new CarteVue(carte1);
//            CarteVue vue2 = new CarteVue(carte2);
//
//            // Ajouter un clic pour retourner les cartes
//            vue1.addMouseListener(new java.awt.event.MouseAdapter() {
//                public void mouseClicked(java.awt.event.MouseEvent evt) {
//                    vue1.retournerCarte();
//                }
//            });
//
//            vue2.addMouseListener(new java.awt.event.MouseAdapter() {
//                public void mouseClicked(java.awt.event.MouseEvent evt) {
//                    vue2.retournerCarte();
//                }
//            });
//
//            frame.add(vue1);
//            frame.add(vue2);
//
//            frame.pack();
//            frame.setVisible(true);
//        });
    }


}


