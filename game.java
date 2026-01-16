package game;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class game extends JPanel implements ActionListener, KeyListener {

    private final int WIDTH = 800;
    private final int HEIGHT = 400;
    private final int TILE = 40;

    private Timer timer;

    // Mario
    private int marioX = WIDTH / 2 - 20;
    private int marioY = HEIGHT - TILE - 60;
    private int marioWidth = 30;
    private int marioHeight = 40;

    // Bewegung
    private double speedX = 0;
    private final double ACCEL = 0.6;
    private final double FRICTION = 0.25;
    private final double MAX_SPEED = 6;

    private int velocityY = 0;
    private boolean jumping = false;
    private boolean onGround = true;

    private boolean moveLeft = false;
    private boolean moveRight = false;

    // Welt-Offset
    private int worldX = 0;

    // Level-System
    private int currentLevel = 0;
    private Rectangle[][] levelBlocks;
    private Rectangle[] blocks;

    // Flagge
    private Rectangle flag;

    // Coins
    private List<Rectangle> coins = new ArrayList<>();
    private int score = 0;

    // Gegner
    private Rectangle[] enemies;
    private int[] enemyDir;

    public game() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(135, 206, 235));

        // Level definieren
        levelBlocks = new Rectangle[][]{
                {
                        new Rectangle(0, HEIGHT - TILE, 3000, TILE),
                        new Rectangle(300, HEIGHT - TILE - 80, TILE, TILE),
                        new Rectangle(600, HEIGHT - TILE - 120, TILE, TILE),
                        new Rectangle(900, HEIGHT - TILE - 80, TILE, TILE),
                        new Rectangle(1200, HEIGHT - TILE - 160, TILE, TILE),
                        new Rectangle(1600, HEIGHT - TILE - 100, TILE, TILE),
                },
                {
                        new Rectangle(0, HEIGHT - TILE, 3500, TILE),
                        new Rectangle(400, HEIGHT - TILE - 100, TILE, TILE),
                        new Rectangle(800, HEIGHT - TILE - 150, TILE, TILE),
                        new Rectangle(1400, HEIGHT - TILE - 200, TILE, TILE),
                        new Rectangle(2000, HEIGHT - TILE - 120, TILE, TILE),
                        new Rectangle(2600, HEIGHT - TILE - 160, TILE, TILE),
                }
        };

        loadLevel(currentLevel);

        timer = new Timer(16, this);
        timer.start();

        addKeyListener(this);
        setFocusable(true);
    }

    private void loadLevel(int level) {
        blocks = levelBlocks[level];

        // Flagge am Ende des Levels
        int flagX = blocks[0].x + blocks[0].width - 200;
        flag = new Rectangle(flagX, HEIGHT - TILE - 150, 40, 150);

        // Coins
        coins.clear();
        if (level == 0) {
            coins.add(new Rectangle(350, HEIGHT - TILE - 120, 20, 20));
            coins.add(new Rectangle(650, HEIGHT - TILE - 160, 20, 20));
            coins.add(new Rectangle(1000, HEIGHT - TILE - 120, 20, 20));
            coins.add(new Rectangle(1400, HEIGHT - TILE - 200, 20, 20));
        } else if (level == 1) {
            coins.add(new Rectangle(450, HEIGHT - TILE - 140, 20, 20));
            coins.add(new Rectangle(850, HEIGHT - TILE - 190, 20, 20));
            coins.add(new Rectangle(1500, HEIGHT - TILE - 230, 20, 20));
            coins.add(new Rectangle(2200, HEIGHT - TILE - 160, 20, 20));
        }

        // Gegner
        if (level == 0) {
            enemies = new Rectangle[]{
                    new Rectangle(500, HEIGHT - TILE - 40, 30, 30),
                    new Rectangle(950, HEIGHT - TILE - 40, 30, 30),
                    new Rectangle(1500, HEIGHT - TILE - 40, 30, 30)
            };
            enemyDir = new int[]{1, -1, 1};
        } else {
            enemies = new Rectangle[]{
                    new Rectangle(700, HEIGHT - TILE - 40, 30, 30),
                    new Rectangle(1300, HEIGHT - TILE - 40, 30, 30),
                    new Rectangle(2100, HEIGHT - TILE - 40, 30, 30)
            };
            enemyDir = new int[]{1, 1, -1};
        }

        // Mario & Welt reset
        marioY = HEIGHT - TILE - 60;
        worldX = 0;
        speedX = 0;
        velocityY = 0;
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Bäume (Parallax)
        g.setColor(new Color(60, 120, 60));
        for (int i = -200; i < 4000; i += 300) {
            int treeX = i - (worldX / 5);
            g.fillRect(treeX, HEIGHT - 200, 40, 200);
            g.fillOval(treeX - 30, HEIGHT - 250, 100, 80);
        }

        // Shpell (Höhle)
        g.setColor(new Color(40, 40, 40));
        int caveX = 1200 - (worldX / 4);
        g.fillOval(caveX, HEIGHT - 140, 200, 140);

        // Blöcke
        g.setColor(new Color(255, 180, 80));
        for (Rectangle block : blocks) {
            g.fillRect(block.x - worldX, block.y, block.width, block.height);
        }

        // Flagge
        g.setColor(Color.GREEN);
        g.fillRect(flag.x - worldX, flag.y, flag.width, flag.height);
        g.setColor(Color.WHITE);
        g.fillOval(flag.x - worldX - 10, flag.y, 60, 40);

        // Coins
        g.setColor(Color.YELLOW);
        for (Rectangle c : coins) {
            g.fillOval(c.x - worldX, c.y, c.width, c.height);
        }

        // Gegner
        g.setColor(Color.DARK_GRAY);
        for (Rectangle e : enemies) {
            g.fillOval(e.x - worldX, e.y, e.width, e.height);
        }

        // Mario
        g.setColor(Color.RED);
        g.fillRect(marioX, marioY, marioWidth, marioHeight);

        // Score & Level
        g.setColor(Color.BLACK);
        g.drawString("Score: " + score, 20, 20);
        g.drawString("Level: " + (currentLevel + 1), 20, 40);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        // Horizontale Bewegung
        if (moveLeft) speedX -= ACCEL;
        if (moveRight) speedX += ACCEL;

        // Mario soll nicht von alleine laufen
        if (!moveLeft && !moveRight) {
            if (onGround) {
                if (speedX > 0) speedX -= FRICTION;
                if (speedX < 0) speedX += FRICTION;
            } else {
                speedX = 0; // in der Luft sofort stoppen
            }
        }

        if (speedX > MAX_SPEED) speedX = MAX_SPEED;
        if (speedX < -MAX_SPEED) speedX = -MAX_SPEED;

        // Welt scrollt nur, wenn man wirklich läuft
        if (moveLeft || moveRight) {
            worldX += (int) speedX;
        }

        // Gravitation / Sprung
        if (!onGround || jumping) {
            velocityY += 1;
            marioY += velocityY;
        }

        onGround = false;
        Rectangle marioRect = new Rectangle(marioX, marioY, marioWidth, marioHeight);

        // Block-Kollision
        for (Rectangle block : blocks) {
            Rectangle shifted = new Rectangle(block.x - worldX, block.y, block.width, block.height);

            if (marioRect.intersects(shifted)) {
                if (velocityY > 0) {
                    marioY = shifted.y - marioHeight;
                    velocityY = 0;
                    jumping = false;
                    onGround = true;
                }
            }
        }

        // Coins einsammeln
        coins.removeIf(c -> {
            Rectangle shifted = new Rectangle(c.x - worldX, c.y, c.width, c.height);
            if (marioRect.intersects(shifted)) {
                score += 100;
                return true;
            }
            return false;
        });

        // Gegner bewegen + Kollision
        for (int i = 0; i < enemies.length; i++) {
            enemies[i].x += enemyDir[i];

            if (enemies[i].x < 0 || enemies[i].x > blocks[0].x + blocks[0].width - 200) {
                enemyDir[i] *= -1;
            }

            Rectangle shifted = new Rectangle(enemies[i].x - worldX, enemies[i].y, enemies[i].width, enemies[i].height);

            if (marioRect.intersects(shifted)) {
                showGameOver();
                return;
            }
        }

        // Flaggen-Kollision → nächstes Level
        Rectangle shiftedFlag = new Rectangle(flag.x - worldX, flag.y, flag.width, flag.height);
        if (marioRect.intersects(shiftedFlag)) {
            nextLevel();
            return;
        }

        // Fall-Tod
        if (marioY > HEIGHT + 200) {
            showGameOver();
            return;
        }

        repaint();
    }

    private void nextLevel() {
        currentLevel++;
        if (currentLevel >= levelBlocks.length) {
            int opt = JOptionPane.showOptionDialog(
                    this,
                    "Du hast alle Level geschafft!\nScore: " + score,
                    "Gewonnen",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    new String[]{"Replay", "Exit"},
                    "Replay"
            );
            if (opt == 0) {
                currentLevel = 0;
                score = 0;
                loadLevel(currentLevel);
            } else {
                System.exit(0);
            }
        } else {
            loadLevel(currentLevel);
        }
    }

    private void showGameOver() {
        int option = JOptionPane.showOptionDialog(
                this,
                "Game Over!\nScore: " + score,
                "Game Over",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                new String[]{"Replay", "Exit"},
                "Replay"
        );

        if (option == 0) {
            score = 0;
            currentLevel = 0;
            loadLevel(currentLevel);
        } else {
            System.exit(0);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        if (code == KeyEvent.VK_LEFT) moveLeft = true;
        if (code == KeyEvent.VK_RIGHT) moveRight = true;

        if (code == KeyEvent.VK_SPACE && onGround) {
            velocityY = -18;
            jumping = true;
            onGround = false;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_LEFT) moveLeft = false;
        if (code == KeyEvent.VK_RIGHT) moveRight = false;
    }

    @Override public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        JFrame frame = new JFrame("Mario Side Scroller – Level & Flag");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new game());
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}