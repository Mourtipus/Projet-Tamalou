package game.menu;

import javax.swing.*;
import game.music_de_fond.Musique;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class SelectionMode extends JPanel {

    private BufferedImage background;
    private JButton btnSolo;
    private JButton btnMultiplayer;
    private ImageIcon soloIcon;
    private ImageIcon soloHoverIcon;
    private ImageIcon multiplayerIcon;
    private ImageIcon multiplayerHoverIcon;
    private Font customFont;

    public SelectionMode(JFrame frame) {

        try {
            background = ImageIO.read(new File("imageMenu/fond.jpg"));
            customFont = Font.createFont(Font.TRUETYPE_FONT, new File("font/CoffeetinInitials-YXJ2.ttf")).deriveFont(60f); 

            soloIcon = new ImageIcon(new ImageIcon("imageMenu/dos.jpg").getImage().getScaledInstance(200, 70, Image.SCALE_SMOOTH)); //image + pour que la taille prend une taille defini et pas celle de base
            soloHoverIcon = new ImageIcon(new ImageIcon("imageMenu/Solo.png").getImage().getScaledInstance(200, 70, Image.SCALE_SMOOTH));

            multiplayerIcon = new ImageIcon(new ImageIcon("imageMenu/dos.jpg").getImage().getScaledInstance(200, 70, Image.SCALE_SMOOTH));
            multiplayerHoverIcon = new ImageIcon(new ImageIcon("imageMenu/Multijoueur.png").getImage().getScaledInstance(200, 70, Image.SCALE_SMOOTH));
        } catch (IOException  | FontFormatException e) {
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
            Musique musicPlayer = new Musique();
            musicPlayer.playMusic("Musique/Larsa.wav"); 
            frame.setContentPane(new DifficultySelection(frame)); 
            frame.revalidate();
        });
        add(btnSolo);

        btnMultiplayer = createImageButton(multiplayerIcon, multiplayerHoverIcon);
        btnMultiplayer.setBounds(middleW - 100, middleH + 50, 200, 70);
        // Ajouter l'action pour le mode multijoueur ici
        add(btnMultiplayer);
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
}


