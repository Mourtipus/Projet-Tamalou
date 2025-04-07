package game.menu;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

public class GameClient {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    public GameClient(String serverAddress, int port) {
        try {
            socket = new Socket(serverAddress, port);
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());
            new Thread(this::listenForMessages).start();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Erreur de connexion au serveur");
            e.printStackTrace();
        }
    }

    private void listenForMessages() {
        try {
            while (true) {
                Object obj = in.readObject();
                if (obj instanceof GameState gameState) {
                    System.out.println("État du jeu reçu !");
                    // Ici, tu peux mettre à jour l'interface graphique avec gameState
                } else if (obj instanceof String message) {
                    if (message.equals("START_GAME")) {
                        SwingUtilities.invokeLater(() -> {
                            Window[] windows = Window.getWindows();
                            for (Window window : windows) {
                                if (window instanceof JFrame) {
                                    window.dispose();
                                }
                            }
                        });
                    } else if (message.startsWith("PLAYER_ID:")) {
                        int playerId = Integer.parseInt(message.substring("PLAYER_ID:".length()));
                        System.out.println("Ton identifiant joueur est : " + playerId);
                    }
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    public void startClient() {
        JFrame waitFrame = new JFrame("En attente du serveur");
        waitFrame.setSize(300, 200);
        waitFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        waitFrame.add(new JLabel("Connecté au serveur", SwingConstants.CENTER));
        waitFrame.setVisible(true);
    }

    // Si tu veux envoyer des commandes au serveur
    public void sendMessage(String message) {
        try {
            out.writeObject(message);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
