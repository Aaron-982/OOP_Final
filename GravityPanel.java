import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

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
    
    private static final double BOX_SIZE = 360;
    private static final int MAX_CIRCLES = 30;
    private static final double MIN_RADIUS = 8, MAX_RADIUS = 40;
    private static final double MIN_MASS = 0.1, MAX_MASS = 1000;
    private static final double MAX_VELOCITY = 300;

    // Starting values of the three circles: x, y, vx, vy, mass, radius.
    private static final double[][] START = {
        {200, 80,  60, 0, 1, 25},
        {400, 80, -40, 0, 2, 35},
        {600, 80,  30, 0, 3, 45},
    };
    private static final Color[] COLORS = {
        new Color(80, 160, 255), new Color(255, 140, 60), new Color(120, 220, 120)
    };

    private final boolean gravityMode;
    private boolean running;
    private final Random random = new Random();
    private final List<Circle> initialShapes = new ArrayList<>();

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

    // 2D controls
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


    public GravityPanel(){

        this(true);
    }

    public GravityPanel(boolean gravityMode) {
        this.gravityMode = gravityMode;
        setBackground(Color.BLACK);

        if(gravityMode){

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
        }

        else{

            view.add(build2DControls(), BorderLayout.NORTH);
           view.add(stats, BorderLayout.SOUTH);
        }

        view.add(this, BorderLayout.CENTER);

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
        if (!gravityMode && (running || shapes.isEmpty())) return;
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

        if (!gravityMode) {
           step2D(dt);
           return;
       }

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

        if (!gravityMode && !prepare2DView(g2)) {
           g2.dispose();
           return;
       }

        for (Circle s : shapes) {
            s.draw(g2);
        }

        if (!gravityMode) drawSelection(g2);
       g2.dispose();
    }

    @Override
    public void reset() {
        stop();
        setPickersEnabled(true);
        shapes.clear();

        if(!gravityMode){

            for (Circle c : initialShapes){

                shapes.add(copyCircle(c));
            }
            refreshScene();
            return;
        }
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

        if (!gravityMode) {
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
        if (gravityMode) return;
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
