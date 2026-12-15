package shapes;

import java.awt.*;

/** Axis-aligned square; it slides. (x, y) is its centre. */
public class Square extends Shape {
    private double size;

    public Square(double x, double y, double vx, double vy, double mass, double size, Color color) {
        super(x, y, vx, vy, mass, color);
        this.size = size;
    }

    @Override public double getSize() { return size; }

    @Override public void setSize(double size) {
        this.size = size;
    }

    @Override public double left()           { return x - size / 2; }
    @Override public double right()          { return x + size / 2; }
    @Override public double top()            { return y - size / 2; }
    @Override public double bottom()         { return y + size / 2; }

    @Override
    public void draw(Graphics2D g) {
        g.setColor(color);
        g.fillRect((int) left(), (int) top(), (int) size, (int) size);

        g.setColor(Color.BLACK);
        g.drawString("m = " + mass, (int) left(), (int) (top() - 8));
        g.drawString("v = " + String.format("%.1f", vx), (int) left(), (int) (top() - 24));
    }
}
