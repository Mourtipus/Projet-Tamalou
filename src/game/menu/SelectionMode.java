package game.menu;

import game.Variante;
import game.music_de_fond.Musique;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import javax.swing.*;

public class SelectionMode extends JPanel {

    private ImageIcon backgroundGif;
    private BufferedImage background;
    private JButton btnSolo;
    private JButton btnMultiplayer;
    private JButton btnRetour;
    private JButton btnTutoriel; // Nouveau bouton tutoriel
    private ImageIcon soloIcon;
    private ImageIcon soloHoverIcon;
    private ImageIcon multiplayerIcon;
    private ImageIcon multiplayerHoverIcon;
    private ImageIcon retourIcon;
    private ImageIcon retourHoverIcon;
    private Font customFont;
    private ImageIcon tutorielIcon;

    public SelectionMode(JFrame frame) {

        try {
            backgroundGif = new ImageIcon("imageMenu/yt4.gif");
            customFont = Font.createFont(Font.TRUETYPE_FONT, new File("font/CoffeetinInitials-YXJ2.ttf"))
                    .deriveFont(60f);

            soloIcon = new ImageIcon(
                    new ImageIcon("imageMenu/dos.jpg").getImage().getScaledInstance(200, 70, Image.SCALE_SMOOTH));
            soloHoverIcon = new ImageIcon(
                    new ImageIcon("imageMenu/Solo.png").getImage().getScaledInstance(200, 70, Image.SCALE_SMOOTH));

            multiplayerIcon = new ImageIcon(
                    new ImageIcon("imageMenu/dos.jpg").getImage().getScaledInstance(200, 70, Image.SCALE_SMOOTH));
            multiplayerHoverIcon = new ImageIcon(new ImageIcon("imageMenu/Multijoueur.png").getImage()
                    .getScaledInstance(200, 70, Image.SCALE_SMOOTH));

            retourIcon = new ImageIcon(
                    new ImageIcon("imageMenu/ret.png").getImage().getScaledInstance(100, 50, Image.SCALE_SMOOTH));
            retourHoverIcon = new ImageIcon(
                    new ImageIcon("imageMenu/retover.png").getImage().getScaledInstance(100, 50, Image.SCALE_SMOOTH));
            tutorielIcon = new ImageIcon(
                    new ImageIcon("imageMenu/Tutoriel.png").getImage().getScaledInstance(200, 70, Image.SCALE_SMOOTH));
        } catch (IOException | FontFormatException e) {
            e.printStackTrace();
        }

        setLayout(null);
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int width = (int) screenSize.getWidth();
        int height = (int) screenSize.getHeight();

        int middleW = width / 2;
        int middleH = height / 2;

        btnSolo = createImageButton(soloIcon, soloHoverIcon);
        btnSolo.setBounds(middleW - 100, middleH - 50, 200, 70);
        btnSolo.addActionListener(e -> {
            Musique musicPlayer = Musique.getInstance();
            musicPlayer.playSoundEffect("Musique/po.wav");
            frame.setContentPane(new SelectionVar(frame));
            frame.revalidate();
        });
        add(btnSolo);
        

        btnMultiplayer = createImageButton(multiplayerIcon, multiplayerHoverIcon);
        btnMultiplayer.setBounds(middleW - 100, middleH + 50, 200, 70);
        btnMultiplayer.addActionListener(e -> {
            frame.setContentPane(new MultiplayerMenu(frame));
            frame.revalidate();
        });
        add(btnMultiplayer);

        JButton btnLocalMulti = createImageButton(multiplayerIcon, multiplayerHoverIcon);
        btnLocalMulti.setBounds(middleW - 100, middleH + 150, 200, 70);
        btnLocalMulti.setText("");
        btnLocalMulti.addActionListener(e -> {
    Musique musicPlayer = Musique.getInstance();
    musicPlayer.playSoundEffect("Musique/po.wav");
    musicPlayer.stopMusic();
    musicPlayer.playMusic2("Musique/yu.wav");
    SwingUtilities.invokeLater(() -> {
        ArrayList<game.Joueur> joueurs = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            joueurs.add(new game.Joueur());
        }
        for (game.Joueur j : joueurs) j.setJoueursPartie(joueurs);
        game.Plateau plateau = new game.Plateau(800, 600);
        game.Deck deck = new game.Deck(52);
        game.Game gameInstance = new game.Game(joueurs, deck, 2);
        int nbCartesMain = 4;
        for (game.Joueur joueur : joueurs) {
            for (int c = 0; c < nbCartesMain; c++) {
                joueur.ajouterCarte(deck.piocher());
            }
        }
        for (game.Joueur joueur : joueurs) {
    for (game.carte.Carte carte : joueur.getMain()) {
        if (carte.isVisible()) {
            carte.retourner();
        }
    }
}

        JFrame fenetre = new JFrame("Dutch Tamalou - Multijoueur local");
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.setLayout(new BorderLayout());
        game.PlateauGraphiqueMulti plateauGraphique = new game.PlateauGraphiqueMulti(
            plateau,
            joueurs.get(0), joueurs.get(1), joueurs.get(2), joueurs.get(3),
            deck, musicPlayer, joueurs, gameInstance
        );
        for (game.Joueur j : joueurs) j.ajouterObservateur(plateauGraphique);
        fenetre.add(plateauGraphique, BorderLayout.CENTER);
        fenetre.setUndecorated(true);
        fenetre.pack();
        fenetre.setLocationRelativeTo(null);
        fenetre.setVisible(true);
    });
});
       
