package game.menu;

import game.music_de_fond.Musique;
import game.view.CarteVue;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.sound.sampled.FloatControl;
import javax.swing.plaf.basic.BasicSliderUI;

public class OptionsMenu extends JPanel {
    private JSlider volumeSlider;
    private JButton btnBack;
    private Musique musicPlayer;
    private JFrame frame;
    private JComboBox<String> themeComboBox;
    private BufferedImage background;
    private ImageIcon backIcon;
    private ImageIcon backHoverIcon;
    private Font customFont;

    public OptionsMenu(JFrame frame, Musique musicPlayer) {
        this.frame = frame;
        this.musicPlayer = musicPlayer;

        try {
            background = ImageIO.read(new File("imageMenu/fond.jpg"));
            customFont = Font.createFont(Font.TRUETYPE_FONT, new File("font/CoffeetinInitials-YXJ2.ttf")).deriveFont(40f);

            backIcon = new ImageIcon(new ImageIcon("imageMenu/dos.jpg").getImage().getScaledInstance(200, 70, Image.SCALE_SMOOTH));
            backHoverIcon = new ImageIcon(new ImageIcon("imageMenu/quitter.png").getImage().getScaledInstance(200, 70, Image.SCALE_SMOOTH));
        } catch (IOException | FontFormatException e) {
            e.printStackTrace();
        }

        setLayout(null);

        // Label pour le titre
        JLabel titleLabel = new JLabel("Options", SwingConstants.CENTER);
        titleLabel.setFont(customFont != null ? customFont : new Font("Arial", Font.BOLD, 40));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(0, 50, frame.getWidth(), 50);
        add(titleLabel);

        // Slider pour régler le volume avec style personnalisé
volumeSlider = new JSlider(JSlider.HORIZONTAL, 0, 100, 50);
volumeSlider.setUI(new CustomSliderUI(volumeSlider));
// Décalage dynamique à droite
volumeSlider.setBounds(frame.getWidth() / 2 + 50, 200, 300, 50);
volumeSlider.addChangeListener(e -> setVolume(volumeSlider.getValue()));
add(volumeSlider);

// Label pour le volume
JLabel volumeLabel = new JLabel("Volume:");
volumeLabel.setFont(customFont.deriveFont(30f));
volumeLabel.setForeground(Color.WHITE);
// Aligné par rapport au slider
volumeLabel.setBounds(frame.getWidth() / 2 - 150 + 50, 200, 200, 50);
add(volumeLabel);

// ComboBox pour le choix du thème
JLabel themeLabel = new JLabel("Choisir un thème :");
themeLabel.setFont(customFont.deriveFont(30f));
themeLabel.setForeground(Color.WHITE);
themeLabel.setBounds(frame.getWidth() / 2 - 150 + 50, 300, 250, 50);
add(themeLabel);

themeComboBox = new JComboBox<>(new String[]{"Thème 1", "Thème 2"});
themeComboBox.setSelectedIndex(0);
themeComboBox.setBounds(frame.getWidth() / 2 + 150, 310, 150, 30);
themeComboBox.addActionListener(e -> updateTheme());
add(themeComboBox);


        // Bouton retour avec effet de survol
        btnBack = createImageButton(backIcon, backHoverIcon);
        btnBack.setLocation(frame.getWidth() / 2 - 100, 500);
        btnBack.addActionListener(e -> {
            frame.setContentPane(new Menu(frame, musicPlayer));
            frame.revalidate();
        });
        add(btnBack);
    }

    private JButton createImageButton(ImageIcon icon, ImageIcon hoverIcon) {
        JButton button = new JButton(icon);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setSize(icon.getIconWidth(), icon.getIconHeight());
        button.setRolloverIcon(hoverIcon);
        return button;
    }

    private void setVolume(int volume) {
        if (musicPlayer != null && musicPlayer.getClip() != null) {
            FloatControl gainControl = (FloatControl) musicPlayer.getClip().getControl(FloatControl.Type.MASTER_GAIN);
            float min = gainControl.getMinimum();
            float max = gainControl.getMaximum();
            float gain = min + (max - min) * (volume / 100.0f);
            gainControl.setValue(gain);
        }
    }

    private void updateTheme() {
        String selectedTheme = (String) themeComboBox.getSelectedItem();
        String themeFolder = selectedTheme.equals("Thème 1") ? "1" : "2";
        CarteVue.setThemeFolder(themeFolder);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (background != null) {
            g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
        }
    }

    // Classe pour personnaliser le slider
    private static class CustomSliderUI extends BasicSliderUI {
        public CustomSliderUI(JSlider slider) {
            super(slider);
        }

        @Override
        public void paintTrack(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(80, 80, 80));
            g2.fillRoundRect(trackRect.x, trackRect.y + trackRect.height / 2 - 4, trackRect.width, 8, 10, 10);
            g2.setColor(new Color(0, 150, 255));
            int filledWidth = (int) ((slider.getValue() / 100.0) * trackRect.width);
            g2.fillRoundRect(trackRect.x, trackRect.y + trackRect.height / 2 - 4, filledWidth, 8, 10, 10);
        }

        @Override
        public void paintThumb(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillOval(thumbRect.x, thumbRect.y, thumbRect.width, thumbRect.height);
            g2.setColor(new Color(0, 150, 255));
            g2.drawOval(thumbRect.x, thumbRect.y, thumbRect.width - 1, thumbRect.height - 1);
        }
    }
}
