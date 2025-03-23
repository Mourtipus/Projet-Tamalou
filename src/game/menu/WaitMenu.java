package game.menu;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.List;
import java.util.ArrayList; // Pour utiliser ArrayList qui implémente List


public class WaitMenu extends JPanel {
    private JFrame frame;
    private JTextArea chatArea;
    private JTextField messageField;
    private JButton sendButton;
    private JList<String> playerList;
    private DefaultListModel<String> playerListModel;
    private JButton startButton;
    private List<String> players;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    public WaitMenu(JFrame frame, GameServer server) {
        this.frame = frame;
        this.players = new ArrayList<>();
        setLayout(null);

        // Zone de chat à droite
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        JScrollPane chatScrollPane = new JScrollPane(chatArea);
        chatScrollPane.setBounds(400, 50, 350, 400);
        add(chatScrollPane);

        // Champ de saisie de message et bouton d'envoi
        messageField = new JTextField();
        messageField.setBounds(400, 460, 250, 30);
        add(messageField);

        sendButton = new JButton("Envoyer");
        sendButton.setBounds(660, 460, 100, 30);
        sendButton.addActionListener(e -> sendMessage());
        add(sendButton);

        // Liste des joueurs à gauche
        playerListModel = new DefaultListModel<>();
        playerList = new JList<>(playerListModel);
        JScrollPane playerListScrollPane = new JScrollPane(playerList);
        playerListScrollPane.setBounds(50, 50, 300, 400);
        add(playerListScrollPane);

        // Bouton "Démarrer" qui est désactivé au début
        startButton = new JButton("Démarrer");
        startButton.setBounds(50, 460, 100, 30);
        startButton.setEnabled(false);
        startButton.addActionListener(e -> startGame());
        add(startButton);

        // Connexion au serveur
        try {
            socket = new Socket("localhost", 12345); // Connexion au serveur
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // Démarrer un thread pour écouter les messages entrants
            new Thread(this::listenForMessages).start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void listenForMessages() {
        try {
            String message;
            while ((message = in.readLine()) != null) {
                final String finalMessage = message;  // Crée une version finale de la variable
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        // Mettre à jour l'interface graphique en utilisant finalMessage
                        chatArea.append(finalMessage + "\n");
                    }
                });
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    

    private void sendMessage() {
        String message = messageField.getText();
        if (!message.isEmpty()) {
            out.println("Message: " + message);
            chatArea.append("Vous: " + message + "\n");
            messageField.setText("");
        }
    }

    private void checkStartButtonState() {
        // Activer le bouton "Démarrer" si au moins 2 joueurs sont connectés
        if (players.size() >= 2) {
            startButton.setEnabled(true);
        } else {
            startButton.setEnabled(false);
        }
    }

    private void startGame() {
        if (players.size() >= 2) {
            // Logique pour démarrer le jeu
            chatArea.append("Le jeu commence maintenant !\n");
        }
    }
}
