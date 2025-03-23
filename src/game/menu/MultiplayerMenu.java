package game.menu;


import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MultiplayerMenu extends JPanel {

    private JButton btnCreateServer;
    private JButton btnJoinServer;
    private JButton btnRetour;
    private JFrame frame;
    private JTextField playerNameField; // Champ pour le nom du joueur

    public MultiplayerMenu(JFrame frame) {
        this.frame = frame;
        setLayout(null);

        // Champ pour entrer le nom du joueur
        JLabel nameLabel = new JLabel("Nom du joueur:");
        nameLabel.setBounds(100, 50, 150, 30);
        add(nameLabel);

        playerNameField = new JTextField();
        playerNameField.setBounds(100, 90, 250, 30);
        add(playerNameField);

        // Bouton pour créer un serveur
        btnCreateServer = new JButton("Créer un serveur");
        btnCreateServer.setBounds(100, 150, 250, 70);
        btnCreateServer.addActionListener(e -> {
            String playerName = playerNameField.getText();
            if (playerName.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Veuillez entrer un nom de joueur.");
                return;
            }
            // Créer un serveur
            GameServer server = new GameServer();
            new Thread(server::startServer).start(); // Démarrer le serveur dans un thread séparé

            // Passer à l'écran d'attente après avoir créé le serveur
            frame.setContentPane(new WaitMenu(frame, server)); // Passer à la page WaitMenu
            frame.revalidate();
        });
        add(btnCreateServer);

        // Bouton pour rejoindre un serveur
        btnJoinServer = new JButton("Rejoindre un serveur");
        btnJoinServer.setBounds(100, 250, 250, 70);
        btnJoinServer.addActionListener(e -> {
            String playerName = playerNameField.getText();
            if (playerName.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Veuillez entrer un nom de joueur.");
                return;
            }
            // Demander à l'utilisateur d'entrer l'IP du serveur
            String ip = JOptionPane.showInputDialog(frame, "Entrez l'adresse IP du serveur");
            if (ip != null && !ip.isEmpty()) {
                GameClient client = new GameClient(ip, 12345, playerName); // Passer le nom du joueur
                client.startClient();
            }
        });
        add(btnJoinServer);

        // Bouton Retour
        btnRetour = new JButton("Retour");
        btnRetour.setBounds(50, 50, 100, 50);
        btnRetour.addActionListener(e -> {
            // Retour au menu principal
            frame.setContentPane(new SelectionMode(frame)); // Retour au menu principal
            frame.revalidate();
        });
        add(btnRetour);
    }
}
