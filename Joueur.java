import java.util.ArrayList;

public class Joueur {
    private int score;
    private boolean didAnnouceTamalou;
    private ArrayList<Carte> main;

    public Joueur(){
        this.score=0;
        this.didAnnouceTamalou=false;
        this.main= new ArrayList<Carte>(4);
    }

    public void setScore(int score){
        if (score<=5){
            score=0;
        }
        this.score=score;
    }

    public int getScore(){
        return this.score;
    }

    public void Tamalou(){
        this.didAnnouceTamalou=true;
    }

    public void setTamalouFalse(){
        this.didAnnouceTamalou=false;
    }

    public boolean getTamalou(){
        return this.didAnnouceTamalou;
    }

    public Carte viewCarte(int pos){ //retourne la carte a la position pos 
        return main.get(pos);
    }

    public Carte remplace(int pos,Carte attente){ //remplace la carte a la position pos et retourne la carte enlevée 
        return main.set(pos, attente);
    }

    public Carte bruler (int pos){
        return main.remove(pos);
    }
}


