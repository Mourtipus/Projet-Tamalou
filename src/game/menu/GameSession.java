package game.menu;

import java.util.*;

public class GameSession {
    private List<String> joueurs = new ArrayList<>();
    private List<List<String>> mains = new ArrayList<>();
    private Stack<String> deck = new Stack<>();
    private Stack<String> defausse = new Stack<>();
    private int currentPlayer = 0;
    private boolean started = false;

    public synchronized void addPlayer(String name) {
        if (started) return;
        joueurs.add(name);
        mains.add(new ArrayList<>());
    }

    public synchronized void startGame() {
        if (started) return;
        started = true;
        List<String> cartes = new ArrayList<>();
        for (int i = 1; i <= 40; i++) cartes.add("Carte" + i);
        Collections.shuffle(cartes);
        deck.addAll(cartes);
        for (List<String> main : mains) {
            for (int i = 0; i < 4; i++) {
                if (!deck.isEmpty()) main.add(deck.pop());
            }
        }
        defausse.clear();
        if (!deck.isEmpty()) defausse.push(deck.pop());
        currentPlayer = 0;
    }

    public synchronized void handleAction(String action, int playerIndex) {
        if (!started) return;
        if (playerIndex != currentPlayer) return;
        if (action.equals("PIOCHE")) {
            if (!deck.isEmpty()) {
                String carte = deck.pop();
                mains.get(playerIndex).add(carte);
            }
        } else if (action.equals("FIN_TOUR")) {
            currentPlayer = (currentPlayer + 1) % joueurs.size();
        } else if (action.startsWith("DEFAUSSE:")) {
            String[] parts = action.split(":");
            if (parts.length > 1) {
                String carteNom = parts[1];
                defausse.push(carteNom);
                mains.get(playerIndex).remove(carteNom);
            }
        } else if (action.startsWith("ECHANGE:")) {
            String[] parts = action.split(":");
            if (parts.length == 4) {
                String carteA = parts[1];
                String carteB = parts[2];
                int autreJoueur = Integer.parseInt(parts[3]);
                List<String> main1 = mains.get(playerIndex);
                List<String> main2 = mains.get(autreJoueur);
                if (main1.contains(carteA) && main2.contains(carteB)) {
                    main1.remove(carteA);
                    main2.remove(carteB);
                    main1.add(carteB);
                    main2.add(carteA);
                }
            }
        }
    }

    public synchronized String getGameState() {
        StringBuilder sb = new StringBuilder();
        sb.append("Joueurs: ").append(joueurs).append("\n");
        sb.append("Tour de: Joueur ").append(joueurs.isEmpty() ? "" : (currentPlayer + 1)).append("\n");
        sb.append("Deck: ").append(deck.size()).append(" cartes\n");
        sb.append("Défausse: ").append(defausse.isEmpty() ? "vide" : defausse.peek()).append("\n");
        for (int i = 0; i < mains.size(); i++) {
            sb.append("Main Joueur ").append(i + 1).append(": ").append(mains.get(i)).append("\n");
        }
        return sb.toString();
    }
}
