package game.menu;

import game.Settings;
import game.music_de_fond.Musique;
import game.view.CarteVue;

import javax.sound.sampled.FloatControl;
import javax.swing.*;
import java.awt.*;

public class OptionsMenu extends JPanel {
    private JSlider volumeSlider;
    private ImageIcon backgroundGif;
    private JButton btnBack;
    private Musique musicPlayer;
    private JFrame frame;
    private JComboBox<String> themeComboBox;
    private JCheckBox powerCheckBox;

    private JButton themeButton1;
    private JButton themeButton2;
    private JPanel previousPanel;

    public OptionsMenu(JFrame frame, Musique musicPlayer, JPanel previousPanel) {
        this.frame = frame;
        this.musicPlayer = musicPlayer;
        this.previousPanel = previousPanel;

        // Charger le fond
        try {
            backgroundGif = new ImageIcon("imageMenu/yt4.gif");
        } catch (Exception e) {
            e.printStackTrace();
        }

        setLayout(new BorderLayout());

        JLabel titleLabel = new JLabel("Options", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 40));
        titleLabel.setForeground(Color.WHITE); // Meilleure lisibilité
        add(titleLabel, BorderLayout.NORTH);
  
        volumeSlider = new JSlider(JSlider.HORIZONTAL, 0, 100, 50);
        volumeSlider.setMajorTickSpacing(25);
        volumeSlider.setPaintTicks(true);
        volumeSlider.setPaintLabels(true);
        volumeSlider.setOpaque(false);
        volumeSlider.addChangeListener(e -> setVolume(volumeSlider.getValue()));
  
        volumeSlider.setBackground(new Color(30, 30, 30, 0)); // fond transparent
        volumeSlider.setForeground(new Color(255, 215, 0)); // couleur des graduations et labels
        volumeSlider.setFont(new Font("Georgia", Font.BOLD, 16));
        volumeSlider.setPreferredSize(new Dimension(300, 60));
        volumeSlider.setUI(new javax.swing.plaf.metal.MetalSliderUI() {
            @Override
            public void paintThumb(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(255, 215, 0));
                g2d.fillOval(thumbRect.x, thumbRect.y, thumbRect.width, thumbRect.height);
                g2d.setColor(Color.BLACK);
                g2d.drawOval(thumbRect.x, thumbRect.y, thumbRect.width, thumbRect.height);
                g2d.dispose();
            }
            @Override
            public void paintTrack(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int cy = trackRect.y + (trackRect.height / 2) - 2;
                g2d.setColor(new Color(80, 80, 80));
                g2d.fillRoundRect(trackRect.x, cy, trackRect.width, 6, 6, 6);
                int filled = (int) (trackRect.width * ((volumeSlider.getValue() - volumeSlider.getMinimum()) / (double)(volumeSlider.getMaximum() - volumeSlider.getMinimum())));
                g2d.setColor(new Color(255, 215, 0));
                g2d.fillRoundRect(trackRect.x, cy, filled, 6, 6, 6);
                g2d.dispose();
            }
        });
        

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
        JLabel themeLabel = new JLabel("Choisir un thème :");
        themeLabel.setFont(new Font("Georgia", Font.BOLD, 18));
        themeLabel.setForeground(new Color(255, 215, 0));
        themePanel.add(themeLabel);

        themeButton1 = createThemeButton("1");
        themeButton2 = createThemeButton("2");

        themePanel.add(themeButton1);
        themePanel.add(themeButton2);
        centerPanel.add(themePanel);
        JLabel powerLabel = new JLabel("Activer Pouvoir :");
        powerLabel.setForeground(Color.WHITE);
        powerLabel.setOpaque(false);
        powerCheckBox = new JCheckBox();
        powerCheckBox.setOpaque(false);
        powerCheckBox.setSelected(Settings.isPouvoirActif());
        powerCheckBox.addActionListener(e -> {
            Settings.setPouvoirActif(powerCheckBox.isSelected());
            System.out.println("Pouvoir activé ? " + Settings.isPouvoirActif());
        });

        centerPanel.add(powerLabel);
        centerPanel.add(powerCheckBox);

        add(centerPanel, BorderLayout.CENTER);

        btnBack = new JButton("Retour");
        btnBack.setFont(new Font("Georgia", Font.BOLD, 18));
        btnBack.setForeground(Color.BLACK);
        btnBack.setBackground(new Color(255, 215, 0));
        btnBack.setFocusPainted(false);
        btnBack.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        btnBack.setPreferredSize(new Dimension(150, 40));
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnBack.addActionListener(e -> {
            if (previousPanel != null) {
                frame.setContentPane(previousPanel);
            } else {
                frame.setContentPane(new Menu(frame));
            }
            frame.revalidate();
        });

        JPanel backPanel = new JPanel();
        backPanel.setOpaque(false);
        backPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        backPanel.add(btnBack);

        add(backPanel, BorderLayout.SOUTH);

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
        System.err.println(" Image non trouvée : " + path);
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


    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundGif != null) {
           
            g.drawImage(backgroundGif.getImage(), 0, 0, getWidth(), getHeight(), this);
        }
    }
}

