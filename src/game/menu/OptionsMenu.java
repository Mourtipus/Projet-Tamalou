package game.menu;

import game.music_de_fond.Musique;
import game.view.CarteVue;
import game.Settings;
import javax.swing.*;
import java.awt.*;
import javax.sound.sampled.FloatControl;

public class OptionsMenu extends JPanel {
    private JSlider volumeSlider;
    private JButton btnBack;
    private Musique musicPlayer;
    private JFrame frame;
    private JComboBox<String> themeComboBox; // ComboBox pour choisir le thème
    private JCheckBox powerCheckBox; // Checkbox pour l'option "Pouvoir"
    private boolean pouvoirActif = false;

    public OptionsMenu(JFrame frame, Musique musicPlayer) {
        this.frame = frame;
        this.musicPlayer = musicPlayer;

        setLayout(new BorderLayout());

        // Label pour le titre
        JLabel titleLabel = new JLabel("Options", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 40));
        add(titleLabel, BorderLayout.NORTH);

        // Slider pour régler le volume
        volumeSlider = new JSlider(JSlider.HORIZONTAL, 0, 100, 50); // Min: 0, Max: 100, Valeur par défaut: 50
        volumeSlider.setMajorTickSpacing(25);
        volumeSlider.setPaintTicks(true);
        volumeSlider.setPaintLabels(true);
        volumeSlider.addChangeListener(e -> setVolume(volumeSlider.getValue()));

        JPanel centerPanel = new JPanel();
        centerPanel.add(new JLabel("Volume: "));
        centerPanel.add(volumeSlider);

        // Ajout de la JComboBox pour le choix du thème
        JLabel themeLabel = new JLabel("Choisir un thème :");
        themeComboBox = new JComboBox<>(new String[]{"Thème 1", "Thème 2"});
        themeComboBox.setSelectedIndex(0); // Par défaut, thème 1 sélectionné
        themeComboBox.addActionListener(e -> updateTheme());

        centerPanel.add(themeLabel);
        centerPanel.add(themeComboBox);

        JLabel powerLabel = new JLabel("Activer Pouvoir :");
        // plus besoin du boolean local pouvoirActif
        
        powerCheckBox = new JCheckBox();
        powerCheckBox.setSelected(Settings.isPouvoirActif()); // état initial
        powerCheckBox.addActionListener(e -> {
            Settings.setPouvoirActif(powerCheckBox.isSelected());
            System.out.println("Pouvoir activé ? " + Settings.isPouvoirActif());
        });
        
        
                centerPanel.add(powerLabel);
                centerPanel.add(powerCheckBox);
        
        add(centerPanel, BorderLayout.CENTER);

        // Bouton retour
        btnBack = new JButton("Retour");
        btnBack.addActionListener(e -> {
            frame.setContentPane(new Menu(frame));
            frame.revalidate();
        });
        add(btnBack, BorderLayout.SOUTH);
    }

    private void setVolume(int volume) {
        if (musicPlayer != null && musicPlayer.getClip() != null) {
            FloatControl gainControl = (FloatControl) musicPlayer.getClip().getControl(FloatControl.Type.MASTER_GAIN);
            
            // Plage de volume autorisée
            float min = gainControl.getMinimum(); // Généralement -80 dB
            float max = gainControl.getMaximum(); // Généralement 6 dB
    
            // Conversion linéaire du volume (0-100) en dB
            float gain = min + (max - min) * (volume / 100.0f);
    
            // Appliquer le volume
            gainControl.setValue(gain);
        }
    }

    
    public boolean isPouvoirActif() {
        return pouvoirActif;
    }

    // Méthode pour mettre à jour le thème sélectionné
    private void updateTheme() {
        // Récupérer le thème sélectionné dans la JComboBox
        String selectedTheme = (String) themeComboBox.getSelectedItem();
        // Déterminer le dossier du thème en fonction de la sélection
        String themeFolder = selectedTheme.equals("Thème 1") ? "1" : "2"; // "1" ou "2" selon le thème

        // Mettre à jour le thème global de l'application
        // Appel à la méthode statique pour changer le thème des cartes
        CarteVue.setThemeFolder(themeFolder);
    }
}
