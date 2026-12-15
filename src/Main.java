import javax.swing.*;
import simulation.*;
import java.awt.*;

public class Main extends JFrame {
    private JButton btnGravity;
    private JButton btn2D;
    private JButton btn1D;
    private JButton btnExit;

    public Main() {
        setTitle("Collision Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        btn1D = new JButton("1D Square Collisions");
        btn2D = new JButton("2D Circular Collisions");
        btnGravity = new JButton("Gravity");
        btnExit = new JButton("Exit");

        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 40, 20, 40));
        buttonPanel.add(btn1D);
        buttonPanel.add(btn2D);
        buttonPanel.add(btnGravity);

        buttonPanel.add(btnExit);
        add(buttonPanel, BorderLayout.CENTER);

        btn1D.addActionListener(e -> openSimulation("1D Square Collisions"));
        btn2D.addActionListener(e -> openSimulation("2D Circular Collisions"));
        btnGravity.addActionListener(e -> openSimulation("Gravity"));

        btnExit.addActionListener(e -> System.exit(0));

        setSize(350, 330);
        setLocationRelativeTo(null);
    }

    private void openSimulation(String mode) {
        Simulation sim;
        switch (mode) {
            case "Gravity":
                sim = new GravityPanel();
                break;
            case "1D Square Collisions":
                sim = new SquareCollision();
                break;
            case "2D Circular Collisions":
                sim = new TwoDCollision();
                break;
            default:
                sim = placeholder(mode);
        }
        new SimulationWindow(mode, sim).setVisible(true);
    }

    // this is just a placeholder with what is needed for the Panel display
    // pls get rid once every mode has a real simulation (and drop the default case in openSimulation())
    private static Simulation placeholder(String mode) {
        return new Simulation() {
            {
                setLayout(new BorderLayout());
                add(new JLabel(mode + " simulation goes here", SwingConstants.CENTER));
            }
            @Override protected void step(double dt) {}
            @Override public void start() { System.out.println(mode + ": start"); }
            @Override public void reset() { System.out.println(mode + ": reset"); }
        };
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}