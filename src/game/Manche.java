package game;

import game.carte.Carte;
import game.carte.Couleur;
import game.carte.Type;

import java.util.*;
import javax.swing.*;

public class Manche {
    private Deck deck;
    private ArrayList<Joueur> players;
    private boolean isTamalouAnnounced;
    private Joueur turnPlayer;
    private Variante variante;
    private static int nb_manches = 0;
    private int id;

    public Manche(ArrayList<Joueur> players, Variante variante, Deck deck) {
        nb_manches++;
        System.out.println("On demarre une nouvelle manche!");
        System.out.println("Manche numéro "+nb_manches);
        this.id = nb_manches;
        this.deck = deck;
        this.players = players;
        this.isTamalouAnnounced = false;
        this.turnPlayer = players.get(0);
        this.variante = variante;
        for (Joueur joueur : players) {
            joueur.getMain().clear(); // Réinitialiser les mains des joueurs
        }

        initJeuPlayer();
    }

    // Distribuer les cartes aux joueurs au début de la manche
    void initJeuPlayer() {
        for (int i = 0; i < 4; i++) {
            for (Joueur j : players) {
                Carte c = this.deck.piocher();
                if(c.isVisible()){
                c.retourner();
                }
                if (c != null) {
                    j.ajouterCarte(c);
                }
            }
        }
    }

//    public static FormeMain determinerFormeMain(ArrayList<Carte> main) {
//        if (main == null || main.isEmpty()) {
//            return FormeMain.AUCUNE;
//        }
//
//        //tri de la main
//        main.sort(Comparator.comparingInt(c -> c.getType().getOrdre()));
//
//        boolean estSuite = true;
//        boolean estCouleur = true;
//        Map<Integer, Integer> occurrences = new HashMap<>();
//
//        for (int i = 0; i < main.size(); i++) {
//            Carte carte = main.get(i);
//            occurrences.put(carte.getType().getOrdre(), occurrences.getOrDefault(carte.getType().getOrdre(), 0) + 1);
//
//            if (i > 0 && main.get(i).getType().getOrdre() != main.get(i - 1).getType().getOrdre() + 1) {
//                estSuite = false;
//            }
//
//            if (i > 0 && main.get(i).getCouleur() != main.get(i - 1).getCouleur()) {
//                estCouleur = false;
//            }
//        }
//
//        int nombrePaires = 0;
//        boolean brelan = false;
//        boolean carre = false;
//
//        for (int count : occurrences.values()) {
//            if (count == 2) {
//                nombrePaires++;
//            } else if (count == 3) {
//                brelan = true;
//            } else if (count == 4) {
//                carre = true;
//            }
//        }
//
//        if (carre) {
//            return FormeMain.CARRE;
//        }
//        if (estSuite && estCouleur && main.get(0).getType().getOrdre() == Type.DIX.ordinal()) {
//            return FormeMain.SUITE_ROYALE;
//        }
//        if (estSuite && estCouleur) {
//            return FormeMain.QUINTE_FLUSH;
//        }
//        if (brelan) {
//            return FormeMain.BRELAN;
//        }
//        if (estSuite) {
//            return FormeMain.SUITE;
//        }
//        if (nombrePaires == 2 && estCouleur) {
//            return FormeMain.DOUBLE_PAIRE_COULEUR;
//        }
//        if (nombrePaires == 1) {
//            return FormeMain.PAIRE;
//        }
//
//        return FormeMain.AUCUNE;
//    }

