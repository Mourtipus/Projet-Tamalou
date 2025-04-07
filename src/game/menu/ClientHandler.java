package game.menu;

import java.io.*;
import java.net.*;
import game.*;

public class ClientHandler implements Runnable {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private GameServer server;
    private Game game;

    public ClientHandler(Socket socket, GameServer server, Game game) {
        this.socket = socket;
        this.server = server;
        this.game = game;
        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());
            server.registerClient(out); // 🔥 Important !
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendGameState(GameState state) {
        try {
            out.writeObject(state);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void run() {
        try {
            sendGameState(new GameState(game)); // Envoie l'état initial

            while (true) {
                Object obj = in.readObject();
                if (obj instanceof String msg) {
                    System.out.println("Reçu du client : " + msg);

                    // Action de jeu ici si besoin

                    server.broadcastGameState(); // Synchroniser tous les clients
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
}

