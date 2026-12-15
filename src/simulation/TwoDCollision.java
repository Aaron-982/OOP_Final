package simulation;

import shapes.*;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class TwoDCollision extends Simulation {
    private static final double PIXELS_PER_METER = 100;
    private static final double BOX_SIZE = 360;
    private static final int MAX_CIRCLES = 30;
    private static final double MIN_RADIUS = 8, MAX_RADIUS = 40;
    private static final double MIN_MASS = 0.1, MAX_MASS = 1000;
    private static final double MAX_VELOCITY = 300;

    private static final Color[] COLORS = {
        new Color(80, 160, 255), new Color(255, 140, 60), new Color(120, 220, 120)
    };

    private boolean running;
    private final Random random = new Random();
    private final List<Circle> shapes = new ArrayList<>();
    private final List<Circle> initialShapes = new ArrayList<>();
    private final JPanel view = new JPanel(new BorderLayout());

    private final JTextField radiusField = new JTextField("18", 4);
    private final JTextField massField = new JTextField("1", 4);
    private final JTextField vxField = new JTextField("100", 4);
    private final JTextField vyField = new JTextField("60", 4);
    private final JButton addButton = new JButton("Add");
    private final JButton randomButton = new JButton("Add Random");
    private final JButton removeButton = new JButton("Remove Selected");
    private final JButton clearButton = new JButton("Clear");
    private final JComboBox<String> circleBox = new JComboBox<>();
    private final JLabel stats = new JLabel();

    public TwoDCollision() {
        setBackground(Color.BLACK);
        view.add(build2DControls(), BorderLayout.NORTH);
        view.add(stats, BorderLayout.SOUTH);
        view.add(this, BorderLayout.CENTER);
        reset();
    }

    @Override
    public JComponent getView() {
        return view;
    }

    @Override
    public void start() {
        if (running || shapes.isEmpty()) return;
        running = true;
        setPickersEnabled(false); // settings can only be chosen before the run
        super.start();
    }

    @Override
    public void stop() {
        super.stop();
        running = false;
        setPickersEnabled(true);
    }

    @Override
    protected void step(double dt) {
        step2D(dt);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (!prepare2DView(g2)) {
            g2.dispose();
            return;
        }
        for (Circle s : shapes) {
            s.draw(g2);
        }
        drawSelection(g2);
        g2.dispose();
    }

    @Override
    public void reset() {
        stop();
        shapes.clear();
        for (Circle c : initialShapes){

            shapes.add(copyCircle(c));
        }
        refreshScene();
    }

    private void setPickersEnabled(boolean enabled) {
        radiusField.setEnabled(enabled);
        massField.setEnabled(enabled);
        vxField.setEnabled(enabled);
        vyField.setEnabled(enabled);
        addButton.setEnabled(enabled);
        randomButton.setEnabled(enabled);
        removeButton.setEnabled(enabled && !shapes.isEmpty());
        clearButton.setEnabled(enabled && !shapes.isEmpty());
        circleBox.setEnabled(!shapes.isEmpty());
    }

    private JPanel build2DControls() {
        JPanel controls = new JPanel(new GridLayout(2, 1));
        JPanel fields = new JPanel(new FlowLayout());
        fields.add(new JLabel("Radius (px):"));
        fields.add(radiusField);
        fields.add(new JLabel("Mass (kg):"));
        fields.add(massField);
        fields.add(new JLabel("Vx (px/s):"));
        fields.add(vxField);
        fields.add(new JLabel("Vy (px/s):"));
        fields.add(vyField);

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(addButton);
        buttons.add(randomButton);
        circleBox.setPreferredSize(new Dimension(155, 25));
        buttons.add(circleBox);
        buttons.add(removeButton);
        buttons.add(clearButton);
        controls.add(fields);
        controls.add(buttons);

        addButton.addActionListener(e -> addCircle(false));
        randomButton.addActionListener(e -> addCircle(true));
        removeButton.addActionListener(e -> removeSelected());
        clearButton.addActionListener(e -> {
            if (running) return;
            shapes.clear();
            saveSetup();
            refreshScene();
        });
        circleBox.addActionListener(e -> repaint());
        return controls;
    }

    private double readNumber(JTextField field, String name,
                              double min, double max) {
        double value;
        try {
            value = Double.parseDouble(field.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(name + " must be a number.");
        }
        if (!Double.isFinite(value) || value < min || value > max) {
            throw new IllegalArgumentException(
                name + " must be between " + min + " and " + max + ".");
        }
        return value;
    }

    private void addCircle(boolean randomValues) {
        if (running) return;
        if (shapes.size() >= MAX_CIRCLES) {
            showError("The limit is " + MAX_CIRCLES + " circles.");
            return;
        }
        try {
            double radius = randomValues ? 8 + random.nextDouble() * 17
                : readNumber(radiusField, "Radius", MIN_RADIUS, MAX_RADIUS);
            double mass = randomValues ? 0.5 + random.nextDouble() * 4.5
                : readNumber(massField, "Mass", MIN_MASS, MAX_MASS);
            double vx = randomValues ? random.nextDouble() * 400 - 200
                : readNumber(vxField, "Vx", -MAX_VELOCITY, MAX_VELOCITY);
            double vy = randomValues ? random.nextDouble() * 400 - 200
                : readNumber(vyField, "Vy", -MAX_VELOCITY, MAX_VELOCITY);

            for (int attempt = 0; attempt < 1000; attempt++) {
                double x = radius + random.nextDouble() * (BOX_SIZE - 2 * radius);
                double y = radius + random.nextDouble() * (BOX_SIZE - 2 * radius);
                boolean free = true;
                for (Circle c : shapes) {
                    if (Math.hypot(x - c.getX(), y - c.getY())
                            < radius + c.getRadius() + 1) {
                        free = false;
                        break;
                    }
                }
                if (!free) continue;
                Circle c = new Circle(x, y, vx, vy, mass, radius,
                    COLORS[shapes.size() % COLORS.length]);
                c.setRestitution(1);
                c.setRestSpeed(0);
                shapes.add(c);
                saveSetup();
                refreshScene();
                circleBox.setSelectedIndex(shapes.size() - 1);
                return;
            }
            showError("Could not find a free position. Try a smaller radius.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(view, message, "Invalid input",
                                      JOptionPane.WARNING_MESSAGE);
    }

    private void removeSelected() {
        if (running) return;
        int index = circleBox.getSelectedIndex();
        if (index < 0) return;
        shapes.remove(index);
        saveSetup();
        refreshScene();
    }

    private Circle copyCircle(Circle c) {
        Circle copy = new Circle(c.getX(), c.getY(), c.getVx(), c.getVy(),
            c.getMass(), c.getRadius(), c.getColor());
        copy.setRestitution(c.getRestitution());
        copy.setRestSpeed(c.getRestSpeed());
        return copy;
    }

    private void saveSetup() {
        initialShapes.clear();
        for (Circle c : shapes) initialShapes.add(copyCircle(c));
    }

    private void refreshScene() {
        circleBox.removeAllItems();
        for (int i = 0; i < shapes.size(); i++) {
            circleBox.addItem("Circle " + (i + 1));
        }
        setPickersEnabled(!running);
        updateStats();
        repaint();
    }

    private void updateStats() {
        double energy = 0;
        for (Circle c : shapes) {
            double vx = c.getVx() / PIXELS_PER_METER;
            double vy = c.getVy() / PIXELS_PER_METER;
            energy += 0.5 * c.getMass() * (vx * vx + vy * vy);
        }
        stats.setText(String.format("Objects: %d    Kinetic energy: %.3f J",
                                   shapes.size(), energy));
    }

    private void step2D(double dt) {
        double minRadius = MAX_RADIUS, maxSpeed = 0;
        for (Circle c : shapes) {
            minRadius = Math.min(minRadius, c.getRadius());
            maxSpeed = Math.max(maxSpeed, Math.hypot(c.getVx(), c.getVy()));
        }
        int divisions = Math.max(1, (int)Math.ceil(maxSpeed * dt / (minRadius / 4)));
        double h = dt / divisions;
        for (int k = 0; k < divisions; k++) {
            for (Circle c : shapes) {
                c.move(h);
                c.collideWithBox(0, BOX_SIZE, 0, BOX_SIZE);
            }
            for (int i = 0; i < shapes.size(); i++) {
                for (int j = i + 1; j < shapes.size(); j++) {
                    shapes.get(i).collideWith(shapes.get(j));
                }
            }
            // Circle separation can push a circle across a wall.
            for (Circle c : shapes) c.collideWithBox(0, BOX_SIZE, 0, BOX_SIZE);
        }
        updateStats();
    }

    private boolean prepare2DView(Graphics2D g2) {
        // Scale the fixed square arena without changing circle positions.
        double side = Math.min(getWidth(), getHeight()) - 20.0;
        if (side <= 0) return false;
        g2.translate((getWidth() - side) / 2, (getHeight() - side) / 2);
        g2.scale(side / BOX_SIZE, side / BOX_SIZE);
        g2.setColor(Color.WHITE);
        g2.drawRect(0, 0, (int)BOX_SIZE, (int)BOX_SIZE);
        return true;
    }

    private void drawSelection(Graphics2D g2) {
        int selected = circleBox.getSelectedIndex();
        if (selected < 0 || selected >= shapes.size()) return;
        Circle c = shapes.get(selected);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2));
        g2.draw(new java.awt.geom.Ellipse2D.Double(c.left(), c.top(),
                                                 c.getSize(), c.getSize()));
    }
}