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

    @Override
    public void dispose() {
        simulation.stop(); // don't leave the Timer running after the window closes
        super.dispose();
    }
}
