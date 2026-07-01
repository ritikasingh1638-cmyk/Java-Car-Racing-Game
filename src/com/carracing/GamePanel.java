package com.carracing;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.Random;

import java.io.*;

import javax.sound.sampled.*;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class GamePanel extends JPanel implements KeyListener {

    int carX = 160;
    int carY = 550;

    int lineY = 0;

    int[] lanes = {60, 160, 260};

    int enemyX = lanes[1];
    int enemyY = -150;

    int enemy2X = lanes[0];
    int enemy2Y = -400;

    int enemy3X = lanes[2];
    int enemy3Y = -650;

    int speed = 8;
    boolean nitro = false;
    int nitroFuel = 100;
    boolean paused = false;
    int normalSpeed = 8;
    int nitroSpeed = 16;

    int score = 0;
    int finalScore = 0;
    int highScore = 0;
    File highScoreFile = new File("highscore.txt");
    int level = 1;
    double distance = 0;

    int coinX = lanes[1];
    int coinY = -200;

    int coins = 0;

    int lives = 3;

    boolean gameOver = false;
    boolean gameStarted = false;
    boolean showMenu = true;

    int difficulty = 2;   // 1=Easy, 2=Medium, 3=Hard
    String difficultyName = "MEDIUM";

    boolean blink = true;

    int shake = 0;

    long lastCrashTime = 0;

    BufferedImage playerImage;
    BufferedImage enemy1Image;
    BufferedImage enemy2Image;
    BufferedImage enemy3Image;

    BufferedImage treeImage;
    BufferedImage lampImage;
    BufferedImage buildingImage;

    int treeY1 = -100;
    int treeY2 = -350;
    int treeY3 = -600;

    int lampY = -200;

    int buildingY = -500;

    int tree1Y = -100;
    int tree2Y = -400;
    int tree3Y = -700;

    Clip crashSound;
    Clip backgroundMusic;
    Clip coinSound;
    Clip gameOverSound;
    Clip startSound;

    Random random = new Random();

    public GamePanel(){

        if (highScoreFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(highScoreFile))) {
                String line = br.readLine();
                if (line != null) {
                    highScore = Integer.parseInt(line);
                }
            } catch (Exception e) {
                highScore = 0;
            }
        }

        try {

            playerImage = ImageIO.read(
                    getClass().getResource("/images/player.png"));

            enemy1Image = ImageIO.read(
                    getClass().getResource("/images/enemy1.png"));

            enemy2Image = ImageIO.read(
                    getClass().getResource("/images/enemy2.png"));

            enemy3Image = ImageIO.read(
                    getClass().getResource("/images/enemy3.png"));

            treeImage = ImageIO.read(
                    getClass().getResource("/images/tree.png"));

            lampImage = ImageIO.read(
                    getClass().getResource("/images/lamp.png")
            );

            buildingImage = ImageIO.read(
                    getClass().getResource("/images/building.png")
            );

        } catch (IOException e) {
            e.printStackTrace();
        }
        try {
            var url = getClass().getResource("/sounds/crash.wav");

            if (url == null) {
                System.out.println("crash.wav NOT FOUND");
            } else {
                AudioInputStream audio = AudioSystem.getAudioInputStream(url);

                crashSound = AudioSystem.getClip();
                crashSound.open(audio);

                System.out.println("Crash sound loaded");
            }

        } catch (Exception e) {

            System.out.println("Crash sound failed");
            e.printStackTrace();
        }
        try {
            AudioInputStream audio =
                    AudioSystem.getAudioInputStream(
                            getClass().getResource("/sounds/coin.wav")
                    );

            coinSound = AudioSystem.getClip();
            coinSound.open(audio);

        } catch (Exception e) {
            System.out.println("Coin sound not found");
        }
        try {
            AudioInputStream audio =
                    AudioSystem.getAudioInputStream(
                            getClass().getResource("/sounds/gameover.wav")
                    );

            try {

                AudioInputStream musicAudio =
                        AudioSystem.getAudioInputStream(
                                getClass().getResource("/sounds/racing.wav")
                        );

                backgroundMusic = AudioSystem.getClip();

                backgroundMusic.open(musicAudio);

                backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);

                backgroundMusic.start();

                System.out.println("Background music loaded");

            }
            catch(Exception e){

                System.out.println("Background music not found");

            }

            gameOverSound = AudioSystem.getClip();
            gameOverSound.open(audio);

        } catch (Exception e) {
            System.out.println("GameOver sound not found");
        }

        try {
            AudioInputStream audio =
                    AudioSystem.getAudioInputStream(
                            getClass().getResource("/sounds/start.wav")
                    );

            startSound = AudioSystem.getClip();
            startSound.open(audio);

        } catch (Exception e) {
            System.out.println("Start sound not found");
        }
        setPreferredSize(new Dimension(400, 700));
        setBackground(Color.DARK_GRAY);

        setFocusable(true);
        addKeyListener(this);

        Timer timer = new Timer(30, event -> {

            if(System.currentTimeMillis() % 1000 < 500){
                blink = true;
            }
            else{
                blink = false;
            }

            if (!gameStarted) {
                repaint();
                return;
            }

            if (gameOver) {
                repaint();
                return;
            }

            if (paused) {
                repaint();
                return;
            }

            lineY += 10;

            if (lineY > 80) {
                lineY = 0;
            }

            enemyY += speed;
            enemy2Y += speed;

            if(difficulty == 3){
                enemy3Y += speed;
            }

            coinY += speed;

            treeY1 += speed;
            treeY2 += speed;
            treeY3 += speed;


            lampY += speed;

            buildingY += speed;

            if(treeY1 > 700){
                treeY1=-100;
            }

            if(treeY2 >700){
                treeY2=-350;
            }

            if(treeY3>700){
                treeY3=-600;
            }

            if(lampY>700){
                lampY=-200;
            }


            if(buildingY>700){
                buildingY=-500;
            }

            if(tree1Y > 700){
                tree1Y = -100;
            }

            if(tree2Y > 700){
                tree2Y = -400;
            }

            if(tree3Y > 700){
                tree3Y = -700;
            }

            if(nitro && nitroFuel > 0){
                nitroFuel--;
            }

            if(!nitro && nitroFuel < 100){
                nitroFuel++;
            }

            Rectangle player = new Rectangle(carX + 15, carY + 15, 50, 90);

            Rectangle enemy1Rect =
                    new Rectangle(enemyX + 15, enemyY + 15, 50, 90);

            Rectangle enemy2Rect =
                    new Rectangle(enemy2X + 15, enemy2Y + 15, 50, 90);

            Rectangle enemy3Rect =
                    new Rectangle(enemy3X + 15, enemy3Y + 15, 50, 90);

            Rectangle coinRect =
                    new Rectangle(coinX + 25, coinY + 5, 28, 28);

            if (player.intersects(enemy1Rect)
                    || player.intersects(enemy2Rect)
                    || (difficulty == 3 && player.intersects(enemy3Rect))){

                lives--;
                shake = 10;

                playCrashSound();

                // ✅ ADD THIS FIRST

                carX = 160;
                carY = 550;

                enemyY = -150;
                enemy2Y = -400;

                if (lives <= 0) {
                    gameOver = true;
                    finalScore = score;

                    stopMusic();

                    playGameOverSound();
                }
            }
            if (player.intersects(coinRect)) {

                playCoinSound();

                coins++;

                coinY = -300;

                coinX = lanes[random.nextInt(3)];
            }

            if (enemyY > 700) {

                enemyY = -150;
                enemyX = lanes[random.nextInt(3)];

                score++;

                if (score % 5 == 0) {
                    speed++;
                }

                if (score > highScore) {

                    highScore = score;

                    try {

                        PrintWriter pw =
                                new PrintWriter(new FileWriter(highScoreFile));

                        pw.println(highScore);

                        pw.close();

                    } catch (Exception e) {

                        e.printStackTrace();
                    }
                }

            }   // <-- YE BRACE IMPORTANT HAI

            if (enemy2Y > 700) {

                enemy2Y = -400;
                enemy2X = lanes[random.nextInt(3)];
            }

            if(difficulty == 3 && enemy3Y > 700){

                enemy3Y = -650;
                enemy3X = lanes[random.nextInt(3)];
            }

            if (coinY > 700) {

                coinY = -300;

                coinX = lanes[random.nextInt(3)];
            }
            distance += speed * 0.02;

            level = (score / 10) + 1;

            repaint();

        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        if(shake > 0){

            g.translate(
                    random.nextInt(10)-5,
                    random.nextInt(10)-5
            );

            shake--;
        }

        if(showMenu){

            g.setColor(Color.BLACK);
            g.fillRect(0, 0, 400, 700);

            g.setColor(Color.YELLOW);
            g.setFont(new Font("Arial", Font.BOLD, 36));
            g.drawString("CAR RACING GAME", 40, 200);

            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 24));

            g.drawString("1 = EASY", 120, 280);
            g.drawString("2 = MEDIUM", 100, 320);
            g.drawString("3 = HARD", 120, 360);

            g.setColor(Color.GREEN);
            g.drawString("Selected : " + difficultyName, 80, 420);

            g.setColor(Color.WHITE);
            g.drawString("Press ENTER to Start", 70, 480);
            g.drawString("Press ESC to Exit", 90, 540);

            return;
        }
        // START SCREEN

        if (!gameStarted) {

            // SKY

            g.setColor(new Color(255,180,80));
            g.fillRect(0,0,400,700);

            // GRASS

            g.setColor(new Color(40,150,40));

            g.fillRect(0,0,40,700);

            g.fillRect(360,0,40,700);

            // BUILDING BACKGROUND

            g.drawImage(
                    buildingImage,
                    0,
                    buildingY,
                    100,
                    200,
                    null
            );

            g.drawImage(
                    buildingImage,
                    300,
                    buildingY + 250,
                    100,
                    200,
                    null
            );

            // GRASS
            g.setColor(new Color(40,150,40));
            g.fillRect(0, 0, 40, 700);
            g.fillRect(360, 0, 40, 700);

            // ROAD
            g.setColor(Color.GRAY);
            g.fillRect(40, 0, 320, 700);


            // ROAD BORDER
            g.setColor(Color.YELLOW);
            g.fillRect(35, 0, 5, 700);
            g.fillRect(360, 0, 5, 700);

            g.setColor(Color.WHITE);

            g.setFont(new Font("Arial", Font.BOLD, 35));
            g.drawString("CAR RACING GAME", 35, 250);

            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("Press ENTER to Start", 85, 320);

            return;
        }

        // PROFESSIONAL GAME BACKGROUND
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // GRASS / SIDE AREA
        g.setColor(new Color(34, 120, 45));
        g.fillRect(0, 0, 400, 700);

        // ROAD
        g.setColor(new Color(80, 80, 80));
        g.fillRect(50, 0, 300, 700);

        // ROAD BORDER
        g.setColor(Color.YELLOW);
        g.fillRect(50, 0, 4, 700);
        g.fillRect(346, 0, 4, 700);

        // SIDE DECORATION - small trees and lamps outside road
      /*  g.drawImage(treeImage, 8, treeY1, 35, 60, null);
        g.drawImage(treeImage, 357, treeY2, 35, 60, null);
        g.drawImage(treeImage, 8, treeY3, 35, 60, null);

        g.drawImage(lampImage, 18, lampY, 18, 55, null);
        g.drawImage(lampImage, 365, lampY + 250, 18, 55, null);*/

        // ROAD LINES
        g.setColor(Color.WHITE);
        for (int i = -80; i < 700; i += 80) {
            g.fillRoundRect(190, i + lineY, 20, 50, 5, 5);
        }

        // HUD BOX
        g.setColor(new Color(0, 0, 0, 130));
        g.fillRoundRect(10, 40, 190, 180, 15, 15);

        // TITLE
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 22));

        g.drawString("CAR RACING GAME", 90, 25);

        // SCORE
        g.drawString("Score : " + score, 20, 55);
        g.drawString("High Score : " + highScore, 20, 85);
        g.drawString("Level : " + level, 20, 115);
        g.drawString("Mode : " + difficultyName, 20, 145);
        g.drawString("Coins : " + coins, 20, 175);
        g.drawString("Speed : " +
                (speed * 10) + " km/h", 20, 205);

        if (nitro) {

            g.setColor(Color.CYAN);
            g.drawString("NITRO BOOST ON", 220, 145);

            g.setColor(Color.WHITE);
            g.drawString("Speed : " + (speed * 10) + " km/h", 20, 205);

            g.drawString("Distance : " + (int)distance + " m", 20, 235);

            g.setColor(Color.WHITE);
            g.drawString("Nitro", 20, 265);

            g.setColor(Color.GRAY);
            g.fillRect(80, 250, 100, 15);

            g.setColor(Color.CYAN);
            g.fillRect(80, 250, nitroFuel, 15);

            g.setColor(Color.WHITE);
            g.drawRect(80, 250, 100, 15);
        }

        //g.drawString("Lives : " + lives, 20, 175);

        g.setColor(Color.RED);

        for (int i = 0; i < lives; i++) {

            int startX = 240 + (i * 45);
            int startY = 50;

            g.fillOval(startX, startY, 18, 18);
            g.fillOval(startX + 18, startY, 18, 18);

            int[] x = {
                    startX - 2,
                    startX + 38,
                    startX + 18
            };

            int[] y = {
                    startY + 12,
                    startY + 12,
                    startY + 40
            };

            g.fillPolygon(x, y, 3);
        }

        g.drawImage(enemy1Image, enemyX, enemyY, 80, 120, null);

        g.drawImage(enemy2Image, enemy2X, enemy2Y, 80, 120, null);

        if(difficulty == 3){
            g.drawImage(enemy3Image, enemy3X, enemy3Y, 80, 120, null);
        }

        if (!paused) {

            g.setColor(Color.YELLOW);
            g.fillOval(coinX + 25, coinY + 5, 28, 28);

            g.setColor(Color.ORANGE);
            g.drawOval(coinX + 25, coinY + 5, 28, 28);
        }

        g.drawImage(playerImage, carX, carY, 80, 120, null);

        if (paused) {

            g.setColor(Color.YELLOW);

            g.setFont(new Font("Arial", Font.BOLD, 40));
            g.drawString("PAUSED", 110, 330);

            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("Press P to Resume", 85, 380);
        }

        // GAME OVER
        if (gameOver) {

            // BLACK OVERLAY
            g.setColor(new Color(0,0,0,235));
            g.fillRect(0,0,400,700);

// CENTER PANEL
            g.setColor(new Color(30,30,30,220));
            g.fillRoundRect(45,120,310,430,25,25);
// GAME OVER GLOW EFFECT

            g.setFont(new Font("Arial", Font.BOLD, 45));

// Shadow
            g.setColor(Color.BLACK);
            g.drawString("GAME OVER", 62, 255);

// Main Text
            g.setColor(Color.RED);
            g.drawString("GAME OVER", 75, 190);
            g.setColor(Color.WHITE);

            g.setFont(new Font("Arial", Font.BOLD, 22));
            g.drawString("Final Score : " + finalScore, 95, 260);
            g.drawString("Coins : " + coins, 125, 300);
            g.setFont(new Font("Arial", Font.PLAIN, 14));
            g.drawString("Press B = Buy Life (10 Coins)", 75, 380);

            g.drawString("High Score : " + highScore, 95, 40);

            g.setColor(Color.YELLOW);

            if(blink){

                g.setColor(Color.YELLOW);
                g.setFont(new Font("Arial", Font.BOLD, 22));

                g.drawString("Press ENTER to Restart", 70, 435);
            }
            g.drawString("Press ESC to Exit", 95, 470);
            g.drawString("Press B to Buy Life", 90, 505);
        }
    }

    private void playCrashSound() {
        try {
            if (crashSound != null) {
                crashSound.stop();
                crashSound.setFramePosition(0);
                crashSound.start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void playCoinSound() {

        try {

            if (coinSound != null) {

                coinSound.stop();

                coinSound.setFramePosition(0);

                coinSound.start();

            }

        }
        catch(Exception e){

            e.printStackTrace();

        }
    }

    private void playGameOverSound() {
        if (gameOverSound != null) {
            gameOverSound.stop();
            gameOverSound.setFramePosition(0);
            gameOverSound.start();
        }
    }

    private void playStartSound() {
        if (startSound != null) {
            startSound.stop();
            startSound.setFramePosition(0);
            startSound.start();
        }
    }

    private void stopMusic() {
        if (backgroundMusic != null) {
            backgroundMusic.stop();
        }
    }

    private void drawCar(Graphics g, int x, int y, Color color) {

        g.setColor(color);
        g.fillRoundRect(x, y, 80, 120, 20, 20);

        g.setColor(Color.CYAN);
        g.fillRoundRect(x + 15, y + 15, 50, 30, 10, 10);

        g.setColor(Color.BLACK);

        g.fillOval(x - 5, y + 15, 15, 30);
        g.fillOval(x + 70, y + 15, 15, 30);

        g.fillOval(x - 5, y + 75, 15, 30);
        g.fillOval(x + 70, y + 75, 15, 30);
    }

    @Override
    public void keyPressed(KeyEvent e) {

        System.out.println("Key Pressed = " + e.getKeyCode());

        if(showMenu){

            if(e.getKeyCode() == KeyEvent.VK_1){

                difficulty = 1;
                difficultyName = "EASY";
                speed = 5;
            }

            if(e.getKeyCode() == KeyEvent.VK_2){

                difficulty = 2;
                difficultyName = "MEDIUM";
                speed = 8;
            }

            if(e.getKeyCode() == KeyEvent.VK_3){

                difficulty = 3;
                difficultyName = "HARD";
                speed = 12;
            }

            repaint();
        }

        if(showMenu){

            if(e.getKeyCode() == KeyEvent.VK_1){

                difficulty = 1;
                difficultyName = "EASY";
                speed = 5;
            }

            if(e.getKeyCode() == KeyEvent.VK_2){

                difficulty = 2;
                difficultyName = "MEDIUM";
                speed = 8;
            }

            if(e.getKeyCode() == KeyEvent.VK_3){

                difficulty = 3;
                difficultyName = "HARD";
                speed = 12;
            }

            repaint();
        }

        if (e.getKeyCode() == KeyEvent.VK_ENTER) {

            playStartSound();

            if (gameOver) {

                restartGame();

            } else {

                showMenu = false;
                gameStarted = true;
            }

            repaint();
        }
        if (paused) {
            if (backgroundMusic != null) {
                backgroundMusic.stop();
            }
        } else {
            if (backgroundMusic != null) {
                backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
            }
        }


        if (e.getKeyCode() == KeyEvent.VK_R) {

            carX = 160;
            carY = 550;

            enemyX = lanes[1];
            enemyY = -150;

            enemy2X = lanes[0];
            enemy2Y = -400;

            score = 0;
            level = 1;
            speed = 8;

            coins = 0;

            lives = 3;

            coinX = lanes[1];
            coinY = -200;

            gameOver = false;

            repaint();
        }
        if (e.getKeyCode() == KeyEvent.VK_B) {

            System.out.println("B Pressed");
            System.out.println("Coins = " + coins);
            System.out.println("GameOver = " + gameOver);

            if (coins >= 10 && gameOver) {

                coins -= 10;

                lives = 1;
                gameOver = false;

                carX = 160;
                carY = 550;

                enemyX = lanes[1];
                enemyY = -150;

                enemy2X = lanes[0];
                enemy2Y = -400;

                System.out.println("Life Purchased");
                System.out.println("Lives = " + lives);

                repaint();
            }
        }

        if (gameOver) {
            return;
        }


        if (e.getKeyCode() == KeyEvent.VK_LEFT) {

            carX = Math.max(60, carX - 20);
        }

        if (e.getKeyCode() == KeyEvent.VK_RIGHT) {

            carX = Math.min(260, carX + 20);

        }
        if (e.getKeyCode() == KeyEvent.VK_SPACE && nitroFuel > 0) {

            nitro = true;
            speed = nitroSpeed;
        }
        if (e.getKeyCode() == KeyEvent.VK_P) {

            paused = !paused;

            if (backgroundMusic != null) {
                if (paused) {
                    backgroundMusic.stop();
                } else {
                    backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
                }
            }

            repaint();
        }

        if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {

            System.exit(0);
        }

        repaint();
    }   // <-- YE keyPressed() ko close karta hai

    @Override
    public void keyReleased(KeyEvent e) {

        if (e.getKeyCode() == KeyEvent.VK_SPACE) {

            nitro = false;
            speed = normalSpeed;
        }
    }

    // RESTART GAME METHOD
    public void restartGame() {

        distance = 0;
        nitroFuel = 100;

        carX = 160;
        carY = 550;

        enemyX = lanes[1];
        enemyY = -150;

        enemy2X = lanes[0];
        enemy2Y = -400;

        score = 0;
        finalScore = 0;

        level = 1;
        speed = 8;

        coins = 0;
        lives = 3;

        coinX = lanes[1];
        coinY = -200;

        gameOver = false;

        nitro = false;
        paused = false;


        showMenu = false;
        gameStarted = true;

        if (backgroundMusic != null) {
            backgroundMusic.stop();
            backgroundMusic.setFramePosition(0);
            backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);
        }

    }

    @Override
    public void keyTyped(KeyEvent e) {

    }
}