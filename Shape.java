import java.awt.*;

/**
 * Base class for a body in a simulation. Position (x, y) is the centre.
 * Screen coordinates: y grows downward.
 *
 * Subclasses supply only their own geometry (bounds, drawing); box-wall collision response is
 * written once here. Shape-vs-shape collision is shape-specific (see Circle.collideWith).
 */
public abstract class Shape {
    /** Impacts slower than this (px/s) don't bounce, so resting shapes settle instead of jittering. */
    protected static final double REST_SPEED = 30;

    protected double x, y;
    protected double vx, vy;
    protected double mass;
    protected Color color;

    public Shape(double x, double y, double vx, double vy, double mass, Color color){
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.mass = mass;
        this.color = color;
    }

    public void move(double dt){
        x += vx * dt;
        y += vy * dt;
    }

    public abstract void draw(Graphics2D g);

    // ---- Shape-specific geometry: each subclass supplies its own ----

    /** Axis-aligned bounds. Screen coordinates: y grows downward. */
    public abstract double left();
    public abstract double right();
    public abstract double top();
    public abstract double bottom();

    public void setLeft(double l)   { x += l - left(); }
    public void setRight(double r)  { x += r - right(); }
    public void setTop(double t)    { y += t - top(); }
    public void setBottom(double b) { y += b - bottom(); }

    // ---- Shared physics ----

    /** Constant acceleration (e.g. gravity) applied over dt seconds. */
    public void accelerate(double ax, double ay, double dt){
        vx += ax * dt;
        vy += ay * dt;
    }

    /**
     * Bounce off the inside of a rectangular box.
     * restitution: 1 = perfectly elastic, 0 = no bounce.
     */
    public void collideWithBox(double minX, double maxX, double minY, double maxY, double restitution){
        if (left() < minX)   { setLeft(minX);    if (vx < 0) vx = bounce(vx, restitution); }
        if (right() > maxX)  { setRight(maxX);   if (vx > 0) vx = bounce(vx, restitution); }
        if (top() < minY)    { setTop(minY);     if (vy < 0) vy = bounce(vy, restitution); }
        if (bottom() > maxY) { setBottom(maxY);  if (vy > 0) vy = bounce(vy, restitution); }
    }

    /** Reverse a velocity component; slow impacts lose all their bounce so shapes can come to rest. */
    private static double bounce(double v, double restitution){
        return -v * (Math.abs(v) < REST_SPEED ? 0 : restitution);
    }

    public double getX(){
        return x;
    }
    public double getY(){
        return y;
    }
    public double getVx(){
        return vx;
    }
    public double getVy(){
        return vy;
    }
    public double getMass(){
        return mass;
    }
    public Color getColor(){
        return color;
    }

    public void setX(double x){
        this.x = x;
    }
    public void setY(double y){
        this.y = y;
    }
    public void setVx(double vx){
        this.vx = vx;
    }
    public void setVy(double vy){
        this.vy = vy;
    }
}
