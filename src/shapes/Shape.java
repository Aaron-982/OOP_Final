package shapes;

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
    protected double restitution = 0.6;
    protected Color color;
    protected double rest_speed = REST_SPEED;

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

    /** Overall size in px: diameter for a circle, side length for a square. */
    // size is derived from radius in circle
    public abstract double getSize();
    public abstract void setSize(double size); 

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

    /** Bounce off the inside of a rectangular box, losing energy according to this shape's restitution. */
    public void collideWithBox(double minX, double maxX, double minY, double maxY){
        if (left() < minX)   { setLeft(minX);    if (vx < 0) vx = bounce(vx, restitution); }
        if (right() > maxX)  { setRight(maxX);   if (vx > 0) vx = bounce(vx, restitution); }
        if (top() < minY)    { setTop(minY);     if (vy < 0) vy = bounce(vy, restitution); }
        if (bottom() > maxY) { setBottom(maxY);  if (vy > 0) vy = bounce(vy, restitution); }
    }

    /** Reverse a velocity component; slow impacts lose all their bounce so shapes can come to rest. */
    private double bounce(double v, double restitution){
        return -v * (Math.abs(v) < rest_speed ? 0 : restitution);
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
    public double getRestitution(){
        return restitution;
    }
    public Color getColor(){
        return color;
    }

    public double getRestSpeed(){
        return rest_speed;
    }

    public void setMass(double mass){
        this.mass = mass;
    }
    /** 1 = perfectly elastic, 0 = no bounce. */
    public void setRestitution(double restitution){
        this.restitution = Math.max(0, Math.min(1, restitution));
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

    public void setRestSpeed(double rest_speed){

        if (!Double.isFinite(rest_speed) || rest_speed < 0){

            throw new IllegalArgumentException(
                "Resting speed most be non-negative."
            );
        }
        
        this.rest_speed = rest_speed;
    }
}
