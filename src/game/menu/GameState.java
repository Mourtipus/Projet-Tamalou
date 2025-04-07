package game.menu;

import java.io.Serializable;
import java.util.*;
import game.carte.*;
import game.Game;

public class GameState implements Serializable {
    public List<Carte> defausseVisible;
    public Map<String, Integer> scores;

    public GameState(Game game) {
        this.defausseVisible = game.getDefausse(); // À adapter selon ta classe Game
        this.scores = game.getScores(); // Idem
    }
}
