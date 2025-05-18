package game.animation;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class DuelAnimationPanel extends JPanel {
    private String text = "C EST L HEURE DU DUEL";
    private float alpha = 0f; // Opacité pour effet de fondu
    private int fontSize = 50;
    private Timer animationTimer;
    private int scale = 1;
    private boolean growing = true;
    private Runnable onAnimationEnd;
    
    public DuelAnimationPanel(Runnable onAnimationEnd) {
        setOpaque(false);
        this.onAnimationEnd = onAnimationEnd;
        startAnimation();
    }
    
    private void startAnimation() {
        animationTimer = new Timer(50, new ActionListener() {
            private int step = 0;
            
            @Override
            public void actionPerformed(ActionEvent e) {
                if (step < 20) {
                    alpha += 0.05f; // Augmente l'opacité
                } else if (step < 40) {
                    if (growing) {
                        scale++;
                        if (scale >= 3) growing = false;
                    } else {
                        scale--;
                        if (scale <= 1) growing = true;
                    }
                } else if (step < 60) {
                    alpha -= 0.05f; // Réduit l'opacité
                } else {
                    animationTimer.stop(); // Fin de l'animation
                    if (onAnimationEnd != null) {
                        onAnimationEnd.run(); // Exécute l'action à la fin
                    }
                }
                step++;
                repaint();
            }
        });
        animationTimer.start();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
    
        alpha = Math.max(0.0f, Math.min(alpha, 1.0f));  
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
    
        g2d.setFont(new Font("Impact", Font.BOLD, fontSize * scale));
        g2d.setColor(Color.BLUE);
    
        FontMetrics fm = g2d.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(text)) / 2;
        int y = (getHeight() / 2) + (fm.getAscent() / 2);
        g2d.drawString(text, x, y-100);
    }
    
}
