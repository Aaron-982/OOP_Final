import javax.swing.*;
import java.awt.*;

/**
 * 1D collision simulation: two squares slide along the floor of a box
 * and bounce elastically off each other and the left/right walls.
 */
public class OneDCollision extends JPanel implements Simulation {
    private static final int FRAME_MS = 16;
    private static final int SUBSTEPS = 20;   
    private static final int MARGIN = 40;     

    private final Timer timer;

    private Square squareA;   // left square
    private Square squareB;   // right square
    private int collisions;

    public OneDCollision(){
        setBackground(Color.WHITE);
        timer = new Timer(FRAME_MS, e -> {
            double dt = FRAME_MS / 1000.0;
            for (int i = 0; i < SUBSTEPS; i++){
                step(dt / SUBSTEPS);
            }
            repaint();
        });
        reset();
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

    private void step(double dt){//updates the squares position, velocity, etc
        if (getWidth() == 0) return;

        squareA.move(dt);
        squareB.move(dt);

        if (squareA.right() >= squareB.left() && squareA.getVx() > squareB.getVx()){
            double m1 = squareA.getMass(), m2 = squareB.getMass();
            double v1 = squareA.getVx(),   v2 = squareB.getVx();
            squareA.setVx(((m1 - m2) * v1 + 2 * m2 * v2) / (m1 + m2));
            squareB.setVx(((m2 - m1) * v2 + 2 * m1 * v1) / (m1 + m2));
            squareA.setX(squareB.left() - squareA.getSize());
            collisions++;
        }

        //left wall
        if (squareA.left() <= leftWall() && squareA.getVx() < 0){
            squareA.setX(leftWall());
            squareA.setVx(-squareA.getVx());
            collisions++;
        }

        //right wall
        if (squareB.right() >= rightWall() && squareB.getVx() > 0){
            squareB.setX(rightWall() - squareB.getSize());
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

        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(3));
        g2.drawLine(left, MARGIN, left, floor);
        g2.drawLine(right, MARGIN, right, floor);
        g2.drawLine(left, floor, right, floor);

        squareA.setFloor(floor);
        squareB.setFloor(floor);
        squareA.draw(g2);
        squareB.draw(g2);

        g2.setColor(Color.BLACK);
        g2.drawString("Collisions: " + collisions, left + 10, MARGIN + 20);
    }

    @Override
    public void start(){
        timer.start();
    }
    @Override
    public void stop(){
        timer.stop();
    }

    @Override
    public void reset(){
        timer.stop();
        squareA = new Square(150, 0, 200, 1, 50, new Color(80, 160, 255));
        squareB = new Square(500, 0, -120, 3, 80, new Color(255, 140, 60));
        collisions = 0;
        repaint();
    }

    @Override
    public JComponent getView(){
        return this;
    }
}