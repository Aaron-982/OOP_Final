import java.awt.*;
import java.awt.geom.Ellipse2D;

public class Circle extends Shape {
    private double radius;

    /** (x, y) is the centre of the circle. */
    public Circle(double x, double y, double vx, double vy, double mass, double radius, Color color) {
        super(x, y, vx, vy, mass, color);
        this.radius = radius;
    }

    public double getRadius(){
        return radius;
    }

    public void setRadius(double radius){
        this.radius = radius;
    }

    @Override public double getSize()           { return 2 * radius; }
    @Override public void setSize(double size)  { setRadius(size / 2); }

    @Override public double left()   { return x - radius; }
    @Override public double right()  { return x + radius; }
    @Override public double top()    { return y - radius; }
    @Override public double bottom() { return y + radius; }

    /**
     * Collide with another circle: push apart in proportion to inverse mass, then bounce along
     * the line between the centres. The bounce uses the lower of the two restitutions.
     * Returns true if they were touching.
     */
    public boolean collideWith(Circle o) {
        double dx = o.x - x, dy = o.y - y;
        double dist = Math.hypot(dx, dy);
        double depth = radius + o.radius - dist;
        if (depth <= 0 || dist == 0) return false;

        double nx = dx / dist, ny = dy / dist;   // from this toward o
        double ima = 1 / mass, imb = 1 / o.mass;

        x -= nx * depth * ima / (ima + imb);
        y -= ny * depth * ima / (ima + imb);
        o.x += nx * depth * imb / (ima + imb);
        o.y += ny * depth * imb / (ima + imb);

        double vn = (o.vx - vx) * nx + (o.vy - vy) * ny;   // < 0 means approaching
        if (vn >= 0) return true;
        double e = -vn < REST_SPEED ? 0 : Math.min(restitution, o.restitution);
        double j = -(1 + e) * vn / (ima + imb);
        vx -= j * nx * ima;
        vy -= j * ny * ima;
        o.vx += j * nx * imb;
        o.vy += j * ny * imb;
        return true;
    }

    @Override
    public void draw(Graphics2D g) {
        g.setColor(color);
        g.fill(new Ellipse2D.Double(x - radius, y - radius, 2 * radius, 2 * radius));
    }
}
