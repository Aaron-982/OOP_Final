import java.awt.*;

public class Square extends Polygon {
    private final double size;

    /** (x, y) is the centre of the square. */
    public Square(double x, double y, double vx, double vy, double mass, double size, Color color) {
        super(x, y, vx, vy, mass, color, corners(size));
        this.size = size;
    }

    private static double[][] corners(double s) {
        double h = s / 2;
        return new double[][]{{-h, -h}, {h, -h}, {h, h}, {-h, h}};
    }

    public double getSize(){
        return size;
    }

    @Override public double momentOfInertia(){ return mass * size * size / 6; }

    @Override
    public void draw(Graphics2D g) {
        super.draw(g);
        g.setColor(Color.BLACK);
        g.drawString("m = " + mass, (int) left(), (int) (top() - 8));
    }
}
