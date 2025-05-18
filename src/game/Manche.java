package game;

import game.carte.Carte;
import game.carte.Couleur;
import game.carte.Type;
import game.joueur.Joueur;
import game.menu.ResultatManchePopup;

import java.util.*;
import javax.swing.*;

import java.util.ArrayList;
import java.util.Random;

public class Manche {
    private Deck deck;
    private ArrayList<Joueur> players;
    private boolean isTamalouAnnounced;
    private Joueur turnPlayer;
    private Variante variante;
    private static int nb_manches = 0;
    private int id;
    public static ArrayList<Carte> valorisee = new ArrayList<Carte>(5);// max 5 cartes valorisées;
    public static int nbrvalo = 0;

    public Manche(ArrayList<Joueur> players, Variante variante, Deck deck) {
        nb_manches++;
        System.out.println("On demarre une nouvelle manche!");
        System.out.println("Manche numéro " + nb_manches);
        this.id = nb_manches;
        this.deck = deck;
        this.players = players;
        this.isTamalouAnnounced = false;
        this.turnPlayer = players.get(0);
        this.variante = variante;
        for (Joueur joueur : players) {
            joueur.getMain().clear(); // Réinitialiser les mains des joueurs
        }
        if (Game.variante == Variante.V_ONE) {
            initvalorisee();
        }

        initJeuPlayer();
    }

    // Distribuer les cartes aux joueurs au début de la manche
    void initJeuPlayer() {
        for (int i = 0; i < 4; i++) {
            for (Joueur j : players) {
                Carte c = this.deck.piocher();
                if (c.isVisible()) {
                    c.retourner();
                }
                if (c != null) {
                    j.ajouterCarte(c);
                }
            }
        }
    }

    //fonction propre a la variante V_POKER permettant d'itentifier une forme de main definie dans l'enum FormeMain
    public static FormeMain determinerFormeMain(ArrayList<Carte> main) {
        if (main == null || main.isEmpty()) {
            return FormeMain.AUCUNE;
        }

        Map<Integer, Integer> occurrences = new HashMap<>(); // compter combien de fois apparait chaque ordre de carte
        boolean memeCouleur = true; // pour verifier si toutes les cartes sont de la meme couleur
        Couleur premiereCouleur = main.get(0).getCouleur(); // la couleur de la premiere carte pour comparer les autres
                                                            // a celle-la
        List<Integer> ordres = new ArrayList<>(); // on stocke tous les ordres des cartes pour detecter une suite

        // remplissage
        for (Carte carte : main) {
            int ordre = carte.getType().getOrdre();
            ordres.add(ordre); // ajouter l'ordre de la carte a la liste
            occurrences.put(ordre, occurrences.getOrDefault(ordre, 0) + 1); // incrementer le compteur d'occurence
            if (carte.getCouleur() != premiereCouleur) { // si la carte n'a pas la meme couleur que la premiere
                memeCouleur = false; // alors toutes les cartes ne sont pas de la meme couleur
            }
        }

        Collections.sort(ordres); // on trie les ordres pour detecter facilement une suite
        boolean estSuite = true;
        // verifier la suite: regarder pour chaque carte si son ordre est exactement +1
        // par rapport a la precedente
        for (int i = 1; i < ordres.size(); i++) {
            if (ordres.get(i) != ordres.get(i - 1) + 1) {
                estSuite = false;
                break;
            }
        }

        // comme on a 4 cartes par main dans cette variante de Tamalou on considere
        // qu'une SuiteRoyale est 10-J-Q-K ou J-Q-K-A
        boolean estSuiteRoyale = (ordres.equals(Arrays.asList(10, 11, 12, 13)) ||
                ordres.equals(Arrays.asList(1, 11, 12, 13)));

        // analyse des occurrences pour trouver Paire, Double Paire, Brelan, Carré
        int nbPaires = 0;
        boolean aBrelan = false;
        boolean aCarre = false;

        for (int count : occurrences.values()) {
            if (count == 2)
                nbPaires++; // l'ordre d'une carte apparait exactement 2 fois
            if (count == 3)
                aBrelan = true; // l'ordre d'une carte apparait exactement 3 fois
            if (count == 4)
                aCarre = true; // l'ordre d'une carte apparait exactement 4 fois
        }

        if (aCarre)
            return FormeMain.CARRE;
        if (estSuiteRoyale && memeCouleur)
            return FormeMain.SUITE_ROYALE;
        if (estSuite && memeCouleur)
            return FormeMain.QUINTE_FLUSH;
        if (aBrelan)
            return FormeMain.BRELAN;
        if (estSuite)
            return FormeMain.SUITE;
        if (memeCouleur)
            return FormeMain.COULEUR;
        if (nbPaires >= 2)
            return FormeMain.DOUBLE_PAIRE;
        if (nbPaires == 1)
            return FormeMain.PAIRE;

        return FormeMain.AUCUNE; // aucune forme speciale
    }

