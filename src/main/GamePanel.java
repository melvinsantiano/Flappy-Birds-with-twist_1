import javax.sound.sampled.Clip;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.*;


public class GamePanel extends JPanel implements ActionListener, KeyListener {

    private Clip introClip;
    private Image backgroundImage = Toolkit.getDefaultToolkit().getImage("src/assets/images/background.png");
    private ArrayList<Cloud> clouds = new ArrayList<>();
    private int highScore = 0;


    private static final int DEFAULT_WIDTH = 800;
    private static final int DEFAULT_HEIGHT = 600;
    private static final int FPS = 60;
    private boolean invincible = false;


    private int panelWidth = DEFAULT_WIDTH;
    private int panelHeight = DEFAULT_HEIGHT;

    private Bird bird;
    private ArrayList<Pipe> pipes;
    private ArrayList<PowerUp> powerUps;

    private javax.swing.Timer timer;
    private boolean running = true;
    private boolean gameStarted = false;
    private boolean paused = false;
    private boolean muted = false;
    private boolean gameOver = false;

    private int score = 0;
    private long lastPowerUpSpawn;
    private final long POWERUP_SPAWN_DELAY = 5000;

    private boolean hasShield = false;
    private boolean doublePoints = false;
    private boolean slowMotion = false;
    private boolean skipPipes = false;
    private int reviveCount = 0;
    private int pipesSkipped = 0;

    private int currentSkin = 0;
    private final Color[] birdSkins = { Color.RED, Color.ORANGE, Color.GREEN, Color.BLUE };

    private Font gameFont;



    public GamePanel() {
        setPreferredSize(new Dimension(DEFAULT_WIDTH, DEFAULT_HEIGHT));
        setBackground(new Color(135, 206, 235));
        setFocusable(true);
        addKeyListener(this);
        loadGameFont();

        for (int i = 0; i < 5; i++) {
            int x = i * 200 + 100;
            int y = (int)(Math.random() * 100 + 50);
            clouds.add(new Cloud(x, y, 60, 40, 1));
        }


        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                panelWidth = getWidth();
                panelHeight = getHeight();
                repaint();
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Point p = e.getPoint();

                Rectangle muteBtn = new Rectangle(panelWidth / 2 - 120, 80, 100, 40);
                Rectangle skinBtn = new Rectangle(panelWidth / 2 + 20, 80, 100, 40);
                Rectangle pauseBtn = new Rectangle(panelWidth - 120, 20, 120, 60);
                Rectangle playAgainBtn = new Rectangle(panelWidth / 2 - 60, panelHeight / 2 + 80, 120, 40);

                if (gameOver && playAgainBtn.contains(p)) {
                    resetGame();
                } else {
                    if (!gameStarted) {
                        if (muteBtn.contains(p)) muted = !muted;
                        else if (skinBtn.contains(p)) {
                            currentSkin = (currentSkin + 1) % 6;
                        }
                    } else {
                        if (pauseBtn.contains(p)) paused = !paused;
                    }
                }
            }
        });

        bird = new Bird(100, panelHeight / 2);
        pipes = new ArrayList<>();
        powerUps = new ArrayList<>();
        lastPowerUpSpawn = System.currentTimeMillis();

        timer = new javax.swing.Timer(1000 / FPS, this);
        timer.start();
        introClip = SoundManager.loopSound("starting.wav", muted);
    }

    private void loadGameFont() {
        try {
            File fontFile = new File("src/fonts/PressStart2P.ttf");
            Font baseFont = Font.createFont(Font.TRUETYPE_FONT, fontFile);
            gameFont = baseFont.deriveFont(Font.PLAIN, 24f);
        } catch (Exception e) {
            System.err.println("Failed to load game font: " + e.getMessage());
            gameFont = new Font("Arial", Font.BOLD, 24);
        }
    }