    public static FormeMain determinerFormeMain(ArrayList<Carte> main) {
        if (main == null || main.isEmpty()) {
            return FormeMain.AUCUNE;
        }

        Map<Integer, Integer> occurrences = new HashMap<>(); //compter combien de fois apparait chaque ordre de carte
        boolean memeCouleur = true; //pour verifier si toutes les cartes sont de la meme couleur
        Couleur premiereCouleur = main.get(0).getCouleur(); //la couleur de la premiere carte pour comparer les autres a celle-la
        List<Integer> ordres = new ArrayList<>(); //on stocke tous les ordres des cartes pour detecter une suite

        //remplissage
        for (Carte carte : main) {
            int ordre = carte.getType().getOrdre();
            ordres.add(ordre); //ajouter l'ordre de la carte a la liste
            occurrences.put(ordre, occurrences.getOrDefault(ordre, 0) + 1); //incrementer le compteur d'occurence
            if (carte.getCouleur() != premiereCouleur) { //si la carte n'a pas la meme couleur que la premiere
                memeCouleur = false;                    //alors toutes les cartes ne sont pas de la meme couleur
            }
        }

        Collections.sort(ordres); //on trie les ordres pour detecter facilement une suite
        boolean estSuite = true;
        //verifier la suite: regarder pour chaque carte si son ordre est exactement +1 par rapport a la precedente
        for (int i = 1; i < ordres.size(); i++) {
            if (ordres.get(i) != ordres.get(i-1)+1) {
                estSuite = false;
                break;
            }
        }

        //comme on a 4 cartes par main dans cette variante de Tamalou on considere qu'une SuiteRoyale est 10-J-Q-K ou J-Q-K-A
        boolean estSuiteRoyale = (ordres.equals(Arrays.asList(10, 11, 12, 13)) ||
                ordres.equals(Arrays.asList(1, 11, 12, 13)));

        //analyse des occurrences pour trouver Paire, Double Paire, Brelan, Carré
        int nbPaires = 0;
        boolean aBrelan = false;
        boolean aCarre = false;

        for (int count : occurrences.values()) {
            if (count == 2) nbPaires++;  //l'ordre d'une carte apparait exactement 2 fois
            if (count == 3) aBrelan = true; //l'ordre d'une carte apparait exactement 3 fois
            if (count == 4) aCarre = true; //l'ordre d'une carte apparait exactement 4 fois
        }

        if (aCarre) return FormeMain.CARRE;
        if (estSuiteRoyale && memeCouleur) return FormeMain.SUITE_ROYALE;
        if (estSuite && memeCouleur) return FormeMain.QUINTE_FLUSH;
        if (aBrelan) return FormeMain.BRELAN;
        if (estSuite) return FormeMain.SUITE;
        if (memeCouleur) return FormeMain.COULEUR;
        if (nbPaires >= 2) return FormeMain.DOUBLE_PAIRE;
        if (nbPaires == 1) return FormeMain.PAIRE;

        return FormeMain.AUCUNE; //aucune forme speciale
    }

    public void afficherFormeMain(ArrayList<Carte> main) {
        FormeMain forme = determinerFormeMain(main);
        System.out.println("Forme de la main détectée : " + forme);
    }

    public static int calcul_score(ArrayList<Carte> main, Variante variante){
        if (main.isEmpty()) return 0;

        int scoreManche = 0;

        for (Carte carte : main) {
            scoreManche += carte.getValeur();
        }

        if(variante == Variante.V_POKER) {
            FormeMain forme = determinerFormeMain(main);
            switch (forme) {
                case SUITE_ROYALE:
                case QUINTE_FLUSH:
                case CARRE:
                    scoreManche = 0;
                    System.out.println("Forme: " + forme + " → Score = 0");
                    break;

                case BRELAN:
                    scoreManche = trouverValeurHorsBrelan(main);
                    System.out.println("Forme: Brelan → Score = "+scoreManche);
                    System.out.println("/votre score est la valeur de la carte hors Brelan/");
                    break;

                case SUITE:
                    int plusPetiteValeur = Integer.MAX_VALUE;
                    for (Carte carte : main) {
                        if (carte.getType().getOrdre() < plusPetiteValeur) {
                            plusPetiteValeur = carte.getType().getOrdre();
                        }
                    }
                    scoreManche = plusPetiteValeur;
                    System.out.println("Forme: SUITE →  Score = " + scoreManche );
                    System.out.println("/votre score est la valeur de la carte la plus petite de la suite/");
                    break;

                case DOUBLE_PAIRE:
                case COULEUR:
                    scoreManche /= 2;
                    System.out.println("Forme: " + forme+ " → Score = "+ scoreManche);
                    System.out.println("/votre score a été divisé par 2/");
                    break;

                case PAIRE:
                    scoreManche-=3;
                    System.out.println("Forme: Paire  → Score =" + scoreManche );
                    System.out.println("/votre score a été réduit de 3 points/");
                    break;

                default:
                    System.out.println("Aucune forme → Score =" + scoreManche);
            }
        }

        return scoreManche;
    }


