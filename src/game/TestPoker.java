package game;

import game.FormeMain;
import game.Manche;
import game.Variante;
import game.carte.Carte;
import game.carte.Couleur;
import game.carte.Type;

import java.util.ArrayList;
import java.util.Arrays;

public class TestPoker {

    public static void main(String[] args) {
        System.out.println("test forme mains");

        //paire de "2"
        ArrayList<Carte> mainPaire = new ArrayList<>(Arrays.asList(
                new Carte(Couleur.TREFLE, Type.QUATRE),
                new Carte(Couleur.COEUR, Type.DEUX),
                new Carte(Couleur.CARREAU, Type.SIX),
                new Carte(Couleur.PIQUE, Type.DEUX)
        ));
        FormeMain formePaire = Manche.determinerFormeMain(mainPaire);
        System.out.println("Attendu: PAIRE, Trouvé: " + formePaire);

        //paire de "2" et paire de "6"
        ArrayList<Carte> mainDoublePaire = new ArrayList<>(Arrays.asList(
                new Carte(Couleur.COEUR, Type.DEUX),
                new Carte(Couleur.TREFLE, Type.SIX),
                new Carte(Couleur.PIQUE, Type.DEUX),
                new Carte(Couleur.CARREAU, Type.SIX)
        ));
        FormeMain formeDoublePaire = Manche.determinerFormeMain(mainDoublePaire);
        System.out.println("Attendu: DOUBLE_PAIRE, Trouvé: " + formeDoublePaire);

        //brelan de "6"
        ArrayList<Carte> mainBrelan = new ArrayList<>(Arrays.asList(
                new Carte(Couleur.PIQUE, Type.SIX),
                new Carte(Couleur.COEUR, Type.TROIS),
                new Carte(Couleur.TREFLE, Type.SIX),
                new Carte(Couleur.CARREAU, Type.SIX)
        ));
        FormeMain formeBrelan = Manche.determinerFormeMain(mainBrelan);
        System.out.println("Attendu: BRELAN, Trouvé: " + formeBrelan);

        //suite "2-3-4-5"
        ArrayList<Carte> mainSuite = new ArrayList<>(Arrays.asList(
                new Carte(Couleur.PIQUE, Type.TROIS),
                new Carte(Couleur.TREFLE, Type.QUATRE),
                new Carte(Couleur.COEUR, Type.DEUX),
                new Carte(Couleur.CARREAU, Type.CINQ)
        ));
        System.out.println("Attendu: SUITE, Trouvé: " + Manche.determinerFormeMain(mainSuite));

        //suite Royale "10-J-Q-K"
        ArrayList<Carte> mainSuiteRoyale1 = new ArrayList<>(Arrays.asList(
                new Carte(Couleur.PIQUE, Type.VALET),
                new Carte(Couleur.PIQUE, Type.DAME),
                new Carte(Couleur.PIQUE, Type.DIX),
                new Carte(Couleur.PIQUE, Type.ROI)
        ));
        System.out.println("Attendu: SUITE_ROYALE, Trouvé: " + Manche.determinerFormeMain(mainSuiteRoyale1));

        //suite Royale "J-Q-K-AS"
        ArrayList<Carte> mainSuiteRoyale2 = new ArrayList<>(Arrays.asList(
                new Carte(Couleur.COEUR, Type.VALET),
                new Carte(Couleur.COEUR, Type.ROI),
                new Carte(Couleur.COEUR, Type.AS),
                new Carte(Couleur.COEUR, Type.DAME)
        ));
        System.out.println("Attendu: SUITE_ROYALE, Trouvé: " + Manche.determinerFormeMain(mainSuiteRoyale2));

        //couleur coeur
        ArrayList<Carte> mainCouleur = new ArrayList<>(Arrays.asList(
                new Carte(Couleur.COEUR, Type.DEUX),
                new Carte(Couleur.COEUR, Type.CINQ),
                new Carte(Couleur.COEUR, Type.HUIT),
                new Carte(Couleur.COEUR, Type.DAME)
        ));
        System.out.println("Attendu: COULEUR, Trouvé: " + Manche.determinerFormeMain(mainCouleur));

        //carre de "9"
        ArrayList<Carte> mainCarre = new ArrayList<>(Arrays.asList(
                new Carte(Couleur.COEUR, Type.NEUF),
                new Carte(Couleur.PIQUE, Type.NEUF),
                new Carte(Couleur.TREFLE, Type.NEUF),
                new Carte(Couleur.CARREAU, Type.NEUF)
        ));
        System.out.println("Attendu: CARRE, Trouvé: " + Manche.determinerFormeMain(mainCarre));

        //quinte flush "4-5-6-7" trefle
        ArrayList<Carte> mainQuinteFlush = new ArrayList<>(Arrays.asList(
                new Carte(Couleur.TREFLE, Type.SEPT),
                new Carte(Couleur.TREFLE, Type.CINQ),
                new Carte(Couleur.TREFLE, Type.SIX),
                new Carte(Couleur.TREFLE, Type.QUATRE)
        ));
        System.out.println("Attendu: QUINTE_FLUSH, Trouvé: " + Manche.determinerFormeMain(mainQuinteFlush));

        System.out.println();
        System.out.println("test score mains");
        System.out.println();
        System.out.println("Score Pair, Attendu: 11, Obtenu: "+ Manche.calcul_score(mainPaire, Variante.V_POKER));
        System.out.println();
        System.out.println("Score Double Pair, Attendu: 8, Obtenu: "+ Manche.calcul_score(mainDoublePaire, Variante.V_POKER));
        System.out.println();
        System.out.println("Score Brelan, Attendu: 3, Obtenu: "+ Manche.calcul_score(mainBrelan, Variante.V_POKER));
        System.out.println();
        System.out.println("Score Couleur, Attendu: 12, Obtenu: "+ Manche.calcul_score(mainCouleur, Variante.V_POKER));
        System.out.println();
        System.out.println("Score Carre, Attendu: 0, Obtenu: "+ Manche.calcul_score(mainCarre, Variante.V_POKER));
        System.out.println();
        System.out.println("Score Suite, Attendu: 2, Obtenu: "+ Manche.calcul_score(mainSuite, Variante.V_POKER));
        System.out.println();
        System.out.println("Score Suite Royale 1, Attendu: 0, Obtenu: "+ Manche.calcul_score(mainSuiteRoyale1, Variante.V_POKER));
        System.out.println();
        System.out.println("Score Suite Royale 2, Attendu: 0, Obtenu: "+ Manche.calcul_score(mainSuiteRoyale2, Variante.V_POKER));
        System.out.println();
        System.out.println("Score Quinte Flush, Attendu: 0, Obtenu: "+ Manche.calcul_score(mainQuinteFlush, Variante.V_POKER));



    }

}
