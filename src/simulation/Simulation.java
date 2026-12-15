package simulation;

import javax.swing.*;

/** Base class for anything that can be hosted inside a SimulationWindow. Owns the frame timer. */
public abstract class Simulation extends JPanel {
    protected static final int FRAME_MS = 16; // ~60 fps
    protected static final int SUBSTEPS = 10;

    private final Timer timer = new Timer(FRAME_MS, e -> {
        double dt = FRAME_MS / 1000.0;
        for (int i = 0; i < SUBSTEPS; i++){
            step(dt / SUBSTEPS);
        }
        repaint();
    });

    /** Advance the simulation by dt seconds. */
    //step is used to edvance the positions of the objects without actually calling repaint in order to reduce load
    protected abstract void step(double dt);

    public abstract void reset();

    public void start() { timer.start(); }
    public void stop()  { timer.stop(); }
    
    public boolean isRunning(){
        return timer.isRunning();
    }

    /** The Swing component the window should display. */
    public JComponent getView() { return this; }
}
