package shapes;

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
    public boolean collideWith(Circle other) {
        if (other == this) return false;

        double dx = other.x - x;
        double dy = other.y - y;
        double distance = Math.hypot(dx, dy);
        double depth = radius + other.radius - distance;

        if (depth <= 0) return false;

        double nx;
        double ny;

        if (distance > 0) {
            nx = dx / distance;
            ny = dy / distance;

        } else {
            
            double rx = vx - other.vx;
            double ry = vy - other.vy;
            double speed = Math.hypot(rx, ry);

            nx = speed > 0 ? rx / speed : 1;
            ny = speed > 0 ? ry / speed : 0;
        }

        double ima = 1 / mass;
        double imb = 1 / other.mass;
        double inverseMass = ima + imb;

        x -= nx * depth * ima / inverseMass;
        y -= ny * depth * ima / inverseMass;
        other.x += nx * depth * imb / inverseMass;
        other.y += ny * depth * imb / inverseMass;

        double normalVelocity =
            (other.vx - vx) * nx + (other.vy - vy) * ny;

        if (normalVelocity >= 0) return true;

        double cutoff = Math.max(rest_speed, other.rest_speed);
        double e = -normalVelocity < cutoff
            ? 0
            : Math.min(restitution, other.restitution);

        double impulse = -(1 + e) * normalVelocity / inverseMass;

        vx -= impulse * nx * ima;
        vy -= impulse * ny * ima;
        other.vx += impulse * nx * imb;
        other.vy += impulse * ny * imb;

        return true;
    }

    @Override
    public void draw(Graphics2D g) {
        g.setColor(color);
        g.fill(new Ellipse2D.Double(x - radius, y - radius, 2 * radius, 2 * radius));
    }
}
