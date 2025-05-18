package game.menu;

import game.*;
import game.joueur.Joueur;
import game.music_de_fond.Musique;
import game.plateau.Plateau;
import game.plateau.PlateauGraphiqueMulti;

import java.awt.*;
import java.io.*;
import java.net.*;
import java.util.*;
import javax.swing.*;

public class WaitMenu extends JPanel {
    private JFrame frame;
    private JTextArea chatArea;
    private JTextField messageField;
    private JList<String> playerList;
    private DefaultListModel<String> playerListModel;
    private JButton startButton;
    private int playerCount = 0;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private boolean isHost;

    public WaitMenu(JFrame frame, GameServer server) {
        this.frame = frame;
        this.isHost = (server != null);
        setLayout(new BorderLayout());

        // Panel gauche (joueurs)
        JPanel leftPanel = new JPanel(new BorderLayout());
        playerListModel = new DefaultListModel<>();
        playerList = new JList<>(playerListModel);
        leftPanel.add(new JScrollPane(playerList), BorderLayout.CENTER);

        startButton = new JButton("Démarrer le jeu");
        startButton.setEnabled(isHost);
        startButton.addActionListener(e -> startGame());
        leftPanel.add(startButton, BorderLayout.SOUTH);

        // Panel central (chat)
        JPanel centerPanel = new JPanel(new BorderLayout());
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        centerPanel.add(new JScrollPane(chatArea), BorderLayout.CENTER);

        messageField = new JTextField();
        messageField.addActionListener(e -> sendMessage());
        JButton sendButton = new JButton("Envoyer");
        sendButton.addActionListener(e -> sendMessage());

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(messageField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);
        centerPanel.add(bottomPanel, BorderLayout.SOUTH);

        // Organisation des panels
        add(leftPanel, BorderLayout.WEST);
        add(centerPanel, BorderLayout.CENTER);

        connectToServer();
    }

    private void connectToServer() {
        try {
            socket = new Socket("localhost", 12345);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            new Thread(this::listenForMessages).start();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Erreur de connexion au serveur");
            e.printStackTrace();
        }
    }

    private void listenForMessages() {
        try {
            String message;
            while ((message = in.readLine()) != null) {
                final String msg = message;
                SwingUtilities.invokeLater(() -> processMessage(msg));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void processMessage(String message) {
        if (message.startsWith("PLAYER_COUNT:")) {
            playerCount = Integer.parseInt(message.substring(13));
            updatePlayerList();
        } else if (message.equals("START_GAME")) {
            launchGame();
        } else {
            chatArea.append(message + "\n");
        }
    }

    private void updatePlayerList() {
        playerListModel.clear();
        for (int i = 0; i < playerCount; i++) {
            playerListModel.addElement("Joueur " + (i + 1));
        }
    }

    private void sendMessage() {
        String message = messageField.getText().trim();
        if (!message.isEmpty()) {
            out.println(message);
            messageField.setText("");
        }
    }

    private void startGame() {
        if (playerCount >= 2) {
            out.println("START_GAME_REQUEST");
        } else {
            chatArea.append("Minimum 2 joueurs requis\n");
        }
    }

    private void launchGame() {
        ArrayList<Joueur> joueurs = new ArrayList<>();
        for (int i = 0; i < playerCount; i++) {
            joueurs.add(new Joueur());
        }

        Deck deck = new Deck(52);
        Game game = new Game(joueurs, deck, Variante.ORIGINALE);

        SwingUtilities.invokeLater(() -> {
            JFrame gameFrame = new JFrame("Jeu de Cartes");
            Plateau plateau = new Plateau(800, 600);
            Musique musicPlayer = Musique.getInstance();

            PlateauGraphiqueMulti plateauGraphique = new PlateauGraphiqueMulti(
                    plateau,
                    joueurs.get(0), joueurs.get(1),
                    joueurs.size() > 2 ? joueurs.get(2) : new Joueur(),
                    joueurs.size() > 3 ? joueurs.get(3) : new Joueur(),
                    deck, musicPlayer, joueurs, game);

            gameFrame.add(plateauGraphique);
            gameFrame.pack();
            gameFrame.setLocationRelativeTo(null);
            gameFrame.setVisible(true);

            frame.dispose();
        });
    }
}