@Override
public void actionPerformed(ActionEvent e) {
    if (!running || paused) return;

    if (!gameStarted) {
        bird.y = Math.min(panelHeight - bird.height, panelHeight / 2 + (int)(Math.sin(System.currentTimeMillis() / 200.0) * 5));
        repaint();
        return;
    }

    bird.update(panelHeight);
    for (Cloud c : clouds) {
    c.update();
    }
    clouds.removeIf(c -> c.x + c.width < 0);
    if (clouds.size() < 5) {
        int x = panelWidth + 100;
        int y = (int)(Math.random() * 100 + 50);
        clouds.add(new Cloud(x, y, 60, 40, 1));
    }
    int pipeSpeed = slowMotion ? 2 : 5;



    if (pipes.isEmpty() || pipes.get(pipes.size() - 1).x < panelWidth - 250) {
        int gap = 210;
        int pipeHeight = (int) (Math.random() * (panelHeight - gap - 100) + 100);
        pipes.add(new Pipe(panelWidth, 0, 80, pipeHeight));
        pipes.add(new Pipe(panelWidth, pipeHeight + gap, 80, panelHeight - pipeHeight - gap));
    }

    Iterator<Pipe> itPipe = pipes.iterator();
    while (itPipe.hasNext()) {
        Pipe p = itPipe.next();

        if (skipPipes && pipesSkipped < 5) {
            itPipe.remove();
            pipesSkipped++;
            score += doublePoints ? 2 : 1;
            continue;
        }

        p.x -= pipeSpeed;

        if (p.x + p.width < 0) {
            itPipe.remove();
        }

        if (p.y == 0 && !p.scored && p.x + p.width < bird.x) {
            score += doublePoints ? 2 : 1;
            p.scored = true;
        }
    }

    if (skipPipes && pipesSkipped >= 5) {
        skipPipes = false;
        pipesSkipped = 0;
    }

    long now = System.currentTimeMillis();
    if (now - lastPowerUpSpawn > POWERUP_SPAWN_DELAY) {
        PowerUp p = spawnPowerUpInGap();
        if (p != null) powerUps.add(p);
        lastPowerUpSpawn = now;
    }

    Iterator<PowerUp> itPu = powerUps.iterator();
    while (itPu.hasNext()) {
        PowerUp pu = itPu.next();
        pu.update();

        if (pu.x + pu.width < 0) {
            itPu.remove();
            continue;
        }

        Rectangle birdRect = new Rectangle(bird.x + 12, bird.y + 12, bird.width - 32, bird.height - 24);
        if (birdRect.intersects(pu.getBounds())) {
            activatePowerUp(pu.type);
            itPu.remove();
        }
    }

    if (invincible) {
        repaint();
        return;
    }

    Rectangle birdBounds = new Rectangle(bird.x + 12, bird.y + 12, bird.width - 32, bird.height - 24);
    boolean hitPipe = false;

    for (Pipe p : pipes) {
        if (birdBounds.intersects(p.getBounds())) {
            hitPipe = true;
            break;
        }
    }

    if (hitPipe) {
        if (hasShield) {
            hasShield = false;
            SoundManager.playSound("shield.wav", muted);
            pipes.removeIf(p -> birdBounds.intersects(p.getBounds())); // ✅ remove hit pipe
            repaint();
            return;
        }

        if (reviveCount > 0) {
            reviveCount--;
            bird.y = panelHeight / 2;
            pipes.clear();

            invincible = true;
            new java.util.Timer().schedule(new java.util.TimerTask() {
                public void run() {
                    invincible = false;
                }
            }, 1000);

            SoundManager.playSound("revive.wav", muted);
            repaint();
            return;
        }

        SoundManager.playSound("gameover.wav", muted);
        running = false;
        gameOver = true;
        timer.stop();

        if (score > highScore) {
            highScore = score;
        }
    }

    if (bird.y + bird.height >= panelHeight || bird.y < 0) {
        if (reviveCount > 0) {
            reviveCount--;
            bird.y = panelHeight / 2;
            pipes.clear();

            invincible = true;
            new java.util.Timer().schedule(new java.util.TimerTask() {
                public void run() {
                    invincible = false;
                }
            }, 1000);

            SoundManager.playSound("revive.wav", muted);
            repaint();
            return;
        }

        SoundManager.playSound("gameover.wav", muted);
        running = false;
        gameOver = true;
        timer.stop();

        if (score > highScore) {
            highScore = score;
        }
    }

    repaint();
}


private PowerUp spawnPowerUpInGap() {
    for (int i = pipes.size() - 1; i >= 1; i--) {
        Pipe top = pipes.get(i - 1);
        Pipe bottom = pipes.get(i);
        if (top.x == bottom.x && top.y == 0) {
            int gapY = top.height;
            int gapHeight = bottom.y - top.height;
            int powerUpY = gapY + (gapHeight / 2) - 12;
            return new PowerUp(top.x + top.width + 10, powerUpY,
                PowerUpType.values()[(int)(Math.random() * PowerUpType.values().length)]);
        }
    }
    return null;
}

