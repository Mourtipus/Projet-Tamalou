package game;

import game.carte.Carte;
import game.carte.Couleur;
import game.carte.Type;

import java.util.ArrayList;

public class Manche {
 private Deck pioche;
 private Deck defausse;
 private ArrayList<Joueur> players;
 private boolean isTamalouAnnouced;
 private Joueur turnPlayer;

 public Manche(ArrayList<Joueur> players) {
  this.pioche = new Deck();
  this.defausse = new Deck();
  this.players = players;
  this.isTamalouAnnouced = false;
  this.turnPlayer = players.get(0);
  initPioche();
  initJeuPlayer();
 }

 //fonction qui initialise la pioche de 52 cartes
 void initPioche(){
  for (Couleur couleur : Couleur.values()){
   for (Type type : Type.values()){
    this.pioche.addCarte(new Carte(couleur,type));
   }
  }
 }

 //fonction qui distribue a chaque joueur ses 4 cartes au debut du jeu
 void initJeuPlayer(){
  for (int i=0; i<4 ; i++){ //chaque joueur recevra 4 cartes
   for (Joueur j : players){
    j.addCarte(this.pioche.piocheCarte()); //donne au joueur la carte au dessu de la pioche
                                           //comme une vrai distribution de cartes en rond
   }
  }
 }

}