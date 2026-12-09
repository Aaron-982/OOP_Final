import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class GravityPanel extends Simulation {
    private static final double PIXELS_PER_METER = 50;
    private static final double RESTITUTION = 0.6;
    private static final double FRICTION = 0.4;

    private static final String[] PLANETS = {"Earth", "Moon", "Mars"};
    private static final double[] GRAVITY = {9.81, 1.62, 3.71}; // m/s^2, same order as PLANETS

    private final List<Shape> shapes = new ArrayList<>();
    private final JComboBox<String> planetBox = new JComboBox<>(PLANETS);
    private final JPanel view = new JPanel(new BorderLayout());
    private double gravity = GRAVITY[0] * PIXELS_PER_METER; // px/s^2

    public GravityPanel() {
        setBackground(Color.BLACK);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Gravity:"));
        top.add(planetBox);
        view.add(top, BorderLayout.NORTH);
        view.add(this, BorderLayout.CENTER);

        planetBox.addActionListener(e ->
            gravity = GRAVITY[planetBox.getSelectedIndex()] * PIXELS_PER_METER);

        reset();
    }

    /** The window shows the picker plus the simulation, not just the bare panel. */
    @Override
    public JComponent getView() {
        return view;
    }

    @Override
    public void start() {
        planetBox.setEnabled(false); // gravity can only be chosen before the run
        super.start();
    }

    @Override
    protected void step(double dt) {
        if (getWidth() == 0) return;
        for (Shape s : shapes) {
            s.accelerate(0, gravity, dt);
            s.move(dt);
            s.collideWithBox(0, getWidth(), 0, getHeight(), RESTITUTION, FRICTION);
        }
        for (int i = 0; i < shapes.size(); i++) {
            for (int j = i + 1; j < shapes.size(); j++) {
                shapes.get(i).collideWith(shapes.get(j), RESTITUTION, FRICTION);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (Shape s : shapes) {
            s.draw(g2);
        }
    }

    @Override
    public void reset() {
        stop();
        planetBox.setEnabled(true);
        shapes.clear();
        shapes.add(new Circle(200, 80, 60, 0, 1, 30, new Color(80, 160, 255)));
        shapes.add(new Square(400, 80, -40, 0, 1, 60, new Color(255, 140, 60)));
        shapes.add(new Triangle(600, 80, 30, 0, 1, 70, 60, new Color(120, 220, 120)));
        shapes.get(1).setAngle(0.4);   // start tilted so they land on a corner and tumble
        shapes.get(2).setAngle(0.3);
        repaint();
    }
}
