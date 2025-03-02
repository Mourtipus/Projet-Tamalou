package game.menu;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import game.music_de_fond.Musique;

public class Menu extends JPanel {

    private JButton btnPlay;
    private JButton btnOptions;
    private JButton btnQuit;
    private BufferedImage background;
    private ImageIcon playIcon;
    private ImageIcon playHoverIcon;
    private ImageIcon optionsIcon;
    private ImageIcon optionsHoverIcon;
    private ImageIcon quitIcon;
    private ImageIcon quitHoverIcon;
    private Font customFont;
    private Musique musicPlayer; 

    public Menu(JFrame frame, Musique musicPlayer) {
        this.musicPlayer = musicPlayer;
        try {
            background = ImageIO.read(new File("imageMenu/fond.jpg"));
            customFont = Font.createFont(Font.TRUETYPE_FONT, new File("font/CoffeetinInitials-YXJ2.ttf")).deriveFont(60f);  // font du titre + la taille 

            playIcon = new ImageIcon(new ImageIcon("imageMenu/dos.jpg").getImage().getScaledInstance(200, 70, Image.SCALE_SMOOTH)); //image + pour que la taille prend une taille defini et pas celle de base
            playHoverIcon = new ImageIcon(new ImageIcon("imageMenu/Jouer.png").getImage().getScaledInstance(200, 70, Image.SCALE_SMOOTH));

            optionsIcon = new ImageIcon(new ImageIcon("imageMenu/dos.jpg").getImage().getScaledInstance(200, 70, Image.SCALE_SMOOTH));
            optionsHoverIcon = new ImageIcon(new ImageIcon("imageMenu/option.png").getImage().getScaledInstance(200, 70, Image.SCALE_SMOOTH));

            quitIcon = new ImageIcon(new ImageIcon("imageMenu/dos.jpg").getImage().getScaledInstance(200, 70, Image.SCALE_SMOOTH));
            quitHoverIcon = new ImageIcon(new ImageIcon("imageMenu/quitter.png").getImage().getScaledInstance(200, 70, Image.SCALE_SMOOTH));
        } catch (IOException | FontFormatException e) {
            e.printStackTrace();
        }

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize(); // prend les taille de l'écran
        int width = (int) screenSize.getWidth();
        int height = (int) screenSize.getHeight();
        setLayout(null);

        int middleW = width / 2;
        int middleH = height / 2 + 50;

        btnPlay = createImageButton(playIcon, playHoverIcon);
        btnPlay.setLocation(middleW - 100, middleH - 200);
        btnPlay.addActionListener(e -> {
            musicPlayer.playMusic("Musique/Letsgo.wav"); 
            frame.setContentPane(new SelectionMode(frame));
            frame.revalidate();
        });        
        add(btnPlay);

        btnOptions = createImageButton(optionsIcon, optionsHoverIcon);
        btnOptions.setLocation(middleW - 100, middleH-100);
        btnOptions.addActionListener(e -> {
            frame.setContentPane(new OptionsMenu(frame, musicPlayer));
            frame.revalidate();
        });        
        add(btnOptions);

        btnQuit = createImageButton(quitIcon, quitHoverIcon);
        btnQuit.setLocation(middleW - 100, middleH );
        btnQuit.addActionListener(e -> System.exit(0));
        add(btnQuit);
    }

    private JButton createImageButton(ImageIcon icon, ImageIcon hoverIcon) {
        JButton button = new JButton(icon);
        button.setBorderPainted(false); //enleve la ptite bordure
        button.setSize(icon.getIconWidth(), icon.getIconHeight());
        button.setRolloverIcon(hoverIcon);
        return button;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (background != null) {
            g.drawImage(background, 0, 0, getWidth(), getHeight(), this); 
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

    public static void main(String[] args) {
        JFrame frame = new JFrame("TAMALOUUUUUUUUUUUUUUUUUUUUUUUUUUUUU");

        Musique musicPlayer = new Musique();
        musicPlayer.playMusic2("Musique/wii.wav"); 

        Menu menu = new Menu(frame,musicPlayer);
        frame.setContentPane(menu);

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int width = (int) screenSize.getWidth();
        int height = (int) screenSize.getHeight();

        frame.setSize(width, height);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setUndecorated(true);
        frame.setVisible(true);
    }
}
