package com.game.model;

public class Player {
    private final String name;
    private final boolean isPlayerOne;
    private boolean isAI;
    
    private double balance;
    private final double maxBalance = 100.0;
    private double balanceRecovery = 0.3;
    
    private Weapon weapon;
    private boolean weaponBroken;
    
    private double x;
    private double y;
    private double rotation;
    
    private boolean isAttacking;
    private boolean isParrying;
    private boolean isStunned;
    private boolean inCloseCombat;
    
    private AttackType currentAttackType;
    private double attackProgress;
    private double attackSpeed;
    
    private double parryWindowTimer;
    private boolean canParry;
    
    private double stunnedTimer;
    
    public Player(String name, boolean isPlayerOne) {
        this.name = name;
        this.isPlayerOne = isPlayerOne;
        this.isAI = false;
        this.balance = maxBalance;
        this.weaponBroken = false;
        this.isAttacking = false;
        this.isParrying = false;
        this.isStunned = false;
        this.inCloseCombat = false;
        this.canParry = true;
    }
    
    public void reset() {
        this.balance = maxBalance;
        this.weaponBroken = false;
        this.isAttacking = false;
        this.isParrying = false;
        this.isStunned = false;
        this.inCloseCombat = false;
        this.canParry = true;
        this.attackProgress = 0;
        this.parryWindowTimer = 0;
        this.stunnedTimer = 0;
        if (this.weapon != null) {
            this.weapon.resetDurability();
        }
    }
    
    public void update(double deltaTime, Difficulty difficulty) {
        if (isStunned) {
            stunnedTimer -= deltaTime;
            if (stunnedTimer <= 0) {
                isStunned = false;
                stunnedTimer = 0;
            }
            return;
        }
        
        if (balance < maxBalance) {
            double recoveryRate = balanceRecovery;
            if (weapon != null) {
                recoveryRate *= (1.0 + weapon.getType().getWeight() * 0.005);
            }
            balance = Math.min(maxBalance, balance + recoveryRate * deltaTime);
        }
        
        if (isAttacking) {
            double effectiveSpeed = attackSpeed;
            if (difficulty != null && !isPlayerOne) {
                effectiveSpeed *= difficulty.getAiReactionMultiplier();
            }
            attackProgress += effectiveSpeed * deltaTime;
            
            if (attackProgress >= 1.0) {
                isAttacking = false;
                attackProgress = 0;
                currentAttackType = null;
            }
        }
        
        if (isParrying && !canParry) {
            parryWindowTimer -= deltaTime;
            if (parryWindowTimer <= 0) {
                isParrying = false;
                canParry = true;
                parryWindowTimer = 0;
            }
        }
    }
    
    public void startAttack(AttackType attackType) {
        if (isStunned || isAttacking || isParrying || weaponBroken) {
            return;
        }
        
        this.currentAttackType = attackType;
        this.isAttacking = true;
        this.attackProgress = 0;
        
        if (weapon != null) {
            this.attackSpeed = weapon.getType().getEffectiveSpeed() * 0.003;
        } else {
            this.attackSpeed = 0.005;
        }
    }
    
    public void startParry() {
        if (isStunned || isAttacking || isParrying || weaponBroken || !canParry) {
            return;
        }
        
        this.isParrying = true;
        this.canParry = false;
        
        if (weapon != null) {
            this.parryWindowTimer = weapon.getType().getParryWindow();
        } else {
            this.parryWindowTimer = 5;
        }
    }
    
    public void cancelParry() {
        this.isParrying = false;
        this.canParry = true;
        this.parryWindowTimer = 0;
    }
    
    public void applyBalanceDamage(double damage) {
        this.balance = Math.max(0, this.balance - damage);
        
        if (this.balance <= 0) {
            this.isStunned = true;
            this.stunnedTimer = 2000;
        }
    }
    
    public void applyWeaponDamage(double damage, Difficulty difficulty) {
        if (weapon == null) {
            return;
        }
        
        double effectiveDamage = damage;
        if (difficulty != null && isPlayerOne) {
            effectiveDamage *= difficulty.getAiDamageMultiplier();
        }
        
        weapon.applyDamage(effectiveDamage);
        
        if (weapon.isBroken()) {
            this.weaponBroken = true;
            this.balance = Math.max(0, this.balance - 30);
        }
    }
    
    public void stun(double duration) {
        this.isStunned = true;
        this.stunnedTimer = duration;
    }
    
    public void enterCloseCombat() {
        this.inCloseCombat = true;
    }
    
    public void exitCloseCombat() {
        this.inCloseCombat = false;
    }
    
    public String getName() { return name; }
    public boolean isPlayerOne() { return isPlayerOne; }
    public boolean isAI() { return isAI; }
    public void setAI(boolean AI) { isAI = AI; }
    
    public double getBalance() { return balance; }
    public double getMaxBalance() { return maxBalance; }
    public double getBalancePercentage() { return balance / maxBalance * 100; }
    
    public Weapon getWeapon() { return weapon; }
    public void setWeapon(Weapon weapon) { this.weapon = weapon; }
    public boolean isWeaponBroken() { return weaponBroken; }
    
    public double getX() { return x; }
    public void setX(double x) { this.x = x; }
    public double getY() { return y; }
    public void setY(double y) { this.y = y; }
    public double getRotation() { return rotation; }
    public void setRotation(double rotation) { this.rotation = rotation; }
    
    public boolean isAttacking() { return isAttacking; }
    public boolean isParrying() { return isParrying; }
    public boolean isStunned() { return isStunned; }
    public boolean isInCloseCombat() { return inCloseCombat; }
    
    public AttackType getCurrentAttackType() { return currentAttackType; }
    public double getAttackProgress() { return attackProgress; }
    
    public boolean isInParryWindow() {
        return isParrying && parryWindowTimer > 0;
    }
    
    public double getAttackSpeed() { return attackSpeed; }
    
    public double getStunnedTimer() { return stunnedTimer; }
}
