package com.game.game;

import com.game.model.*;
import java.util.ArrayList;
import java.util.List;

public class GameEngine {
    private GameState state;
    private Difficulty difficulty;
    private boolean isPvp;
    
    private Player player1;
    private Player player2;
    
    private CollisionSystem collisionSystem;
    private EffectSystem effectSystem;
    private AISystem aiSystem;
    
    private List<AttackTrajectory> trajectories;
    private double deltaTime;
    private long lastUpdateTime;
    
    private String winner;
    private boolean inCloseCombat;
    
    public GameEngine() {
        this.state = GameState.MENU;
        this.difficulty = Difficulty.NORMAL;
        this.isPvp = false;
        this.trajectories = new ArrayList<>();
        this.winner = null;
        this.inCloseCombat = false;
        
        this.collisionSystem = new CollisionSystem();
        this.effectSystem = new EffectSystem();
        this.aiSystem = new AISystem();
    }
    
    public void startNewGame(boolean isPvp, Difficulty difficulty) {
        this.isPvp = isPvp;
        this.difficulty = difficulty;
        this.state = GameState.WEAPON_SELECT;
        this.winner = null;
        this.inCloseCombat = false;
        
        this.player1 = new Player("玩家1", true);
        this.player2 = new Player(isPvp ? "玩家2" : "AI", false);
        
        if (!isPvp) {
            this.player2.setAI(true);
        }
        
        this.player1.setX(250);
        this.player1.setY(300);
        this.player1.setRotation(90);
        
        this.player2.setX(550);
        this.player2.setY(300);
        this.player2.setRotation(-90);
        
        this.trajectories.clear();
        this.effectSystem.clearEffects();
    }
    
    public void selectWeapons(WeaponType p1Weapon, WeaponType p2Weapon) {
        this.player1.setWeapon(new Weapon(p1Weapon));
        this.player2.setWeapon(new Weapon(p2Weapon));
        
        this.aiSystem.setPlayer(player2);
        this.aiSystem.setOpponent(player1);
        this.aiSystem.setDifficulty(difficulty);
        
        this.state = GameState.PLAYING;
        this.lastUpdateTime = System.nanoTime();
    }
    
    public void update() {
        if (state != GameState.PLAYING && state != GameState.CLOSE_COMBAT) {
            return;
        }
        
        long currentTime = System.nanoTime();
        deltaTime = (currentTime - lastUpdateTime) / 1_000_000.0;
        lastUpdateTime = currentTime;
        
        player1.update(deltaTime, difficulty);
        player2.update(deltaTime, difficulty);
        
        if (!isPvp && !player2.isAI()) {
            player2.setAI(true);
        }
        
        if (!isPvp && player2.isAI()) {
            aiSystem.update(deltaTime);
        }
        
        updateTrajectories();
        checkCollisions();
        checkCloseCombat();
        effectSystem.update(deltaTime);
        checkGameOver();
    }
    
    private void updateTrajectories() {
        List<AttackTrajectory> newTrajectories = new ArrayList<>();
        
        for (AttackTrajectory traj : trajectories) {
            traj.update(deltaTime);
            if (!traj.isExpired()) {
                newTrajectories.add(traj);
            }
        }
        
        if (player1.isAttacking() && player1.getCurrentAttackType() != null) {
            if (!hasTrajectoryFor(player1)) {
                newTrajectories.add(createTrajectory(player1));
            }
        }
        
        if (player2.isAttacking() && player2.getCurrentAttackType() != null) {
            if (!hasTrajectoryFor(player2)) {
                newTrajectories.add(createTrajectory(player2));
            }
        }
        
        trajectories = newTrajectories;
    }
    
    private boolean hasTrajectoryFor(Player player) {
        for (AttackTrajectory traj : trajectories) {
            if (traj.getAttacker() == player) {
                return true;
            }
        }
        return false;
    }
    
    private AttackTrajectory createTrajectory(Player player) {
        double startX = player.getX();
        double startY = player.getY();
        AttackType attackType = player.getCurrentAttackType();
        Weapon weapon = player.getWeapon();
        
        double weaponLength = 0;
        if (weapon != null && !player.isWeaponBroken()) {
            weaponLength = weapon.getHitboxLength();
        } else {
            weaponLength = 40;
        }
        
        double angleRad = Math.toRadians(player.getRotation() + attackType.getBaseAngle());
        double endX = startX + Math.cos(angleRad) * weaponLength;
        double endY = startY + Math.sin(angleRad) * weaponLength;
        
        return new AttackTrajectory(player, attackType, startX, startY, endX, endY, 
                                     weaponLength, player.getAttackSpeed());
    }
    
