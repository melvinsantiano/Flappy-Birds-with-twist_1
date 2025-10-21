import java.awt.*;
import javax.swing.ImageIcon;

public class PowerUp {
    public int x, y, width, height;
    public PowerUpType type;
    private Image icon;

    public PowerUp(int x, int y, PowerUpType type) {
        this.x = x;
        this.y = y;
        this.width = 63;
        this.height = 63;
        this.type = type;

        icon = new ImageIcon("src/assets/images/powerups/" + getFilename(type)).getImage();
    }

    private String getFilename(PowerUpType type) {
        return switch (type) {
            case REVIVE -> "powerup_revive.png";
            case SHIELD -> "powerup_shield.png";
            case SPEED_UP -> "powerup_skip.png";
            case SLOW_MOTION -> "powerup_slow.png";
            case DOUBLE_POINTS -> "powerup_double.png";
            case BREAK_OBSTACLE -> "powerup_break.png";
        };
    }

    public void update() {
        x -= 5;
    }

    public void draw(Graphics2D g2) {
    // Draw white circle as background
    g2.setColor(Color.WHITE);
    g2.fillOval(x, y, width, height);

    // Draw power-up icon centered inside the circle
    if (icon != null) {
        g2.drawImage(icon, x, y, width, height, null);
    } else {
        // fallback if icon is missing
        g2.setColor(Color.YELLOW);
        g2.fillOval(x + 4, y + 4, width - 8, height - 8);
    }
}

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }
}
