package game.menu;

import game.music_de_fond.Musique;
import game.view.CarteVue;

import javax.sound.sampled.FloatControl;
import javax.swing.*;
import java.awt.*;

public class OptionsMenu extends JPanel {
    private JSlider volumeSlider;
    private JButton btnBack;
    private Musique musicPlayer;
    private JFrame frame;

    private JButton themeButton1;
    private JButton themeButton2;
    private Image backgroundImage;

    public OptionsMenu(JFrame frame, Musique musicPlayer) {
        this.frame = frame;
        this.musicPlayer = musicPlayer;

        // Charger le fond
        backgroundImage = loadImage("Images/fond_opt.png");

        setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel("Options", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 40));
        titleLabel.setForeground(Color.WHITE); // Meilleure lisibilité
        add(titleLabel, BorderLayout.NORTH);

        // Volume
        volumeSlider = new JSlider(JSlider.HORIZONTAL, 0, 100, 50);
        volumeSlider.setMajorTickSpacing(25);
        volumeSlider.setPaintTicks(true);
        volumeSlider.setPaintLabels(true);
        volumeSlider.addChangeListener(e -> setVolume(volumeSlider.getValue()));

        JPanel centerPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                setOpaque(false);
            }
        };
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));

        JPanel volumePanel = new JPanel();
        volumePanel.setOpaque(false);
        volumePanel.add(new JLabel("Volume :"));
        volumePanel.add(volumeSlider);
        centerPanel.add(volumePanel);

        JPanel themePanel = new JPanel();
        themePanel.setOpaque(false);
        themePanel.setBorder(BorderFactory.createTitledBorder("Choisir un thème :"));

        themeButton1 = createThemeButton("1");
        themeButton2 = createThemeButton("2");

        themePanel.add(themeButton1);
        themePanel.add(themeButton2);
        centerPanel.add(themePanel);

        add(centerPanel, BorderLayout.CENTER);

        btnBack = new JButton("Retour");
        btnBack.addActionListener(e -> {
            frame.setContentPane(new Menu(frame));
            frame.revalidate();
        });
        add(btnBack, BorderLayout.SOUTH);

        highlightSelectedTheme("1");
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

    private JButton createThemeButton(String themeNumber) {
        String imagePath = "Images/" + themeNumber + "/R-trefle-1.png";
        ImageIcon icon = loadImageIcon(imagePath);
        if (icon == null) {
            icon = new ImageIcon(); // fallback
        }
        Image scaledImage = icon.getImage().getScaledInstance(120, 180, Image.SCALE_SMOOTH);
        JButton button = new JButton(new ImageIcon(scaledImage));
        button.setBorder(BorderFactory.createEmptyBorder());
        button.setContentAreaFilled(false);
        button.addActionListener(e -> {
            CarteVue.setThemeFolder(themeNumber);
            highlightSelectedTheme(themeNumber);
        });
        return button;
    }

    private ImageIcon loadImageIcon(String path) {
        java.io.File file = new java.io.File(path);
        if (file.exists()) return new ImageIcon(path);
        java.net.URL imageUrl = getClass().getClassLoader().getResource(path);
        if (imageUrl != null) return new ImageIcon(imageUrl);
        System.err.println("❌ Image non trouvée : " + path);
        return null;
    }

    private Image loadImage(String path) {
        ImageIcon icon = loadImageIcon(path);
        return icon != null ? icon.getImage() : null;
    }

    private void highlightSelectedTheme(String selectedTheme) {
        themeButton1.setBorder(BorderFactory.createLineBorder(Color.GRAY, selectedTheme.equals("1") ? 5 : 1));
        themeButton2.setBorder(BorderFactory.createLineBorder(Color.GRAY, selectedTheme.equals("2") ? 5 : 1));
    }

    // Dessine le fond derrière tout
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
    }
}