    private void checkCollisions() {
        for (AttackTrajectory traj : trajectories) {
            if (traj.isCompleted() && !traj.isHit()) {
                continue;
            }
            
            Player attacker = traj.getAttacker();
            Player defender = (attacker == player1) ? player2 : player1;
            
            if (defender.isStunned()) {
                continue;
            }
            
            if (collisionSystem.checkWeaponCollision(traj, defender, difficulty)) {
                CollisionResult result = collisionSystem.getLastResult();
                
                if (result.isParried()) {
                    effectSystem.addParryEffect(traj.getEndX(), traj.getEndY());
                    
                    double parryBalanceDamage = result.getBalanceDamage() * 1.5;
                    attacker.applyBalanceDamage(parryBalanceDamage);
                    attacker.applyWeaponDamage(result.getWeaponDamage() * 0.5, difficulty);
                    
                    traj.setHit(true);
                } else if (result.isWeaponClash()) {
                    effectSystem.addClashEffect(traj.getEndX(), traj.getEndY());
                    
                    attacker.applyWeaponDamage(result.getWeaponDamage() * 0.3, difficulty);
                    defender.applyWeaponDamage(result.getWeaponDamage() * 0.3, difficulty);
                    
                    double clashBalance = Math.min(result.getBalanceDamage(), 10);
                    attacker.applyBalanceDamage(clashBalance);
                    defender.applyBalanceDamage(clashBalance);
                    
                    traj.setHit(true);
                } else if (result.isHit()) {
                    effectSystem.addHitEffect(traj.getEndX(), traj.getEndY());
                    
                    defender.applyBalanceDamage(result.getBalanceDamage());
                    defender.applyWeaponDamage(result.getWeaponDamage(), difficulty);
                    
                    traj.setHit(true);
                }
            }
        }
    }
    
    private void checkCloseCombat() {
        if (player1.isWeaponBroken() && player2.isWeaponBroken()) {
            if (!inCloseCombat) {
                inCloseCombat = true;
                state = GameState.CLOSE_COMBAT;
                player1.enterCloseCombat();
                player2.enterCloseCombat();
            }
            
            double distance = Math.sqrt(
                Math.pow(player1.getX() - player2.getX(), 2) +
                Math.pow(player1.getY() - player2.getY(), 2)
            );
            
            if (distance < 80) {
                if (player1.isAttacking() && player1.getAttackProgress() > 0.5) {
                    winner = player1.getName();
                    state = GameState.GAME_OVER;
                } else if (player2.isAttacking() && player2.getAttackProgress() > 0.5) {
                    winner = player2.getName();
                    state = GameState.GAME_OVER;
                }
            }
        } else if (inCloseCombat) {
            inCloseCombat = false;
            state = GameState.PLAYING;
            player1.exitCloseCombat();
            player2.exitCloseCombat();
        }
    }
    
    private void checkGameOver() {
        if (state == GameState.GAME_OVER) {
            return;
        }
        
        if (player1.isWeaponBroken() && !player2.isWeaponBroken()) {
            double distance = Math.sqrt(
                Math.pow(player1.getX() - player2.getX(), 2) +
                Math.pow(player1.getY() - player2.getY(), 2)
            );
            
            if (distance < 150 && player2.isAttacking() && player2.getAttackProgress() > 0.7) {
                winner = player2.getName();
                state = GameState.GAME_OVER;
                return;
            }
        }
        
        if (player2.isWeaponBroken() && !player1.isWeaponBroken()) {
            double distance = Math.sqrt(
                Math.pow(player1.getX() - player2.getX(), 2) +
                Math.pow(player1.getY() - player2.getY(), 2)
            );
            
            if (distance < 150 && player1.isAttacking() && player1.getAttackProgress() > 0.7) {
                winner = player1.getName();
                state = GameState.GAME_OVER;
            }
        }
    }
    
    public void playerAttack(Player player, AttackType attackType) {
        if (state != GameState.PLAYING && state != GameState.CLOSE_COMBAT) {
            return;
        }
        
        if (player == player1 || (isPvp && player == player2)) {
            player.startAttack(attackType);
        }
    }
    
    public void playerParry(Player player) {
        if (state != GameState.PLAYING) {
            return;
        }
        
        if (player == player1 || (isPvp && player == player2)) {
            player.startParry();
        }
    }
    
    public void playerCancelParry(Player player) {
        if (player == player1 || (isPvp && player == player2)) {
            player.cancelParry();
        }
    }
    
    public void movePlayer(Player player, double dx, double dy) {
        if (state != GameState.PLAYING && state != GameState.CLOSE_COMBAT) {
            return;
        }
        
        if (player.isStunned()) {
            return;
        }
        
        double newX = Math.max(50, Math.min(750, player.getX() + dx));
        double newY = Math.max(100, Math.min(500, player.getY() + dy));
        
        player.setX(newX);
        player.setY(newY);
    }
    
    public GameState getState() { return state; }
    public void setState(GameState state) { this.state = state; }
    public Difficulty getDifficulty() { return difficulty; }
    public void setDifficulty(Difficulty difficulty) { this.difficulty = difficulty; }
    public boolean isPvp() { return isPvp; }
    
    public Player getPlayer1() { return player1; }
    public Player getPlayer2() { return player2; }
    public List<AttackTrajectory> getTrajectories() { return trajectories; }
    public EffectSystem getEffectSystem() { return effectSystem; }
    
    public String getWinner() { return winner; }
    public boolean isInCloseCombat() { return inCloseCombat; }
}