    //fontion servant a tester
    public void afficherFormeMain(ArrayList<Carte> main) {
        FormeMain forme = determinerFormeMain(main);
        System.out.println("Forme de la main détectée : " + forme);
    }

    //fonction permettant de determiner le score totale d'une main d'un joueur
    public static int score_main(ArrayList<Carte> main, Variante variante) {
        //aucune carte
        if (main.isEmpty())
            return 0;

        int scoreManche = 0;

        //on calcule le score de base en accumulant la valeur en points de chacune des cartes
        for (Carte carte : main) {
            scoreManche += carte.getValeur();
        }

        //Pour la variant V_POKER, il faut apporter des modifications au score de base en prenant en compte les formes de mains
        if (variante == Variante.V_POKER) {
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
                    System.out.println("Forme: Brelan → Score = " + scoreManche);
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
                    System.out.println("Forme: SUITE →  Score = " + scoreManche);
                    System.out.println("/votre score est la valeur de la carte la plus petite de la suite/");
                    break;

                case DOUBLE_PAIRE:
                case COULEUR:
                    scoreManche /= 2;
                    System.out.println("Forme: " + forme + " → Score = " + scoreManche);
                    System.out.println("/votre score a été divisé par 2/");
                    break;

                case PAIRE:
                    scoreManche -= 3;
                    System.out.println("Forme: Paire  → Score =" + scoreManche);
                    System.out.println("/votre score a été réduit de 3 points/");
                    break;

                default:
                    System.out.println("Aucune forme → Score =" + scoreManche);
            }
        }

