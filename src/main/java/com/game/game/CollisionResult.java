package com.game.game;

public class CollisionResult {
    private boolean hit;
    private boolean parried;
    private boolean perfectParry;
    private boolean weaponClash;
    private double balanceDamage;
    private double weaponDamage;
    
    public CollisionResult() {
        reset();
    }
    
    public void reset() {
        this.hit = false;
        this.parried = false;
        this.perfectParry = false;
        this.weaponClash = false;
        this.balanceDamage = 0;
        this.weaponDamage = 0;
    }
    
    public boolean isHit() { return hit; }
    public void setHit(boolean hit) { this.hit = hit; }
    
    public boolean isParried() { return parried; }
    public void setParried(boolean parried) { this.parried = parried; }
    
    public boolean isPerfectParry() { return perfectParry; }
    public void setPerfectParry(boolean perfectParry) { this.perfectParry = perfectParry; }
    
    public boolean isWeaponClash() { return weaponClash; }
    public void setWeaponClash(boolean weaponClash) { this.weaponClash = weaponClash; }
    
    public double getBalanceDamage() { return balanceDamage; }
    public void setBalanceDamage(double balanceDamage) { this.balanceDamage = balanceDamage; }
    
    public double getWeaponDamage() { return weaponDamage; }
    public void setWeaponDamage(double weaponDamage) { this.weaponDamage = weaponDamage; }
}
