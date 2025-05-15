package game.menu;

import javax.swing.*;
import java.awt.*;

public class MultiplayerMenu extends JPanel {
    private JButton btnCreateServer;
    private JButton btnJoinServer;
    private JButton btnRetour;
    private JFrame frame;

    public MultiplayerMenu(JFrame frame) {
        this.frame = frame;
        setLayout(null);
        setPreferredSize(new Dimension(800, 600));

        // Titre
        JLabel titleLabel = new JLabel("Multijoueur", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBounds(0, 20, 800, 30);
        add(titleLabel);

        // Bouton Créer serveur
        btnCreateServer = new JButton("Créer un serveur");
        btnCreateServer.setBounds(300, 150, 200, 50);
        btnCreateServer.addActionListener(e -> createServer());
        add(btnCreateServer);

        // Bouton Rejoindre serveur
        btnJoinServer = new JButton("Rejoindre un serveur");
        btnJoinServer.setBounds(300, 220, 200, 50);
        btnJoinServer.addActionListener(e -> joinServer());
        add(btnJoinServer);

        // Bouton Retour
        btnRetour = new JButton("Retour");
        btnRetour.setBounds(20, 20, 80, 30);
        btnRetour.addActionListener(e -> returnToMainMenu());
        add(btnRetour);
    }

    private void createServer() {
        GameServer server = new GameServer();
        new Thread(server::startServer).start();
        frame.setContentPane(new WaitMenu(frame, server));
        frame.revalidate();
    }

    private void joinServer() {
        String ip = JOptionPane.showInputDialog(frame, "Adresse IP du serveur:", "localhost");
        if (ip == null || ip.trim().isEmpty()) return;

        frame.setContentPane(new WaitMenu(frame, null));
        frame.revalidate();
        
        new Thread(() -> {
            GameClient client = new GameClient(ip, 12345);
            client.startClient();
        }).start();
    }

    private void returnToMainMenu() {
        frame.setContentPane(new SelectionMode(frame));
        frame.revalidate();
    }
}