    private static int trouverValeurHorsBrelan(ArrayList<Carte> main) {
        Map<Integer, Integer> countMap = new HashMap<>();
        //compter le nombre d'occurence de chaque carte
        for (Carte c : main) {
            int val = c.getValeur();
            if (countMap.containsKey(val)) {
                countMap.put(val, countMap.get(val) + 1);
            } else {
                countMap.put(val, 1);
            }
        }

        //retourner la valeur de la carte qui n'apparaît qu'une seule fois
        for (Carte c : main) {
            if (countMap.get(c.getValeur()) == 1) {
                return c.getValeur();
            }
        }

        return 0;
    }


//    public void annoncerTamalou(Joueur joueur) {
//        if (!isTamalouAnnounced) {
//            isTamalouAnnounced = true;
//            joueur.annoncerTamalou();
//
//            //pour l'affichage des scores dans la popup
//            StringBuilder message = new StringBuilder();
//            message.append("Résultats de la Manche ").append(this.id).append("\n");
//            message.append("Variante : ").append(this.variante).append("\n\n");
//
//            // Calculer les scores sans les réinitialiser
//            for (Joueur j : players) {
//                int scoreManche = calcul_score(j.getMain(), this.variante); // utiliser le score retourné
//                j.setScore(j.getScore() + scoreManche); // l’ajouter au total
//
//                message.append("Joueur ").append(j.getJoueurID()).append(" : ");
//
//                if (this.variante == Variante.V_POKER) { //afficher la forme de la main pour la variante POKER
//                    FormeMain formeMain = determinerFormeMain(j.getMain());
//                    if (formeMain != FormeMain.AUCUNE) { //si la main ne correspond a aucune forme
//                        message.append("(").append(formeMain).append(") ");
//                    }
//                }
//
//                message.append((scoreManche >= 0 ? "+" : "")).append(scoreManche)
//                        .append(" points cette manche, ")
//                        .append("Score total : ").append(j.getScore()).append("\n");
//            }
//            JOptionPane.showMessageDialog(null, message.toString(), "Fin de la Manche " + this.id, JOptionPane.INFORMATION_MESSAGE);
//        }
//    }

    public void annoncerTamalou(Joueur joueur) {
        if (!isTamalouAnnounced) {
            isTamalouAnnounced = true;
            joueur.annoncerTamalou();

            Map<Joueur, Integer> scores = new HashMap<>();
            Map<Joueur, List<Carte>> mains = new HashMap<>();
            Map<Joueur, FormeMain> formes = new HashMap<>();

            for (Joueur j : players) {
                int scoreManche = calcul_score(j.getMain(), this.variante);
                j.setScore(j.getScore() + scoreManche);
                scores.put(j, scoreManche);
                mains.put(j, new ArrayList<>(j.getMain()));
                formes.put(j, determinerFormeMain(j.getMain()));
            }


            SwingUtilities.invokeLater(() -> new ResultatManchePopup(this.id, this.variante, scores, mains, formes));
        }
    }
    public boolean isTamalouAnnounced() {
        return isTamalouAnnounced;
    }

    public void passerTourSuivant() {
        int currentIndex = players.indexOf(turnPlayer);
        currentIndex = (currentIndex + 1) % players.size();
        turnPlayer = players.get(currentIndex);
    }

    public Joueur getTurnPlayer() {
        return turnPlayer;
    }

}
