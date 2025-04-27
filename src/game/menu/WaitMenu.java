package game.menu;

import javax.swing.*;
import game.*;
import game.carte.Carte;
import game.music_de_fond.Musique;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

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
    private int myPlayerIndex = -1;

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
        } 
        else if (message.equals("START_GAME")) {
            out.println("GET_GAME_STATE");
        }
        else if (message.startsWith("GAME_STATE:")) {
            String gameState = message.substring("GAME_STATE:".length());
            afficherEtatJeu(gameState);
        }
        else if (message.startsWith("YOUR_INDEX:")) {
            myPlayerIndex = Integer.parseInt(message.substring("YOUR_INDEX:".length()));
        }
        else {
            chatArea.append(message + "\n");
        }
    }

    private void updatePlayerList() {
        playerListModel.clear();
        for (int i = 0; i < playerCount; i++) {
            playerListModel.addElement("Joueur " + (i+1));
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
        Game game = new Game(joueurs, deck, 0);

        SwingUtilities.invokeLater(() -> {
            JFrame gameFrame = new JFrame("Jeu de Cartes");
            Plateau plateau = new Plateau(800, 600);
            Musique musicPlayer = Musique.getInstance();
            
            PlateauGraphiqueMulti plateauGraphique = new PlateauGraphiqueMulti(
                plateau, 
                joueurs.get(0), joueurs.get(1), 
                joueurs.size() > 2 ? joueurs.get(2) : new Joueur(),
                joueurs.size() > 3 ? joueurs.get(3) : new Joueur(), 
                deck, musicPlayer, joueurs, game
            );

            gameFrame.add(plateauGraphique);
            gameFrame.pack();
            gameFrame.setLocationRelativeTo(null);
            gameFrame.setVisible(true);
            
            frame.dispose();
        });
    }

    private void afficherEtatJeu(String gameState) {
        // Parsing manuel sans JSON
        String[] lignes = gameState.split("\\n");
        ArrayList<Joueur> joueurs = new ArrayList<>();
        ArrayList<ArrayList<Carte>> mains = new ArrayList<>();
        String derniereDefausse = null;
        int currentPlayer = 0;
        for (String ligne : lignes) {
            if (ligne.startsWith("Main Joueur")) {
                int idx = ligne.indexOf(":");
                String mainStr = ligne.substring(idx + 1).replace("[", "").replace("]", "").trim();
                ArrayList<Carte> main = new ArrayList<>();
                if (!mainStr.isEmpty()) {
                    String[] cartes = mainStr.split(",");
                    for (String c : cartes) {
                        main.add(new Carte(c.trim()));
                    }
                }
                mains.add(main);
            }
            if (ligne.startsWith("Tour de:")) {
                String[] parts = ligne.split(":");
                if (parts.length > 1) {
                    String joueurStr = parts[1].trim();
                    if (joueurStr.startsWith("Joueur ")) {
                        try {
                            currentPlayer = Integer.parseInt(joueurStr.replace("Joueur ", "")) - 1;
                        } catch (Exception e) { currentPlayer = 0; }
                    }
                }
            }
            if (ligne.startsWith("Défausse:")) {
                int idx = ligne.indexOf(":");
                derniereDefausse = ligne.substring(idx + 1).trim();
            }
        }
        // Crée les joueurs et leur main
        for (ArrayList<Carte> main : mains) {
            Joueur j = new Joueur();
            j.mainJoueur = main;
            joueurs.add(j);
        }
        while (joueurs.size() < 4) {
            joueurs.add(new Joueur());
        }
        for (Joueur j : joueurs) {
            j.setJoueursPartie(joueurs);
        }
        Deck deck = new Deck(32); // Affichage seulement
        // Synchronisation de la défausse (affichage)
        if (derniereDefausse != null && !derniereDefausse.equals("vide")) {
            deck.ajouterCarteDefausse(new Carte(derniereDefausse));
        }
        Plateau plateau = new Plateau(800, 600);
        Musique musique = Musique.getInstance();
        PlateauGraphiqueMulti plateauMulti = new PlateauGraphiqueMulti(
            plateau,
            joueurs.get(0),
            joueurs.get(1),
            joueurs.get(2),
            joueurs.get(3),
            deck, musique, joueurs, null);
        boolean monTour = (myPlayerIndex == currentPlayer);
        plateauMulti.setEnabled(monTour);
        frame.setContentPane(plateauMulti);
        frame.revalidate();
        // Force la mise à jour de l'affichage des mains/cartes
        plateauMulti.mettreAJourAffichage();
        plateauMulti.repaint();
        SwingUtilities.invokeLater(() -> {
            try {
                // --- PIOCHE ---
                java.lang.reflect.Field piocheLabelField = PlateauGraphiqueMulti.class.getDeclaredField("piocheLabel");
                piocheLabelField.setAccessible(true);
                JLabel piocheLabel = (JLabel) piocheLabelField.get(plateauMulti);
                if (piocheLabel != null) {
                    for (java.awt.event.MouseListener ml : piocheLabel.getMouseListeners()) {
                        piocheLabel.removeMouseListener(ml);
                    }
                    piocheLabel.setEnabled(monTour);
                    if (monTour) {
                        piocheLabel.addMouseListener(new java.awt.event.MouseAdapter() {
                            @Override
                            public void mouseReleased(java.awt.event.MouseEvent evt) {
                                out.println("ACTION:PIOCHE:" + myPlayerIndex);
                            }
                        });
                    }
                }
                // --- FINIR TOUR ---
                java.lang.reflect.Field btnFinirTourField = PlateauGraphiqueMulti.class.getDeclaredField("btnFinirTour");
                btnFinirTourField.setAccessible(true);
                JButton btnFinirTour = (JButton) btnFinirTourField.get(plateauMulti);
                for (java.awt.event.ActionListener al : btnFinirTour.getActionListeners()) {
                    btnFinirTour.removeActionListener(al);
                }
                btnFinirTour.setEnabled(monTour);
                if (monTour) {
                    btnFinirTour.addActionListener(e -> out.println("ACTION:FIN_TOUR:" + myPlayerIndex));
                }
                // --- DEFAUSSE ---
                java.lang.reflect.Field defaussePanelField = PlateauGraphiqueMulti.class.getDeclaredField("defaussePanel");
                defaussePanelField.setAccessible(true);
                JLabel defaussePanel = (JLabel) defaussePanelField.get(plateauMulti);
                for (java.awt.event.MouseListener ml : defaussePanel.getMouseListeners()) {
                    defaussePanel.removeMouseListener(ml);
                }
                defaussePanel.setEnabled(monTour);
                if (monTour) {
                    defaussePanel.addMouseListener(new java.awt.event.MouseAdapter() {
                        @Override
                        public void mouseReleased(java.awt.event.MouseEvent evt) {
                            if (!joueurs.get(myPlayerIndex).mainJoueur.isEmpty()) {
                                String carteNom = joueurs.get(myPlayerIndex).mainJoueur.get(0).toString();
                                out.println("ACTION:DEFAUSSE:" + carteNom + ":" + myPlayerIndex);
                            }
                        }
                    });
                }
                // Forcer la mise à jour graphique
                plateauMulti.revalidate();
                plateauMulti.repaint();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}