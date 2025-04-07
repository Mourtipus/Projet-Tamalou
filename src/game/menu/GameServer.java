package game.menu;

import game.*;
import java.io.*;
import java.net.*;
import java.util.*;

public class GameServer {
    private static final int PORT = 12345;
    private final ArrayList<ObjectOutputStream> clientOutputs = new ArrayList<>();
    private Game sharedGame;

    public void startServer() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Serveur en attente de connexions sur le port " + PORT);

            // Initialisation de la partie
            ArrayList<Joueur> joueurs = new ArrayList<>();
Deck deck = new Deck(52);
int gamemode = 0;
sharedGame = new Game(joueurs, deck, gamemode);

while (true) {
    Socket clientSocket = serverSocket.accept();
    System.out.println("Client connecté : " + clientSocket.getInetAddress());

    Joueur joueur = new Joueur();
    joueurs.add(joueur);

    // Mets à jour la liste des joueurs dans chaque joueur
    for (Joueur j : joueurs) {
        j.setJoueursPartie(joueurs);
    }

    ClientHandler handler = new ClientHandler(clientSocket, this, sharedGame);
    new Thread(handler).start();
}


        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public synchronized void broadcastGameState() {
        GameState state = new GameState(sharedGame);
        for (ObjectOutputStream out : clientOutputs) {
            try {
                out.writeObject(state);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public synchronized void registerClient(ObjectOutputStream out) {
        clientOutputs.add(out);
    }
}
