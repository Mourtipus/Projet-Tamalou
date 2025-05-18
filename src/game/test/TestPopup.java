package game.test;

import game.FormeMain;
import game.joueur.Joueur;
import game.menu.ResultatManchePopup;
import game.Variante;
import game.carte.Carte;
import game.carte.Couleur;
import game.carte.Type;

import java.util.*;
import javax.swing.*;

public class TestPopup {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            //crée deux faux joueurs
            Joueur j1 = new Joueur();
            Joueur j2 = new Joueur();

            //simule leurs mains
            List<Carte> main1 = Arrays.asList(
                    new Carte(Couleur.COEUR, Type.DAME),
                    new Carte(Couleur.COEUR, Type.ROI),
                    new Carte(Couleur.COEUR, Type.VALET),
                    new Carte(Couleur.COEUR, Type.DIX)
            );

            List<Carte> main2 = Arrays.asList(
                    new Carte(Couleur.PIQUE, Type.ROI),
                    new Carte(Couleur.TREFLE, Type.ROI),
                    new Carte(Couleur.CARREAU, Type.ROI),
                    new Carte(Couleur.COEUR, Type.DEUX)
            );

            //scores fictifs
            Map<Joueur, Integer> scores = new HashMap<>();
            scores.put(j1, 0);
            scores.put(j2, 2);

            //mains
            Map<Joueur, List<Carte>> mains = new HashMap<>();
            mains.put(j1, main1);
            mains.put(j2, main2);

            //formes
            Map<Joueur, FormeMain> formes = new HashMap<>();
            formes.put(j1, FormeMain.QUINTE_FLUSH);
            formes.put(j2, FormeMain.BRELAN);

            //lance la popup avec des données fictives
            new ResultatManchePopup(1, Variante.V_POKER, scores, mains, formes);
            //new ResultatManchePopup(1, Variante.ORIGINALE, scores, mains, formes);

        });
    }
}