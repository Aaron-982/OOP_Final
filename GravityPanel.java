import java.awt.*;

public class GravityPanel extends Simulation {
    // Placeholder state: one ball falling under gravity.
    private double x, y, vy;

    public GravityPanel() {
        setBackground(Color.BLACK);
        reset();
    }

    @Override
    protected void step(double dt) {
        // TODO: replace with real gravity simulation (bodies, forces, collisions).
        vy += 500 * dt;
        y += vy * dt;
        if (y > getHeight() - 10) {
            y = getHeight() - 10;
            vy = -vy * 0.8;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Color.WHITE);
        g2.fillOval((int) x - 10, (int) y - 10, 20, 20);
    }

    @Override
    public void reset() {
        stop();
        x = 400;
        y = 50;
        vy = 0;
        repaint();
    }
}
