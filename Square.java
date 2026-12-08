import java.awt.*;

public class Square extends Shape {
    private final double size;

    public Square(double x, double floorY, double vx, double mass, double size, Color color) {
        super(x, floorY, vx, 0, mass, color);
        this.size = size;
    }

    public double getSize(){
        return size;
    }

    public double left(){
        return x;
    }

    public double right(){
        return x + size;
    }

    public void setFloor(double floorY){
        this.y = floorY;
    }

    @Override
    public void draw(Graphics2D g) {
        g.setColor(color);
        g.fillRect((int) x, (int) (y - size), (int) size, (int) size);

        g.setColor(Color.BLACK);
        g.drawString("m = " + mass, (int) x, (int) (y - size - 8));
    }
}