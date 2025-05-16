# 2024-LG1-C-Les Croupiers



## Description
Ce projet est une simulation d'un jeu de carte appelé "Tamalou", dont le but est d'avoir le moins de points possible lorsqu' un des joueurs dépasse la limite de score.
Les règles détaillées se trouvent dans le fichier "règle".

## Authors 
Hiba Maziad
Mathis Moutayet
Rayan Nedder
Jacques Ung
Lucas Poitevin

## Installation
Utilisez VScode ou un autre IDE, car la classe Musique ne compile pas avec la commande javac. 
Télécharger les fichiers et extrairez-les.
Ouvrez le dossier extrait dans votre IDE et exécuter le fichier src\game\menu\Menu.java (C'est là que ce trouve le main).

Pour lancer une partie, cliquez sur le bouton jouer.
Choisissez si vous voulez jouer en solo contre des IA, en multijoueur local ou suivre le tutoriel.
Choisissez le mode de jeu. (plus de détail dans les règles)
Si vous avez choisi le mode solo, choisissez la difficulté des IA.

Dans les options vous pouvez: 
Modifier le volume 
changer le thème des cartes 
Activer des pouvoirs bonus 

## Indication
Une fois en jeu, appuyer sur "ECHAP" pour ouvrir une fenêtre qui permait de fermer le jeu.Sinon appuyez sur Alt+F4 ou cliquez sur le bouton "quitter" à la fin de la partie.
Les cartes en main sont agencées comme dans l'image si dessous
![1 2 \n 3 4](image.png)

    carte 1  carte 2

    carte 3  carte 4

Les joueurs sont agancés comme dans l'image si dessous
![S=J1,W=J2,N=J4,E=J3](image-1.png)

        J4
    J2      J3
        J1

## Problèmes connus :
Sous linux, la carte joker ne s'affiche pas correctement.
La position de la boîte de dialogue en jeu dépend de la résolution utilisée; elle peut donc se retrouver superposée à la main du joueur de gauche selon la résolution.
