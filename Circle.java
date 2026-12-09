import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.List;

public class Circle extends Shape {
    private final double radius;

    /** (x, y) is the centre of the circle. */
    public Circle(double x, double y, double vx, double vy, double mass, double radius, Color color) {
        super(x, y, vx, vy, mass, color);
        this.radius = radius;
    }

    public double getRadius(){
        return radius;
    }

    @Override public double momentOfInertia(){ return 0.5 * mass * radius * radius; }
    @Override public double boundingRadius() { return radius; }

    @Override
    public double[] project(double dx, double dy) {
        double c = x * dx + y * dy;
        return new double[]{c - radius, c + radius};
    }

    @Override
    public List<double[]> candidatePoints(double dx, double dy) {
        List<double[]> pts = new ArrayList<>();
        pts.add(new double[]{x + dx * radius, y + dy * radius});   // the one point facing that way
        return pts;
    }

    @Override
    public void draw(Graphics2D g) {
        g.setColor(color);
        g.fill(new Ellipse2D.Double(x - radius, y - radius, 2 * radius, 2 * radius));
        // A spoke makes the rotation visible
        g.setColor(Color.BLACK);
        g.drawLine((int) x, (int) y,
                   (int) (x + radius * Math.cos(angle)), (int) (y + radius * Math.sin(angle)));
    }
}
