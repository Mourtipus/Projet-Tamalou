package game;

import game.carte.Carte;
import game.carte.Couleur;
import game.carte.Type;

import static game.Game.gamemode;

import java.util.ArrayList;
import java.util.Random;

public class Manche {
    private Deck deck;
    private ArrayList<Joueur> players;
    private boolean isTamalouAnnounced;
    private Joueur turnPlayer;
    public static ArrayList<Carte> valorisé = new ArrayList<Carte>(5);// max 5 cartes valorisées;
    public static int nbrvalo = 0;

    public Manche(ArrayList<Joueur> players, Deck deck) {
        System.out.println("On demarre une nouvelle manche!");
        this.deck = deck;
        this.players = players;
        this.isTamalouAnnounced = false;
        this.turnPlayer = players.get(0);
        for (Joueur joueur : players) {
            joueur.getMain().clear(); // Réinitialiser les mains des joueurs
        }
        if (Game.gamemode == 1) {
            initvalorisé();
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

    public void annoncerTamalou(Joueur joueur) {
        if (!isTamalouAnnounced) {
            isTamalouAnnounced = true;
            joueur.annoncerTamalou();
            // Calculer les scores sans les réinitialiser
            calcscore(Game.gamemode);
        }
    }

    public void calcscore(int mode) {
        if (mode == 1) {
            for (Joueur j : players) {
                int scoreManche = 0;
                int max = 0;
                int joker = 0;
                for (Carte carte : j.getMain()) {
                    int value = 0;
                    for (Carte valo : valorisé) {
                        if (valo != null) {
                            if (carte.getType() == valo.getType()) {
                                value = carte.getValeur() - 2;
                            } else {
                                value = carte.getValeur();
                            }
                        }
                    }
                    if (max < value) { // joker vaut la valeur la plus haute de la main (affecter par la réduction de
                                       // valorisé)
                        max = value;
                    }
                    if (carte.getType() == Type.JOKER) {
                        joker++;
                    }
                    scoreManche += value;
                }
                if (scoreManche < 0) {
                    scoreManche = 0;
                }
                j.setScore(j.getScore() + scoreManche + (max * joker)); // Ajouter le score de la manche au score total
            }
        } else {
            for (Joueur j : players) {
                int scoreManche = 0;
                for (Carte carte : j.getMain()) {
                    scoreManche += carte.getValeur();
                }
                j.setScore(j.getScore() + scoreManche); // Ajouter le score de la manche au score total
            }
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

    public static void révélerValorisé() {
        Carte valo = new Carte(Couleur.values()[new Random().nextInt(Couleur.values().length)],
                Type.values()[new Random().nextInt(Type.values().length)]);
        if (nbrvalo < 5) {
             if (nbrvalo > 0) {
                Manche.valorisé.remove(nbrvalo);
             }
            Manche.valorisé.add(nbrvalo, valo);
            nbrvalo++;
        }
        
    }

    private void initvalorisé() {
        if (!valorisé.isEmpty()) {
            valorisé.clear();
        }
        if (nbrvalo > 0) {
            nbrvalo = 0;
        }
        révélerValorisé();
        for (int i = 0; i < 4; i++) {
            valorisé.add(null);
        }
    }

}