private void activatePowerUp(PowerUpType type) {
    SoundManager.playSound("powerup.wav", muted);
    switch (type) {
        case REVIVE:
            reviveCount = 1;
            break;
        case BREAK_OBSTACLE:
            pipes.clear();
            break;
        case SPEED_UP:
            skipPipes = true;
            pipesSkipped = 0;
            break;
        case SHIELD:
            hasShield = true;
            new java.util.Timer().schedule(new java.util.TimerTask() {
                public void run() {
                    hasShield = false;
                }
            }, 3000);
            break;
        case SLOW_MOTION:
            slowMotion = true;
            new java.util.Timer().schedule(new java.util.TimerTask() {
                public void run() {
                    slowMotion = false;
                }
            }, 3000);
            break;
        case DOUBLE_POINTS:
            doublePoints = true;
            new java.util.Timer().schedule(new java.util.TimerTask() {
                public void run() {
                    doublePoints = false;
                }
            }, 10000);
            break;
    }
}


@Override
protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    Graphics2D g2 = (Graphics2D) g;

    g2.setColor(getBackground());
    g2.fillRect(0, 0, panelWidth, panelHeight);

    g2.drawImage(backgroundImage, 0, 0, panelWidth, panelHeight, this);

    for (Cloud c : clouds) c.draw(g2);
    for (Pipe p : pipes) p.draw(g2);
    for (PowerUp pu : powerUps) pu.draw(g2);

    Image birdImg = SkinManager.getSkin(currentSkin);
    if (birdImg != null) {
        g2.drawImage(birdImg, bird.x, bird.y, bird.width, bird.height, this);
    } else {
        g2.setColor(Color.RED);
        g2.fillOval(bird.x, bird.y, bird.width, bird.height);
    }

    // Score display
    g2.setFont(gameFont);
    g2.setColor(Color.BLUE);
    String scoreText = "Score: " + score;
    FontMetrics fm = g2.getFontMetrics(); // Already declared here
    int scoreX = (panelWidth - fm.stringWidth(scoreText)) / 2;
    g2.drawString(scoreText, scoreX, 50);

   // Power-up status (centered, simplified)
g2.setColor(Color.BLACK);
Font statusFont = gameFont.deriveFont(Font.BOLD, 18f);
g2.setFont(statusFont);
FontMetrics statusfm = g2.getFontMetrics(statusFont);

int y = 80; // starting vertical position
int spacing = 20; // vertical spacing between lines

if (hasShield) {
    String label = "Shield";
    int x = (panelWidth - statusfm.stringWidth(label)) / 2;
    g2.drawString(label, x, y);
    y += spacing;
}
if (doublePoints) {
    String label = "2x";
    int x = (panelWidth - statusfm.stringWidth(label)) / 2;
    g2.drawString(label, x, y);
    y += spacing;
}
if (slowMotion) {
    String label = "Slow";
    int x = (panelWidth - statusfm.stringWidth(label)) / 2;
    g2.drawString(label, x, y);
    y += spacing;
}
if (skipPipes) {
    String label = "Dash";
    int x = (panelWidth - statusfm.stringWidth(label)) / 2;
    g2.drawString(label, x, y);
    y += spacing;
}
if (reviveCount > 0) {
    String label = "Angel";
    int x = (panelWidth - statusfm.stringWidth(label)) / 2;
    g2.drawString(label, x, y);
    y += spacing;
}


