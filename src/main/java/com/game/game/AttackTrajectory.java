package com.game.game;

import com.game.model.AttackType;
import com.game.model.Player;

public class AttackTrajectory {
    private final Player attacker;
    private final AttackType attackType;
    
    private final double startX;
    private final double startY;
    private final double endX;
    private final double endY;
    
    private final double weaponLength;
    private final double speed;
    
    private double progress;
    private boolean hit;
    private boolean expired;
    
    public AttackTrajectory(Player attacker, AttackType attackType,
                           double startX, double startY, double endX, double endY,
                           double weaponLength, double speed) {
        this.attacker = attacker;
        this.attackType = attackType;
        this.startX = startX;
        this.startY = startY;
        this.endX = endX;
        this.endY = endY;
        this.weaponLength = weaponLength;
        this.speed = speed;
        this.progress = 0;
        this.hit = false;
        this.expired = false;
    }
    
    public void update(double deltaTime) {
        if (progress < 1.0) {
            progress += speed * deltaTime * 0.001;
            if (progress > 1.0) {
                progress = 1.0;
            }
        } else if (progress >= 1.0 && !expired) {
            expired = true;
        }
    }
    
    public double getCurrentX() {
        return startX + (endX - startX) * progress;
    }
    
    public double getCurrentY() {
        return startY + (endY - startY) * progress;
    }
    
    public boolean isInHitWindow() {
        return progress >= 0.3 && progress <= 0.85;
    }
    
    public double getPredictedX(double futureProgress) {
        double fp = Math.max(0, Math.min(1.0, futureProgress));
        return startX + (endX - startX) * fp;
    }
    
    public double getPredictedY(double futureProgress) {
        double fp = Math.max(0, Math.min(1.0, futureProgress));
        return startY + (endY - startY) * fp;
    }
    
    public Player getAttacker() { return attacker; }
    public AttackType getAttackType() { return attackType; }
    
    public double getStartX() { return startX; }
    public double getStartY() { return startY; }
    public double getEndX() { return endX; }
    public double getEndY() { return endY; }
    
    public double getWeaponLength() { return weaponLength; }
    public double getSpeed() { return speed; }
    
    public double getProgress() { return progress; }
    public void setProgress(double progress) { this.progress = progress; }
    
    public boolean isHit() { return hit; }
    public void setHit(boolean hit) { this.hit = hit; }
    
    public boolean isExpired() { return expired; }
    public void setExpired(boolean expired) { this.expired = expired; }
    
    public boolean isCompleted() {
        return progress >= 1.0;
    }
}
