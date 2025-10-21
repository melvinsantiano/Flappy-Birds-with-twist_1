import java.awt.Image;
import javax.swing.ImageIcon;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public class Pipe {
    public int x, y, width, height;

    private static final Image pipeTop = new ImageIcon("src/assets/images/pipes/pipe_top.png").getImage();
    private static final Image pipeBottom = new ImageIcon("src/assets/images/pipes/pipe_bottom.png").getImage();

    public boolean scored = false;

    public Pipe(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public void draw(Graphics2D g2) {
        if (y == 0) {
        g2.drawImage(pipeTop, x, y, width, height, null);
        } else {
        g2.drawImage(pipeBottom, x, y, width, height, null);
        }
    }

    public Rectangle getBounds() {
    return new Rectangle(x, y, width, height);
    }




}