        return scoreManche;
    }

    //fonction auxiliere permettant de calculer le score d'une main forme BRELAN
    private static int trouverValeurHorsBrelan(ArrayList<Carte> main) {
        Map<Integer, Integer> countMap = new HashMap<>();
        // compter le nombre d'occurence de chaque carte
        for (Carte c : main) {
            int val = c.getValeur();
            if (countMap.containsKey(val)) {
                countMap.put(val, countMap.get(val) + 1);
            } else {
                countMap.put(val, 1);
            }
        }

        // retourner la valeur de la carte qui n'apparaît qu'une seule fois
        for (Carte c : main) {
            if (countMap.get(c.getValeur()) == 1) {
                return c.getValeur();
            }
        }

        return 0;
    }

    //Fonction qui applique pour toutes les variantes des regles de calcul de scores par rapport a l'annonce de Tamalou
    private void appliquerReglesTamalou(Map<Joueur, Integer> scores, Map<Joueur, Integer> anciensScoresManche) {
        Joueur annonceur = null;

        for (Joueur j : players) {
            if (j.aAnnoncerTamalou()) {
                annonceur = j;
                break;
            }
        }

        if (annonceur == null) return; // aucun Tamalou annoncé

        int scoreAnnonceur = scores.getOrDefault(annonceur, 0);
        boolean tamalouReussi = scoreAnnonceur < 5; //l'annonceur du Tamalou doit avoir moins de 5 points pour que le Tamalou soit reussit
        boolean egalite = false;
        boolean battu = false;

        for (Joueur j : players) {
            if (j == annonceur) continue;

            int score = scores.getOrDefault(j, 0);

            if (score == scoreAnnonceur) {  //tester si un autre joueur égalise l'annonceur de Tamalou
                egalite = true;
            } else if (score < scoreAnnonceur) { //tester si un joueur a un meilleur score que l'annonceur de Tamalou (moins de points)
                battu = true;
            }
        }

        if (egalite) { //appliquer la reduction pour les gagnants
            scores.put(annonceur, 0);
            for (Joueur j : players) {
                if (j != annonceur && scores.get(j) == scoreAnnonceur) {
                    scores.put(j, 0);
                }
            }
        } else if (battu) { //appliquer la pénalité pour l'annonceur de Tamalou
            scores.put(annonceur, scoreAnnonceur + 5);
            for (Joueur j : players) {
                if (j != annonceur && scores.get(j) < scoreAnnonceur) {
                    scores.put(j, 0); //appliquer la reduction pour les gagnants
                }
            }
        } else {
            if (tamalouReussi) {
                scores.put(annonceur, 0); //appliquer la reduction pour le gagnant (l'annonceur de Tamalou)
            } else {
                scores.put(annonceur, scoreAnnonceur + 5); //appliquer la pénalité pour l'annonceur de Tamalou (car il a un total de 5 pts ou plus)
            }
        }

        // Mise à jour du score total du joueur (avec les réductions ou pénalités définies ci-dessus)
        for (Joueur joueur : players) {
            int ancienScore = joueur.getScore();
            int scoreAvantTamalou = anciensScoresManche.getOrDefault(joueur, 0);
            int scoreApresTamalou = scores.getOrDefault(joueur, 0);

            int nouveauTotal = ancienScore - scoreAvantTamalou + scoreApresTamalou;
            joueur.setScore(nouveauTotal);
        }

    }


    //fonction qui sert à calculer les scores en fin d'une manche
    public void calcscore(Variante variante) {
        Map<Joueur, Integer> anciensScoresManche = new HashMap<>();
        Map<Joueur, Integer> scores = new HashMap<>();
        Map<Joueur, List<Carte>> mains = new HashMap<>();
        Map<Joueur, FormeMain> formes = new HashMap<>();

        //calcul particulier pour la variante V_ONE carte valorisée
        if (variante == Variante.V_ONE) {
            for (Joueur j : players) {
                int scoreManche = 0;
                int max = 0;
                int joker = 0;
                for (Carte carte : j.getMain()) {
                    int bonus = 0;
                    int value;
                    for (Carte valo : valorisee) {
                        if (valo != null) {
                            if (carte.getType() == valo.getType()) {
                                bonus = bonus - 2; // on compte les bonus qui peuvent ce cumuler
                            }
                        }
                    }
                    value = carte.getValeur();
                    if (carte.getType() == Type.JOKER) { // pour ne pas fausser le calcul
                        value = 0;
                        joker++;
                    }
                    if (max < value)
                        max = value;
                    scoreManche += value + bonus;
                }
                if (scoreManche < 0)
                    scoreManche = 0;

                int total = scoreManche + (max * joker); // joker = la plus haute valeur dans la main
                j.setScore(j.getScore() + total);

                scores.put(j, total);
                anciensScoresManche.put(j, total);
                mains.put(j, new ArrayList<>(j.getMain()));
                formes.put(j, FormeMain.AUCUNE); // pas de forme en V_ONE
            }
        } else { //calcul pour les variantes ORIGINALE et V_POKER
            for (Joueur j : players) {
                int scoreManche = score_main(j.getMain(), this.variante);
                j.setScore(j.getScore() + scoreManche);
                scores.put(j, scoreManche);
                anciensScoresManche.put(j, scoreManche);
                mains.put(j, new ArrayList<>(j.getMain()));

                // on ajoute la forme de la main uniquement en variante POKER
                if (this.variante == Variante.V_POKER) {
                    formes.put(j, determinerFormeMain(j.getMain()));
                } else {
                    formes.put(j, FormeMain.AUCUNE);
                }
            }
        }
        appliquerReglesTamalou(scores, anciensScoresManche); // permet d'appliquer les dernieres modifications sur le score (reductions et penalites propre au Tamalou)

        //instanciation d'une popup qui marque la fin d'une manche de jeu
        SwingUtilities.invokeLater(() -> new ResultatManchePopup(this.id, this.variante, scores, mains, formes));
    }


    //fonction d'annonce de Tamalou marquant la fin de la manche
    public void annoncerTamalou(Joueur joueur) {
        if (!isTamalouAnnounced) {
            isTamalouAnnounced = true;
            joueur.annoncerTamalou(); //appel de la fonction qui m-a-j le statut du joueur par rapport a l'annonce de Tamalou

            calcscore(this.variante); //effectuer tout les calcul en fin de manche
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


    //fonction propre a la variante V_ONE carte valorisée
    public static void revelerValorisee() {
        Carte valo = new Carte(Couleur.values()[new Random().nextInt(Couleur.values().length)],
                Type.values()[new Random().nextInt(Type.values().length)]);
        if (nbrvalo < 5) {
            if (nbrvalo > 0) {
                Manche.valorisee.remove(nbrvalo);
            }
            Manche.valorisee.add(nbrvalo, valo);
            nbrvalo++;
        }

    }

    //fonction propre a la variante V_ONE carte valorisée
    private void initvalorisee() {
        if (!valorisee.isEmpty()) {
            valorisee.clear();
        }
        if (nbrvalo > 0) {
            nbrvalo = 0;
        }
        revelerValorisee();
        for (int i = 0; i < 4; i++) {
            valorisee.add(null);
        }
    }

}
