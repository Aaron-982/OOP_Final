import java.awt.*;

/** Isosceles triangle, apex up at angle 0. (x, y) is the centroid. */
public class Triangle extends Polygon {
    private final double base, height;

    public Triangle(double x, double y, double vx, double vy, double mass, double base, double height, Color color) {
        super(x, y, vx, vy, mass, color, corners(base, height));
        this.base = base;
        this.height = height;
    }

    // The centroid sits 1/3 of the height above the base.
    private static double[][] corners(double base, double height) {
        return new double[][]{{0, -2 * height / 3}, {base / 2, height / 3}, {-base / 2, height / 3}};
    }

    public double getBase()   { return base; }
    public double getHeight() { return height; }

    @Override public double momentOfInertia() {
        // Polar moment about the centroid: m(a^2 + b^2 + c^2) / 36
        double side2 = height * height + base * base / 4;
        return mass * (base * base + 2 * side2) / 36;
    }
}
