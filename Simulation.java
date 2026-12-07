import javax.swing.JComponent;

/** Anything that can be hosted inside a SimulationWindow. */
public interface Simulation {
    void start();
    void stop();
    void reset();

    /** The Swing component the window should display. */
    JComponent getView();
}
