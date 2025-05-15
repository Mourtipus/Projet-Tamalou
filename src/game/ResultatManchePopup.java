package game;

import game.carte.Carte;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Comparator;

public class ResultatManchePopup extends JFrame {
    public ResultatManchePopup(int mancheID, Variante variante, Map<Joueur, Integer> scores, Map<Joueur, List<Carte>> mains, Map<Joueur, FormeMain> formes) {
        setTitle("Résultats - Manche #" + mancheID);
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());

        JLabel titre = new JLabel("Résultats de la Manche #" + mancheID, JLabel.CENTER);
        titre.setFont(new Font("Arial", Font.BOLD, 16));
        mainPanel.add(titre, BorderLayout.NORTH);

        JPanel joueurPanel = new JPanel();
        joueurPanel.setLayout(new BoxLayout(joueurPanel, BoxLayout.Y_AXIS));


        List<Joueur> joueurs = new ArrayList<>(scores.keySet());
        joueurs.sort(Comparator.comparingInt(Joueur::getJoueurID)); //on fait un tri pour que les joueurs soient affiché en ordre de leurs IDs

        for (Joueur joueur : joueurs) {
            int score = scores.get(joueur);
            List<Carte> main = mains.get(joueur);
            FormeMain forme = formes.getOrDefault(joueur, FormeMain.AUCUNE);

            String scoreText = "Joueur " + joueur.getJoueurID() + " : " + score + " pts";
            if (variante == Variante.V_POKER && forme != FormeMain.AUCUNE) {
                scoreText += " (" + forme.name().replace("_", " ") + ")";
            }

            JPanel ligne = new JPanel(new FlowLayout(FlowLayout.LEFT));
            ligne.add(new JLabel(scoreText));

            JButton voirCartesBtn = new JButton("Voir Cartes");
            voirCartesBtn.setToolTipText("Voir la main du joueur");
            voirCartesBtn.addActionListener(e -> {
                StringBuilder cartesStr = new StringBuilder("Cartes de Joueur " + joueur.getJoueurID() + " :\n");
                for (Carte c : main) {
                    cartesStr.append(c.toString()).append("\n");
                }
                JOptionPane.showMessageDialog(this, cartesStr.toString(), "Main du joueur", JOptionPane.INFORMATION_MESSAGE);
            });

            ligne.add(voirCartesBtn);
            joueurPanel.add(ligne);
        }

        JScrollPane scrollPane = new JScrollPane(joueurPanel);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel basPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton reglesBtn = new JButton("i Règles");
        reglesBtn.addActionListener(e -> {
            String message = getReglesPourVariante(variante);
            JOptionPane.showMessageDialog(this, message, "Règles de la variante", JOptionPane.INFORMATION_MESSAGE);
        });

        JButton okBtn = new JButton("OK");
        okBtn.addActionListener(e -> dispose());

        basPanel.add(reglesBtn);
        basPanel.add(okBtn);

        mainPanel.add(basPanel, BorderLayout.SOUTH);
        add(mainPanel);
        setVisible(true);
    }

    private String cartesToString(ArrayList<Carte> cartes) {
        StringBuilder sb = new StringBuilder();
        for (Carte c : cartes) {
            sb.append(c.toString()).append("\n");
        }
        return sb.toString();
    }

    private String getReglesPourVariante(Variante v) {
        switch (v) {
            case ORIGINALE:
                return "regles";
            case V_ONE:
                return "regles";
            case V_POKER:
                return "Forme de main :\n"
                        + "- Paire : valeur -3\n"
                        + "- Double Paire ou Couleur : valeur / 2\n"
                        + "- Suite : valeur = plus petite carte\n"
                        + "- Brelan : valeur = carte restante\n"
                        + "- Suite Royale, Quinte flush, Carré : valeur = 0";
            default:
                return "Pas de règle spécifique pour cette variante.";
        }
    }
}