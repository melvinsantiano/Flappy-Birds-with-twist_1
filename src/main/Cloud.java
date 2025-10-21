import java.awt.Graphics2D;
import java.awt.Color;

public class Cloud {
    public int x, y, width, height, speed;

    public Cloud(int x, int y, int width, int height, int speed) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
    }

    public void update() {
        x -= speed;
    }

    public void draw(Graphics2D g2) {
        g2.setColor(Color.WHITE);
        g2.fillOval(x, y, width, height);
        g2.fillOval(x + width / 4, y - height / 4, width, height);
        g2.fillOval(x + width / 2, y, width, height);
    }
}
