import javax.swing.*;
/*
Parent class for each of the simulations since we want the FRAME_MS, substeps, and the Timer to be shared/consistent
accross all of the simulations
*/
public abstract class SimulationPanel extends JPanel implements Simulation {
    protected static final int FRAME_MS = 16;
    private static final int SUBSTEPS = 20;

    private final Timer timer;

    public SimulationPanel(){
        timer = new Timer(FRAME_MS, e -> {
            double dt = FRAME_MS / 1000.0;
            for (int i = 0; i < SUBSTEPS; i++){
                step(dt / SUBSTEPS);
            }
            repaint();
        });
    }

    protected abstract void step(double dt);

    @Override
    public void start(){
        timer.start();
    }

    @Override
    public void stop(){
        timer.stop();
    }

    @Override
    public JComponent getView(){
        return this;
    }
}