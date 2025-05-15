package game;

public class Settings {
    private static boolean pouvoirActif = false;

    public static boolean isPouvoirActif() {
        return pouvoirActif;
    }

    public static void setPouvoirActif(boolean actif) {
        pouvoirActif = actif;
    }
}
