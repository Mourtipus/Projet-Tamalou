package game.menu;

import game.music_de_fond.Musique;
import game.view.CarteVue;
import game.Settings;
import javax.swing.*;
import java.awt.*;

import javax.sound.sampled.FloatControl;

public class OptionsMenu extends JPanel {
    private JSlider volumeSlider;
    private ImageIcon backgroundGif;
    private JButton btnBack;
    private Musique musicPlayer;
    private JFrame frame;
    private JComboBox<String> themeComboBox;
    private JCheckBox powerCheckBox;

    public OptionsMenu(JFrame frame, Musique musicPlayer) {
        this.frame = frame;
        this.musicPlayer = musicPlayer;

        // Utiliser un layout personnalisé pour mieux positionner les éléments
        setLayout(new OverlayLayout(this));

        try {
            backgroundGif = new ImageIcon("imageMenu/yt4.gif");
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Créer un panel pour le contenu avec un fond semi-transparent
        JPanel contentPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                // Dessiner un fond semi-transparent
                g.setColor(new Color(0, 0, 0, 150)); // Noir avec 150/255 d'opacité
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        contentPanel.setLayout(new BorderLayout());
        contentPanel.setOpaque(false); // Rendre le panel transparent

        // Label pour le titre
        JLabel titleLabel = new JLabel("Options", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 40));
        titleLabel.setForeground(Color.WHITE); // Texte en blanc pour mieux voir
        titleLabel.setOpaque(false);
        contentPanel.add(titleLabel, BorderLayout.NORTH);

        // Slider pour régler le volume
        volumeSlider = new JSlider(JSlider.HORIZONTAL, 0, 100, 50);
        volumeSlider.setMajorTickSpacing(25);
        volumeSlider.setPaintTicks(true);
        volumeSlider.setPaintLabels(true);
        volumeSlider.setOpaque(false);
        volumeSlider.addChangeListener(e -> setVolume(volumeSlider.getValue()));

        JPanel centerPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        centerPanel.setOpaque(false);

        JLabel volumeLabel = new JLabel("Volume: ");
        volumeLabel.setForeground(Color.WHITE);
        volumeLabel.setOpaque(false);
        centerPanel.add(volumeLabel);
        centerPanel.add(volumeSlider);

        // Ajout de la JComboBox pour le choix du thème
        JLabel themeLabel = new JLabel("Choisir un thème :");
        themeLabel.setForeground(Color.WHITE);
        themeLabel.setOpaque(false);
        themeComboBox = new JComboBox<>(new String[]{"Thème 1", "Thème 2"});
        themeComboBox.setOpaque(false);
        themeComboBox.setSelectedIndex(0);
        themeComboBox.addActionListener(e -> updateTheme());

        centerPanel.add(themeLabel);
        centerPanel.add(themeComboBox);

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

        contentPanel.add(centerPanel, BorderLayout.CENTER);

        // Bouton retour
        btnBack = new JButton("Retour");
        btnBack.addActionListener(e -> {
            musicPlayer.playSoundEffect("Musique/po.wav");
            frame.setContentPane(new Menu(frame));
            frame.revalidate();
        });
        contentPanel.add(btnBack, BorderLayout.SOUTH);

        // Ajouter le contentPanel au panel principal
        add(contentPanel);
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

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundGif != null) {
            // Dessiner le gif en arrière-plan
            g.drawImage(backgroundGif.getImage(), 0, 0, getWidth(), getHeight(), this);
        }
    }

    private void updateTheme() {
        String selectedTheme = (String) themeComboBox.getSelectedItem();
        String themeFolder = selectedTheme.equals("Thème 1") ? "1" : "2";
        CarteVue.setThemeFolder(themeFolder);
    }
}