if (!gameStarted) {
    // High Score display
    String highScoreText = "High Score: " + highScore;
    Font highFont = gameFont.deriveFont(Font.BOLD, 24f);
    g2.setFont(highFont);
    g2.setColor(Color.YELLOW);
    FontMetrics highFM = g2.getFontMetrics(highFont);
    int highX = (panelWidth - highFM.stringWidth(highScoreText)) / 2;
    int highY = panelHeight / 2 - 100; // Adjust vertical position as needed
    g2.drawString(highScoreText, highX, highY);

    // Define buttons
    Rectangle muteBtn = new Rectangle(panelWidth / 2 - 120, 80, 100, 40);
    Rectangle skinBtn = new Rectangle(panelWidth / 2 + 20, 80, 100, 40);

    // Set font and draw buttons
    Font buttonFont = gameFont.deriveFont(Font.BOLD, 15f);
    g2.setFont(buttonFont);
    g2.setColor(new Color(34, 139, 34));
    g2.fillRect(muteBtn.x, muteBtn.y, muteBtn.width, muteBtn.height);
    g2.fillRect(skinBtn.x, skinBtn.y, skinBtn.width, skinBtn.height);

    g2.setColor(Color.BLACK);
    g2.drawRect(muteBtn.x, muteBtn.y, muteBtn.width, muteBtn.height);
    g2.drawRect(skinBtn.x, skinBtn.y, skinBtn.width, skinBtn.height);

    // Centered text for Mute/Unmute
    String muteLabel = muted ? "Unmute" : "Mute";
    FontMetrics muteFM = g2.getFontMetrics(buttonFont);
    int muteTextX = muteBtn.x + (muteBtn.width - muteFM.stringWidth(muteLabel)) / 2;
    int muteTextY = muteBtn.y + ((muteBtn.height - muteFM.getHeight()) / 2) + muteFM.getAscent();
    g2.setColor(Color.WHITE);
    g2.drawString(muteLabel, muteTextX, muteTextY);

    // Centered text for Skin
    String skinLabel = "Skin";
    FontMetrics skinFM = g2.getFontMetrics(buttonFont);
    int skinTextX = skinBtn.x + (skinBtn.width - skinFM.stringWidth(skinLabel)) / 2;
    int skinTextY = skinBtn.y + ((skinBtn.height - skinFM.getHeight()) / 2) + skinFM.getAscent();
    g2.drawString(skinLabel, skinTextX, skinTextY);
}


    // pause button
    if (gameStarted && !gameOver) {
    g2.setFont(gameFont);
    g2.setColor(new Color(34, 139, 34));

    Rectangle pauseBtn = new Rectangle(panelWidth - 120, 20, 100, 40);
    g2.fillRect(pauseBtn.x, pauseBtn.y, pauseBtn.width, pauseBtn.height);

    g2.setColor(Color.BLACK);
    g2.drawRect(pauseBtn.x, pauseBtn.y, pauseBtn.width, pauseBtn.height);

    g2.setColor(Color.WHITE);
    String label = paused ? "Resume" : "Pause";
    Font pauseFont = gameFont.deriveFont(Font.BOLD, 15f);
    g2.setFont(pauseFont);
    FontMetrics pauseFM = g2.getFontMetrics(pauseFont);

    int textX = pauseBtn.x + (pauseBtn.width - pauseFM.stringWidth(label)) / 2;
    int textY = pauseBtn.y + ((pauseBtn.height - pauseFM.getHeight()) / 2) + pauseFM.getAscent();
    g2.drawString(label, textX, textY);

}


    // Game over screen
    if (gameOver) {
    // Score display
    g2.setColor(new Color(0, 0, 255));
    g2.setFont(gameFont.deriveFont(Font.BOLD, 33f));
    // Play Again button setup
    String playLabel = "Play Again";
    Font playFont = gameFont.deriveFont(Font.BOLD, 20f);
    g2.setFont(playFont);
    FontMetrics playFM = g2.getFontMetrics(playFont);

    int padding = 20; // 10px left + right
    int btnWidth = playFM.stringWidth(playLabel) + padding;
    int btnHeight = 40;
    int btnX = (panelWidth - btnWidth) / 2;
    int btnY = panelHeight / 2 + 80;
    Rectangle playAgainBtn = new Rectangle(btnX, btnY, btnWidth, btnHeight);

    // Draw button
    g2.setColor(new Color(34, 139, 34));
    g2.fillRect(playAgainBtn.x, playAgainBtn.y, playAgainBtn.width, playAgainBtn.height);

    g2.setColor(Color.BLACK);
    g2.drawRect(playAgainBtn.x, playAgainBtn.y, playAgainBtn.width, playAgainBtn.height);

    // Draw centered text
    int playTextX = playAgainBtn.x + (playAgainBtn.width - playFM.stringWidth(playLabel)) / 2;
    int playTextY = playAgainBtn.y + ((playAgainBtn.height - playFM.getHeight()) / 2) + playFM.getAscent();

    g2.setColor(Color.WHITE);
    g2.drawString(playLabel, playTextX, playTextY);
    }
    }

@Override
public void keyPressed(KeyEvent e) {
    try {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            if (!gameStarted) {
                gameStarted = true;
                if (introClip != null && introClip.isRunning()) {
                    introClip.stop();
                    introClip.close();
                }
            }
            SoundManager.playSound("flap.wav", muted);
            bird.jump();
        }
    } catch (Exception ex) {
        System.err.println("Error in keyPressed:");
        ex.printStackTrace();
    }
}

@Override public void keyReleased(KeyEvent e) {}
@Override public void keyTyped(KeyEvent e) {}

private void resetGame() {
    bird = new Bird(100, panelHeight / 2);
    pipes.clear();
    powerUps.clear();
    score = 0;

    hasShield = false;
    doublePoints = false;
    slowMotion = false;
    skipPipes = false;
    reviveCount = 0;
    pipesSkipped = 0;

    gameStarted = false;
    gameOver = false;
    running = true;
    paused = false;

    timer.start();
    introClip = SoundManager.loopSound("starting.wav", muted);
}

@Override
public Dimension getPreferredSize() {
    return new Dimension(DEFAULT_WIDTH, DEFAULT_HEIGHT);
}
}
