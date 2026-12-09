import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Base class for a rigid body in a simulation. Position (x, y) is the centre of mass.
 * Screen coordinates: y grows downward, positive angle turns clockwise.
 *
 * Subclasses supply only their own geometry (area, inertia, support points, drawing);
 * collision detection and response are written once here against that geometry.
 */
public abstract class Shape {
    /** Impacts slower than this (px/s) don't bounce, so resting shapes settle instead of jittering. */
    private static final double REST_SPEED = 30;
    /** Contact points within this many px of the deepest one are all treated as touching. */
    private static final double CONTACT_SLOP = 1.0;

    protected double x, y;
    protected double vx, vy;
    protected double angle, omega;   // radians, radians/s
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
        angle += omega * dt;
    }

    public abstract void draw(Graphics2D g);

    // ---- Shape-specific geometry: each subclass supplies its own ----

    /** Moment of inertia about the centre of mass. */
    public abstract double momentOfInertia();

    /** Radius of the smallest circle centred on (x, y) that contains the shape. */
    public abstract double boundingRadius();

    /** {min, max} of the shape's extent along the unit direction (dx, dy). */
    public abstract double[] project(double dx, double dy);

    /** World-space points of the shape that can touch something in unit direction (dx, dy). */
    public abstract List<double[]> candidatePoints(double dx, double dy);

    // ---- Bounds follow from the (rotated) geometry ----

    public double left()   { return project(1, 0)[0]; }
    public double right()  { return project(1, 0)[1]; }
    public double top()    { return project(0, 1)[0]; }
    public double bottom() { return project(0, 1)[1]; }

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

    private double invMass()    { return 1 / mass; }
    private double invInertia() { return 1 / momentOfInertia(); }

    /**
     * Bounce off the inside of a rectangular box. A wall is a plane with outward normal n
     * (pointing out of the box); points of the shape past it are in contact.
     * restitution: 1 = perfectly elastic. friction: Coulomb coefficient, makes shapes spin and roll.
     */
    public void collideWithBox(double minX, double maxX, double minY, double maxY,
                               double restitution, double friction){
        collideWithWall( 0,  1,  maxY, restitution, friction); // floor
        collideWithWall(-1,  0, -minX, restitution, friction); // left
        collideWithWall( 1,  0,  maxX, restitution, friction); // right
        collideWithWall( 0, -1, -minY, restitution, friction); // ceiling
    }

    private void collideWithWall(double nx, double ny, double d, double e, double mu){
        List<double[]> points = candidatePoints(nx, ny);
        double maxDepth = 0;
        for (double[] p : points){
            maxDepth = Math.max(maxDepth, p[0] * nx + p[1] * ny - d);
        }
        if (maxDepth <= 0) return;

        List<double[]> touching = new ArrayList<>();
        for (double[] p : points){
            if (p[0] * nx + p[1] * ny - d > maxDepth - CONTACT_SLOP) touching.add(p);
        }
        x -= nx * maxDepth;   // push back inside (contact points shift with the centre)
        y -= ny * maxDepth;
        for (double[] p : touching){
            impulse(this, null, p[0], p[1], nx, ny, e, mu);
        }
    }

    /**
     * Collide with another shape, treating both as circles of their bounding radius. Exact for
     * circles, approximate for squares and triangles (their corners poke past the circle).
     * Returns true if they were touching.
     */
    public boolean collideWith(Shape o, double e, double mu){
        double dx = o.x - x, dy = o.y - y;
        double dist = Math.hypot(dx, dy);
        double ra = boundingRadius(), depth = ra + o.boundingRadius() - dist;
        if (depth <= 0 || dist == 0) return false;

        double nx = dx / dist, ny = dy / dist;   // from this toward o

        // Separate in proportion to inverse mass, then bounce at the touching point
        double ima = invMass(), imb = o.invMass();
        x -= nx * depth * ima / (ima + imb);
        y -= ny * depth * ima / (ima + imb);
        o.x += nx * depth * imb / (ima + imb);
        o.y += ny * depth * imb / (ima + imb);
        impulse(this, o, x + nx * ra, y + ny * ra, nx, ny, e, mu);
        return true;
    }

    /**
     * Impulse at contact point p with unit normal n pointing from a toward b (b == null: immovable
     * wall). Normal impulse gives the bounce; tangential (friction) impulse gives the spin.
     */
    private static void impulse(Shape a, Shape b, double px, double py,
                                double nx, double ny, double e, double mu){
        double rax = px - a.x, ray = py - a.y;
        double rbx = b == null ? 0 : px - b.x, rby = b == null ? 0 : py - b.y;
        double ima = a.invMass(), iia = a.invInertia();
        double imb = b == null ? 0 : b.invMass(), iib = b == null ? 0 : b.invInertia();

        double[] rv = relativeVelocity(a, b, rax, ray, rbx, rby);
        double vn = rv[0] * nx + rv[1] * ny;
        if (vn >= 0) return;                      // already separating
        if (-vn < REST_SPEED) e = 0;

        double ca = rax * ny - ray * nx, cb = rbx * ny - rby * nx;
        double j = -(1 + e) * vn / (ima + imb + ca * ca * iia + cb * cb * iib);
        apply(a, b, rax, ray, rbx, rby, j * nx, j * ny);

        // Friction along the contact tangent, capped by Coulomb's law
        rv = relativeVelocity(a, b, rax, ray, rbx, rby);
        double tx = rv[0] - (rv[0] * nx + rv[1] * ny) * nx;
        double ty = rv[1] - (rv[0] * nx + rv[1] * ny) * ny;
        double len = Math.hypot(tx, ty);
        if (len < 1e-9) return;
        tx /= len;
        ty /= len;
        double cat = rax * ty - ray * tx, cbt = rbx * ty - rby * tx;
        double jt = -(rv[0] * tx + rv[1] * ty) / (ima + imb + cat * cat * iia + cbt * cbt * iib);
        jt = Math.max(-mu * j, Math.min(mu * j, jt));
        apply(a, b, rax, ray, rbx, rby, jt * tx, jt * ty);
    }

    /** Velocity of b relative to a at the contact point (includes spin: v + omega x r). */
    private static double[] relativeVelocity(Shape a, Shape b,
                                             double rax, double ray, double rbx, double rby){
        double vax = a.vx - a.omega * ray, vay = a.vy + a.omega * rax;
        double vbx = 0, vby = 0;
        if (b != null){
            vbx = b.vx - b.omega * rby;
            vby = b.vy + b.omega * rbx;
        }
        return new double[]{vbx - vax, vby - vay};
    }

    /** Apply impulse (jx, jy) to b and the opposite to a, updating velocity and spin. */
    private static void apply(Shape a, Shape b, double rax, double ray,
                              double rbx, double rby, double jx, double jy){
        a.vx -= jx * a.invMass();
        a.vy -= jy * a.invMass();
        a.omega -= (rax * jy - ray * jx) * a.invInertia();
        if (b != null){
            b.vx += jx * b.invMass();
            b.vy += jy * b.invMass();
            b.omega += (rbx * jy - rby * jx) * b.invInertia();
        }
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
    public double getAngle(){
        return angle;
    }
    public double getOmega(){
        return omega;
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
    public void setAngle(double angle){
        this.angle = angle;
    }
    public void setOmega(double omega){
        this.omega = omega;
    }
}
