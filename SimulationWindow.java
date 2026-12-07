import javax.swing.*;
import java.awt.*;

public class SimulationWindow extends JFrame {
    private JButton btnStart;
    private JButton btnReset;
    private JButton btnClose;
    private final Simulation simulation;

    public SimulationWindow(String mode, Simulation simulation) {
        this.simulation = simulation;
        setTitle(mode);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // getView returns a JComponent (Panel, label) to display
        // this is the principal simulation display
        add(simulation.getView(), BorderLayout.CENTER);

        btnStart = new JButton("Start");
        btnReset = new JButton("Reset");
        btnClose = new JButton("Close");

        JPanel controls = new JPanel(new FlowLayout());
        controls.add(btnStart);
        controls.add(btnReset);
        controls.add(btnClose);
        add(controls, BorderLayout.SOUTH);

        btnStart.addActionListener(e -> simulation.start());
        btnReset.addActionListener(e -> simulation.reset());
        btnClose.addActionListener(e -> dispose());

        setSize(800, 500);
        setLocationRelativeTo(null);
    }

    // this is just a placeholder with what is needed for the Panel display 
    // pls get rid once you're done using it (or keep it but swap it out in Main.openSimulation())
    public static Simulation placeholder(String mode) {
        return new Simulation() {
            private final JLabel label =
                new JLabel(mode + " simulation goes here", SwingConstants.CENTER);
            public void start() { System.out.println(mode + ": start"); }
            public void stop() {}
            public void reset() { System.out.println(mode + ": reset"); }
            public JComponent getView() { return label; }
        };
    }

    @Override
    public void dispose() {
        simulation.stop(); // don't leave the Timer running after the window closes
        super.dispose();
    }
}
