import java.awt.*;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;

/**
 * A convex polygon defined by vertices relative to its centre of mass. Squares and triangles
 * only describe their corners (and their own area and inertia); rotation, bounds and the
 * collision geometry live here.
 */
public abstract class Polygon extends Shape {
    private final double[][] local;   // corners relative to the centre, unrotated

    protected Polygon(double x, double y, double vx, double vy, double mass, Color color,
                      double[][] local) {
        super(x, y, vx, vy, mass, color);
        this.local = local;
    }

    /** Corners in world space, rotated by the current angle. */
    protected double[][] vertices() {
        double c = Math.cos(angle), s = Math.sin(angle);
        double[][] v = new double[local.length][];
        for (int i = 0; i < local.length; i++) {
            v[i] = new double[]{x + local[i][0] * c - local[i][1] * s,
                                y + local[i][0] * s + local[i][1] * c};
        }
        return v;
    }

    @Override
    public double boundingRadius() {
        double r = 0;
        for (double[] p : local) r = Math.max(r, Math.hypot(p[0], p[1]));
        return r;
    }

    @Override
    public double[] project(double dx, double dy) {
        double min = Double.MAX_VALUE, max = -Double.MAX_VALUE;
        for (double[] p : vertices()) {
            double d = p[0] * dx + p[1] * dy;
            min = Math.min(min, d);
            max = Math.max(max, d);
        }
        return new double[]{min, max};
    }

    @Override
    public List<double[]> candidatePoints(double dx, double dy) {
        List<double[]> pts = new ArrayList<>();
        for (double[] p : vertices()) pts.add(p);
        return pts;
    }

    @Override
    public void draw(Graphics2D g) {
        double[][] v = vertices();
        Path2D.Double path = new Path2D.Double();
        path.moveTo(v[0][0], v[0][1]);
        for (int i = 1; i < v.length; i++) path.lineTo(v[i][0], v[i][1]);
        path.closePath();
        g.setColor(color);
        g.fill(path);
    }
}
