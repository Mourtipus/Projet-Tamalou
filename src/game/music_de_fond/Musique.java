package game.music_de_fond;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

public class Musique {
    private Clip clip;
    private static Musique instance;

    public void playSoundEffect(String filePath) {
        try {
            File soundFile = new File(filePath);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundFile);
            Clip soundClip = AudioSystem.getClip();
            soundClip.open(audioStream);
            soundClip.start(); // Démarre le bruitage
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("Erreur lors de la lecture du bruitage : " + e.getMessage());
        }
    }

    public void playMusic2(String filePath) {
        try {
            File musicFile = new File(filePath);
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(musicFile);
            clip = AudioSystem.getClip();
            clip.open(audioStream);
            clip.loop(Clip.LOOP_CONTINUOUSLY); // Répète la musique
            clip.start(); // Démarre la musique
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("Erreur lors de la lecture de la musique : " + e.getMessage());
        }
    }

    public void stopMusic() {
        if (clip != null && clip.isRunning()) {
            clip.stop();
            clip.close();
        } else {
            System.out.println("Aucune musique en cours ou déjà arrêtée.");
        }
    }
    

    public Clip getClip() {
        return clip;
    }

    private Musique() {}

    // Méthode pour obtenir l'instance unique
    public static Musique getInstance() {
        if (instance == null) {
            instance = new Musique();
        }
        return instance;
    }
    
}
