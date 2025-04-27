package game.menu;

import java.io.*;
import java.net.*;
import java.util.*;

public class GameServer {
    private static final int PORT = 12345;
    private ServerSocket serverSocket;
    private GameSession session = new GameSession();
    private List<PrintWriter> clientWriters = new ArrayList<>();
    private List<Integer> clientIndexes = new ArrayList<>();
    private int playerCount = 0;

    public void startServer() {
        try {
            serverSocket = new ServerSocket(PORT);
            System.out.println("Serveur démarré sur le port " + PORT);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Nouvelle connexion client");
                PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                int playerIndex = playerCount++;
                session.addPlayer("Joueur " + (playerIndex + 1));
                clientWriters.add(out);
                clientIndexes.add(playerIndex);
                out.println("YOUR_INDEX:" + playerIndex);
                broadcastPlayerCount();
                new Thread(new ClientHandler(clientSocket, out, in, playerIndex)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private class ClientHandler implements Runnable {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private int playerIndex;

        public ClientHandler(Socket socket, PrintWriter out, BufferedReader in, int playerIndex) {
            this.socket = socket;
            this.out = out;
            this.in = in;
            this.playerIndex = playerIndex;
        }

        @Override
        public void run() {
            try {
                String message;
                while ((message = in.readLine()) != null) {
                    if (message.equals("START_GAME_REQUEST")) {
                        session.startGame();
                        broadcastGameState();
                    } else if (message.startsWith("ACTION:")) {
                        String[] parts = message.split(":");
                        String action = parts[1];
                        int playerIndex = Integer.parseInt(parts[2]);
                        session.handleAction(action, playerIndex);
                        broadcastGameState();
                    } else if (message.equals("GET_GAME_STATE")) {
                        out.println("GAME_STATE:" + session.getGameState());
                    } else {
                        broadcastMessage(message);
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                clientWriters.remove(out);
                clientIndexes.remove((Integer)playerIndex);
                playerCount--;
                broadcastPlayerCount();
            }
        }
    }

    private void broadcastMessage(String message) {
        for (PrintWriter writer : clientWriters) {
            writer.println(message);
        }
    }

    private void broadcastPlayerCount() {
        broadcastMessage("PLAYER_COUNT:" + playerCount);
    }

    private void broadcastGameState() {
        String state = session.getGameState();
        broadcastMessage("GAME_STATE:" + state);
    }
}