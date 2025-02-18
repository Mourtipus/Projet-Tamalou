package game;

import game.carte.Carte;
import game.carte.Couleur;
import game.carte.Type;

import java.util.ArrayList;

public class Manche {
    private Deck deck;
    private ArrayList<Joueur> players;
    private boolean isTamalouAnnouced = false;
    private int turnPlayer; // indice du joueur dont le tour est en cours
    private int annoncantDuTamalou = -1; // indice du joueur ayant annoncé Tamalou (au début de la mache personne n'as
                                         // annoncé tamalou: initialisé à -1)
    private boolean estTerminee = false; // indique si la manche est terminee ou est en cours

    public Manche(ArrayList<Joueur> players) {
        this.deck = new Deck(52);
        this.players = players;
        this.turnPlayer = 0;
        initJeuPlayer();
        for (Joueur j : players) {
            j.setJoueursPartie(players); // Met à jour la liste des joueurs pour chacun d'eux
        }

    }

    // fonction qui distribue a chaque joueur ses 4 cartes au debut du jeu
    void initJeuPlayer() {
        for (int i = 0; i < 4; i++) { // chaque joueur recevra 4 cartes
            for (Joueur j : players) {
                Carte c = this.deck.piocher();
                if (c != null) {
                    j.ajouterCarte(c); // donne au joueur la carte au dessu de la pioche
                } // comme une vrai distribution de cartes en rond
            }
        }
    }

    // fonction qui retourne l'indice du joueur dont le tour sera le suivant
    int quiEstLeSuivant() {
        return (turnPlayer + 1) % players.size(); // addition modulaire
    }

    // fonction qui fait avancer le tour au joueur suivant
    void tourDuSuivant() {
        this.turnPlayer = quiEstLeSuivant();
    }

    // fonction qui declenche le tour d'un joueur et lui propose toutes les actions
    // qui lui sont possibles
    void letJoueurPlay() { // permet specifiquement au joueur dont l'indice correspond a turnPlayer

    }

    // fonction qui gere l'annonce du Tamalou et declanche les actions qui en
    // resultent
    void announceTamalou(int indiceJoueur) {
        this.players.get(indiceJoueur).annoncerTamalou();
        annoncantDuTamalou = indiceJoueur;
        this.isTamalouAnnouced = true;
        finManche();
    }

    // fontion qui verifie que tout les joueur ont le meme nombre de cartes
    boolean memeNbCartes() {
        int s = players.get(0).getMain().size();
        for (Joueur j : players) {
            if (j.getMain().size() != s) {
                return false;
            }
        }
        return true;
    }

    // fonction qui gere la fin d'une manche, son fonctionnement depend du nombre de
    // cartes dans la main de chaque joueur
    void finManche() {
        if (!isTamalouAnnouced)
            return;
        if (!memeNbCartes()) { // au cas ou les joueurs n'ont pas tous le meme nombre de cartes, on leur permet
                               // de jouer une derniere fois
            while (quiEstLeSuivant() != annoncantDuTamalou) {
                tourDuSuivant();
                letJoueurPlay();
            }
        }
        this.estTerminee = true; // on termine la manche pour de bon
    }

    public Deck getDeck() {
        return deck;
    }
}