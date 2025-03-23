package game.menu;

import java.io.*;
import java.net.*;
import java.util.*;

public class GameServer {
    private static final int PORT = 12345;
    private ServerSocket serverSocket;
    private List<PrintWriter> clientWriters = new ArrayList<>();
    private List<String> playerNames = new ArrayList<>();

    public void startServer() {
        try {
            serverSocket = new ServerSocket(PORT);
            System.out.println("Serveur démarré sur le port " + PORT);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Un client est connecté.");
                PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

                clientWriters.add(out);

                // Recevoir le nom du joueur
                String playerName = in.readLine().split(":")[1].trim(); // Extraire le nom
                playerNames.add(playerName);

                // Informer tous les clients que le joueur a rejoint
                for (PrintWriter writer : clientWriters) {
                    writer.println(playerName + " a rejoint le serveur !");
                }

                // Créer un thread pour gérer la communication avec ce client
                new Thread(new ClientHandler(clientSocket, out, playerName)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private class ClientHandler implements Runnable {
        private Socket socket;
        private PrintWriter out;
        private String playerName;

        public ClientHandler(Socket socket, PrintWriter out, String playerName) {
            this.socket = socket;
            this.out = out;
            this.playerName = playerName;
        }

        @Override
        public void run() {
            try {
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                String message;
                while ((message = in.readLine()) != null) {
                    // Envoyer le message à tous les clients, y compris celui qui l'a envoyé
                    for (PrintWriter writer : clientWriters) {
                        writer.println(playerName + ": " + message); // Inclure le nom du joueur
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                // Enlever le client de la liste à la déconnexion
                clientWriters.remove(out);
            }
        }
    }

    // Nouvelle méthode pour obtenir la liste des noms des joueurs
    public List<String> getPlayerNames() {
        return playerNames;
    }
}
