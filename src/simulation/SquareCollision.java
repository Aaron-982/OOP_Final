package simulation;

import shapes.*;
import java.awt.*;
import javax.swing.*;

/**
 * 1D collision simulation: two squares slide along the floor of a box
 * and bounce elastically off each other and the left/right walls.
 */
public class SquareCollision extends Simulation {
    private static final int MARGIN = 40;     

    private Square squareA;   // left square
    private Square squareB;   // right square
    private int collisions;
    private static final double DEFAULT_MASS_A = 1;
    private static final double DEFAULT_VEL_A = 200;
    private static final double DEFAULT_MASS_B = 3;
    private static final double DEFAULT_VEL_B = 120; 

    private final JTextField txtMassA = new JTextField(String.valueOf(DEFAULT_MASS_A), 5);
    private final JTextField txtVelA  = new JTextField(String.valueOf(DEFAULT_VEL_A), 5);
    private final JTextField txtMassB = new JTextField(String.valueOf(DEFAULT_MASS_B), 5);
    private final JTextField txtVelB  = new JTextField(String.valueOf(DEFAULT_VEL_B), 5);
    private final JPanel inputPanel;

    private double massA = DEFAULT_MASS_A;
    private double velA = DEFAULT_VEL_A;
    private double massB = DEFAULT_MASS_B;
    private double velB = -DEFAULT_VEL_B;

    public SquareCollision(){
        setBackground(Color.WHITE);
        setLayout(new BorderLayout());
        inputPanel = buildInputPanel();
        add(inputPanel, BorderLayout.NORTH);
        reset();
    }

    private JPanel buildInputPanel(){
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));

        panel.add(new JLabel("Square A  mass:"));
        panel.add(txtMassA);
        panel.add(new JLabel("velocity:"));
        panel.add(txtVelA);

        panel.add(Box.createHorizontalStrut(20));

        panel.add(new JLabel("Square B  mass:"));
        panel.add(txtMassB);
        panel.add(new JLabel("velocity:"));
        panel.add(txtVelB);

        JButton btnApply = new JButton("Apply");
        btnApply.addActionListener(e -> reset());
        panel.add(btnApply);

        return panel;
    }

    private void readInputs(){
        try {
            double mA = Double.parseDouble(txtMassA.getText().trim());
            double vA = Double.parseDouble(txtVelA.getText().trim());
            double mB = Double.parseDouble(txtMassB.getText().trim());
            double vB = Double.parseDouble(txtVelB.getText().trim());

            if (mA <= 0 || mB <= 0){
                showError("Mass must be greater than 0.");
                return;
            }

            if (vB < 0){
                showError("Square B's speed must be 0 or more.");
                return;
            }

            massA = mA;
            velA = vA;
            massB = mB;
            velB = -vB;  
        } catch (NumberFormatException ex){
            showError("Please enter numbers only (for example 2 or -150).");
        }
    }

    private void showError(String message){
        JOptionPane.showMessageDialog(this, message, "Invalid input", JOptionPane.WARNING_MESSAGE);
        txtMassA.setText(String.valueOf(massA));
        txtVelA.setText(String.valueOf(velA));
        txtMassB.setText(String.valueOf(massB));
        txtVelB.setText(String.valueOf(-velB));
    }

    // Box edges
    private double leftWall(){
        return MARGIN;
    }
    private double rightWall(){
        return getWidth() - MARGIN;
    }
    private double floorY(){
        return getHeight() - MARGIN;
    }
    private double topY(){
        return inputPanel.getHeight() + MARGIN;
    }

    @Override
    protected void step(double dt){
        if (getWidth() == 0) return;

        squareA.move(dt);
        squareB.move(dt);

        if (squareA.right() >= squareB.left() && squareA.getVx() > squareB.getVx()){
            double m1 = squareA.getMass(), m2 = squareB.getMass();
            double v1 = squareA.getVx(),   v2 = squareB.getVx();
            squareA.setVx(((m1 - m2) * v1 + 2 * m2 * v2) / (m1 + m2));
            squareB.setVx(((m2 - m1) * v2 + 2 * m1 * v1) / (m1 + m2));
            squareA.setRight(squareB.left());
            collisions++;
        }

        //left wall
        if (squareA.left() <= leftWall() && squareA.getVx() < 0){
            squareA.setLeft(leftWall());
            squareA.setVx(-squareA.getVx());
            collisions++;
        }

        //right wall
        if (squareB.right() >= rightWall() && squareB.getVx() > 0){
            squareB.setRight(rightWall());
            squareB.setVx(-squareB.getVx());
            collisions++;
        }
    }

    @Override
    protected void paintComponent(Graphics g){//triggered on every repaint implictly
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int floor = (int) floorY();
        int left = (int) leftWall();
        int right = (int) rightWall();
        int top = (int) topY();

        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(3));
        g2.drawLine(left, top, left, floor);
        g2.drawLine(right, top, right, floor);  
        g2.drawLine(left, floor, right, floor);

        squareA.setBottom(floor);
        squareB.setBottom(floor);
        squareA.draw(g2);
        squareB.draw(g2);

        g2.setColor(Color.BLACK);
        g2.drawString("Collisions: " + collisions, left + 10, MARGIN + 20);
    }

    @Override
    public void reset(){
        stop();
        readInputs();
        squareA = new Square(150, 0, velA, 0, massA, 50, new Color(80, 160, 255));
        squareB = new Square(500, 0, velB, 0, massB, 50, new Color(255, 140, 60));
        collisions = 0;
        repaint();
    }
}