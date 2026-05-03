package com.game.ui;

import com.game.game.AttackTrajectory;
import com.game.game.EffectSystem;
import com.game.game.GameEngine;
import com.game.game.GameState;
import com.game.model.Player;
import com.game.model.Weapon;
import com.game.model.WeaponType;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.AffineTransform;
import java.awt.geom.Line2D;
import java.util.List;

public class GamePanel extends JPanel implements Runnable, ActionListener {
    private static final int FPS = 120;
    private static final long NANOS_PER_FRAME = 1000000000 / FPS;
    
    private final MainFrame mainFrame;
    private final GameEngine gameEngine;
    
    private Thread gameThread;
    private boolean running;
    
    private final Color backgroundColor = new Color(30, 30, 40);
    private final Color groundColor = new Color(50, 50, 60);
    private final Color player1Color = new Color(100, 200, 255);
    private final Color player2Color = new Color(255, 100, 100);
    
    private final JPanel gameOverButtonPanel;
    private final JButton restartButton;
    private final JButton reselectWeaponButton;
    private final JButton exitToMenuButton;
    private final JButton exitGameButton;
    
    public GamePanel(MainFrame mainFrame, GameEngine gameEngine) {
        this.mainFrame = mainFrame;
        this.gameEngine = gameEngine;
        
        setLayout(new BorderLayout());
        setBackground(backgroundColor);
        setFocusable(true);
        setDoubleBuffered(true);
        
        gameOverButtonPanel = new JPanel();
        gameOverButtonPanel.setLayout(new GridBagLayout());
        gameOverButtonPanel.setBackground(new Color(240, 240, 245, 220));
        gameOverButtonPanel.setOpaque(true);
        gameOverButtonPanel.setVisible(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        restartButton = new JButton("重新开始 (R)");
        restartButton.setFont(new Font("宋体", Font.BOLD, 16));
        restartButton.setBackground(new Color(180, 200, 180));
        restartButton.setForeground(Color.BLACK);
        restartButton.setFocusPainted(false);
        restartButton.setOpaque(true);
        restartButton.addActionListener(this);
        
        reselectWeaponButton = new JButton("重新选择兵器");
        reselectWeaponButton.setFont(new Font("宋体", Font.BOLD, 16));
        reselectWeaponButton.setBackground(new Color(180, 180, 220));
        reselectWeaponButton.setForeground(Color.BLACK);
        reselectWeaponButton.setFocusPainted(false);
        reselectWeaponButton.setOpaque(true);
        reselectWeaponButton.addActionListener(this);
        
        exitToMenuButton = new JButton("返回菜单");
        exitToMenuButton.setFont(new Font("宋体", Font.BOLD, 16));
        exitToMenuButton.setBackground(new Color(220, 200, 180));
        exitToMenuButton.setForeground(Color.BLACK);
        exitToMenuButton.setFocusPainted(false);
        exitToMenuButton.setOpaque(true);
        exitToMenuButton.addActionListener(this);
        
        exitGameButton = new JButton("退出游戏");
        exitGameButton.setFont(new Font("宋体", Font.BOLD, 16));
        exitGameButton.setBackground(new Color(220, 160, 160));
        exitGameButton.setForeground(Color.BLACK);
        exitGameButton.setFocusPainted(false);
        exitGameButton.setOpaque(true);
        exitGameButton.addActionListener(this);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        gameOverButtonPanel.add(restartButton, gbc);
        
        gbc.gridx = 1;
        gbc.gridy = 0;
        gameOverButtonPanel.add(reselectWeaponButton, gbc);
        
        gbc.gridx = 2;
        gbc.gridy = 0;
        gameOverButtonPanel.add(exitToMenuButton, gbc);
        
        gbc.gridx = 3;
        gbc.gridy = 0;
        gameOverButtonPanel.add(exitGameButton, gbc);
        
        add(gameOverButtonPanel, BorderLayout.SOUTH);
    }
    
    public void startGameLoop() {
        running = true;
        gameOverButtonPanel.setVisible(false);
        gameThread = new Thread(this);
        gameThread.start();
        requestFocusInWindow();
    }
    
    public void stopGameLoop() {
        running = false;
        if (gameThread != null) {
            try {
                gameThread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
    
    @Override
    public void run() {
        long lastTime = System.nanoTime();
        double accumulator = 0;
        
        while (running) {
            long currentTime = System.nanoTime();
            long elapsedTime = currentTime - lastTime;
            lastTime = currentTime;
            
            accumulator += elapsedTime;
            
            while (accumulator >= NANOS_PER_FRAME) {
                if (gameEngine.getState() == GameState.PLAYING || 
                    gameEngine.getState() == GameState.CLOSE_COMBAT) {
                    gameEngine.update();
                }
                accumulator -= NANOS_PER_FRAME;
            }
            
            repaint();
            
            try {
                long remainingTime = NANOS_PER_FRAME - (System.nanoTime() - currentTime);
                if (remainingTime > 0) {
                    Thread.sleep(remainingTime / 1000000);
                }
            } catch (InterruptedException e) {
                break;
            }
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        
        int width = getWidth();
        int height = getHeight();
        
        drawBackground(g2d, width, height);
        
        if (gameEngine.getState() == GameState.PLAYING || 
            gameEngine.getState() == GameState.CLOSE_COMBAT) {
            
            gameOverButtonPanel.setVisible(false);
            
            drawGround(g2d, width, height);
            drawTrajectories(g2d);
            drawPlayers(g2d);
            drawEffects(g2d);
            drawHUD(g2d, width, height);
            
            if (gameEngine.isInCloseCombat()) {
                drawCloseCombatIndicator(g2d, width, height);
            }
        } else if (gameEngine.getState() == GameState.GAME_OVER) {
            gameOverButtonPanel.setVisible(true);
            drawGameOver(g2d, width, height);
        }
    }
    
    private void drawBackground(Graphics2D g2d, int width, int height) {
        g2d.setColor(backgroundColor);
        g2d.fillRect(0, 0, width, height);
        
        for (int i = 0; i < 50; i++) {
            int x = (int) (Math.random() * width);
            int y = (int) (Math.random() * height);
            int size = (int) (Math.random() * 3) + 1;
            
            g2d.setColor(new Color(80, 80, 100, 50));
            g2d.fillOval(x, y, size, size);
        }
    }
    
    private void drawGround(Graphics2D g2d, int width, int height) {
        g2d.setColor(groundColor);
        g2d.fillRect(0, height - 100, width, 100);
        
        g2d.setColor(new Color(70, 70, 80));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(0, height - 100, width, height - 100);
    }
    
    private void drawPlayers(Graphics2D g2d) {
        Player player1 = gameEngine.getPlayer1();
        Player player2 = gameEngine.getPlayer2();
        
        drawPlayer(g2d, player1, player1Color);
        drawPlayer(g2d, player2, player2Color);
    }
    
    private void drawPlayer(Graphics2D g2d, Player player, Color baseColor) {
        AffineTransform oldTransform = g2d.getTransform();
        
        int x = (int) player.getX();
        int y = (int) player.getY();
        
        Color bodyColor = baseColor;
        if (player.isStunned()) {
            bodyColor = Color.YELLOW;
        } else if (player.isParrying()) {
            bodyColor = Color.CYAN;
        } else if (player.isAttacking()) {
            bodyColor = Color.ORANGE;
        }
        
        g2d.translate(x, y);
        
        int bodySize = 20;
        g2d.setColor(bodyColor);
        g2d.fillOval(-bodySize / 2, -bodySize / 2, bodySize, bodySize);
        
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawOval(-bodySize / 2, -bodySize / 2, bodySize, bodySize);
        
        if (!player.isWeaponBroken()) {
            drawWeapon(g2d, player, baseColor);
        } else {
            drawBrokenWeapon(g2d, player);
        }
        
        if (player.isStunned()) {
            g2d.setColor(Color.YELLOW);
            g2d.setFont(new Font("宋体", Font.BOLD, 16));
            g2d.drawString("眩晕!", -20, -35);
        }
        
        if (player.isParrying()) {
            g2d.setColor(Color.CYAN);
            g2d.drawOval(-bodySize - 5, -bodySize - 5, bodySize + 10, bodySize + 10);
        }
        
        g2d.setTransform(oldTransform);
    }
    
    private void drawWeapon(Graphics2D g2d, Player player, Color playerColor) {
        Weapon weapon = player.getWeapon();
        if (weapon == null) {
            return;
        }
        
        WeaponType type = weapon.getType();
        double angle = player.getRotation();
        
        if (player.isAttacking() && player.getCurrentAttackType() != null) {
            angle += player.getCurrentAttackType().getBaseAngle();
            angle += player.getAttackProgress() * 90;
        }
        
        double length = type.getLength();
        double width = type.equals(WeaponType.SPEAR) ? 4 : 6;
        
        AffineTransform weaponTransform = new AffineTransform();
        weaponTransform.rotate(Math.toRadians(angle - 90));
        
        g2d.transform(weaponTransform);
        
        g2d.setColor(weapon.getWeaponColor());
        g2d.setStroke(new BasicStroke((float) width));
        
        Line2D weaponLine = new Line2D.Double(0, 0, 0, -length);
        g2d.draw(weaponLine);
        
        if (player.isAttacking() && player.getAttackProgress() > 0.3) {
            g2d.setColor(new Color(255, 200, 100, 100));
            g2d.setStroke(new BasicStroke((float) width + 4));
            g2d.draw(weaponLine);
        }
        
        g2d.setTransform(new AffineTransform());
    }
    
    private void drawBrokenWeapon(Graphics2D g2d, Player player) {
        g2d.setColor(Color.DARK_GRAY);
        g2d.setStroke(new BasicStroke(3));
        
        g2d.drawLine(-5, -10, 5, -5);
        g2d.drawLine(5, -5, 8, -8);
    }
    
    private void drawTrajectories(Graphics2D g2d) {
        List<AttackTrajectory> trajectories = gameEngine.getTrajectories();
        
        for (AttackTrajectory traj : trajectories) {
            drawTrajectory(g2d, traj);
        }
    }
    
    private void drawTrajectory(Graphics2D g2d, AttackTrajectory traj) {
        Player attacker = traj.getAttacker();
        Color color = attacker.isPlayerOne() ? player1Color : player2Color;
        
        double startX = traj.getStartX();
        double startY = traj.getStartY();
        double endX = traj.getEndX();
        double endY = traj.getEndY();
        
        double currentX = traj.getCurrentX();
        double currentY = traj.getCurrentY();
        
        float alpha = (float) (1.0 - traj.getProgress() * 0.5);
        Color trailColor = new Color(color.getRed(), color.getGreen(), color.getBlue(), (int) (100 * alpha));
        
        g2d.setColor(trailColor);
        g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        
        Line2D trailLine = new Line2D.Double(startX, startY, currentX, currentY);
        g2d.draw(trailLine);
        
        if (traj.isInHitWindow()) {
            g2d.setColor(Color.RED);
            g2d.setStroke(new BasicStroke(3));
            g2d.drawOval((int) currentX - 5, (int) currentY - 5, 10, 10);
        }
        
        if (traj.getProgress() < 0.3) {
            g2d.setColor(new Color(255, 255, 255, 50));
            g2d.setStroke(new BasicStroke(1, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{5, 5}, 0));
            
            Line2D predictionLine = new Line2D.Double(currentX, currentY, endX, endY);
            g2d.draw(predictionLine);
        }
    }
    
    private void drawEffects(Graphics2D g2d) {
        EffectSystem effectSystem = gameEngine.getEffectSystem();
        List<EffectSystem.Effect> effects = effectSystem.getEffects();
        
        for (EffectSystem.Effect effect : effects) {
            drawEffect(g2d, effect);
        }
    }
    
    private void drawEffect(Graphics2D g2d, EffectSystem.Effect effect) {
        int x = (int) effect.getX();
        int y = (int) effect.getY();
        
        if (effect instanceof EffectSystem.ParryEffect) {
            EffectSystem.ParryEffect parryEffect = (EffectSystem.ParryEffect) effect;
            g2d.setColor(parryEffect.getColor());
            g2d.setStroke(new BasicStroke(3));
            
            double radius = parryEffect.getRadius();
            g2d.drawOval((int) (x - radius), (int) (y - radius), 
                          (int) (radius * 2), (int) (radius * 2));
        } else if (effect instanceof EffectSystem.PerfectParryEffect) {
            EffectSystem.PerfectParryEffect perfectEffect = (EffectSystem.PerfectParryEffect) effect;
            g2d.setColor(perfectEffect.getColor());
            g2d.setStroke(new BasicStroke(4));
            
            double radius = perfectEffect.getRadius();
            int ringCount = perfectEffect.getRingCount();
            
            for (int i = 0; i < ringCount; i++) {
                double ringRadius = radius * (1.0 - i * 0.2);
                g2d.drawOval((int) (x - ringRadius), (int) (y - ringRadius),
                              (int) (ringRadius * 2), (int) (ringRadius * 2));
            }
        } else if (effect instanceof EffectSystem.ClashEffect) {
            EffectSystem.ClashEffect clashEffect = (EffectSystem.ClashEffect) effect;
            g2d.setColor(clashEffect.getColor());
            g2d.setStroke(new BasicStroke(2));
            
            double radius = clashEffect.getRadius();
            int sparks = clashEffect.getSparks();
            
            for (int i = 0; i < sparks; i++) {
                double angle = Math.toRadians(i * (360.0 / sparks));
                double dist = radius * (0.5 + Math.random() * 0.5);
                
                int sparkX = x + (int) (Math.cos(angle) * dist);
                int sparkY = y + (int) (Math.sin(angle) * dist);
                
                g2d.fillOval(sparkX - 2, sparkY - 2, 4, 4);
            }
        } else if (effect instanceof EffectSystem.HitEffect) {
            EffectSystem.HitEffect hitEffect = (EffectSystem.HitEffect) effect;
            g2d.setColor(hitEffect.getColor());
            g2d.setStroke(new BasicStroke(3));
            
            double radius = hitEffect.getRadius();
            g2d.drawOval((int) (x - radius), (int) (y - radius),
                          (int) (radius * 2), (int) (radius * 2));
        } else if (effect instanceof EffectSystem.WeaponBreakEffect) {
            EffectSystem.WeaponBreakEffect breakEffect = (EffectSystem.WeaponBreakEffect) effect;
            g2d.setColor(breakEffect.getColor());
            
            for (EffectSystem.WeaponBreakEffect.Particle particle : breakEffect.getParticles()) {
                int px = (int) particle.getX();
                int py = (int) particle.getY();
                g2d.fillRect(px - 2, py - 2, 4, 4);
            }
        } else if (effect instanceof EffectSystem.CloseCombatEffect) {
            EffectSystem.CloseCombatEffect ccEffect = (EffectSystem.CloseCombatEffect) effect;
            g2d.setColor(ccEffect.getColor());
            g2d.setStroke(new BasicStroke(4));
            
            double pulseSize = ccEffect.getPulseSize();
            g2d.drawOval((int) (x - pulseSize), (int) (y - pulseSize),
                          (int) (pulseSize * 2), (int) (pulseSize * 2));
        }
    }
    
    private void drawHUD(Graphics2D g2d, int width, int height) {
        Player player1 = gameEngine.getPlayer1();
        Player player2 = gameEngine.getPlayer2();
        
        drawPlayerHUD(g2d, player1, 20, 20, true);
        
        drawPlayerHUD(g2d, player2, width - 220, 20, false);
        
        if (gameEngine.getDifficulty() != null) {
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("宋体", Font.PLAIN, 12));
            String difficultyText = "难度: " + gameEngine.getDifficulty().getName() + " | 帧率: " + FPS + "FPS";
            g2d.drawString(difficultyText, width / 2 - 70, 20);
        }
    }
    
    private void drawPlayerHUD(Graphics2D g2d, Player player, int x, int y, boolean isLeft) {
        String name = player.getName();
        Color color = isLeft ? player1Color : player2Color;
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("宋体", Font.BOLD, 14));
        if (isLeft) {
            g2d.drawString(name, x, y);
        } else {
            int textWidth = g2d.getFontMetrics().stringWidth(name);
            g2d.drawString(name, x + 200 - textWidth, y);
        }
        
        int barWidth = 200;
        int barHeight = 15;
        int barY = y + 20;
        
        g2d.setColor(new Color(60, 60, 70));
        g2d.fillRect(x, barY, barWidth, barHeight);
        
        double balancePercent = player.getBalancePercentage() / 100.0;
        Color balanceColor = Color.GREEN;
        
        if (balancePercent < 0.3) {
            balanceColor = Color.RED;
        } else if (balancePercent < 0.6) {
            balanceColor = Color.YELLOW;
        }
        
        g2d.setColor(balanceColor);
        g2d.fillRect(x, barY, (int) (barWidth * balancePercent), barHeight);
        
        g2d.setColor(color);
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRect(x, barY, barWidth, barHeight);
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("宋体", Font.PLAIN, 11));
        String balanceText = String.format("平衡: %.1f%%", player.getBalancePercentage());
        if (isLeft) {
            g2d.drawString(balanceText, x, barY + 35);
        } else {
            int textWidth = g2d.getFontMetrics().stringWidth(balanceText);
            g2d.drawString(balanceText, x + 200 - textWidth, barY + 35);
        }
        
        if (player.getWeapon() != null && !player.isWeaponBroken()) {
            int durabilityY = barY + 45;
            double durabilityPercent = player.getWeapon().getDurabilityPercentage() / 100.0;
            
            g2d.setColor(new Color(60, 60, 70));
            g2d.fillRect(x, durabilityY, barWidth, barHeight - 3);
            
            Color durabilityColor = new Color(192, 192, 192);
            if (durabilityPercent < 0.3) {
                durabilityColor = new Color(255, 100, 100);
            } else if (durabilityPercent < 0.6) {
                durabilityColor = new Color(255, 200, 100);
            }
            
            g2d.setColor(durabilityColor);
            g2d.fillRect(x, durabilityY, (int) (barWidth * durabilityPercent), barHeight - 3);
            
            g2d.setColor(color);
            g2d.drawRect(x, durabilityY, barWidth, barHeight - 3);
            
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("宋体", Font.PLAIN, 10));
            String durabilityText = String.format("兵刃耐久: %.1f%%", player.getWeapon().getDurabilityPercentage());
            if (isLeft) {
                g2d.drawString(durabilityText, x, durabilityY + 20);
            } else {
                int textWidth = g2d.getFontMetrics().stringWidth(durabilityText);
                g2d.drawString(durabilityText, x + 200 - textWidth, durabilityY + 20);
            }
        } else if (player.isWeaponBroken()) {
            int durabilityY = barY + 45;
            
            g2d.setColor(Color.RED);
            g2d.setFont(new Font("宋体", Font.BOLD, 12));
            if (isLeft) {
                g2d.drawString("兵刃已断裂!", x, durabilityY + 10);
            } else {
                int textWidth = g2d.getFontMetrics().stringWidth("兵刃已断裂!");
                g2d.drawString("兵刃已断裂!", x + 200 - textWidth, durabilityY + 10);
            }
        }
    }
    
    private void drawCloseCombatIndicator(Graphics2D g2d, int width, int height) {
        g2d.setColor(new Color(255, 50, 50, 100));
        g2d.fillRect(0, 0, width, height);
        
        g2d.setColor(Color.RED);
        g2d.setFont(new Font("宋体", Font.BOLD, 36));
        
        String text = "近身缠斗 - 一击必杀!";
        int textWidth = g2d.getFontMetrics().stringWidth(text);
        
        g2d.drawString(text, width / 2 - textWidth / 2, 100);
    }
    
    private void drawGameOver(Graphics2D g2d, int width, int height) {
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRect(0, 0, width, height);
        
        g2d.setColor(new Color(255, 215, 0));
        g2d.setFont(new Font("宋体", Font.BOLD, 48));
        
        String winner = gameEngine.getWinner();
        String text = winner + " 获胜!";
        int textWidth = g2d.getFontMetrics().stringWidth(text);
        
        g2d.drawString(text, width / 2 - textWidth / 2, height / 2 - 50);
        
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("宋体", Font.PLAIN, 20));
        String instruction = "可点击下方按钮，或按 R 重新开始 | 按 ESC 返回菜单";
        int instrWidth = g2d.getFontMetrics().stringWidth(instruction);
        
        g2d.drawString(instruction, width / 2 - instrWidth / 2, height / 2 + 10);
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        
        if (source == restartButton) {
            mainFrame.restartGame();
        } else if (source == reselectWeaponButton) {
            mainFrame.restartGame();
        } else if (source == exitToMenuButton) {
            mainFrame.returnToMenu();
        } else if (source == exitGameButton) {
            System.exit(0);
        }
    }
}
