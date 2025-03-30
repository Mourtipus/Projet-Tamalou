package game.menu;

import javax.swing.*;

import game.Deck;
import game.Game;
import game.Joueur;
import game.Plateau;
import game.PlateauGraphique;
import game.PlateauGraphiqueMulti;
import game.music_de_fond.Musique;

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
        startButton.setEnabled(true);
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
                final String finalMessage = message;
    
                SwingUtilities.invokeLater(() -> {
                    if (finalMessage.startsWith("Player: ")) {
                        // Ancienne gestion d'un seul joueur
                        String playerName = finalMessage.substring(8);
                        updatePlayerList(playerName);
                    } else if (finalMessage.startsWith("Players: ")) { 
                        // Nouvelle gestion pour la liste complète des joueurs
                        String[] playerNames = finalMessage.substring(9).split(",");
                        players.clear();
                        playerListModel.clear();
                        for (String name : playerNames) {
                            updatePlayerList(name);
                        }
                    } else {
                        // Message normal du chat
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

    private void updatePlayerList(String playerName) {
        if (!players.contains(playerName)) {
            players.add(playerName);
            playerListModel.addElement(playerName);
            System.out.println("Joueur ajouté : " + playerName);
            System.out.println("Nombre de joueurs actuellement : " + players.size()); // DEBUG
        }
    }
    
    

    

    private void startGame() {
        System.out.println("startGame() appelé !");
    System.out.println("Nombre de joueurs dans startGame : " + players.size()); // DEBUG
    if (players.size() >= 1) {
        chatArea.append("Le jeu commence maintenant !\n");

        // Initialisation des joueurs
        ArrayList<Joueur> joueurs = new ArrayList<>();
        for (String playerName : players) {
            joueurs.add(new Joueur()); // Crée un nouveau joueur avec le nom
        }

        // Création du deck
        Deck deck = new Deck(52);

        // Création de la partie
        Game game = new Game(joueurs, deck, 0);

        // Création de la fenêtre du jeu
        SwingUtilities.invokeLater(() -> {
            JFrame fenetre = new JFrame("Jeu de Cartes");
            fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            fenetre.setLayout(new BorderLayout());

            Plateau plateau = new Plateau(800, 600);
            Musique musicPlayer = Musique.getInstance();

            // Création du plateau graphique avec uniquement des joueurs humains
            PlateauGraphiqueMulti plateauGraphique = new PlateauGraphiqueMulti(
                plateau, 
                joueurs.get(0), // joueur1
                joueurs.get(1), // joueur2
                joueurs.size() > 2 ? joueurs.get(2) : new Joueur(), // joueur3
                joueurs.size() > 3 ? joueurs.get(3) : new Joueur(), // joueur4
                deck, 
                musicPlayer, 
                joueurs, 
                game
            );
            
            // Ajout du plateau à la fenêtre
            fenetre.add(plateauGraphique, BorderLayout.CENTER);
            fenetre.setUndecorated(true);
            fenetre.pack();
            fenetre.setLocationRelativeTo(null);
            fenetre.setVisible(true);
        });

        // Fermer la fenêtre d'attente
        SwingUtilities.getWindowAncestor(this).dispose();
    } else {
        chatArea.append("Il faut au moins 2 joueurs pour commencer !\n");
    }
}

}
