package com.game.model;

import java.awt.Color;

public class Weapon {
    private final WeaponType type;
    private double currentDurability;
    private final Color weaponColor;
    
    public Weapon(WeaponType type) {
        this.type = type;
        this.currentDurability = type.getDurability();
        this.weaponColor = getColorForType(type);
    }
    
    private Color getColorForType(WeaponType type) {
        return switch (type) {
            case DAGGER -> new Color(192, 192, 192);
            case SHORT_SWORD -> new Color(169, 169, 169);
            case LONG_SWORD -> new Color(139, 139, 139);
            case SPEAR -> new Color(160, 120, 60);
            case HALBERD -> new Color(105, 105, 105);
            case TWIN_BLADES -> new Color(200, 200, 200);
        };
    }
    
    public void applyDamage(double damage) {
        this.currentDurability = Math.max(0, this.currentDurability - damage);
    }
    
    public void resetDurability() {
        this.currentDurability = type.getDurability();
    }
    
    public boolean isBroken() {
        return currentDurability <= 0;
    }
    
    public double getCurrentDurability() {
        return currentDurability;
    }
    
    public double getDurabilityPercentage() {
        return currentDurability / type.getDurability() * 100;
    }
    
    public WeaponType getType() {
        return type;
    }
    
    public Color getWeaponColor() {
        return weaponColor;
    }
    
    public double getHitboxLength() {
        return type.getLength();
    }
    
    public double getHitboxWidth() {
        return switch (type) {
            case DAGGER, SHORT_SWORD, LONG_SWORD, TWIN_BLADES -> 8;
            case SPEAR -> 6;
            case HALBERD -> 10;
        };
    }
}