        add(btnLocalMulti);

        

        // Bouton Tutoriel
       JButton btnTutoriel = createImageButton(tutorielIcon, tutorielIcon);

        
        
        btnTutoriel.setBounds(middleW - 100, middleH + 250, 200, 70);
       
        btnTutoriel.setForeground(Color.BLACK);
        btnTutoriel.setFocusPainted(false);
        btnTutoriel.addActionListener(e -> {
            Musique musicPlayer = Musique.getInstance();
            musicPlayer.playSoundEffect("Musique/po.wav");
            musicPlayer.stopMusic(); // Arrête la musique actuelle
            musicPlayer.playMusic2("Musique/Clair.wav"); // Joue la nouvelle musique
            musicPlayer.playSoundEffect("Musique/po.wav");
            // Lancer la partie en mode tutoriel (gamemode=0, ia=0, tutoriel=true)
            game.Game.lancer_partie(Variante.ORIGINALE, 0);
            JFrame topFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
            topFrame.dispose();
        });
        add(btnTutoriel);

        // Bouton Retour
        btnRetour = new JButton(retourIcon);
        btnRetour.setBounds(50, 50, retourIcon.getIconWidth(), retourIcon.getIconHeight()); // Taille ajustée à l'image
        btnRetour.setBorderPainted(false); // Supprime la bordure
        btnRetour.setContentAreaFilled(false); // Supprime le fond du bouton
        btnRetour.setFocusPainted(false); // Supprime l'effet de sélection
        btnRetour.setOpaque(false); // Rend le bouton totalement transparent
        btnRetour.setRolloverIcon(retourHoverIcon); // Image au survol
        btnRetour.addActionListener(e -> {

            frame.setContentPane(new Menu(frame)); // Retour au menu principal

            frame.revalidate();
        });
        add(btnRetour);
    }

    private JButton createImageButton(ImageIcon icon, ImageIcon hoverIcon) {
        JButton button = new JButton(icon);
        button.setBorderPainted(false); // enleve la ptite bordure
        button.setSize(icon.getIconWidth(), icon.getIconHeight());
        button.setRolloverIcon(hoverIcon);
        return button;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundGif != null) {
            g.drawImage(backgroundGif.getImage(), 0, 0, getWidth(), getHeight(), this);
        }


        if (customFont != null) {
            g.setFont(customFont);
        } else {
            g.setFont(new Font("Arial", Font.BOLD, 60));
        }
        g.setColor(Color.WHITE);

        String title = "Dutch Tamalou";
        FontMetrics fm = g.getFontMetrics();
        int textWidth = fm.stringWidth(title);
        int middleW = getWidth() / 2;
        int middleH = getHeight() / 2 + 50;

        g.drawString(title, middleW - textWidth / 2, middleH - 350);
    }
}
