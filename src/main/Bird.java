public class Bird {
    public int x, y, width, height;
    private int velocityY;
    private final int gravity = 1;
    private final int jumpPower = -10;
    private final int groundY = 550;
    private int velocity;


    public Bird(int x, int y) {
    this.x = x;
    this.y = y;
    this.width = 70;
    this.height = 70;
    this.velocity = 0;
}


    public void update() {
    velocity += 1; // gravity
    y += velocity;

    if (y < 0) y = 0;
    if (y + height > 600) y = 600 - height;
}


    public void jump() {
    velocity = -10;
}

    public void update(int panelHeight) {
    velocity += gravity;
    y += velocity;

    if (y + height > panelHeight) {
        y = panelHeight - height;
        velocity = 0;
    }
}

}
