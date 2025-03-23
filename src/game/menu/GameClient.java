package game.menu;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

public class GameClient {
    private Socket socket;
    private BufferedReader input;
    private PrintWriter output;
    private String serverAddress;
    private int serverPort;
    private String playerName;
    private JTextArea chatArea;
    private JTextField messageField;

    public GameClient(String serverAddress, int serverPort, String playerName) {
        this.serverAddress = serverAddress;
        this.serverPort = serverPort;
        this.playerName = playerName;
    }

    public void startClient() {
        try {
            socket = new Socket(serverAddress, serverPort);
            System.out.println("Connecté au serveur : " + serverAddress);

            input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            output = new PrintWriter(socket.getOutputStream(), true);

            // Envoyer le nom du joueur au serveur dès la connexion
            output.println("Nom du joueur: " + playerName);

            // Créer l'interface utilisateur pour le chat
            createChatInterface();

            // Lire les messages du serveur dans un thread séparé
            new Thread(new MessageListener()).start();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Classe pour écouter les messages du serveur
    class MessageListener implements Runnable {
        @Override
        public void run() {
            try {
                String message;
                while ((message = input.readLine()) != null) {
                    // Afficher le message reçu dans le chat
                    chatArea.append(message + "\n");
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // Créer l'interface graphique pour le chat
    private void createChatInterface() {
        JFrame frame = new JFrame("Chat Multijoueur");
        frame.setSize(600, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        // Zone de chat
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        JScrollPane chatScrollPane = new JScrollPane(chatArea);
        frame.add(chatScrollPane, BorderLayout.CENTER);

        // Champ pour entrer le message
        messageField = new JTextField();
        frame.add(messageField, BorderLayout.SOUTH);

        // Bouton d'envoi
        JButton sendButton = new JButton("Envoyer");
        frame.add(sendButton, BorderLayout.EAST);
        
        // Action pour envoyer le message
        sendButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sendMessage();
            }
        });

        // Envoi du message lorsque l'utilisateur appuie sur Entrée
        messageField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sendMessage();
            }
        });

        frame.setVisible(true);
    }

    // Méthode pour envoyer un message au serveur
    private void sendMessage() {
        String message = messageField.getText();
        if (!message.isEmpty()) {
            output.println(playerName + ": " + message); // Envoyer le message avec le nom du joueur
            chatArea.append("Vous: " + message + "\n");
            messageField.setText("");
        }
    }

    public static void main(String[] args) {
        // Demander le nom du joueur avant de démarrer
        String playerName = JOptionPane.showInputDialog("Entrez votre nom de joueur:");

        if (playerName != null && !playerName.isEmpty()) {
            GameClient client = new GameClient("localhost", 12345, playerName);
            client.startClient();
        } else {
            JOptionPane.showMessageDialog(null, "Nom de joueur requis !");
        }
    }
}
