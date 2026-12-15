package simulation;

import shapes.*;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class GravityPanel extends Simulation {
    private static final double PIXELS_PER_METER = 100;

    private static final String[] PLANETS = {"Earth", "Moon", "Mars"};
    private static final double[] GRAVITY = {9.81, 1.62, 3.71}; // m/s^2, same order as PLANETS

    // Presets scale the starting values below; "Normal" (index 1) is always the unchanged value.
    private static final String[] SIZE_LABELS = {"Smaller", "Normal", "Bigger"};
    private static final double[] SIZE_SCALE  = {0.6, 1, 1.5};
    private static final String[] MASS_LABELS = {"Lighter", "Normal", "Heavier"};
    private static final double[] MASS_SCALE  = {0.5, 1, 2};
    private static final String[] VEL_LABELS  = {"Slower", "Normal", "Faster"};
    private static final double[] VEL_SCALE   = {0.5, 1, 2};
    private static final String[] BOUNCE_LABELS = {"Deadened", "Normal", "Bouncier"};
    private static final double[] BOUNCE_SCALE  = {0.5, 1, 1.5};

    // Starting values of the three circles: x, y, vx, vy, mass, radius.
    private static final double[][] START = {
        {200, 80,  60, 0, 1, 25},
        {400, 80, -40, 0, 2, 35},
        {600, 80,  30, 0, 3, 45},
    };
    private static final Color[] COLORS = {
        new Color(80, 160, 255), new Color(255, 140, 60), new Color(120, 220, 120)
    };

    private final JComboBox<String> planetBox = new JComboBox<>(PLANETS);
    private final JComboBox<String> sizeBox   = presetBox(SIZE_LABELS);
    private final JComboBox<String> massBox   = presetBox(MASS_LABELS);
    private final JComboBox<String> velBox    = presetBox(VEL_LABELS);
    private final JComboBox<String> bounceBox = presetBox(BOUNCE_LABELS);
    private final JComboBox<?>[] pickers = {planetBox, sizeBox, massBox, velBox, bounceBox};

    // MAIN SHAPES
    private final List<Circle> shapes = new ArrayList<>();

    private final JPanel view = new JPanel(new BorderLayout());
    private double gravity = GRAVITY[0] * PIXELS_PER_METER; // px/s^2

    public GravityPanel() {
        setBackground(Color.BLACK);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Gravity:"));
        top.add(planetBox);
        addPicker(top, "Size:", sizeBox);
        addPicker(top, "Mass:", massBox);
        addPicker(top, "Velocity:", velBox);
        addPicker(top, "Bounce:", bounceBox);
        view.add(top, BorderLayout.NORTH);
        view.add(this, BorderLayout.CENTER);

        planetBox.addActionListener(e ->
            gravity = GRAVITY[planetBox.getSelectedIndex()] * PIXELS_PER_METER);

        reset();
    }

    /** A drop-down of presets, starting on "Normal". Changing it rebuilds the shapes so the preview updates. */
    private JComboBox<String> presetBox(String[] labels) {
        JComboBox<String> box = new JComboBox<>(labels);
        box.setSelectedIndex(1);
        box.addActionListener(e -> reset());
        return box;
    }

    private static void addPicker(JPanel row, String label, JComboBox<String> box) {
        row.add(new JLabel(label));
        row.add(box);
    }

    /** The window shows the picker plus the simulation, not just the bare panel. */
    @Override
    public JComponent getView() {
        return view;
    }

    @Override
    public void start() {
        setPickersEnabled(false); // settings can only be chosen before the run
        super.start();
    }

    @Override
    public void stop() {
        super.stop();
        setPickersEnabled(true);
    }

    @Override
    protected void step(double dt) {
        if (getWidth() == 0) return;
        for (Circle s : shapes) {
            s.accelerate(0, gravity, dt);
            s.move(dt);
            s.collideWithBox(0, getWidth(), 0, getHeight());
        }
        for (int i = 0; i < shapes.size(); i++) {
            for (int j = i + 1; j < shapes.size(); j++) {
                shapes.get(i).collideWith(shapes.get(j));
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (Circle s : shapes) {
            s.draw(g2);
        }
        g2.dispose();
    }

    @Override
    public void reset() {
        stop();
        setPickersEnabled(true);
        shapes.clear();
        double sizeK   = SIZE_SCALE[sizeBox.getSelectedIndex()];
        double massK   = MASS_SCALE[massBox.getSelectedIndex()];
        double velK    = VEL_SCALE[velBox.getSelectedIndex()];
        double bounceK = BOUNCE_SCALE[bounceBox.getSelectedIndex()];
        for (int i = 0; i < START.length; i++) {
            double[] s = START[i];
            Circle c = new Circle(s[0], s[1], s[2] * velK, s[3] * velK, s[4], s[5], COLORS[i]);
            c.setSize(c.getSize() * sizeK);
            c.setMass(c.getMass() * massK);
            c.setRestitution(c.getRestitution() * bounceK);
            shapes.add(c);
        }
        repaint();
    }

    private void setPickersEnabled(boolean enabled) {
        for (JComboBox<?> box : pickers) box.setEnabled(enabled);
    }
}