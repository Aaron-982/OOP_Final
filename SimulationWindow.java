import javax.swing.*;
import java.awt.*;

public class SimulationWindow extends JFrame {
    private JButton btnStart;
    private JButton btnReset;
    private JButton btnClose;

    public SimulationWindow(String mode) {
        setTitle(mode);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JLabel placeholder = new JLabel(mode + " simulation goes here", SwingConstants.CENTER);
        add(placeholder, BorderLayout.CENTER);

        btnStart = new JButton("Start");
        btnReset = new JButton("Reset");
        btnClose = new JButton("Close");

        JPanel controls = new JPanel(new FlowLayout());
        controls.add(btnStart);
        controls.add(btnReset);
        controls.add(btnClose);
        add(controls, BorderLayout.SOUTH);

        btnStart.addActionListener(e -> System.out.println(mode + ": start"));
        btnReset.addActionListener(e -> System.out.println(mode + ": reset"));
        btnClose.addActionListener(e -> dispose());

        setSize(800, 500);
        setLocationRelativeTo(null);
    }
}
