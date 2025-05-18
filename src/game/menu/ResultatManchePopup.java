package game.menu;

import game.FormeMain;
import game.joueur.Joueur;
import game.Variante;
import game.carte.Carte;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import javax.swing.*;

public class ResultatManchePopup extends JDialog {
    public ResultatManchePopup(int mancheID, Variante variante, Map<Joueur, Integer> scores,
                               Map<Joueur, List<Carte>> mains, Map<Joueur, FormeMain> formes) {
        super((Frame) null, true);
        setUndecorated(true);
        setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        getRootPane().setBorder(BorderFactory.createLineBorder(new Color(255, 215, 0), 4, true));
        getContentPane().setBackground(new Color(20, 20, 20, 230));
        setSize(420, 340);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel();
        mainPanel.setOpaque(false);
        mainPanel.setLayout(new BorderLayout());

        JLabel titre = new JLabel("Résultats de la Manche #" + mancheID, JLabel.CENTER);
        titre.setFont(new Font("Georgia", Font.BOLD, 20));
        titre.setForeground(new Color(255, 215, 0));
        titre.setBorder(BorderFactory.createEmptyBorder(15, 0, 10, 0));
        mainPanel.add(titre, BorderLayout.NORTH);

        JPanel joueurPanel = new JPanel();
        joueurPanel.setOpaque(false);
        joueurPanel.setLayout(new BoxLayout(joueurPanel, BoxLayout.Y_AXIS));

        List<Joueur> joueurs = new ArrayList<>(scores.keySet());
        joueurs.sort(Comparator.comparingInt(Joueur::getJoueurID));

        for (Joueur joueur : joueurs) {
            int score = scores.get(joueur);
            List<Carte> main = mains.get(joueur);
            FormeMain forme = formes.getOrDefault(joueur, FormeMain.AUCUNE);

            String scoreText = "Joueur " + joueur.getJoueurID() + " : " + score + " pts (total: " + joueur.getScore() +")";
            if (variante == Variante.V_POKER && forme != FormeMain.AUCUNE) {
                scoreText += " (" + forme.name().replace("_", " ") + ")";
            }

            JPanel ligne = new JPanel(new FlowLayout(FlowLayout.LEFT));
            ligne.setOpaque(false);
            JLabel scoreLabel = new JLabel(scoreText);
            scoreLabel.setForeground(Color.WHITE);
            scoreLabel.setFont(new Font("Georgia", Font.PLAIN, 16));
            ligne.add(scoreLabel);

            JButton voirCartesBtn = new JButton("Voir Cartes");
            styliseElegantButton(voirCartesBtn);
            voirCartesBtn.setToolTipText("Voir la main du joueur");
            voirCartesBtn.addActionListener(e -> {
                StringBuilder cartesStr = new StringBuilder("Cartes de Joueur " + joueur.getJoueurID() + " :\n");
                for (Carte c : main) {
                    cartesStr.append(c.toString()).append("\n");
                }
                showElegantPopup(cartesStr.toString(), "Main du joueur");
            });

            ligne.add(voirCartesBtn);
            joueurPanel.add(ligne);
        }

        JScrollPane scrollPane = new JScrollPane(joueurPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel basPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        basPanel.setOpaque(false);

        JButton reglesBtn = new JButton("i Règles");
        styliseElegantButton(reglesBtn);
        reglesBtn.addActionListener(e -> {
            String message = getReglesPourVariante(variante);
            showElegantPopup(message, "Règles de la variante");
        });

        JButton okBtn = new JButton("OK");
        styliseElegantButton(okBtn);
        okBtn.addActionListener(e -> dispose());

        basPanel.add(reglesBtn);
        basPanel.add(okBtn);

        mainPanel.add(basPanel, BorderLayout.SOUTH);
        add(mainPanel);
        setVisible(true);
    }

    private String getReglesPourVariante(Variante v) {
        switch (v) {
            case ORIGINALE:
                return "As – 10 = valeur numérique points\n" +
                        "Valets ou Dames = 10 points\n" +
                        "Roi Noir = 15 points\n" +
                        "Roi Rouge = 0 points\n" +
                        "\n" +
                        "\n" +
                        "--> Pour le joueur ayant annoncé Tamalou :\n" +
                        "  <5 = 0 point\n" +
                        "  >5 = décompte total des points +5 points de pénalité\n" +
                        "\n" +
                        "--> Si un joueur égalise le Tamalou : 0 point pour les deux joueurs\n" +
                        "\n" +
                        "--> Si un joueur a moins de points que celui qui a annoncé Tamalou :\n" +
                        " - décompte total des points +5 points de pénalité pour le joueur ayant annoncé Tamalou\n" +
                        " - 0 point pour le joueur ayant battu le Tamalou";
            case V_ONE:
                return "As – 10 = valeur numérique points\n" +
                        "Valets ou Dames = 10 points\n" +
                        "Roi Noir = 15 points\n" +
                        "Roi Rouge = 0 points\n" +
                        "Joker = autant que la carte possédant la plus haute valeur dans la main\n" +
                        "\n" +
                        "Carte valorisée --> score manche - 2 \n" +
                        "As --> score manche - 1\n" +
                        "Roi Rouge --> score manche - 2\n" +
                        "Joker --> score manche - 2\n" +
                        "\n" +
                        "PAS DE SCORE NEGATIF";
            case V_POKER:
                return "As – 10 = valeur numérique points\n" +
                        "Valets ou Dames = 10 points\n" +
                        "Roi Noir = 15 points\n" +
                        "Roi Rouge = 0 points\n" +
                        "\n" +
                        "--> Forme de main (de la moins forte à la plus forte):\n" +
                        "Pair : score - 3\n" +
                        "Couleur et Double Paire : score / 2\n" +
                        "Suite : score =  valeur de la plus petite carte de la suite\n" +
                        "Brelan : score = valeur de la carte qui n'appartient pas au brelan\n" +
                        "Suite Royale , Quinte flush et Carré : score = 0\n" +
                        "\n" +
                        "On applique toujours qu’une seule réduction , celle de la main de la forme la plus forte.\n" +
                        "\n" +
                        "PAS DE SCORE NEGATIF";
            default:
                return "Pas de règle spécifique pour cette variante.";
        }
    }

    private void showElegantPopup(String message, String title) {
        JDialog dialog = new JDialog(this, true);
        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        dialog.setLayout(new BorderLayout());
        dialog.getRootPane().setBorder(BorderFactory.createLineBorder(new Color(255, 215, 0), 4, true));
        dialog.getContentPane().setBackground(new Color(20, 20, 20, 230));

        JLabel label = new JLabel(
                "<html><div style='text-align:center;'>" + message.replace("\n", "<br>") + "</div></html>");
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Georgia", Font.BOLD, 22));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setBorder(BorderFactory.createEmptyBorder(30, 30, 10, 30));
        dialog.add(label, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 20));
        buttonPanel.setOpaque(false);

        JButton okBtn = new JButton("OK");
        styliseElegantButton(okBtn);
        okBtn.addActionListener(e -> dialog.dispose());
        buttonPanel.add(okBtn);

        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void styliseElegantButton(JButton btn) {
        btn.setFont(new Font("Georgia", Font.BOLD, 18));
        btn.setBackground(new Color(255, 215, 0));
        btn.setForeground(Color.BLACK);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 25, 8, 25));
    }
}