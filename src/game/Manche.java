package game;

import game.carte.Carte;
import game.carte.Couleur;
import game.carte.Type;

import javax.swing.*;
import java.util.ArrayList;

public class Manche {
 private Deck deck;
 private ArrayList<Joueur> players;
 private boolean isTamalouAnnouced = false;
 private int turnPlayer; //indice du joueur dont le tour est en cours
 private boolean playerTurnOver = false; //pour suivre si le tour du joueur courant est terminé
 private int annoncantDuTamalou = -1; //indice du joueur ayant annoncé Tamalou (au début de la manche personne n'a annoncé tamalou: initialisé à -1)
 private boolean estTerminee = false; //indique si la manche est terminee ou est en cours

 public Manche(ArrayList<Joueur> players) {
  this.deck = new Deck(52);
  this.players = players;
  this.turnPlayer = 0;
  initJeuPlayer();
 }

 /*
    public Manche(ArrayList<Joueur> players) {
        // this.deck = new Deck(52);
        this.players = players;
        this.isTamalouAnnouced = false;
        this.turnPlayer = players.get(0);
        for (Joueur joueur : players) {
            joueur.setJoueursPartie(players);
        }

        initJeuPlayer();
    }*/


 //fonction qui distribue a chaque joueur ses 4 cartes au debut du jeu
 void initJeuPlayer(){
  for (int i=0; i<4 ; i++){ //chaque joueur recevra 4 cartes
   for (Joueur j : players){
    Carte c = this.deck.piocher();
    if (c != null){
     j.ajouterCarte(c); //donne au joueur la carte au dessu de la pioche
    }             //comme une vrai distribution de cartes en rond
   }
  }
 }


 //fonction qui retourne l'indice du joueur dont le tour sera le suivant
 int quiEstLeSuivant(){
  return (turnPlayer+1) % players.size(); //addition modulaire
 }

 //fonction qui fait avancer le tour au joueur suivant
 void tourDuSuivant(){
  this.turnPlayer = quiEstLeSuivant();
 }

 //fonction qui propose toutes les actions qui sont possibles au joueur
 void letJoueurPlay(){ //permet specifiquement au joueur dont l'indice correspond a turnPlayer
  playerTurnOver = false;

  //activation des boutons actions du joueur courant
  enablePlayerActions();

  JButton endTurnButton = new JButton("Fin du tour"); //bouton permettant au joueur d'arreter son tour
  endTurnButton.addActionListener(e -> playerTurnOver = true);

  //boucle d'attente du tour
  new Thread(() -> {
   while (!playerTurnOver) {
    try {
     Thread.sleep(100); //attendre pour eviter une boucle trop rapide
    } catch (InterruptedException ex) {
     ex.printStackTrace();
    }
   }

   //fin du tour, desactivation des actions et passage au joueur suivant
   SwingUtilities.invokeLater(() -> endPlayerTurn());
  }).start();
 }


 //fonction qui gere l'annonce du Tamalou et declanche les actions qui en resultent
 void annoncerTamalou(int indiceJoueur){
  this.players.get(indiceJoueur).annoncerTamalou();
  annoncantDuTamalou = indiceJoueur;
  this.isTamalouAnnouced = true;
  finManche();
 }

 //active les actions effectuables par le joueur courant (turnplayer)
 private void enablePlayerActions() {
//  boutonPiocher.setEnabled(true);
//  boutonDefausser.setEnabled(true);
//  boutonJouerEffetCarte.setEnabled(true);
//  boutonBrulerCarte.setEnabled(true);
//  boutonAnnoncerTamalou.setEnabled(true);
 }

 //desactive les actions effectuables par le joueur courant (turnplayer)
 private void disablePlayerActions() {
//  boutonPiocher.setEnabled(false);
//  boutonDefausser.setEnabled(false);
//  boutonJouerEffetCarte.setEnabled(false);
//  boutonBrulerCarte.setEnabled(false);
//  boutonAnnoncerTamalou.setEnabled(false);
 }

 //termine le
 private void endPlayerTurn() {
  disablePlayerActions();
  System.out.println("Tour terminé pour : " + players.get(turnPlayer).getJoueurID());
  tourDuSuivant(); //passe au joueur suivant
 }

 //fontion qui verifie que tout les joueur ont le meme nombre de cartes
 boolean memeNbCartes() {
  int s = players.get(0).getMain().size();
  for (Joueur j : players) {
   if (j.getMain().size() != s) {
    return false;
   }
  }
  return true;
 }

 //fonction qui gere la fin d'une manche, son fonctionnement depend du nombre de cartes dans la main de chaque joueur
 void finManche() {
   if (!isTamalouAnnouced) return;
   if(!memeNbCartes()){ //au cas ou les joueurs n'ont pas tous le meme nombre de cartes, on leur permet de jouer une derniere fois
    while(quiEstLeSuivant() != annoncantDuTamalou){
     tourDuSuivant();
     letJoueurPlay();
    }
   }
   this.estTerminee = true; //on termine la manche pour de bon
 }

 //fonction principale de Manche
 public void jouerManche(){
  while (!isTamalouAnnouced){
   this.letJoueurPlay();
  }
  finManche();
 }
}