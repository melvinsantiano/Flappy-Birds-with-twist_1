import java.awt.*;

public abstract class GameObject {
    protected double x, y;
    protected int width, height;
    public GameObject(double x, double y, int w, int h) {
        this.x = x; this.y = y; this.width = w; this.height = h;
    }
    public Rectangle getBounds() {
        return new Rectangle((int)x, (int)y, width, height);
    }
    public boolean collidesWith(GameObject other) {
        return getBounds().intersects(other.getBounds());
    }
    public abstract void update(double speedMultiplier);
    public abstract void render(Graphics2D g);
    public double getX() { return x; }
    public int getWidth() { return width; }
}
