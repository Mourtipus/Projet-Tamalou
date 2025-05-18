package game.menu;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;

public class GameClient {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    public GameClient(String serverAddress, int port) {
        try {
            socket = new Socket(serverAddress, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            new Thread(this::listenForMessages).start();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Erreur de connexion au serveur");
            e.printStackTrace();
        }
    }

    private void listenForMessages() {
        try {
            String message;
            while ((message = in.readLine()) != null) {
                if (message.equals("START_GAME")) {
                    SwingUtilities.invokeLater(() -> {
                        Window[] windows = Window.getWindows();
                        for (Window window : windows) {
                            if (window instanceof JFrame) {
                                window.dispose();
                            }
                        }
                    });
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void startClient() {
        // Simple fenêtre d'attente
        JFrame waitFrame = new JFrame("En attente du serveur");
        waitFrame.setSize(300, 200);
        waitFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        waitFrame.add(new JLabel("Connecté au serveur", SwingConstants.CENTER));
        waitFrame.setVisible(true);
    }
}